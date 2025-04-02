package util;

import java.time.format.DateTimeParseException;

/**
 * A class made to handler exceptions.
 */
public class ExceptionHandler {
  /**
   * Handles DateTimeParseException when user inputs invalid date or datetime format.
   * @param e DateTimeParseException.
   */
  public static void handleDateTimeParseException(DateTimeParseException e) {
    System.out.println("Invalid date/time format! Please enter a valid format.");
  }

  /**
   * Handles IllegalArgumentException when user inputs invalid command.
   * @param e DateTimeParseException.
   */
  public static void handleInvalidCommandException(Exception e) {
    System.out.println("Invalid command. " + e.getMessage());
  }
}
