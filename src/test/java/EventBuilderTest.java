import org.junit.Test;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.Set;

import model.calendar.Calendar;
import model.calendar.CalendarImpl;
import model.calendar.Event;
import model.calendar.EventBuilder;
import model.calendar.EventFactory;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Test file for event builder.
 */
public class EventBuilderTest {
  private final LocalDateTime start = LocalDateTime.of(2024, Month.MARCH, 1,
          10, 0);
  private final LocalDateTime end = LocalDateTime.of(2024, Month.MARCH, 1,
          12, 0);


  // with optional fields
  // single event
  // single add day event
  // recur with repeat count
  // recur with until date
  @Test
  public void testSingleEventWithAllParams() {
    Event singleEvent = new EventBuilder("Meeting", start)
            .withEndDateTime(end)
            .withDescription("Test single event 1")
            .withLocation("Playground")
            .withPublicStatus(false)
            .build();

    assertEquals("Meeting", singleEvent.getName());
    assertEquals(start, singleEvent.getStartDateTime());
    assertEquals("Test single event 1", singleEvent.getDescription());
    assertFalse(singleEvent.isPublicEvent());
    assertTrue(singleEvent instanceof Event);
    assertFalse(singleEvent.isAllDayEvent());
  }

  // single day event
  @Test
  public void testSingleEventAllDay() {
    Event singleEvent = new EventBuilder("Meeting", start)
            .withDescription("Test single event 1")
            .withLocation("Playground")
            .withPublicStatus(false)
            .build();

    assertEquals("Meeting", singleEvent.getName());
    assertEquals(start, singleEvent.getStartDateTime());
    assertEquals("Test single event 1", singleEvent.getDescription());
    assertFalse(singleEvent.isPublicEvent());
    assertTrue(singleEvent.isAllDayEvent());
    assertNull(singleEvent.getRepeatCount());
  }

  @Test
  public void testRecurringEventWithRepeatCount() {
    Event event = new EventBuilder("Standup", start)
            .withEndDateTime(end)
            .withRepeatDays(Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY))
            .withPublicStatus(false)
            .withRepeatCount(5)
            .build();

