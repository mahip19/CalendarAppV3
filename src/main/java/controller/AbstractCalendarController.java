package controller;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

import controller.commands.CommandHandler;
import controller.commands.CreateCalendarHandler;
import controller.commands.UseCalendarHandler;
import controller.service.CalendarService;
import controller.service.CalendarServiceImpl;
import controller.service.UserService;
import model.calendar.AdapterCalendar;
import model.calendar.Calendar;
import util.ExceptionHandler;
import util.FileUtil;

/**
 * Abstract base controller implementing IController with common functionality.
 * This class provides the shared implementation between different calendar controllers.
 */
public abstract class AbstractCalendarController implements IController {
  protected Calendar calendar = null;
  protected UserService userService;
  protected Readable readable;
  protected Appendable appendable;

  /**
   * Initializes the service part of application.
   * @param userService the service.
   * @param readable the readable object.
   * @param appendable the appendable object.
   */
  public AbstractCalendarController(UserService userService, Readable readable,
                                    Appendable appendable) {
    try {
      if ((userService == null) || (readable == null) || (appendable == null)) {
        throw new IllegalStateException("Service, readable or appendable is null.");
      }
      this.readable = readable;
      this.appendable = appendable;
      this.userService = userService;
    } catch (IllegalStateException e) {
      ExceptionHandler.handleInvalidCommandException(e);
    }
  }

  /**
   * Template method for program execution. This defines the general flow,
   * allowing subclasses to customize specific steps.
   *
   * @param args the command line arguments passed from the main method.
   */
  @Override
  public void abracadabra(String[] args) {
    // Check if arguments are empty or insufficient
    if (args.length < 2) {
      handleInsufficientArgs(args);
      return;
    }

    // Parse the mode argument (case-insensitive)
    String mode = args[0].toLowerCase();
    if (!mode.equals("--mode")) {
      printUsage();
      return;
    }

    // Determine the mode and run the application accordingly
    String modeType = args[1].toLowerCase();
    switch (modeType) {
      case "interactive":
        // Run in interactive mode
        interactiveMode();
        break;
      case "headless":
        // Check if the file path is provided for headless mode
        if (args.length < 3) {
          writeMessage("Error: File path is required for headless mode.\n");
          printUsage();
          return;
        }
        String filepath = args[2];
        // Run in headless mode
        headlessMode(filepath);
        break;
      default:
        System.out.println("Error: Invalid mode specified.");
        printUsage();
        break;
    }
  }

  /**
   * Hook method for subclasses to handle insufficient arguments differently.
   * Default implementation prints usage instructions.
   *
   * @param args the command line arguments
   */
  protected void handleInsufficientArgs(String[] args) {
    printUsage();
  }

  /**
   * This is called when users wants to run in interactive mode.
   */
  protected void interactiveMode() {
    // FOR CONSOLE
    writeMessage("This is Calendar. Start by entering your first command :)\n");
    Scanner scanner = new Scanner(readable);
    while (scanner.hasNext()) {
      String command;

      // Try to read the entire line, trimming whitespace
      command = scanner.nextLine().trim();

      // Skip empty lines
      if (command.isEmpty()) {
        continue;
      }

      if (command.equalsIgnoreCase("exit")) {
        writeMessage("Hope you see you again. Goodbye!\n");
        break;
      }
      processCommand(command);
    }
  }

  /**
   * this gets called when user wants to go headless.
   * @param filepath the file
   */
  protected void headlessMode(String filepath) {
    // read cmd from file
    try {
      List<String> commands = FileUtil.readCommands(filepath);
      for (String command : commands) {
        if (command.equalsIgnoreCase("exit")) {
          System.out.println("Exiting headless mode...");
          break;
        }
        processCommand(command);
      }
    } catch (IOException e) {
      System.out.println("Error reading file: " + e);
    }
  }

  /**
   * Prints usage instructions for the application.
   */
  protected void printUsage() {
    writeMessage("Usage: java CalendarApp --mode <mode> [filepath]\n");
    writeMessage("Modes:\n");
    writeMessage("  --mode interactive   : Run in interactive mode.\n");
    writeMessage("  --mode headless <filepath> : " +
            "Run in headless mode with commands from the specified file.\n");
    writeMessage("Example:\n");
    writeMessage("  java CalendarApp --mode interactive\n");
    writeMessage("  java CalendarApp --mode headless commands.txt\n");
  }

  /**
   * This method appends the output string to the appendable instance. Allowing a multi-source
   * output functionality.
   * @param message the output message
   * @throws IllegalStateException if there is an i/o exception.
   */
  protected void writeMessage(String message) throws IllegalStateException {
    try {
      appendable.append(message);
    } catch (IOException e) {
      ExceptionHandler.handleInvalidCommandException(e);
    }
  }

  /**
   * This method takes in command and starts processing with the help of a handler.
   * This implementation is shared across all controller implementations.
   *
   * @param command the command
   */
  @Override
  public void processCommand(String command) {
    // delegate processing of comamnd to command handler
    CommandHandler handler = CommandFactory.getHandler(command);
    if (handler == null) {
      System.out.println("unexpected command: " + command);
    } else {
      // before executing, we need to make sure a user is actually using a calendar or not.
      if (!(handler instanceof CreateCalendarHandler || handler instanceof UseCalendarHandler)) {
        if (!userService.isUsingACalendar()) {
          System.out.println("Create or Use a calendar before proceeding further.");
          return;
        }
      }
      if (handler instanceof UseCalendarHandler) {
        calendar = ((UseCalendarHandler) handler).getCalendar(userService);
        if (calendar != null) {
          System.out.println("Active calendar: " + ((AdapterCalendar)calendar).getName());
        }
      }
      CalendarService calendarService = new CalendarServiceImpl(calendar);

      handler.execute(calendarService, userService);
    }
  }
}