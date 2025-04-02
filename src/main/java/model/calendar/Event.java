package model.calendar;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.Set;

/**
 * Represents a calendar event with fundamental properties for an event.
 */
public interface Event {
  /**
   * Checks if an event is an all day event.
   * @return true if event is all day.
   */
  boolean isAllDayEvent();

  /**
   * Returns the start date time of event.
   * @return the start date time.
   */
  LocalDateTime getStartDateTime();

  /**
   * Returns the end date time of event.
   * @return the end date time.
   */
  LocalDateTime getEndDateTime();

  /**
   * Checks if event is a recurring event.
   * @return true if event is a recurring event.
   */
  boolean isRecurringEvent();

  /**
   * Returns the event name.
   * @return event name.
   */
  String getName();

  /**
   * Sets the name of event with given name.
   * @param value new name.
   */
  void setName(String value);

  /**
   * Sets the description of event.
   * @param value the description.
   */
  void setDescription(String value);

  /**
   * Sets the location of event.
   * @param value the location.
   */
  void setLocation(String value);

  /**
   * Sets an event public or private.
   * @param b true if public or false for private.
   */
  void setPublicEvent(boolean b);

  /**
   * Returns the description of event.
   * @return the description.
   */
  String getDescription();

  /**
   * Returns the location of event.
   * @return the location.
   */
  String getLocation();

  /**
   * Returns true if event is a public event.
   * @return true if event is public or false for private.
   */
  boolean isPublicEvent();

  /**
   * Returns the repeat count of an event.
   * @return the repeat count of an event.
   */
  Integer getRepeatCount();

  /**
   * Sets the start date time of an event.
   * @param newStartDateTime the new start date time.
   */
  void setStartDateTime(LocalDateTime newStartDateTime);

  /**
   * Sets the new end date time of event.
   * @param newEndDateTime new end date time.
   */
  void setEndDateTime(LocalDateTime newEndDateTime);

  /**
   * Sets the repeat days of an event.
   * @param repeatDays the repeat days.
   */
  void setRepeatDays(Set<DayOfWeek> repeatDays);

  /**
   * Sets the repeat count of an event.
   * @param count the repeat count.
   */
  void setRepeatCount(int count);

  /**
   * Sets repeat until of an event.
   * @param repeatUntil the repeat until datetime.
   */
  void setRepeatUntil(LocalDateTime repeatUntil);

  /**
   * Returns the repeating days of week for an event.
   * @return the repeating days in a week.
   */
  Set<DayOfWeek> getRepeatDays();

  /**
   * Returns the repeat until date time of an event.
   * @return the repeat until date time.
   */
  LocalDateTime getRepeatUntil();
}
