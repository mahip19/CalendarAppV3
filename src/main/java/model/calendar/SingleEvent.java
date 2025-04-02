package model.calendar;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Set;

/**
 * This class represents a single event. Unlike a recurring event, this event do not have
 * recurring properties.
 */
public class SingleEvent extends AbstractEvent {

  /**
   * Constructor for single event provided all optional fields.
   * create event --autoDecline eventName from dateStringTtimeString to dateStringTtimeString.
   * create event --autoDecline eventName on dateStringTtimeString.
   * @param name          event name
   * @param startDateTime start date and time
   * @param endDateTime   end date and time (null for all-day events)
   * @param description   event description
   * @param location      event location
   * @param isPublicEvent whether the event is public
   */
  public SingleEvent(String name, LocalDateTime startDateTime, LocalDateTime endDateTime,
                     String description, String location, boolean isPublicEvent) {
    super(name, startDateTime,
            (endDateTime == null)
                    ? startDateTime.toLocalDate().atTime(LocalTime.MAX) : endDateTime,
            description,
            location,
            isPublicEvent);
  }

  @Override
  public boolean isRecurringEvent() {
    return false;
  }

  @Override
  public void setRepeatDays(Set<DayOfWeek> repeatDays) {
    return;
  }

  @Override
  public void setRepeatCount(int count) {
    return;
  }

  @Override
  public void setRepeatUntil(LocalDateTime repeatUntil) {
    return;
  }

  @Override
  public Set<DayOfWeek> getRepeatDays() {
    return null;
  }

  @Override
  public LocalDateTime getRepeatUntil() {
    return null;
  }
}
