import org.junit.Before;
import org.junit.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.Set;

import model.calendar.Calendar;
import model.calendar.CalendarImpl;
import model.calendar.Event;
import model.calendar.EventBuilder;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Test file for event builder.
 */
public class TestForConflicts {

  private LocalDateTime start1;
  private LocalDateTime end1;
  private LocalDateTime start2;
  private LocalDateTime end2;
  private Calendar calendar;

  @Before
  public void setUp() {
    calendar = new CalendarImpl();
    // 10th march, 2 pm
    start1 = LocalDateTime.of(2025, 3, 10, 14, 0);
    // 10th march, 4 pm
    end1 = LocalDateTime.of(2025, 3, 10, 16, 0);

    // start and end for event 2 - 3pm to 5pm  - overlaps with event 1
    start2 = LocalDateTime.of(2025, 3, 10, 15, 0);
    end2 = LocalDateTime.of(2025, 3, 10, 17, 0);
  }

  // ways to conflict
  // single-single done
  // single-allday done
  // single-recur done - recur is present, we add single
  // allday-recur
  // allday-single
  //recur-single
  // recur-allday
  // recur-recur

  @Test
  public void addNonConflictingEvents() {
    Event event1 = new EventBuilder("Meeting", start1).withEndDateTime(end1).buildSingleEvent();
    // Starts at 5 PM (no overlap)
    Event event2 = new EventBuilder("Lunch", start2.plusHours(2))
            .withEndDateTime(end2.plusHours(2)).buildSingleEvent();

    assertTrue(calendar.addEvent(event1, true));
    assertTrue(calendar.addEvent(event2, true));
  }

  @Test
  public void addNonConflictingEventsNoAutodecline() {
    Event event1 = new EventBuilder("Meeting", start1).withEndDateTime(end1)
            .buildSingleEvent();
    // Starts at 5 PM (no overlap)
    Event event2 = new EventBuilder("Lunch", start2.plusHours(2))
            .withEndDateTime(end2.plusHours(2)).buildSingleEvent();

    assertTrue(calendar.addEvent(event1, true));
    assertTrue(calendar.addEvent(event2, true));
  }

  // single-single
  @Test
  public void addConflictingEventsWithAutoDecline() {
    Event event1 = new EventBuilder("Meeting", start1)
            .withEndDateTime(end1).buildSingleEvent();
    // overlaps with Event 1
    Event event2 = new EventBuilder("Lunch", start2).withEndDateTime(end2)
            .buildSingleEvent();

    assertTrue(calendar.addEvent(event1, true));
    assertFalse(calendar.addEvent(event2, true)); // conflicting event
  }

  // conflicting single event. autodecline = true. should preserve event
  @Test
  public void addConflictingEventsWithoutAutoDecline() {
    Event event1 = new EventBuilder("Meeting", start1).withEndDateTime(end1)
            .buildSingleEvent();
    Event event2 = new EventBuilder("Lunch", start2) // Overlaps with Event 1
            .withEndDateTime(end2).buildSingleEvent();

    assertTrue(calendar.addEvent(event1, true));
    assertFalse(calendar.addEvent(event2, true)); // conflicting
  }

  // conflicting with all day event - single-allday
  @Test
  public void addAllDayEventConflictsWithTimedEvent() {
    Event allDayEvent = EventBuilder.allDayEvent("Holiday",
                    LocalDate.of(2025, Month.MARCH, 10))
            .buildSingleEvent();
    Event timedEvent = new EventBuilder("Meeting", start1).
            withEndDateTime(end1)
            .buildSingleEvent();

    assertTrue(calendar.addEvent(allDayEvent, true));
    // adding event on the same day as all day event. should allow
    assertFalse(calendar.addEvent(timedEvent, true));
  }

  // single-recur
  @Test
  public void addRecurringEventConflictsWithSingleEvent() {
    Event singleEvent = new EventBuilder("Meeting", start1)
            .withEndDateTime(end1)
            .build();
    Event recurringEvent = new EventBuilder("Standup", start1)
            .withEndDateTime(end1)
            .withRepeatDays(Set.of(DayOfWeek.MONDAY))
            .withRepeatCount(3)
            .build();

    // Add recurring event (conflicts with single event)
    assertTrue(calendar.addEvent(recurringEvent, true));
    assertFalse(calendar.addEvent(singleEvent, true));

  }

