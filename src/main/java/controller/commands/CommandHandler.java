package controller.commands;


import controller.service.CalendarService;
import controller.service.UserService;

/**
 * CommandHandler interface will represent what each handler is supposed to do.
 */
public interface CommandHandler {
  void execute(CalendarService calendarService, UserService userService);
}
