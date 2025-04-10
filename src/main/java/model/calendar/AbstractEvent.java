package model.calendar;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;


/**
 * Abstract base implementation of the Event interface that provides common functionality
 * for different types of events in the calendar system.
 * <p>
 * This class encapsulates the core attributes of calendar events such as name, description,
 * start/end times, location, and visibility status. It implements common behaviors like
 * conflict detection and all-day event checking that are shared across all event types.
 * <p>
 * Concrete event types (e.g., SingleEvent, RecurringEvent) extend this class to inherit
 * the common implementation while adding type-specific functionality.
 */
public abstract class AbstractEvent implements Event {
  // what's common between single and recurring event?
  // name, start d/t, end d/t, desc, location, public/pvt
  private String name;
  private String description;
  private LocalDateTime startDateTime;
  private LocalDateTime endDateTime;
  private String location;
  private boolean isPublicEvent;

  // only child classes can initialize this abs class
  protected AbstractEvent(String name, LocalDateTime startDateTime,
                          LocalDateTime endDateTime, String description, String location,
                          boolean isPublicEvent) {
    this.name = name;
    this.description = description;
    this.startDateTime = startDateTime;
    this.endDateTime = endDateTime;
    this.location = location;
    this.isPublicEvent = isPublicEvent;
  }

  // what could be common methods between single and recurring events?
  // check if they are all day event?
  // check if the new event is conflicting

  /**
   * This method checks if new event clashes with other event.
   * @param otherEvent the new event.
   * @return true if new event conflicts with this event.
   */
  boolean isConflicting(Event otherEvent) {
    return checkSingleEventConflict(this, otherEvent);
  }

  /**
   * Checks if single event conflict with other event.
   * @param event1 one event.
   * @param event2 other event.
   * @return true if they are clashing.
   */
  private boolean checkSingleEventConflict(Event event1, Event event2) {
    return datesConflict(
            event1.getStartDateTime().toLocalDate(),
            event2.getStartDateTime().toLocalDate(),
            event1, event2
    );
  }

  /**
   * Checks if two dates conflict based on event types and times.
   * @param date1  Date of first event
   * @param date2  Date of second event
   * @param event1 First event
   * @param event2 Second event
   * @return true if events conflict on these dates
   */
  private boolean datesConflict(LocalDate date1, LocalDate date2, Event event1, Event event2) {
    // If dates are different, no conflict
    if (!date1.equals(date2)) {
      return false;
    }

    // If either event is an all-day event and dates match, there's a conflict
    if (event1.isAllDayEvent() || event2.isAllDayEvent()) {
      return true;
    }


    LocalDateTime start1 = event1.getStartDateTime();
    LocalDateTime start2 = event2.getStartDateTime();
    LocalDateTime end1 = event1.getEndDateTime();
    LocalDateTime end2 = event2.getEndDateTime();
    if ((start1.equals(start2) && end1.equals(end2))) {
      return true;
    }
    // Check if time slots overlap
    return !(end1.isBefore(start2) || start1.isAfter(end2)
            || end1.equals(start2) || start1.equals(end2));
  }

  /**
   * Method to check if the event is an all-day event.
   *
   * @return true if event is an all-day event.
   */
  @Override
  public boolean isAllDayEvent() {
    return Objects.equals(this.endDateTime, startDateTime.toLocalDate().atTime(LocalTime.MAX));
  }

  @Override
  public LocalDateTime getStartDateTime() {
    return this.startDateTime;
  }

  @Override
  public LocalDateTime getEndDateTime() {
    return this.endDateTime;
  }

  @Override
  public String getName() {
    return this.name;
  }

  @Override
  public void setName(String value) {
    this.name = value;
  }

  @Override
  public void setDescription(String value) {
    this.description = value;
  }

  @Override
  public void setLocation(String value) {
    this.location = value;
  }

  @Override
  public void setPublicEvent(boolean value) {
    this.isPublicEvent = value;
  }

  @Override
  public void setStartDateTime(LocalDateTime value) {
    this.startDateTime = value;
  }

  @Override
  public void setEndDateTime(LocalDateTime value) {
    this.endDateTime = value;
  }

  @Override
  public String getDescription() {
    return this.description;
  }

  @Override
  public String getLocation() {
    return this.location;
  }

  @Override
  public boolean isPublicEvent() {
    return this.isPublicEvent;
  }

  @Override
  public Integer getRepeatCount() {
    return null;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof Event)) {
      return false;
    }

    AbstractEvent that = (AbstractEvent) o;

    if (!name.equals(that.name)) {
      return false;
    }
    if (!startDateTime.equals(that.startDateTime)) {
      return false;
    }
    return endDateTime.equals(that.endDateTime);
  }

  @Override
  public int hashCode() {
    int result = name.hashCode();
    result = 31 * result + startDateTime.hashCode();
    result = 31 * result + endDateTime.hashCode();
    return result;
  }
}
