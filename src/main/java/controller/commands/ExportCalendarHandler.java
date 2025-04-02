package controller.commands;

import controller.service.CalendarService;
import controller.service.UserService;
import util.ExceptionHandler;

/**
 * This class will handle the calendar export.
 */
public class ExportCalendarHandler implements CommandHandler {
  private String fileName;
  private boolean isValidCommand = true;

  /**
   * Initializes the file name.
   * @param args the command
   */
  public ExportCalendarHandler(String[] args) {
    try {
      this.fileName = args[2];
    } catch (Exception e) {
      ExceptionHandler.handleInvalidCommandException(e);
      this.isValidCommand = false;
    }
  }

  @Override
  public void execute(CalendarService calendarService, UserService userService) {
    if (!isValidCommand) {
      return;
    }
    String filePath = calendarService.exportCalendar(fileName);
    System.out.println("Calendar exported to: " + filePath);
  }
}
