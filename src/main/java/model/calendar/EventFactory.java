package model.calendar;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.Set;

/**
 * Factory class that provides static methods for creating different types of calendar events.
 * Simplifies event creation by encapsulating the use of the EventBuilder pattern.
 */
public class EventFactory {

  /**
   * Default constructor with no implementation.
   * Factory methods are static so instantiation is not required.
   */
  public EventFactory() {
    // this represents an empty constructor for testing.
  }

  /**
   * Uses the builder to make a simple event.
   *
   * @param name          name
   * @param startDateTime event start time
   * @param endDateTime   end time
   * @param description   event description
   * @param location      event location
   * @param isPublic      public / private
   * @return created event
   */
  public static Event createSingleEvent(String name, LocalDateTime startDateTime,
                                        LocalDateTime endDateTime, String description,
                                        String location, boolean isPublic) {
    return new EventBuilder(name, startDateTime)
            .withEndDateTime(endDateTime)
            .withDescription(description)
            .withLocation(location)
            .withPublicStatus(isPublic)
            .build();
  }

  /**
   * Uses builder to build a recurring event.
   *
   * @param name          name
   * @param startDateTime event start time
   * @param endDateTime   end time
   * @param description   event description
   * @param location      event location
   * @param isPublic      public / private
   * @param repeatDays    repeating week days
   * @param repeatCount   repeatign count
   * @param repeatUntil   until date time
   * @return created recurring event
   */
  public static Event createRecurringEvent(String name, LocalDateTime startDateTime,
                                           LocalDateTime endDateTime, String description,
                                           String location, boolean isPublic,
                                           Set<DayOfWeek> repeatDays, int repeatCount,
                                           LocalDateTime repeatUntil) {
    //System.out.println("in factory " + name);
    return new EventBuilder(name, startDateTime)
            .withEndDateTime(endDateTime)
            .withDescription(description)
            .withLocation(location)
            .withPublicStatus(isPublic)
            .withRepeatDays(repeatDays)
            .withRepeatUntil(repeatUntil)
            .withRepeatCount(repeatCount)
            .build();
  }
}