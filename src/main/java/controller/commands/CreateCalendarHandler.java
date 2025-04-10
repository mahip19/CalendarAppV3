package controller.commands;

import java.util.Objects;
import java.util.TimeZone;

import controller.service.CalendarService;
import controller.service.UserService;
import util.ExceptionHandler;

/**
 * Command handler for creating new calendars in the application.
 * Processes commands in the format: create calendar --name [name] --timezone [area/location].
 */
public class CreateCalendarHandler implements CommandHandler {

  private final String[] command;

  public CreateCalendarHandler(String[] command) {
    this.command = command;
  }

  @Override
  public void execute(CalendarService calendarService, UserService userService) {
    // calendar name, timezone
    try {
      if (!Objects.equals(command[2], "--name")) {
        System.out.println("invalid command. --name required");
        return;
      }
      String calendarName = command[3];
      if (!Objects.equals(command[4], "--timezone")) {
        System.out.println("invalid command. --timezone required");
        return;
      }

      String tzc = command[5];
      TimeZone tz = TimeZone.getTimeZone(tzc);
      if (!tzc.matches("^[A-Za-z]+/[A-Za-z_]+$") || "GMT".equals(tz.getID())) {
        System.out.println("invalid timezone format. area/location is required");
        return;
      }
      System.out.println("Creating Calendar " + calendarName + " with timezone " + tz.getID());
      if (!userService.createCalendar(calendarName, tz)) {
        System.out.println("Calendar creation failed.");
        return;
      }
      System.out.println("Calendar created.");
    } catch (Exception e) {
      ExceptionHandler.handleInvalidCommandException(e);
    }
  }
}
