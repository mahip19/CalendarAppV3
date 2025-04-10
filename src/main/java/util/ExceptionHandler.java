package util;

import java.time.format.DateTimeParseException;

/**
 * Utility class for centralizing exception handling across the application.
 * Provides standardized methods to handle different types of exceptions
 * and display appropriate error messages to the user.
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
