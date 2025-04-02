import org.junit.Before;
import org.junit.Test;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.Set;

import model.calendar.Calendar;
import model.calendar.CalendarImpl;
import model.calendar.Event;
import model.calendar.EventBuilder;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

/**
 * This file tests Abstract Event class and its implementation.
 */
public class TestForAbstractEvent {
  Calendar calendar;
  LocalDateTime startDateTime; // 2025-03-04T12:00
  LocalDateTime endDateTime; // 2025-03-04T18:00
  Set<DayOfWeek> repeatDays; // monday, thursday, sunday

  @Before
  public void setUp() throws Exception {
    calendar = new CalendarImpl();
    // 2025-03-04T12:00 - 2025-03-04T18:00
    startDateTime = LocalDateTime.of(2025, 3, 4, 12, 0);
    endDateTime = LocalDateTime.of(2025, 3, 4, 18, 0);
    repeatDays = Set.of(DayOfWeek.MONDAY, DayOfWeek.THURSDAY, DayOfWeek.SUNDAY);
  }

  @Test
  public void testEqualsMethod() {
    Event e = new EventBuilder("simpleevent1", startDateTime).withEndDateTime(endDateTime)
            .build();
    Event r = new EventBuilder("simpleRecur", startDateTime.plusMonths(1))
            .withEndDateTime(endDateTime.plusMonths(1))
            .withRepeatDays(repeatDays)
            .withRepeatCount(4)
            .build();
    calendar.addEvent(e, true);
    calendar.addEvent(r, true);

    assertFalse(e == null);
    assertFalse(e.equals(12));
  }

  @Test
  public void testEqualsMethod2() {
    Event e0 = new EventBuilder("simpleevent0", startDateTime.plusMonths(3))
            .withEndDateTime(endDateTime.plusMonths(3))
            .build();
    Event e1 = new EventBuilder("simpleevent1", startDateTime)
            .withEndDateTime(endDateTime)
            .build();
    // same nothing
    // same end
    // same end start
    // same end start name
    Event e2 = new EventBuilder("simpleevent2", startDateTime.plusSeconds(1))
            .withEndDateTime(endDateTime)
            .build();
    Event e3 = new EventBuilder("simpleevent2", startDateTime)
            .withEndDateTime(endDateTime)
            .build();
    Event e4 = new EventBuilder("simpleevent1", startDateTime)
            .withEndDateTime(endDateTime)
            .build();
    assertFalse(e1.equals(e0));
    assertFalse(e1.equals(e2));
    assertFalse(e1.equals(e3));
    assertTrue(e1.equals(e4));
    assertTrue(e1.equals(e1));
  }

  @Test
  public void testHashCode() {
    Event e1 = new EventBuilder("simpleevent1", startDateTime)
            .withEndDateTime(endDateTime)
            .build();
    int hashCode = e1.hashCode();
    int hashCode2 = e1.hashCode();
    assertEquals(hashCode2, hashCode);
  }

  @Test
  public void testHashCodeForEqualObjects() {
    Event e1 = new EventBuilder("simpleevent1", startDateTime)
            .withEndDateTime(endDateTime)
            .build();

    Event e2 = new EventBuilder("simpleevent1", startDateTime)
            .withEndDateTime(endDateTime)
            .build();

    // Equal objects should have equal hash codes
    assertTrue(e1.equals(e2));
    assertEquals(e1.hashCode(), e2.hashCode());
  }

  @Test
  public void testHashCodeForDifferentObjects() {
    Event e1 = new EventBuilder("simpleevent1", startDateTime)
            .withEndDateTime(endDateTime)
            .build();


    Event e2 = new EventBuilder("simpleevent2", startDateTime)
            .withEndDateTime(endDateTime)
            .build();


    Event e3 = new EventBuilder("simpleevent1", startDateTime.plusHours(1))
            .withEndDateTime(endDateTime)
            .build();


    Event e4 = new EventBuilder("simpleevent1", startDateTime)
            .withEndDateTime(endDateTime.plusHours(1))
            .build();


    assertFalse(e1.equals(e2));
    assertFalse(e1.equals(e3));
    assertFalse(e1.equals(e4));
  }

  @Test
  public void testHashCodeForRecurringEvents() {
    Event r1 = new EventBuilder("recurringEvent", startDateTime)
            .withEndDateTime(endDateTime)
            .withRepeatDays(repeatDays)
            .withRepeatCount(4)
            .build();

    Event r2 = new EventBuilder("recurringEvent", startDateTime)
            .withEndDateTime(endDateTime)
            .withRepeatDays(repeatDays)
            .withRepeatCount(4)
            .build();

    // Equal recurring events should have equal hash codes
    assertTrue(r1.equals(r2));
    assertEquals(r1.hashCode(), r2.hashCode());
  }

