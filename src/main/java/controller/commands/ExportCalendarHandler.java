package controller.commands;

import controller.service.CalendarService;
import controller.service.UserService;
import util.ExceptionHandler;

/**
 * Command handler for exporting the current calendar to a file.
 * Processes commands in the format: export calendar [filename].
 *
 * <p>This handler extracts the filename from the command arguments
 * and delegates to the CalendarService to perform the actual export operation.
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
