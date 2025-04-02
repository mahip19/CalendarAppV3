package controller.commands;

import java.util.Objects;

import controller.service.CalendarService;
import controller.service.UserService;
import util.ExceptionHandler;

/**
 * Handler to handle commands for editing name or timezone of a calendar.
 */
public class EditCalendarHandler implements CommandHandler {

  private final String[] command;

  /**
   * Initializes the command parameters.
   * @param command the command parameters.
   */
  public EditCalendarHandler(String[] command) {
    this.command = command;
  }

  @Override
  public void execute(CalendarService calendarService, UserService userService) {
    // edit calendar --name <name-of-calendar> --property <property-name> <new-property-value>
    try {
      if (command.length < 6) {
        System.out.println("invalid command");
        return;
      }
      if (!Objects.equals(command[2], "--name")) {
        System.out.println("invalid command. --name required");
        return;
      }
      String calendarName = command[3];
      if (!Objects.equals(command[4], "--property")) {
        System.out.println("invalid command. --property required");
        return;
      }
      String property = command[5];
      String value = command[6];
      if (userService.editCalendar(calendarName, property, value)) {
        System.out.println("calendar edited successfully");
      } else {
        System.out.println("calendar edit failed");
      }
    } catch (Exception e) {
      ExceptionHandler.handleInvalidCommandException(e);
    }
  }
}