  // single-recur true
  @Test
  public void addRecurringEventConflictsWithSingleEventFalse() {
    Event singleEvent = new EventBuilder("Meeting", start1)
            .withEndDateTime(end1)
            .buildSingleEvent();
    Event recurringEvent = new EventBuilder("Standup", start1)
            .withEndDateTime(end1)
            .withRepeatDays(Set.of(DayOfWeek.FRIDAY))
            .withRepeatCount(3)
            .buildRecurringEvent();

    assertTrue(calendar.addEvent(recurringEvent, true));
    assertTrue(calendar.addEvent(singleEvent, true));
  }

  // single-allday
  @Test
  public void addSingleToAllDayEvent() {
    Event allDayEvent = new EventBuilder("Meeting", start1)
            .build();
    Event singleEvent = new EventBuilder("single", start1.plusHours(3))
            .withEndDateTime(end1)
            .build();

    assertTrue(calendar.addEvent(allDayEvent, true));
    assertFalse(calendar.addEvent(singleEvent, true));
  }

  // singel-allday true
  @Test
  public void addSingleToAllDayEventFalse() {
    Event allDayEvent = new EventBuilder("Meeting", start1)
            .build();
    Event singleEvent = new EventBuilder("single", start1.plusHours(3))
            .withEndDateTime(end1.plusHours(3))
            .build();

    assertTrue(calendar.addEvent(allDayEvent, true));
    assertFalse(calendar.addEvent(singleEvent, true));
  }

  // recur-single
  @Test
  public void addRecurToSingleEvent() {
    Event recurringEvent = new EventBuilder("Standup", start1)
            .withEndDateTime(end1)
            .withRepeatDays(Set.of(
                    DayOfWeek.MONDAY,
                    DayOfWeek.TUESDAY,
                    DayOfWeek.WEDNESDAY,
                    DayOfWeek.THURSDAY,
                    DayOfWeek.FRIDAY,
                    DayOfWeek.SATURDAY,
                    DayOfWeek.SUNDAY))
            .withRepeatCount(7)
            .build();
    Event singleEvent = new EventBuilder("single event", start1)
            .withEndDateTime(end1)
            .build();

    assertTrue(calendar.addEvent(singleEvent, true));
    assertFalse(calendar.addEvent(recurringEvent, true));
  }

  // recur-single, autodecline is true
  @Test
  public void addRecurToSingleEventFalse() {
    Event recurringEvent = new EventBuilder("Standup", start1)
            .withEndDateTime(end1)
            .withRepeatDays(Set.of(
                    DayOfWeek.MONDAY,
                    DayOfWeek.TUESDAY,
                    DayOfWeek.WEDNESDAY,
                    DayOfWeek.THURSDAY,
                    DayOfWeek.FRIDAY,
                    DayOfWeek.SATURDAY,
                    DayOfWeek.SUNDAY))
            .withRepeatCount(7)
            .build();
    Event singleEvent = new EventBuilder("single event", start1)
            .withEndDateTime(end1)
            .build();

    assertTrue(calendar.addEvent(singleEvent, true));
    assertFalse(calendar.addEvent(recurringEvent, true));
  }

  // recur-allday
  @Test
  public void addRecurringEventConflictsWithAllDayEvent() {
    Event allDayEvent = EventBuilder.allDayEvent("Holiday",
                    LocalDate.of(2025, Month.MARCH, 13))
            .buildSingleEvent();
    Event recurringEvent = new EventBuilder("Standup", start1)
            .withEndDateTime(end1)
            .withRepeatDays(Set.of(
                    DayOfWeek.MONDAY,
                    DayOfWeek.TUESDAY,
                    DayOfWeek.WEDNESDAY,
                    DayOfWeek.THURSDAY,
                    DayOfWeek.FRIDAY,
                    DayOfWeek.SATURDAY,
                    DayOfWeek.SUNDAY))
            .withRepeatCount(7)
            .buildRecurringEvent();

    assertTrue(calendar.addEvent(allDayEvent, true));
    assertFalse(calendar.addEvent(recurringEvent, true));
  }

  @Test
  public void addRecurringEventConflictsWithAllDayEventAutoDeclineFalse() {
    Event allDayEvent = EventBuilder.allDayEvent("Holiday",
                    LocalDate.of(2025, Month.MARCH, 13))
            .buildSingleEvent();
    Event recurringEvent = new EventBuilder("Standup", start1)
            .withEndDateTime(end1)
            .withRepeatDays(Set.of(
                    DayOfWeek.MONDAY,
                    DayOfWeek.TUESDAY,
                    DayOfWeek.WEDNESDAY,
                    DayOfWeek.THURSDAY,
                    DayOfWeek.FRIDAY,
                    DayOfWeek.SATURDAY,
                    DayOfWeek.SUNDAY))
            .withRepeatCount(7)
            .buildRecurringEvent();

    assertTrue(calendar.addEvent(allDayEvent, true));
    assertFalse(calendar.addEvent(recurringEvent, true));
  }

