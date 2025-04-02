package model.calendar;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Set;

/**
 * This class represents a recurring event. Unlike a simple event, this event
 * will have additional properties like the repeating days in a week, repeat count
 * and time until which this event repeats.
 */
public class RecurringEvent extends AbstractEvent {
  private Set<DayOfWeek> repeatDays;
  private Integer repeatCount;
  private LocalDateTime repeatUntil;

  /**
   * Constructor for recurring event with an end date.
   * @param name          event name
   * @param startDateTime start date and time
   * @param endDateTime   end date and time (must be on the same day as start)
   * @param description   event description
   * @param location      event location
   * @param isPublicEvent whether the event is public
   * @param repeatDays    days of week on which the event repeats
   * @param repeatUntil   date until which the event repeats
   */
  public RecurringEvent(String name, LocalDateTime startDateTime, LocalDateTime endDateTime,
                        String description, String location, boolean isPublicEvent,
                        Set<DayOfWeek> repeatDays, LocalDateTime repeatUntil) {
    super(name, startDateTime, endDateTime, description, location, isPublicEvent);
    this.repeatDays = repeatDays;
    this.repeatUntil = repeatUntil;
    this.repeatCount = null;
  }

  /**
   * Constructor for recurring event with occurrence count.
   * @param name          event name
   * @param startDateTime start date and time
   * @param endDateTime   end date and time (must be on the same day as start)
   * @param description   event description
   * @param location      event location
   * @param isPublicEvent whether the event is public
   * @param repeatDays    days of week on which the event repeats
   * @param repeatCount   number of occurrences
   */
  public RecurringEvent(String name, LocalDateTime startDateTime, LocalDateTime endDateTime,
                        String description, String location, boolean isPublicEvent,
                        Set<DayOfWeek> repeatDays, int repeatCount) {
    super(name, startDateTime, (endDateTime == null)
            ? startDateTime.toLocalDate().atTime(LocalTime.MAX) : endDateTime, description,
            location, isPublicEvent);
    this.repeatDays = repeatDays;
    this.repeatUntil = null;
    this.repeatCount = repeatCount;
  }

  @Override
  public boolean isRecurringEvent() {
    return true;
  }

  @Override
  public Integer getRepeatCount() {
    return repeatCount;
  }

  @Override
  public void setRepeatDays(Set<DayOfWeek> value) {
    this.repeatDays = value;
  }

  @Override
  public void setRepeatCount(int count) {
    this.repeatCount = count;
  }

  @Override
  public void setRepeatUntil(LocalDateTime repeatUntil) {
    this.repeatUntil = repeatUntil;
  }

  /**
   * Gets the days of the week on which this event repeats.
   * @return Set of days of week for repetition
   */
  public Set<DayOfWeek> getRepeatDays() {
    return this.repeatDays;
  }

  /**
   * Gets the date until which this event repeats.
   * @return LocalDateTime until which event repeats, or null if repeat count is used
   */
  public LocalDateTime getRepeatUntil() {
    return repeatUntil;
  }
}
