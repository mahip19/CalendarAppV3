package controller.commands;

import java.util.Objects;

import controller.service.CalendarService;
import controller.service.UserService;
import model.calendar.AdapterCalendar;

/**
 * Command handler for selecting a calendar as the active calendar.
 * Processes commands in the format: use calendar --name [calendar-name].
 *
 * <p>Unlike other command handlers, this class has a specialized implementation
 * that provides direct access to the selected calendar through the getCalendar method.
 * The execute method is essentially a no-op as the actual calendar selection occurs
 * through the getCalendar method.</p>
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
