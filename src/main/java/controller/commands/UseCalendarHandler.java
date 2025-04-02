package controller.commands;

import java.util.Objects;

import controller.service.CalendarService;
import controller.service.UserService;
import model.calendar.AdapterCalendar;

/**
 * Handler to handle commands for using a calendar.
 */
public class UseCalendarHandler implements CommandHandler {

  private final String[] command;

  /**
   * Initializes the command parameter.
   * @param command the command parameter.
   */
  public UseCalendarHandler(String[] command) {
    this.command = command;
  }

  @Override
  public void execute(CalendarService calendarService, UserService userService) {
    // do nothing here
  }

  /**
   * Method to fetch and return the using calendar so that we can track the calendar using.
   * @param userService the user service.
   * @return Calendar to be used further.
   */
  public AdapterCalendar getCalendar(UserService userService) {
    if (!Objects.equals(command[2], "--name")) {
      System.out.println("--name required");
      return null;
    }
    String calendarName = command[3];
    return userService.useCalendar(calendarName);
  }
}
