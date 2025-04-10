package model.user;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.TimeZone;

import model.calendar.AdapterCalendar;

/**
 * Represents a user entity that can manage multiple calendars within the system.
 * This interface defines operations for creating, selecting, modifying calendars
 * and copying events between calendars.
 */
public interface User {
  // a user can
  // create a calendar - calendar name, timezone

  /**
   * Creates a new calendar with given name and timezone.
   * @param calendarName the calendar.
   * @param timeZone the timezone
   * @return created calendar
   */
  AdapterCalendar createCalendar(String calendarName, TimeZone timeZone);

  // use a calendar

  /**
   * Sets current calendar as present calendar.
   * @param calendarName Name of the calendar.
   * @return Calendar to be used.
   */
  AdapterCalendar useCalendar(String calendarName);

  // edit a calendar name or timezone

  /**
   * Edits name or timezone of the calendar.
   * @param calendarName Name of the calendar.
   * @param property property to be edited.
   * @param value new value of property.
   * @return true if updated.
   */
  boolean editCalendar(String calendarName, String property, String value);

  /**
   * Copies a single event happening on given datetime to target calendar on given datetime.
   * @param eventName event name.
   * @param eventTime the start datetime of event.
   * @param targetCalendar the name of target calendar.
   * @param targetEventTime the start datetime of event in target calendar.
   * @return true if it is possible to copy.
   */
  boolean copySingleEvent(String eventName, LocalDateTime eventTime, String targetCalendar,
                          LocalDateTime targetEventTime);

  /**
   * Copies events happening on given date to target calendar on given date.
   * @param startDate the start date of event.
   * @param targetCalendar the name of target calendar.
   * @param targetDate the start date of event in target calendar.
   * @return true if it is possible to copy.
   */
  boolean copyEventsOnDate(LocalDate startDate, String targetCalendar, LocalDate targetDate);

  /**
   * Copies events happening on given date range to target calendar on given date.
   * @param startDate the start date of event.
   * @param endDate the end date of event.
   * @param targetCalendar the name of target calendar.
   * @param targetDate the start date of event in target calendar.
   * @return true if it is possible to copy.
   */
  boolean copyEventsInDateRange(LocalDate startDate, LocalDate endDate, String targetCalendar,
                                LocalDate targetDate);
}
