package controller.commands;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import controller.service.CalendarService;
import controller.service.UserService;
import model.calendar.Event;
import util.ExceptionHandler;

/**
 * Command handler for retrieving and displaying events from the calendar.
 * Processes two formats:
 * <ul>
 *   <li>shows events on a specific date</li>
 *   <li>shows events in a date/time range</li>
 * </ul>
 */
public class PrintEventsHandler implements CommandHandler {
  boolean isDateRangeQuery;
  LocalDate startDate;
  LocalDateTime startDateTime;
  LocalDateTime endDateTime;
  List<Event> events;
  CalendarService calendarService;
  boolean isValidDate = true;

  /**
   * Initializes the start date, end date and event name for priting.
   * @param command the command
   */
  public PrintEventsHandler(String[] command) {
    events = new ArrayList<Event>();
    isDateRangeQuery = command[2].equals("from");

    try {
      if (isDateRangeQuery) {
        // Handle "print events from <start> to <end>" format
        startDateTime = parseDateTime(command[3]);
        endDateTime = parseDateTime(command[5]); // Note: index 5 because of "to" at index 4
      } else {
        // Handle "print events on <date>" format
        startDate = LocalDate.parse(command[3]);
      }
    } catch (DateTimeParseException e) {
      isValidDate = false;
      ExceptionHandler.handleDateTimeParseException(e);
    }
    // System.out.println(startTime + " " + endTime);
  }

  /**
   * Parses the string in correct format.
   *
   * @param dateTimeStr the string
   * @return local date time format
   */
  private LocalDateTime parseDateTime(String dateTimeStr) {
    try {
      return LocalDateTime.parse(dateTimeStr);
    } catch (DateTimeParseException e) {
      // If parsing as LocalDateTime fails, try parsing as LocalDate and convert to start of day
      System.out.println("here");
      try {
        return LocalDate.parse(dateTimeStr).atStartOfDay();
      } catch (DateTimeParseException e2) {
        System.out.println("no valid " + dateTimeStr);
        isValidDate = false;
        ExceptionHandler.handleDateTimeParseException(e);
        return null; // If both parsing attempts fail, throw the original exception
      }
    }
  }


  @Override
  public void execute(CalendarService calendarService, UserService userService) {
    // System.out.println(isAskForEventsInRange + " " + startTime + " " + endTime);
    if (isValidDate) {
      try {
        if (isDateRangeQuery) {
          events = calendarService.getEventsInDateRange(startDateTime, endDateTime);
        } else {
          events = calendarService.getEventsOnDate(LocalDate.from(startDate));
        }
      } catch (Exception e) {
        System.out.println(e.getMessage());
      } finally {
        if (isValidDate) {
          if (events != null) {
            if (events.isEmpty()) {
              System.out.println("No events were found.");
            }
            for (Event event : events) {
              System.out.println("* " + event.getName() + " " + event.getStartDateTime()
                      + " " + event.getEndDateTime() + " " + event.getLocation());
            }
          } else {
            System.out.println("No events found");
          }
        }
      }
    }
  }
}
