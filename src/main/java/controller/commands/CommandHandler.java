package controller.commands;


import controller.service.CalendarService;
import controller.service.UserService;

/**
 * Defines the contract for command handlers in the application's command pattern implementation.
 * Each concrete CommandHandler implementation processes a specific type of user command
 * by interacting with the appropriate services.
 */
public interface CommandHandler {
  void execute(CalendarService calendarService, UserService userService);
}
