package controller.commands;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

import controller.service.CalendarService;
import controller.service.UserService;
import util.ExceptionHandler;

/**
 * This class will handle commands related to user status.
 */
public class UserStatusHandler implements CommandHandler {
  private LocalDateTime dateTime;
  private boolean isValidDate;

  /**
   * Initializes the datetime.
   *
   * @param args the command
   */
  public UserStatusHandler(String[] args) {
    this.isValidDate = true;
    try {
      this.dateTime = LocalDateTime.parse(args[3]);
    } catch (DateTimeParseException e) {
      ExceptionHandler.handleDateTimeParseException(e);
      this.isValidDate = false;
    }
  }

  @Override
  public void execute(CalendarService calendarService, UserService userService) {
    if (isValidDate) {
      boolean isBusy = calendarService.showUserStatus(dateTime);
      System.out.println(isBusy ? "Busy" : "Available");
    }
  }
}
