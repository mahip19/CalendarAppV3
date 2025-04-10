package controller;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import controller.commands.CommandHandler;
import controller.commands.CopyEventsCalendarHandler;
import controller.commands.CreateCalendarHandler;
import controller.commands.CreateEventHandler;
import controller.commands.EditCalendarHandler;
import controller.commands.EditEventHandler;
import controller.commands.ExportCalendarHandler;
import controller.commands.PrintEventsHandler;
import controller.commands.UseCalendarHandler;
import controller.commands.UserStatusHandler;

/**
 * Factory class that creates appropriate command handlers based on user input.
 * Implements the Factory Method pattern to delegate user commands to specialized handler classes.
 */
public class CommandFactory {
  /**
   * This method will delegate approritate command to relevant handler.
   * @param command the command.
   * @return relevant handler.
   */
  public static CommandHandler getHandler(String command) {
    if (command == null || command.isEmpty() || command.equals("\n")) {
      return null;
    }

    // Convert list to array
    String[] command_params = splitCommand(command);
    if (command_params.length < 3) {
      return null;
    }

    String headCommand = command_params[0]; // create, edit, print, show, export
    String secondCommandArg = command_params[1]; // event, events, cal, status

    // Create a key for switch case using both command arguments
    String commandKey = headCommand.toLowerCase() + "-" + secondCommandArg.toLowerCase();

    switch (commandKey) {
      case "create-event":
        return new CreateEventHandler(command_params);

      case "edit-event":
      case "edit-events":
        return new EditEventHandler(command_params);

      case "print-events":
        return new PrintEventsHandler(command_params);

      case "show-status":
        return new UserStatusHandler(command_params);

      case "export-cal":
        return new ExportCalendarHandler(command_params);

      case "create-calendar":
        return new CreateCalendarHandler(command_params);

      case "use-calendar":
        return new UseCalendarHandler(command_params);

      case "edit-calendar":
        return new EditCalendarHandler(command_params);

      case "copy-event":
      case "copy-events":
        return new CopyEventsCalendarHandler(command_params);

      default:
        return null;
    }
  }

  /**
   * A private helper to split command in different strings.
   *
   * @param command the command string.
   * @return String array of parameters.
   */
  private static String[] splitCommand(String command) {
    List<String> tokens = new ArrayList<>();

    // Pattern to match quoted strings (preserving them) or non-quoted words
    Pattern pattern = Pattern.compile("\"([^\"]*)\"|(\\S+)");
    Matcher matcher = pattern.matcher(command);

    while (matcher.find()) {
      if (matcher.group(1) != null) {
        // This is a quoted string - add it with the quotes
        tokens.add(matcher.group(1));
      } else {
        // This is a regular word
        tokens.add(matcher.group(2));
      }
    }

    return tokens.toArray(new String[0]);
  }
}