  // recur-single
  @Test
  public void addRecurEventConflictWithSingleEventAutoDecline() {
    Event recurringEvent = new EventBuilder("Standup", start1)
            .withEndDateTime(end1)
            .withRepeatDays(Set.of(
                    DayOfWeek.MONDAY,
                    DayOfWeek.TUESDAY,
                    DayOfWeek.WEDNESDAY,
                    DayOfWeek.THURSDAY,
                    DayOfWeek.FRIDAY,
                    DayOfWeek.SATURDAY,
                    DayOfWeek.SUNDAY))
            .withRepeatCount(7)
            .buildRecurringEvent();

    Event singleEvent = new EventBuilder("single event", start1)
            .build();

    assertTrue(calendar.addEvent(singleEvent, true));
    assertFalse(calendar.addEvent(recurringEvent, true));
  }

  @Test
  public void addRecurEventConflictWithSingleEventAutoDeclineFalse() {
    Event recurringEvent = new EventBuilder("Standup", start1)
            .withEndDateTime(end1)
            .withRepeatDays(Set.of(
                    DayOfWeek.MONDAY,
                    DayOfWeek.TUESDAY,
                    DayOfWeek.WEDNESDAY,
                    DayOfWeek.THURSDAY,
                    DayOfWeek.FRIDAY,
                    DayOfWeek.SATURDAY,
                    DayOfWeek.SUNDAY))
            .withRepeatCount(7)
            .buildRecurringEvent();

    Event singleEvent = new EventBuilder("single event", start1)
            .build();

    assertTrue(calendar.addEvent(singleEvent, true));
    assertFalse(calendar.addEvent(recurringEvent, true));
  }


  // recur-recur
  @Test
  public void addRecurringEventConflictsWithAnotherRecurringEvent() {
    Event recurringEvent1 = new EventBuilder("Standup", start1)
            .withEndDateTime(end1)
            .withRepeatDays(Set.of(DayOfWeek.MONDAY))
            .withRepeatCount(3)
            .buildRecurringEvent();
    Event recurringEvent2 = new EventBuilder("Team Sync", start1)
            .withEndDateTime(end1)
            .withRepeatDays(Set.of(DayOfWeek.MONDAY))
            .withRepeatCount(3)
            .buildRecurringEvent();

    assertTrue(calendar.addEvent(recurringEvent1, true));
    // Add second recurring event which conflicts with first recurring event
    assertFalse(calendar.addEvent(recurringEvent2, true));
  }

  // recur-recur, autodecline is true
  @Test
  public void addRecurringEventConflictsWithAnotherRecurringEventFalse() {
    Event recurringEvent1 = new EventBuilder("Standup", start1)
            .withEndDateTime(end1)
            .withRepeatDays(Set.of(DayOfWeek.THURSDAY))
            .withRepeatCount(3)
            .buildRecurringEvent();
    Event recurringEvent2 = new EventBuilder("Team Sync", start1)
            .withEndDateTime(end1)
            .withRepeatDays(Set.of(DayOfWeek.THURSDAY))
            .withRepeatCount(3)
            .buildRecurringEvent();

    assertTrue(calendar.addEvent(recurringEvent1, true));
    // Add second recurring event which conflicts with first recurring event
    assertFalse(calendar.addEvent(recurringEvent2, true));
  }

  @Test
  public void addAdjacentEvents() {
    Event event1 = new EventBuilder("Meeting", start1)
            .withEndDateTime(end1)
            .buildSingleEvent();
    Event event2 = new EventBuilder("Lunch", end1)
            .withEndDateTime(end1.plusHours(1))
            .buildSingleEvent();

    assertTrue(calendar.addEvent(event1, true));
    //  (no conflict, just touches)
    assertTrue(calendar.addEvent(event2, true));
  }

  // non conflicting events
  // single-single
  @Test
  public void addNonConflictingSingleEvents() {
    Event event1 = new EventBuilder("Workout", start1)
            .withEndDateTime(end1)
            .buildSingleEvent();

    Event event2 = new EventBuilder("Lunch", start2.plusHours(4))
            .withEndDateTime(end2.plusHours(4))
            .buildSingleEvent();

    assertTrue(calendar.addEvent(event1, true));
    assertTrue(calendar.addEvent(event2, true));
  }

