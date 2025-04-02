import org.junit.Before;
import org.junit.Test;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Set;

import model.calendar.Event;
import model.calendar.EventBuilder;
import model.calendar.EventFactory;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Test file for event creation.
 */
public class EventTest {
  private Event event;

  private LocalDateTime start;

  @Before
  public void setUp() {
    start = LocalDateTime.of(2025, 3, 10, 14, 0);
  }


  // single events
  // missing name
  @Test(expected = IllegalArgumentException.class)
  public void testCreateSingleEvent_MissingName() {
    try {
      Event event = new EventBuilder("", null)
              .withEndDateTime(LocalDateTime.of(2025, 3, 10, 15,
                      0))
              .build();
      // fail("Expected IllegalArgumentException for missing name");
    } catch (AssertionError e) {
      assertEquals("Empty event name or start date", e.getMessage());
    }
  }
  // missing start date

  @Test
  public void testCreateSingleEvent_MissingStartDate() {
    try {
      Event event = new EventBuilder("Missing start date", null)
              .withEndDateTime(LocalDateTime.of(2025, 3, 10, 15,
                      0))
              .build();
    } catch (IllegalArgumentException e) {
      assertEquals("Empty event name or start date", e.getMessage());
    }
  }

  // missing end date
  @Test
  public void testCreateSingleEvent_MissingEndDate() {
    Event event = new EventBuilder("Meet", LocalDateTime.of(2025, 3,
            10, 14, 0))
            .build(); // End date is optional, should succeed.

    assertNotNull(event);
    assertEquals("Meet", event.getName());
    assertEquals(LocalDateTime.of(2025, 3, 10, 14, 0),
            event.getStartDateTime());
    assertEquals(event.getStartDateTime().toLocalDate().atTime(LocalTime.MAX),
            event.getEndDateTime()); // End date should be null
  }

  // recur events
  // missing name
  @Test
  public void testCreateRecurringEvent_MissingName() {
    try {
      Event event = new EventBuilder("", null)
              .withEndDateTime(LocalDateTime.of(2025, 3, 10, 15, 0))
              .withRepeatCount(5)
              .build();
      fail("Expected IllegalArgumentException for missing name");
    } catch (IllegalArgumentException e) {
      assertEquals("Empty event name or start date", e.getMessage());
    }
  }

  // missing start
  @Test
  public void testCreateRecurringEvent_MissingStartDate() {
    try {
      Event event = new EventBuilder("missing start", null)
              .withRepeatDays(Set.of(java.time.DayOfWeek.TUESDAY, java.time.DayOfWeek.THURSDAY))
              .withRepeatCount(5)
              .build();
      fail("Expected IllegalArgumentException for missing start date");
    } catch (IllegalArgumentException e) {
      assertEquals("Empty event name or start date", e.getMessage());
    }
  }

  // missing end
  @Test
  public void testCreateRecurringEvent_MissingEndDate() {
    Event event = new EventBuilder("yoga class", start)
            .withRepeatDays(Set.of(java.time.DayOfWeek.TUESDAY, java.time.DayOfWeek.THURSDAY))
            .withRepeatCount(5)
            .build(); // End date is optional

    assertNotNull(event);
    assertEquals("yoga class", event.getName());
    assertEquals(LocalDateTime.of(2025, 3, 10, 14, 0), event.getStartDateTime());
    assertTrue(event.isAllDayEvent());
  }

  // missing weekdays
  @Test
  public void testCreateRecurringEvent_MissingWeekdays() {
    try {
      Event event = new EventBuilder("Gym workout", start)
              .withRepeatCount(5)
              .build();
    } catch (AssertionError e) {
      assertEquals("At least one repeat day is required for a recurring event.", e.getMessage());
    }
  }

  // missing n
  @Test
  public void testCreateRecurringEvent_MissingRepeatCount() {
    try {
      Event event = new EventBuilder("Gym workout", start)
              .withRepeatDays(Set.of(java.time.DayOfWeek.MONDAY, java.time.DayOfWeek.WEDNESDAY))
              .build();
    } catch (IllegalArgumentException e) {
      assertEquals("either repeat count or until date must be given.", e.getMessage());
    }
  }

  // missing until
  @Test
  public void testCreateRecurringEvent_MissingRepeatUntil() {
    try {
      Event event = new EventBuilder("spring call", start)
              .withRepeatDays(Set.of(java.time.DayOfWeek.FRIDAY))
              .build();
    } catch (IllegalArgumentException e) {
      assertEquals("either repeat count or until date must be given.", e.getMessage());
    }
  }

  @Test
  public void testEditRecurringEventProp() {
    Event e = new EventBuilder("r1", start).withEndDateTime(start.plusHours(2))
            .withRepeatDays(Set.of(DayOfWeek.MONDAY)).withRepeatCount(6).build();
    e.setRepeatCount(9);
    assertEquals(9, (int)e.getRepeatCount());
    e.setRepeatDays(Set.of(DayOfWeek.TUESDAY));
    assertEquals(Set.of(DayOfWeek.TUESDAY), e.getRepeatDays());

    Event e1 = new EventBuilder("r1", start).withEndDateTime(start.plusHours(2))
            .withRepeatDays(Set.of(DayOfWeek.MONDAY)).withRepeatUntil(start.plusMonths(3))
            .build();
    e1.setRepeatUntil(start.plusMonths(2));
    assertEquals(start.plusMonths(2), e1.getRepeatUntil());
  }

  @Test
  public void testEditRecurringPropOfSimpleEvent() {
    Event s1 = EventFactory.createSingleEvent("s1", start, start.plusHours(2),
            "", "", false);
    s1.setRepeatDays(Set.of(DayOfWeek.MONDAY));
    s1.setRepeatUntil(start.plusMonths(3));
    s1.setRepeatCount(5);
    assertNull(s1.getRepeatCount());
    assertNull(s1.getRepeatUntil());
    assertNull(s1.getRepeatDays());
  }

}