  @Test
  public void testHashCodeWithDifferentFieldCombinations() {
    // These events have the same name but different dates
    Event e1 = new EventBuilder("sameEvent", startDateTime)
            .withEndDateTime(endDateTime)
            .build();

    Event e2 = new EventBuilder("sameEvent", startDateTime.plusDays(1))
            .withEndDateTime(endDateTime.plusDays(1))
            .build();

    // These should have different hashes because start and end times differ
    assertNotEquals(e1.hashCode(), e2.hashCode());

    // Test with same start time but different names and end times
    Event e3 = new EventBuilder("event3", startDateTime)
            .withEndDateTime(endDateTime.plusHours(2))
            .build();

    Event e4 = new EventBuilder("event4", startDateTime)
            .withEndDateTime(endDateTime.plusHours(3))
            .build();

    // Different due to both name and end time
    assertNotEquals(e3.hashCode(), e4.hashCode());

    // Test with same end time but different names and start times
    Event e5 = new EventBuilder("event5", startDateTime.minusHours(1))
            .withEndDateTime(endDateTime)
            .build();

    Event e6 = new EventBuilder("event6", startDateTime.minusHours(2))
            .withEndDateTime(endDateTime)
            .build();

    // Different due to both name and start time
    assertNotEquals(e5.hashCode(), e6.hashCode());
  }

  @Test
  public void testHashCodeNotZero() {
    // Simple event
    Event e1 = new EventBuilder("simpleevent1", startDateTime)
            .withEndDateTime(endDateTime)
            .build();

    // Hash code should not be zero
    assertNotEquals(0, e1.hashCode());

    // Test with a variety of inputs
    Event e2 = new EventBuilder("a", startDateTime)  // Empty name
            .withEndDateTime(endDateTime)
            .build();

    assertNotEquals(0, e2.hashCode());

    // Extreme date values
    LocalDateTime farFuture = LocalDateTime.of(9999, 12, 31, 23, 59);
    Event e3 = new EventBuilder("futureEvent", farFuture)
            .withEndDateTime(farFuture.plusHours(1))
            .build();

    assertNotEquals(0, e3.hashCode());
  }

  @Test
  public void testHashCodeMultiplicationFactor() {
    // Create two events with different field orders to test the multiplication effect

    // For this event, name contributes more to the hash
    String longName = "ThisIsAVeryLongEventNameThatWillProduceALargeHashValue";
    Event e1 = new EventBuilder(longName, startDateTime)
            .withEndDateTime(endDateTime)
            .build();

    // For this event, dates contribute more to the hash
    String shortName = "x";
    LocalDateTime farFutureStart = LocalDateTime.of(9999, 12, 31, 23,
            59);
    LocalDateTime farFutureEnd = LocalDateTime.of(9999, 12, 31, 23,
            59).plusHours(5);
    Event e2 = new EventBuilder(shortName, farFutureStart)
            .withEndDateTime(farFutureEnd)
            .build();

    // These should have different hash codes because the multiplication
    // by 31 affects how each field contributes to the final hash
    assertNotEquals(e1.hashCode(), e2.hashCode());

    // Creating events with carefully chosen values
    Event e3 = new EventBuilder("A", startDateTime)
            .withEndDateTime(endDateTime)
            .build();

    // Here we use a name that would generate a different hash if multiplication is removed
    Event e4 = new EventBuilder("B", startDateTime)
            .withEndDateTime(endDateTime)
            .build();

    assertNotEquals(e3.hashCode(), e4.hashCode());
  }

  @Test
  public void testForHashCode3() {
    Event e1 = new EventBuilder("simpleevent1", startDateTime)
            .withEndDateTime(endDateTime)
            .build();

    // Hash code should not be zero
    assertNotEquals(0, e1.hashCode());
    int hashcode1 = e1.hashCode();

    String newname = "newname";
    LocalDateTime newstart = startDateTime.plusSeconds(1);
    LocalDateTime newend = endDateTime.plusSeconds(1);
    int newexpectedhashcode = newname.hashCode();
    newexpectedhashcode = 31 * newexpectedhashcode + newstart.hashCode();
    newexpectedhashcode = 31 * newexpectedhashcode + newend.hashCode();

    e1.setName(newname);
    e1.setStartDateTime(newstart);
    e1.setEndDateTime(newend);
    assertEquals(newexpectedhashcode, e1.hashCode());
  }
}