  // single-allday
  @Test
  public void addSingleEventNotConflictingWithAllDayEvent() {
    Event allDayEvent = EventBuilder.allDayEvent("Holiday",
                    LocalDate.of(2025, Month.MARCH, 12))
            .buildSingleEvent();

    Event singleEvent = new EventBuilder("Meeting", start1)
            .withEndDateTime(end1)
            .buildSingleEvent();

    assertTrue(calendar.addEvent(allDayEvent, true));
    assertTrue(calendar.addEvent(singleEvent, true));
  }

  // single-recur
  @Test
  public void addSingleEventNotConflictingWithRecurringEvent() {
    Event singleEvent = new EventBuilder("Doctor Appointment", start1.plusDays(17))
            .withEndDateTime(end1.plusDays(17))
            .build();

    Event recurringEvent = new EventBuilder("Daily Standup", start1)
            .withEndDateTime(end1)
            .withRepeatDays(Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY))
            .withRepeatCount(5)
            .build();

    assertTrue(calendar.addEvent(recurringEvent, true));
    assertTrue(calendar.addEvent(singleEvent, true));
  }

  // allday-recur
  @Test
  public void addAllDayEventNotConflictingWithRecurringEvent() {
    Event allDayEvent = EventBuilder.allDayEvent("Holiday",
                    LocalDate.of(2025, Month.MARCH, 15))
            .buildSingleEvent();

    Event recurringEvent = new EventBuilder("Weekly Sync", start1)
            .withEndDateTime(end1)
            .withRepeatDays(Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY))
            .withRepeatCount(3)
            .buildRecurringEvent();

    assertTrue(calendar.addEvent(recurringEvent, true));
    assertTrue(calendar.addEvent(allDayEvent, true));
  }

  // recur-recur
  @Test
  public void addRecurringEventsNotConflictingWithEachOther() {
    Event recurringEvent1 = new EventBuilder("Standup", start1)
            .withEndDateTime(end1)
            .withRepeatDays(Set.of(DayOfWeek.TUESDAY, DayOfWeek.THURSDAY))
            .withRepeatCount(3)
            .buildRecurringEvent();

    Event recurringEvent2 = new EventBuilder("Yoga Class", start1.plusHours(5))
            .withEndDateTime(end1.plusHours(5))
            .withRepeatDays(Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY))
            .withRepeatCount(3)
            .buildRecurringEvent();

    assertTrue(calendar.addEvent(recurringEvent1, true));
    assertTrue(calendar.addEvent(recurringEvent2, true));
  }

  @Test
  public void simpleEventConflict() {
    // start1 = 2025-03-10T14:00 - 16
    Event s1 = new EventBuilder(
            "s1", LocalDateTime.of(2025, 3, 10, 14, 0))
            .withEndDateTime(LocalDateTime.of(2025, 3, 10, 18,
                    0))
            .build();

    Event s2 = new EventBuilder(
            "s2", LocalDateTime.of(2025, 3, 10, 11, 0))
            .withEndDateTime(LocalDateTime.of(2025, 3, 10, 17,
                    0))
            .build();
    Calendar cal = new CalendarImpl();

    assertTrue(cal.addEvent(s1, true));
    assertFalse(cal.addEvent(s2, true));
  }

  @Test
  public void conflictWithRecur() {
    // start1 = 2025-03-10T14:00 - 16
    Event s1 = new EventBuilder(
            "s1", LocalDateTime.of(2025, 3, 10, 14, 0))
            .withEndDateTime(LocalDateTime.of(2025, 3, 10, 18,
                    0))
            .build();
    Event r1 = new EventBuilder("r1", LocalDateTime.of(2025, 3, 10,
            21, 0))
            .withEndDateTime(LocalDateTime.of(2025, 3, 10, 23,
                    0))
            .withRepeatDays(Set.of(DayOfWeek.MONDAY,DayOfWeek.TUESDAY,DayOfWeek.WEDNESDAY,
                    DayOfWeek.THURSDAY,DayOfWeek.FRIDAY,DayOfWeek.SATURDAY,DayOfWeek.SUNDAY))
            .withRepeatUntil(LocalDateTime.of(2026, 3, 10, 10,
                    0))
            .build();

    Calendar cal = new CalendarImpl();
    assertTrue(cal.addEvent(s1, true));
    assertTrue(cal.addEvent(r1, true));
  }


}
