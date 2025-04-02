package controller.commands;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Set;

import controller.service.CalendarService;
import controller.service.UserService;
import model.calendar.Event;
import util.ExceptionHandler;

import static controller.service.CalendarServiceImpl.parseDaysOfWeek;

/**
 * This class will handle event creation. The class will first parse the input command.
 * And using logic, it will detect which method to call in the calendar service.
 * To make the code clean, we use a private class to store all possible fields and their values.
 */
public class CreateEventHandler implements CommandHandler {

  // create have 6 commands
  // command for
  // single event from to - 7 args + t/f = 7/8
  // recurring repeating with repeat count - 12 args + t/f = 12/13
  // recurring repeating with until date - 11 args + t/f = 11/12
  // all day event - on date/time - 5 args + t/f = 5/6
  // recurring all day with repeat count - on date/time - 10 args without t/f + 1 t/f = 10/11
  // recurring all day with repeat until - on date/time - 9 args without t/f + 1 t/f = 9/10

  private final String[] command;
  boolean isDateValid;

  /**
   * Initializes necessary fiels for event creation by the command.
   * @param command the command.
   */
  public CreateEventHandler(String[] command) {
    this.command = command;
    this.isDateValid = true;
  }

  @Override
  public void execute(CalendarService calendarService, UserService userService) {
    // Parse command arguments
    try {
      CommandParams params = parseCommandParams();

      if (isDateValid) {
        // Create the event
        Event event = buildEvent(calendarService, params);

        // Attempt to add the event to the calendar
        if (calendarService.createEvent(event, params.autoDecline)) {
          System.out.println("Event created: " + params.eventName);
        } else {
          System.out.println(params.eventName + " cannot be created.");
        }
      }
    } catch (Exception e) {
      ExceptionHandler.handleInvalidCommandException(e);
    }
  }

  /**
   * Parse the command and collect relevant information about evnet.
   * @return CommandParams object
   */
  private CommandParams parseCommandParams() {
    CommandParams params = new CommandParams();

    // Determine if auto-decline is set
    params.autoDecline = command[2].equals("--autoDecline");

    // Calculate offset based on autoDecline presence
    int offset = params.autoDecline ? 1 : 0;

    // Get event name
    params.eventName = command[2 + offset];

    // Check if this is an all-day event
    params.isAllDay = command[3 + offset].equals("on");


    // Parse command details based on type
    parseCommandDetails(params, offset);

    return params;
  }

  /**
   * Parses the command params object and stores the relevant fields.
   * @param params the CommandParams object.
   * @param offset offset based on the type of command.
   */
  private void parseCommandDetails(CommandParams params, int offset) {
    if (params.isAllDay) {
      parseAllDayEvent(params, offset);
    } else {
      parseRegularEvent(params, offset);
    }
  }

  /**
   * Parse all day event and its relevant fields.
   * @param params the CommandParams object.
   * @param offset offset based on the type of command.
   */
  private void parseAllDayEvent(CommandParams params, int offset) {
    int commandLength = command.length;
    int baseLength = params.autoDecline ? 6 : 5; // Base length for single all-day event

    // Single all-day event
    if (commandLength == baseLength) {
      params.eventStartTime = parseDateTime(command[4 + offset]);
      return;
    }

    // For recurring events
    params.isRecurring = true;
    params.eventStartDate = LocalDate.parse(command[4 + offset]);
    params.repeatDays = parseDaysOfWeek(command[6 + offset]);

    // Determine if it's a "for N times" or "until date" type
    if (command[7 + offset].equals("for")) {
      // Recurring with repeat count
      params.repeatCount = Integer.parseInt(command[8 + offset]);
    } else if (command[7 + offset].equals("until")) {
      // Recurring with until date
      params.repeatUntilDate = LocalDate.parse(command[8 + offset]);
    }
  }

  /**
   * Parse a regular event.
   * @param params the CommandParams object.
   * @param offset offset based on the type of command.
   */
  private void parseRegularEvent(CommandParams params, int offset) {
    int commandLength = command.length;
    int baseLength = params.autoDecline ? 8 : 7; // Base length for single regular event

    // Start and end times are always present for regular events
    params.eventStartTime = parseDateTime(command[4 + offset]);
    params.eventEndTime = parseDateTime(command[6 + offset]);

    if (params.eventStartTime == null || params.eventEndTime == null) {
      // exception must have occured. return
      System.out.println("inspect your command.");
      return;
    }

    // Check if it's a single event or recurring
    if (commandLength == baseLength) {
      return; // Single event, no more parsing needed
    }

    // For recurring events
    params.isRecurring = true;
    params.repeatDays = parseDaysOfWeek(command[8 + offset]);

    // Determine if it's a "for N times" or "until date" type
    if (command[9 + offset].equals("for")) {
      // Recurring with repeat count
      params.repeatCount = Integer.parseInt(command[10 + offset]);
    } else if (command[9 + offset].equals("until")) {
      // Recurring with until date
      params.repeatUntilDateTime = parseDateTime(command[10 + offset]);
    }
  }