    assertTrue(!event.isPublicEvent());
    assertTrue(event.isRecurringEvent());
    assertEquals(5, event.getRepeatCount() == null ? 0 : event.getRepeatCount());
  }

  @Test
  public void testRecurringEventWithRepeatUntil() {
    Event event = new EventBuilder("Standup", start)
            .withPublicStatus(false)
            .withEndDateTime(end)
            .withRepeatDays(Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY))
            .withRepeatUntil(end.plusWeeks(1))
            .build();

    assertFalse(event.isPublicEvent());
    assertTrue(event.isRecurringEvent());
    assertFalse(event.isAllDayEvent());
  }

  @Test
  public void testRecurEventAllDay() {
    Event event = new EventBuilder("Standup", start)
            .withRepeatDays(Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY))
            .withRepeatUntil(end.plusWeeks(1))
            .withPublicStatus(false)
            .build();

    Event e2 = new EventBuilder("Standup", start)
            .withRepeatDays(Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY))
            .withRepeatCount(5)
            .withPublicStatus(false)
            .build();

    assertTrue(event.isRecurringEvent());
    assertTrue(e2.isRecurringEvent());
    assertTrue(event.isAllDayEvent());
    assertTrue(e2.isAllDayEvent());
    assertTrue(!e2.isPublicEvent());
    assertTrue(!event.isPublicEvent());
  }

  // without optional fields
  // single event
  // single add day event
  // recur with repeatcount
  // recur with until daye
  @Test
  public void testSingleEventWithAllParams2() {
    Event singleEvent = new EventBuilder("Meeting", start)
            .withEndDateTime(end)
            .build();

    assertEquals("Meeting", singleEvent.getName());
    assertEquals(start, singleEvent.getStartDateTime());
    assertEquals("", singleEvent.getDescription());
    assertTrue(singleEvent.isPublicEvent());
    assertTrue(singleEvent instanceof Event);
    assertFalse(singleEvent.isAllDayEvent());
  }

  // single day event
  @Test
  public void testSingleEventAllDay2() {
    Event singleEvent = new EventBuilder("Meeting", start)
            .build();

    assertEquals("Meeting", singleEvent.getName());
    assertEquals(start, singleEvent.getStartDateTime());
    assertEquals("", singleEvent.getDescription());
    assertTrue(singleEvent.isPublicEvent());
    assertTrue(singleEvent.isAllDayEvent());
    assertNull(singleEvent.getRepeatCount());
  }


  @Test
  public void testRecurringEventWithRepeatCount2() {
    Event event = new EventBuilder("Standup", start)
            .withEndDateTime(end)
            .withRepeatDays(Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY))
            .withRepeatCount(2)
            .build();

    assertTrue(event.isRecurringEvent());
    assertTrue(event.isPublicEvent());
    assertEquals(2, event.getRepeatCount() == null ? 0 : event.getRepeatCount());
  }

  @Test
  public void testRecurringEventWithRepeatUntil2() {
    Event event = new EventBuilder("Standup", start)
            .withEndDateTime(end)
            .withRepeatDays(Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY))
            .withRepeatUntil(end.plusWeeks(1))
            .build();

    assertTrue(event.isPublicEvent());
    assertTrue(event.isRecurringEvent());
    assertFalse(event.isAllDayEvent());
  }

  @Test
  public void testRecurEventAllDay2() {
    Event event = new EventBuilder("Standup", start)
            .withRepeatDays(Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY))
            .withRepeatUntil(end.plusWeeks(1))
            .build();

    Event e2 = new EventBuilder("Standup", start)
            .withRepeatDays(Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY))
            .withRepeatCount(5)
            .build();

    assertTrue(event.isRecurringEvent());
    assertTrue(e2.isRecurringEvent());
    assertTrue(event.isAllDayEvent());
    assertTrue(e2.isAllDayEvent());
    assertTrue(event.isPublicEvent());
    assertTrue(e2.isPublicEvent());
  }

  @Test
  public void testRecurringEventUntil() {
    Event event = new EventBuilder("recure1", LocalDateTime.of(2025, Month.FEBRUARY,
            1,
            10, 0))
            .withEndDateTime(LocalDateTime.of(2025, Month.FEBRUARY, 1,
                    11, 0))
            .withRepeatDays(Set.of(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY, DayOfWeek.MONDAY,
                    DayOfWeek.TUESDAY))
            .withRepeatUntil(LocalDateTime.of(2026, Month.JUNE, 1, 00,
                    00))
            .build();

    assertTrue(event.isRecurringEvent());

    Calendar cal = new CalendarImpl();
    assertTrue(cal.addEvent(event, false));
    assertTrue(cal.isUserBusy(LocalDateTime.of(2025, Month.FEBRUARY, 1,
            10, 0)));
    assertTrue(cal.isUserBusy(LocalDateTime.of(2025, Month.FEBRUARY, 8,
            10, 0)));
    assertTrue(cal.isUserBusy(LocalDateTime.of(2025, Month.FEBRUARY, 9,
            10, 0)));
    assertTrue(cal.isUserBusy(LocalDateTime.of(2025, Month.FEBRUARY, 10,
            10, 0)));

    assertFalse(cal.isUserBusy(LocalDateTime.of(2025, Month.APRIL, 11,
            10, 0)));

    assertTrue(cal.isUserBusy(LocalDateTime.of(2025, Month.FEBRUARY, 3,
            10, 0)));

  }

  @Test
  public void testRecurringEventRepeatCountBusy() {
    Calendar cal = new CalendarImpl();
    Event event = new EventBuilder("recure1", LocalDateTime.of(2025, Month.FEBRUARY,
            1,
            10, 0))
            .withEndDateTime(LocalDateTime.of(2025, Month.FEBRUARY, 1,
                    11, 0))
            .withRepeatDays(Set.of(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY, DayOfWeek.MONDAY,
                    DayOfWeek.TUESDAY))
            .withRepeatCount(4)
            .build();

    assertTrue(cal.addEvent(event, false));
    assertTrue(cal.isUserBusy(LocalDateTime.of(2025, Month.FEBRUARY, 4,
            10, 0)));

    assertFalse(cal.isUserBusy(LocalDateTime.of(2025, Month.FEBRUARY, 10,
            10, 0)));

  }

  @Test(expected = IllegalArgumentException.class)
  public void testRecurWithNoRepeatDays() {
    Event e = new EventBuilder("r1", start)
            .buildRecurringEvent();
  }

  @Test
  public void testFactory() {
    EventFactory factory = new EventFactory();
    Event e = factory.createSingleEvent("e1", start, end, "", "",
            false);
    assertNotNull(e);
  }

}

