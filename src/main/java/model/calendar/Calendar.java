package model.calendar;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * The Calendar interface defines the core operations for managing events in a calendar system.
 * <p>
 * This interface provides methods for adding, editing, and retrieving events, as well as checking
 * availability at specific times. It serves as the primary contract that all calendar
 * implementations  must fulfill, enabling the system to work with different calendar
 * implementations consistently.
 * <p>
 * Calendar implementations are responsible for:
 * - Maintaining collections of events
 * - Enforcing event conflict rules
 * - Supporting both single and recurring events
 * - Providing efficient access to events by date or date range
 * - Supporting event property modifications
 */
public interface Calendar {

  /**
   * Adds an event to Calendar.
   *
   * @param event       The even to add.
   * @param autoDecline if true, the even won't add if it conflicts.
   * @return true if the event was added else false.
   */
  boolean addEvent(Event event, boolean autoDecline);

  /**
   * Edits an event property.
   *
   * @param eventName  event to update
   * @param property The property to update (name, description, etc.)
   * @param value    The new value for the property
   * @return true if edited successfully, false otherwise
   */
  boolean editEventProperty(String eventName, LocalDateTime startDateTime,
                            LocalDateTime endDateTime, String property, String value);

  /**
   * Edits properties of all recurring events with given name and starting with a date.
   * @param eventName the event name.
   * @param startDateTime the start date time of event.
   * @param property the property to change.
   * @param value the value to change.
   * @return true if change is a success.
   */
  boolean editRecurringEventsWithStartDateTime(String eventName, LocalDateTime startDateTime,
                                              String property, String value);

  /**
   * Edits properties of all recurring events starting with a name.
   * @param eventName the event name.
   * @param property the property to change.
   * @param value the value to change.
   * @return true if change is a success.
   */
  boolean editRecurringEventsWithSameName(String eventName, String property, String value);

  /**
   * Gets list of events scheduled on a specific date.
   *
   * @param date the specific date.
   * @return List of events schedules on given date.
   */
  List<Event> getEventsOnDate(LocalDate date);

  /**
   * Gets list of events scheduled within a range of dates.
   *
   * @param startDate the start date of event.
   * @param endDate   the end date of event.
   * @return list of events scheduled within given range of dates.
   */
  List<Event> getEventsInDateRange(LocalDateTime startDate, LocalDateTime endDate);

  /**
   * Checks if user is occupied on a given date and time.
   *
   * @param dateTime the given date and time.
   * @return true if user is busy on given date and time.
   */
  boolean isUserBusy(LocalDateTime dateTime);

  /**
   * Returns a list of events for the current calendar.
   *
   * @return list of events to controller to add to file
   */
  List<Event> getEvents();
}
