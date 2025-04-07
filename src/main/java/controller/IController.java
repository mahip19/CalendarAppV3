package controller;

/**
 * This is a controller interface which will be used by different controllers.
 * This interface provides methods for processing a command request and the public
 * facing method to start to program.
 */
public interface IController {
  /**
   * Process a given string command and return status or error as a string.
   *
   * @param command the command given.
   */
  void processCommand(String command);

  /**
   * Start the program, i.e. give control to the controller.
   * @param args the command line arguments.
   */
  void abracadabra(String[] args);
}
