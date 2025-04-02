import org.junit.Before;
import org.junit.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.List;

import model.calendar.Calendar;
import model.calendar.CalendarImpl;
import model.calendar.Event;
import model.calendar.EventBuilder;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * This file tests the fetching of events.
 */
public class TestFetchingEvents {
  private Calendar calendar;
  private LocalDateTime start1;
  private LocalDateTime end1;
  private LocalDateTime start2;
  private LocalDateTime end2;
  private LocalDateTime start3;
  private LocalDateTime end3;

  @Before
  public void setUp() {
    calendar = new CalendarImpl();
    // Event 1: March 1, 2024, 10 AM - 12 PM
    start1 = LocalDateTime.of(2024, Month.MARCH, 1, 10, 0);
    end1 = LocalDateTime.of(2024, Month.MARCH, 1, 12, 0);
    // Event 2: March 1, 2024, 11 AM - 1 PM (overlaps with Event 1)
    start2 = LocalDateTime.of(2024, Month.MARCH, 1, 11, 0);
    end2 = LocalDateTime.of(2024, Month.MARCH, 1, 13, 0);
    // Event 3: March 2, 2024, 2 PM - 4 PM
    start3 = LocalDateTime.of(2024, Month.MARCH, 2, 14, 0);
    end3 = LocalDateTime.of(2024, Month.MARCH, 2, 16, 0);
  }

  // Test getting events on a specific date
  @Test
  public void getEventsOnDate() {
    Event event1 = new EventBuilder("Meeting 1", start1)
            .withEndDateTime(end1)
            .build();
    Event event2 = new EventBuilder("Meeting 2", start2)
            .withEndDateTime(end2)
            .build();
    Event event3 = new EventBuilder("Meeting 3", start3)
            .withEndDateTime(end3)
            .build();

    calendar.addEvent(event1, true);
    calendar.addEvent(event2, true); // overlapping event
    calendar.addEvent(event3, true);

    // Get events on March 1, 2024
    LocalDate date = LocalDate.of(2024, Month.MARCH, 1);
    List<Event> eventsOnDate = calendar.getEventsOnDate(date);

    assertEquals(1, eventsOnDate.size());
    assertTrue(eventsOnDate.contains(event1));
    assertFalse(eventsOnDate.contains(event2));
    assertFalse(eventsOnDate.contains(event3));
  }

  // Test getting events on a date with no events
  @Test
  public void getEventsOnDateWithNoEvents() {
    LocalDate date = LocalDate.of(2024, Month.MARCH, 3);
    List<Event> eventsOnDate = calendar.getEventsOnDate(date);

    assertTrue(eventsOnDate.isEmpty());
  }

  // Test getting events within a date range
  @Test
  public void getEventsInDateRange() {
    Event event1 = new EventBuilder("Meeting 1", start1)
            .withEndDateTime(end1)
            .build();
    Event event2 = new EventBuilder("Meeting 2", start2)
            .withEndDateTime(end2)
            .build();
    Event event3 = new EventBuilder("Meeting 3", start3)
            .withEndDateTime(end3)
            .build();

    calendar.addEvent(event1, true);
    calendar.addEvent(event2, true);
    calendar.addEvent(event3, true);

    // Get events between March 1, 2024, and March 2, 2024
    LocalDate startDate = LocalDate.of(2024, Month.MARCH, 1);
    LocalDate endDate = LocalDate.of(2024, Month.MARCH, 2);
    List<Event> eventsInRange = calendar.getEventsInDateRange(startDate.atStartOfDay(),
            endDate.atStartOfDay());

    assertEquals(2, eventsInRange.size());
    assertTrue(eventsInRange.contains(event1));
    assertFalse(eventsInRange.contains(event2));
    assertTrue(eventsInRange.contains(event3));
  }

  // Test getting events within a date range with no events
  @Test
  public void getEventsInDateRangeWithNoEvents() {
    LocalDate startDate = LocalDate.of(2024, Month.MARCH, 3);
    LocalDate endDate = LocalDate.of(2024, Month.MARCH, 4);
    List<Event> eventsInRange = calendar.getEventsInDateRange(startDate.atStartOfDay(),
            endDate.atStartOfDay());

    assertTrue(eventsInRange.isEmpty());
  }

  // Test getting events within an invalid date range (start date after end date)
  @Test
  public void getEventsInInvalidDateRange() {
    LocalDate startDate = LocalDate.of(2024, Month.MARCH, 2);
    LocalDate endDate = LocalDate.of(2024, Month.MARCH, 1);
    List<Event> eventsInRange = calendar.getEventsInDateRange(startDate.atStartOfDay(),
            endDate.atStartOfDay());

    assertTrue(eventsInRange.isEmpty());
  }

  // Test checking if the user is busy at a specific date and time
  @Test
  public void isUserBusy() {
    Event event1 = new EventBuilder("Meeting 1", start1)
            .withEndDateTime(end1)
            .build();
    Event event2 = new EventBuilder("Meeting 2", start2)
            .withEndDateTime(end2)
            .build();

    calendar.addEvent(event1, true);
    calendar.addEvent(event2, true);

    // Check if the user is busy at 11:30 AM on March 1, 2024 (during Meeting 1 and Meeting 2)
    LocalDateTime dateTime = LocalDateTime.of(2024, Month.MARCH, 1, 11,
            30);
    assertTrue(calendar.isUserBusy(dateTime));

    // Check if the user is busy at 9:00 AM on March 1, 2024 (before any event)
    dateTime = LocalDateTime.of(2024, Month.MARCH, 1, 9, 0);
    assertFalse(calendar.isUserBusy(dateTime));

    // Check if the user is busy at 2:00 PM on March 1, 2024 (after all events)
    dateTime = LocalDateTime.of(2024, Month.MARCH, 1, 14, 0);
    assertFalse(calendar.isUserBusy(dateTime));
  }

  // Test checking if the user is busy at a time with no events
  @Test
  public void isUserBusyWithNoEvents() {
    LocalDateTime dateTime = LocalDateTime.of(2024, Month.MARCH, 1, 9,
            0);
    assertFalse(calendar.isUserBusy(dateTime));
  }

}
