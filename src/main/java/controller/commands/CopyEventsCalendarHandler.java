package controller.commands;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

import controller.service.CalendarService;
import controller.service.UserService;
import util.ExceptionHandler;

/**
 * Command handler for copying events between calendars.
 * Supports three types of copy operations:
 * <ul>
 *   <li>Copying a single event to another calendar</li>
 *   <li>Copying all events on a specific date to another calendar</li>
 *   <li>Copying all events within a date range to another calendar</li>
 * </ul>
 */
public class CopyEventsCalendarHandler implements CommandHandler {

  private final String[] command;

  public CopyEventsCalendarHandler(String[] command) {
    this.command = command;
  }

  // copy single event

  // copy all events on a date

  // copy all events in date range

  @Override
  public void execute(CalendarService calendarService, UserService userService) {
    try {
      if (command[0].equals("copy") && command[1].equals("event")) {
        String eventName = command[2];
        if (!Objects.equals(command[3], "on")) {
          System.out.println("invalid command. \"on\"  is missing.");
          return;
        }
        LocalDateTime startTime = LocalDateTime.parse(command[4]);
        if (!Objects.equals(command[5], "--target")) {
          System.out.println("invalid command. \"--target\"  is missing.");
          return;
        }
        String targetCalendarName = command[6];
        if (!Objects.equals(command[7], "to")) {
          System.out.println("invalid command. \"to\"  is missing.");
          return;
        }
        LocalDateTime targetStartTime = LocalDateTime.parse(command[8]);
        if (userService.copySingleEvent(eventName, startTime,
                targetCalendarName, targetStartTime)) {
          System.out.println("Event copied successfully.");
        } else {
          System.out.println("Event could not be copied.");
        }
      } else {
        // copy events on date
        if (Objects.equals(command[2], "on")) {
          LocalDate startDate = LocalDate.parse(command[3]);
          if (!Objects.equals(command[4], "--target")) {
            System.out.println("invalid command. \"--target\"  is missing.");
            return;
          }
          String targetCalendarName = command[5];
          if (!Objects.equals(command[6], "to")) {
            System.out.println("invalid command. \"to\"  is missing.");
            return;
          }
          LocalDate targetStartDate = LocalDate.parse(command[7]);
          if (userService.copyEventsOnDate(startDate, targetCalendarName, targetStartDate)) {
            System.out.println("Events copied successfully.");
          } else {
            System.out.println("Events could not be copied.");
          }
        } else if (Objects.equals(command[2], "between")) {
          LocalDate startDate = LocalDate.parse(command[3]);
          if (!Objects.equals(command[4], "and")) {
            System.out.println("invalid command. \"and\"  is missing.");
            return;
          }
          LocalDate endDate = LocalDate.parse(command[5]);
          if (!Objects.equals(command[6], "--target")) {
            System.out.println("invalid command. \"--target\"  is missing.");
            return;
          }
          String targetCalendarName = command[7];
          if (!Objects.equals(command[8], "to")) {
            System.out.println("invalid command. \"to\"  is missing.");
            return;
          }
          LocalDate targetStartDate = LocalDate.parse(command[9]);
          if (userService.copyEventsInDateRange(startDate, endDate, targetCalendarName,
                  targetStartDate)) {
            System.out.println("Events copied successfully.");
          } else {
            System.out.println("Events could not be copied.");
          }
        } else {
          System.out.println("Invalid copy command");
        }
      }
    } catch (Exception e) {
      ExceptionHandler.handleInvalidCommandException(e);
    }
  }
}
