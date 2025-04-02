package controller.commands;

import java.time.LocalDateTime;
import java.util.Arrays;

import controller.service.CalendarService;
import controller.service.UserService;
import util.ExceptionHandler;

/**
 * Handles editing of event/s.
 * - Edit a single event instance.
 * - Edit all future events with the same name.
 * - Edit all events with the same name.
 * Commands.
 * - edit event property eventName from start to end with NewValue.
 * - edit events property eventName from start with NewValue.
 * - edit events property eventName NewValue.
 */
public class EditEventHandler implements CommandHandler {
  private String property;
  private String eventName;
  private LocalDateTime start;
  private LocalDateTime end;
  private String newValue;
  private boolean editAll;
  private boolean editFrom;
  private boolean isValidCommand = true;

  /**
   * Initializes the fields for edit event.
   *
   * @param command the command
   */
  public EditEventHandler(String[] command) {
    try {
      this.property = command[2];
      this.eventName = command[3];

      // Check which edit command is being used
      if (command.length > 5 && command[4].equalsIgnoreCase("from")) {
        this.start = LocalDateTime.parse(command[5]);
        this.end = (command.length > 7 && command[6].equalsIgnoreCase("to"))
                ? LocalDateTime.parse(command[7]) : null;
        this.newValue = command[command.length - 1];
        this.editFrom = end == null; // If no "to" argument, modify future occurrences
        this.editAll = false;
        System.out.println("Editing from: " + start + (end != null ? " to: " + end : "")
                + ", new Value: " + newValue);

      } else {
        this.start = null;
        this.end = null;
        this.newValue = command[4];
        this.editAll = true;
        this.editFrom = false;
        System.out.println("Editing all events with new Value: " + newValue);
      }

      if (command.length > 8 && command[4].equals("from")
              && command[6].equals("to") && command[8].equals("with")) {
        this.newValue = String.join(" ", Arrays.copyOfRange(command, 9,
                command.length));
        System.out.println("Extracted new Value with from-to-with structure: " + newValue);
      } else if (command.length > 6 && command[4].equals("from") && command[6].equals("with")) {
        this.newValue = String.join(" ", Arrays.copyOfRange(command, 7,
                command.length));
        System.out.println("Extracted newValue with from-with structure: " + newValue);
      } else if (command[1].equals("events")) {
        this.newValue = String.join(" ", Arrays.copyOfRange(command, 4,
                command.length));
        System.out.println("Extracted new Value for all events: " + newValue);
      }
    } catch (Exception e) {
      ExceptionHandler.handleInvalidCommandException(e);
      this.isValidCommand = false;
    }
  }

  @Override
  public void execute(CalendarService calendarService, UserService userService) {
    if (!this.isValidCommand) {
      return;
    }
    if (editAll && !editFrom) {
      System.out.println("Editing all events with same name.");
      calendarService.editEventsWithSameName(eventName, property, newValue);
    } else if (editFrom) {
      System.out.println("Editing all events with or after start date.");
      calendarService.editEventsFromStartDateTime(eventName, start, property, newValue);
    } else {
      System.out.println("Editing a single event.");
      calendarService.editSingleInstanceOfEvent(eventName, start, end, property, newValue);
    }
  }
}
