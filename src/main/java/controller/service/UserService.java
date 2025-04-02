package controller.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.TimeZone;

import model.calendar.AdapterCalendar;
import model.calendar.Calendar;

/**
 * Connects with the user in model.
 */
public interface UserService {
  /**
   * Connects with Model and adds calendar.
   * @param name     The calendar to add.
   * @param timeZone timezone.
   * @return true if it is possible to add.
   */
  boolean createCalendar(String name, TimeZone timeZone);

  /**
   * Switches to given calendar from current calendar.
   * @param name the target calendar name.
   */
  AdapterCalendar useCalendar(String name);

  /**
   * Edits property of a calendar.
   * @param calendarName the calendar to edit.
   * @param property     property to edit.
   * @param value        updated value of that property.
   * @return true if property changed successfully.
   */
  boolean editCalendar(String calendarName, String property, String value);

  /**
   * Copies a single event happening on given datetime to target calendar on given datetime.
   * @param eventName       event name.
   * @param eventTime       the start datetime of event.
   * @param targetCalendar  the name of target calendar.
   * @param targetEventTime the start datetime of event in target calendar.
   * @return true if it is possible to copy.
   */
  boolean copySingleEvent(String eventName, LocalDateTime eventTime, String targetCalendar,
                          LocalDateTime targetEventTime);

  /**
   * Copies events happening on given date to target calendar on given date.
   * @param startDate      the start date of event.
   * @param targetCalendar the name of target calendar.
   * @param targetDate     the start date of event in target calendar.
   * @return true if it is possible to copy.
   */
  boolean copyEventsOnDate(LocalDate startDate, String targetCalendar, LocalDate targetDate);

  /**
   * Copies events happening on given date range to target calendar on given date.
   * @param startDate      the start date of event.
   * @param endDate        the end date of event.
   * @param targetCalendar the name of target calendar.
   * @param targetDate     the start date of event in target calendar.
   * @return true if it is possible to copy.
   */
  boolean copyEventsInDateRange(LocalDate startDate, LocalDate endDate, String targetCalendar,
                                LocalDate targetDate);

  /**
   * To check if a calendar is in use.
   * @return true if a calendar is in use.
   */
  boolean isUsingACalendar();

  List<Calendar> getActiveCalendars();
}