  /**
   * Parse the string to correct date time format.
   * @param dateTimeStr the string
   * @return datetime format
   */
  private LocalDateTime parseDateTime(String dateTimeStr) {
    try {
      return LocalDateTime.parse(dateTimeStr);
    } catch (DateTimeParseException e) {
      // If parsing as LocalDateTime fails, try parsing as LocalDate and convert to start of day
      try {
        return LocalDate.parse(dateTimeStr).atStartOfDay();
      } catch (DateTimeParseException e2) {
        isDateValid = false;
        ExceptionHandler.handleDateTimeParseException(e);
        return null;// If both parsing attempts fail, throw the original exception
      }
    }
  }

  /**
   * Builds event off the params.
   * @param calendarService service used to build event.
   * @param params parameters.
   * @return a newly constructed event.
   */
  private Event buildEvent(CalendarService calendarService, CommandParams params) {
    if (params.isAllDay) {
      return buildAllDayEvent(calendarService, params);
    } else {
      return buildRegularEvent(calendarService, params);
    }
  }

  /**
   * Builds an all day event.
   * @param calendarService the service.
   * @param params the parameters
   * @return All day event
   */
  private Event buildAllDayEvent(CalendarService calendarService, CommandParams params) {

    if (!params.isRecurring) {
      // Single all-day event
      return calendarService.buildEvent(
              params.eventName,
              params.eventStartTime,
              null,
              true,
              false,
              params.repeatDays,
              params.repeatCount,
              null,
              params.description,
              params.location,
              params.isPublicEvent);
    }

    // Prepare start and end times for recurring all-day events
    LocalDateTime startDateTime = params.eventStartDate.atStartOfDay();
    LocalDateTime endDateTime = params.eventStartDate.atTime(LocalTime.MAX);
    LocalDateTime untilDateTime = null;

    if (params.repeatUntilDate != null) {
      untilDateTime = params.repeatUntilDate.atStartOfDay();
    }

    return calendarService.buildEvent(
            params.eventName,
            startDateTime,
            endDateTime,
            true,
            true,
            params.repeatDays,
            params.repeatCount,
            untilDateTime,
            params.description,
            params.location,
            params.isPublicEvent);
  }

  /**
   * Builds an event.
   * @param calendarService the service.
   * @param params the parameters
   * @return event
   */
  private Event buildRegularEvent(CalendarService calendarService, CommandParams params) {
    if (!params.isRecurring) {
      // Single regular event
      return calendarService.buildEvent(
              params.eventName,
              params.eventStartTime,
              params.eventEndTime,
              params.isAllDay,
              false,
              params.repeatDays,
              0,
              null,
              params.description,
              params.location,
              params.isPublicEvent);
    }


    // Use repeatUntilDateTime if provided, otherwise null
    LocalDateTime untilDateTime = params.repeatUntilDateTime;

    return calendarService.buildEvent(
            params.eventName,
            params.eventStartTime,
            params.eventEndTime,
            params.isAllDay,
            true,
            params.repeatDays,
            params.repeatCount,
            untilDateTime,
            params.description,
            params.location,
            params.isPublicEvent);
  }

  /**
   * A helper private custom class to help with the parameters comming from ccomamnd.
   */
  private class CommandParams {
    String eventName = "";
    LocalDateTime eventStartTime = null;
    LocalDateTime eventEndTime = null;
    LocalDate eventStartDate = null;
    LocalDate eventEndDate = null;

    Set<DayOfWeek> repeatDays = Set.of();
    int repeatCount = 0;
    LocalDate repeatUntilDate = null;
    LocalDateTime repeatUntilDateTime = null;
    boolean isRecurring = false;

    // Optional properties
    String description = "";
    String location = "";
    boolean isPublicEvent = false;

    boolean autoDecline = false;
    boolean isAllDay = false;
  }
}