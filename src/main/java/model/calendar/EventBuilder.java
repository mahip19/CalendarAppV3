package model.calendar;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Set;

/**
 * A builder class that facilitates the creation of calendar events with various properties.
 *
 * <p>The EventBuilder implements the Builder design pattern to simplify the creation of
 * Event objects with optional parameters. It supports the creation of both single-occurrence
 * and recurring events, with configuration options for each. This approach allows
 * clients to construct complex Event objects step-by-step without needing constructors with
 *  parameters.</p>
 */
public class EventBuilder {
  // compulsory fields
  private final String name;
  private final LocalDateTime startDateTime;

  // optional
  private LocalDateTime endDateTime = null; // for all day events
  private String description = "";
  private String location = "";
  private boolean isPublicEvent = true;

  // recurring events fields
  private Set<DayOfWeek> repeatDays = null;
  private Integer repeatCount = null;
  private LocalDateTime repeatUntil = null;

  /**
   * Constructor with compulsory fields.
   * @param name The name of the event
   * @param startDateTime The start date and time of the event
   */
  public EventBuilder(String name, LocalDateTime startDateTime) throws IllegalArgumentException {
    if (name == null || name.isEmpty() || startDateTime == null) {
      throw new IllegalArgumentException("Empty event name or start date");
    }
    this.name = name;
    this.startDateTime = startDateTime;
    this.endDateTime = startDateTime.toLocalDate().atTime(LocalTime.MAX);
  }

  /**
   * Sets the end date and time of the event.
   * @param endDateTime The end date and time
   * @return this builder for method chaining
   */
  public EventBuilder withEndDateTime(LocalDateTime endDateTime) {
    this.endDateTime = (endDateTime == null)
            ? startDateTime.toLocalDate().atTime(LocalTime.MAX) : endDateTime;
    return this;
  }

  /**
   * Sets the description of the event.
   * @param description The event description
   * @return this builder for method chaining
   */
  public EventBuilder withDescription(String description) {
    this.description = description;
    return this;
  }

  /**
   * Sets the location of the event.
   * @param location The event location
   * @return this builder for method chaining
   */
  public EventBuilder withLocation(String location) {
    this.location = location;
    return this;
  }

  /**
   * Sets whether the event is public or private.
   * @param isPublicEvent True if the event is public, false otherwise
   * @return this builder for method chaining
   */
  public EventBuilder withPublicStatus(boolean isPublicEvent) {
    this.isPublicEvent = isPublicEvent;
    return this;
  }

  /**
   * Sets the repeat days for a recurring event.
   * @param repeatDays The days of the week on which the event repeats
   * @return this builder for method chaining
   */
  public EventBuilder withRepeatDays(Set<DayOfWeek> repeatDays) {
    this.repeatDays = repeatDays;
    return this;
  }

  /**
   * Sets the repeat count for a recurring event.
   * @param repeatCount The number of times the event repeats
   * @return this builder for method chaining
   */
  public EventBuilder withRepeatCount(int repeatCount) {
    this.repeatCount = repeatCount;
    return this;
  }

  /**
   * Sets the end date for a recurring event.
   * @param repeatUntil The date until which the event repeats
   * @return this builder for method chaining
   */
  public EventBuilder withRepeatUntil(LocalDateTime repeatUntil) {
    this.repeatUntil = repeatUntil;
    return this;
  }

  /**
   * Builds a single event with the current parameters.
   * @return A new SingleEvent instance
   */
  public SingleEvent buildSingleEvent() {
    return new SingleEvent(name, startDateTime, endDateTime, description, location, isPublicEvent);
  }

  /**
   * Builds a recurring event with the current parameters.
   * @return A new RecurringEvent instance
   * @throws IllegalArgumentException if required recurring parameters are missing
   */
  public RecurringEvent buildRecurringEvent() {
    // if not repeatdays, its not valid
    if (repeatDays == null) {
      throw new IllegalArgumentException("Repeat Days cannot be null");
    }

    // if repeat count is present, its repeating n times for weekdays
    if (repeatCount != null) {
      return new RecurringEvent(name, startDateTime, endDateTime, description, location,
              isPublicEvent, repeatDays, repeatCount);
    } else if (repeatUntil != null) {
      // if repeatuntil is given, the recurring event repeats until date for given weekdays
      return new RecurringEvent(name, startDateTime, endDateTime, description, location,
              isPublicEvent, repeatDays, repeatUntil);
    } else {
      throw new IllegalArgumentException("either repeat count or until date must be given.");
    }
  }

  /**
   * Determines the type of event to build based on the parameters set and builds it.
   * @return A new Event instance (either SingleEvent or RecurringEvent)
   */
  public Event build() {
    if (repeatDays != null) {
      return buildRecurringEvent();
    } else {
      return buildSingleEvent();
    }
  }

  /**
   * This method builds an all day event.
   * @param name The name of the event
   * @param date The date of the all-day event
   * @return A new builder configured for an all-day event
   */
  public static EventBuilder allDayEvent(String name, LocalDate date) {
    // System.out.println("creating all day event " + name +" "+ date);
    return new EventBuilder(name, date.atStartOfDay());
  }
}
