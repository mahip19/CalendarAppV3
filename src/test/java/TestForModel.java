import org.junit.Before;
import org.junit.Test;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TimeZone;

import controller.service.CalendarService;
import controller.service.CalendarServiceImpl;
import model.calendar.AbstractEvent;
import model.calendar.Calendar;
import model.calendar.CalendarImpl;
import model.calendar.Event;
import model.calendar.EventBuilder;
import model.calendar.EventFactory;
import model.user.User;
import model.user.UserImpl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Test file for calendar model.
 */
public class TestForModel {

  Calendar calendar;
  LocalDateTime startDateTime; // 2025-03-04T12:00
  LocalDateTime endDateTime; // 2025-03-04T18:00
  Set<DayOfWeek> repeatDays; // monday, thursday, sunday

  @Before
  public void setUp() throws Exception {
    calendar = new CalendarImpl();
    startDateTime = LocalDateTime.of(2025, 3, 4, 12, 0);
    endDateTime = LocalDateTime.of(2025, 3, 4, 18, 0);
    repeatDays = Set.of(DayOfWeek.MONDAY, DayOfWeek.THURSDAY, DayOfWeek.SUNDAY);
  }


  @Test
  public void testRecurAgainstSimpleEvent() {
    Event e = new EventBuilder("simpleevent1", startDateTime).withEndDateTime(endDateTime)
            .build();
    Event r = new EventBuilder("simpleRecur", startDateTime.plusMonths(1))
            .withEndDateTime(endDateTime.plusMonths(1))
            .withRepeatDays(repeatDays)
            .withRepeatCount(4)
            .build();

    assertTrue(calendar.addEvent(e, false));
    assertTrue(calendar.addEvent(r, false));
  }

  @Test
  public void testSimpleAgainstRecur() {
    Event e = new EventBuilder("simpleevent1", startDateTime).withEndDateTime(endDateTime)
            .build();
    Event r = new EventBuilder("simpleRecur", startDateTime.plusMonths(1))
            .withEndDateTime(endDateTime.plusMonths(1))
            .withRepeatDays(repeatDays)
            .withRepeatCount(4)
            .build();

    Event e2 = new EventBuilder("simpleevent3", startDateTime.plusDays(1))
            .withEndDateTime(endDateTime.plusDays(1))
            .build();

    assertTrue(calendar.addEvent(r, true));
    assertTrue(calendar.addEvent(e, true));
  }

  @Test
  public void testSimpleAgainstSimple() {
    Event e = new EventBuilder("simpleevent1", startDateTime).withEndDateTime(endDateTime)
            .build();
    Event r = new EventBuilder("simpleRecur", startDateTime.plusMonths(1))
            .withEndDateTime(endDateTime.plusMonths(1))
            .withRepeatDays(repeatDays)
            .withRepeatCount(4)
            .build();

    Event e2 = new EventBuilder("simpleevent3", startDateTime.plusDays(1))
            .withEndDateTime(endDateTime.plusDays(1))
            .build();

    assertTrue(calendar.addEvent(e2, true));
    assertTrue(calendar.addEvent(e, true));
  }

  @Test
  public void testRecurAgainstRecur() {
    Event r1 = new EventBuilder("simpleRecur1", startDateTime.plusMonths(1))
            .withEndDateTime(endDateTime.plusMonths(1))
            .withRepeatDays(repeatDays)
            .withRepeatCount(4)
            .build();
    Event r2 = new EventBuilder("simpleRecur2", startDateTime.plusMonths(3))
            .withEndDateTime(endDateTime.plusMonths(3))
            .withRepeatDays(repeatDays)
            .withRepeatCount(4)
            .build();


    assertTrue(calendar.addEvent(r1, true));
    assertTrue(calendar.addEvent(r2, false));
  }

  @Test
  public void testRecurAgainstRecur2() {
    Event r1 = new EventBuilder("simpleRecur1", startDateTime.plusMonths(1))
            .withEndDateTime(endDateTime.plusMonths(1))
            .withRepeatDays(repeatDays)
            .withRepeatCount(4)
            .build();
    Event r2 = new EventBuilder("simpleRecur2", startDateTime.plusMonths(3))
            .withEndDateTime(endDateTime.plusMonths(3))
            .withRepeatDays(repeatDays)
            .withRepeatUntil(endDateTime.plusYears(2))
            .build();


    assertTrue(calendar.addEvent(r1, true));
    assertTrue(calendar.addEvent(r2, false));
  }

  @Test
  public void testSimpleAgainstSimpleClash() {
    Event e = new EventBuilder("simpleevent1", startDateTime).withEndDateTime(endDateTime)
            .build();

    Event e2 = new EventBuilder("simpleevent3", startDateTime.plusHours(1))
            .withEndDateTime(endDateTime.plusHours(1))
            .build();

    assertTrue(calendar.addEvent(e2, true));
    assertFalse(calendar.addEvent(e, true));
  }

  @Test
  public void testSimpleAgainstRecurClash() {
    Event e = new EventBuilder("simpleevent1", startDateTime).withEndDateTime(endDateTime)
            .build();
    Event r = new EventBuilder("simpleRecur", startDateTime)
            .withEndDateTime(endDateTime)
            .withRepeatDays(repeatDays)
            .withRepeatCount(4)
            .build();

    Event e2 = new EventBuilder("simpleevent3", startDateTime.plusDays(2))
            .withEndDateTime(endDateTime.plusDays(2))
            .build();

    assertTrue(calendar.addEvent(r, true));
    assertFalse(calendar.addEvent(e2, true));
  }

  @Test
  public void testRecurAgainstRecurClash() {
    Event r1 = new EventBuilder("simpleRecur1", startDateTime.plusMonths(1))
            .withEndDateTime(endDateTime.plusMonths(1))
            .withRepeatDays(repeatDays)
            .withRepeatCount(4)
            .build();
    Event r2 = new EventBuilder("simpleRecur2", startDateTime.plusMonths(1).plusDays(2))
            .withEndDateTime(endDateTime.plusMonths(1).plusDays(2))
            .withRepeatDays(repeatDays)
            .withRepeatCount(4)
            .build();


    assertTrue(calendar.addEvent(r1, true));
    assertFalse(calendar.addEvent(r2, false));
  }

  @Test
  public void testRecurAgainstRecurClash2() {
    Event r1 = new EventBuilder("simpleRecur1", startDateTime.plusMonths(1).plusDays(2))
            .withEndDateTime(endDateTime.plusMonths(1).plusDays(2))
            .withRepeatDays(repeatDays)
            .withRepeatCount(4)
            .build();
    Event r2 = new EventBuilder("simpleRecur2", startDateTime)
            .withEndDateTime(endDateTime)
            .withRepeatDays(repeatDays)
            .withRepeatUntil(endDateTime.plusYears(2))
            .build();


    assertTrue(calendar.addEvent(r2, true));
    assertFalse(calendar.addEvent(r1, false));
  }

  @Test
  public void testRecurAgainstNonRecurNoConflict() {
    // Recurring event
    Event recurringEvent = new EventBuilder("recurEvent", startDateTime.plusMonths(1))
            .withEndDateTime(endDateTime.plusMonths(1))
            .withRepeatDays(repeatDays)
            .withRepeatCount(4)
            .build();

    // Single event that does NOT overlap with any occurrences
    Event nonRecurringEvent = new EventBuilder("nonRecurEvent", startDateTime.plusMonths(2))
            .withEndDateTime(endDateTime.plusMonths(2))
            .build();

    assertTrue(calendar.addEvent(recurringEvent, true));
    assertTrue(calendar.addEvent(nonRecurringEvent, true)); // Should be allowed
  }

  @Test
  public void testRecurAgainstNonRecurConflict() {
    // Recurring event that occurs on the same day as the single event
    Event recurringEvent = new EventBuilder("recurEvent", startDateTime)
            .withEndDateTime(endDateTime)
            .withRepeatDays(repeatDays)
            .withRepeatCount(10) // Will overlap with future dates
            .build();

    // Single event that conflicts with one occurrence of the recurring event
    Event conflictingEvent = new EventBuilder("conflictingEvent", startDateTime.plusDays(5))
            .withEndDateTime(endDateTime.plusDays(5))
            .build();

    assertTrue(calendar.addEvent(recurringEvent, true));
    assertFalse(calendar.addEvent(conflictingEvent, true)); // Should not be allowed
  }

  @Test
  public void testNonRecurAgainstRecurNoConflict() {
    // Single event
    Event nonRecurringEvent = new EventBuilder("nonRecurEvent", startDateTime.plusDays(10))
            .withEndDateTime(endDateTime.plusDays(10))
            .build();

    // Recurring event that does NOT overlap with the single event
    Event recurringEvent = new EventBuilder("recurEvent", startDateTime)
            .withEndDateTime(endDateTime)
            .withRepeatDays(Set.of(DayOfWeek.MONDAY)) // Recurs only on Mondays
            .withRepeatUntil(endDateTime.plusMonths(3))
            .build();

    assertTrue(calendar.addEvent(nonRecurringEvent, true));
    assertTrue(calendar.addEvent(recurringEvent, true)); // Should be allowed
  }

  @Test
  public void testNonRecurAgainstRecurConflict() {
    // Single event on a Monday
    Event nonRecurringEvent = new EventBuilder("nonRecurEvent",
            startDateTime.with(DayOfWeek.MONDAY))
            .withEndDateTime(endDateTime.with(DayOfWeek.MONDAY))
            .build();

    // Recurring event that happens every Monday
    Event recurringEvent = new EventBuilder("recurEvent",
            startDateTime.with(DayOfWeek.MONDAY))
            .withEndDateTime(endDateTime.with(DayOfWeek.MONDAY))
            .withRepeatDays(Set.of(DayOfWeek.MONDAY))
            .withRepeatUntil(endDateTime.plusMonths(3))
            .build();

    assertTrue(calendar.addEvent(recurringEvent, true));
    assertFalse(calendar.addEvent(nonRecurringEvent, true)); // Should not be allowed
  }

  @Test
  public void testRecurEventConflict_MustFailIfNegated() {

    Event r1 = new EventBuilder("Recurring1", startDateTime.plusMonths(1))
            .withEndDateTime(endDateTime.plusMonths(1))
            .withRepeatDays(repeatDays) // Occurs on set weekdays
            .withRepeatCount(5) // Recurs multiple times
            .build();

    Event r2 = new EventBuilder("Recurring2", startDateTime.plusMonths(1).plusDays(2))
            .withEndDateTime(endDateTime.plusMonths(1).plusDays(2))
            .withRepeatDays(repeatDays) // Same repeat days
            .withRepeatCount(5)
            .build();

    assertTrue(calendar.addEvent(r1, true));
    assertFalse(calendar.addEvent(r2, true)); // Should fail due to conflict
  }

  @Test
  public void testRecurVsSingleEventConflict_MustFailIfNegated() {
    Event recurringEvent = new EventBuilder("RecurringEvent", startDateTime)
            .withEndDateTime(endDateTime)
            .withRepeatDays(repeatDays) // Repeats on weekdays
            .withRepeatCount(10)
            .build();

    Event singleEvent = new EventBuilder("SingleEvent",
            startDateTime.plusDays(2)) // A day where recurring event happens
            .withEndDateTime(endDateTime.plusDays(2))
            .build();

    assertTrue(calendar.addEvent(recurringEvent, true));
    assertFalse(calendar.addEvent(singleEvent, true)); // Should fail due to conflict
  }

  @Test
  public void testRecurUntilConflict() {
    calendar = new CalendarImpl();
    Event recur1 = new EventBuilder("recur1", startDateTime)
            .withEndDateTime(endDateTime)
            .withRepeatDays(Set.of(DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY,
                    DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY))
            .withRepeatUntil(endDateTime.plusMonths(5).plusDays(2))
            .build();

    Event simpleEvent1 = new EventBuilder("simpl1", startDateTime.plusMonths(5).plusDays(1))
            .withEndDateTime(endDateTime.plusMonths(5).plusDays(1))
            .build();

    assertTrue(calendar.addEvent(simpleEvent1, true));
    assertFalse(calendar.addEvent(recur1, true));
  }

  @Test
  public void testCalendarImplNull() {
    Calendar calendar = new CalendarImpl();
    assertFalse(calendar.addEvent(null, true));
  }

  @Test
  public void testCalendarImplDiffDates() {
    Calendar calendar = new CalendarImpl();
    Event simpleEvent1 = new EventBuilder("simpl1", startDateTime)
            .withEndDateTime(endDateTime.plusDays(1))
            .build();
    assertTrue(calendar.addEvent(simpleEvent1, true));
  }

  @Test
  public void testSameEvents() {
    Calendar calendar = new CalendarImpl();
    Event simpleEvent1 = new EventBuilder("simpl1", startDateTime)
            .withEndDateTime(endDateTime)
            .build();
    assertTrue(calendar.addEvent(simpleEvent1, true));
    assertFalse(calendar.addEvent(simpleEvent1, true));
  }

  @Test
  public void testNotSameEvents1() {
    Calendar calendar = new CalendarImpl();
    Event simpleEvent1 = new EventBuilder("simpl1", startDateTime)
            .withEndDateTime(endDateTime)
            .build();
    Event simpleEvent2 = new EventBuilder("simpl1", startDateTime)
            .withEndDateTime(endDateTime.plusHours(1))
            .build();

    Event simpleEvent3 = new EventBuilder("simpl1", startDateTime.plusHours(1))
            .withEndDateTime(endDateTime)
            .build();

    Event simpleEvent5 = new EventBuilder("simpl2", startDateTime)
            .withEndDateTime(endDateTime)
            .build();

    Event simpleEvent4 = new EventBuilder("simpl1", startDateTime)
            .withEndDateTime(endDateTime)
            .build();
    assertTrue(calendar.addEvent(simpleEvent1, true));
    assertFalse(calendar.addEvent(simpleEvent2, true));
    assertFalse(calendar.addEvent(simpleEvent3, true));
    assertFalse(calendar.addEvent(simpleEvent5, true));
    assertFalse(calendar.addEvent(simpleEvent4, true));
  }

  @Test
  public void testDifferentName() {
    Event event1 = new EventBuilder("event1", startDateTime)
            .withEndDateTime(endDateTime).build();
    Event event2 = new EventBuilder("event2", startDateTime)
            .withEndDateTime(endDateTime).build();

    assertTrue(calendar.addEvent(event1, true));
    assertFalse("Events with different names should not be considered the same.",
            calendar.addEvent(event2, true));
  }

  @Test
  public void testDifferentStartTime() {
    Event event1 = new EventBuilder("event", startDateTime)
            .withEndDateTime(endDateTime).build();
    Event event2 = new EventBuilder("event", startDateTime
            .plusMinutes(30)).withEndDateTime(endDateTime).build();
    Calendar calendar = new CalendarImpl();
    assertTrue(calendar.addEvent(event1, true));
    assertFalse("Events with different start times should not be considered the same.",
            calendar.addEvent(event2, true));
  }

  @Test
  public void testDifferentEndTime() {
    Event event1 = new EventBuilder("event", startDateTime).withEndDateTime(endDateTime)
            .build();
    Event event2 = new EventBuilder("event", startDateTime).withEndDateTime(endDateTime
            .plusMinutes(30)).build();
    Calendar calendar = new CalendarImpl();
    assertTrue(calendar.addEvent(event1, true));
    assertFalse("Events with different end times should not be considered the same.",
            calendar.addEvent(event2, true));
  }


  @Test
  public void testEditEmptyCal() {
    Calendar calendar = new CalendarImpl();
    assertTrue(calendar.editEventProperty("name", startDateTime, endDateTime,
            "name", "newname"));
  }

  @Test
  public void editNonConflictingProp() {
    Calendar calendar = new CalendarImpl();
    Event simpleEvent1 = new EventBuilder("simpl1", startDateTime)
            .withEndDateTime(endDateTime)
            .build();
    assertTrue(calendar.editEventProperty("simpl1", startDateTime,
            endDateTime, "name", "newname"));
  }

  @Test
  public void editNonConflictingPropForRecur() {
    Calendar calendar = new CalendarImpl();
    Event recur1 = new EventBuilder("recur1", startDateTime)
            .withEndDateTime(endDateTime)
            .withRepeatDays(repeatDays)
            .withRepeatCount(4)
            .build();
    assertTrue(calendar.editEventProperty("recur1", startDateTime,
            endDateTime, "name", "newname"));
  }

  @Test
  public void editNonConflictingPropNoMatchingEvent() {
    Calendar calendar = new CalendarImpl();
    Event simpleEvent1 = new EventBuilder("simpl1", startDateTime)
            .withEndDateTime(endDateTime)
            .build();
    assertTrue(calendar.addEvent(simpleEvent1, true));
    assertFalse(calendar.editEventProperty("notexisitng", startDateTime,
            endDateTime, "name", "newname"));
  }

  @Test
  public void editNonConflictingPropForRecurNoMatch() {
    Calendar calendar = new CalendarImpl();
    Event recur1 = new EventBuilder("recur1", startDateTime)
            .withEndDateTime(endDateTime)
            .withRepeatDays(repeatDays)
            .withRepeatCount(4)
            .build();
    assertTrue(calendar.addEvent(recur1, true));
    assertFalse(calendar.editEventProperty("notexisiting", startDateTime,
            endDateTime, "name", "newname"));
  }

  @Test
  public void editConflictingPropForRecur() {
    Calendar calendar = new CalendarImpl();
    Event recur1 = new EventBuilder("recur1", startDateTime.minusHours(3))
            .withEndDateTime(endDateTime.minusHours(3))
            .withRepeatDays(repeatDays)
            .withRepeatCount(4)
            .build();
    Event simpleEvent1 = new EventBuilder("simpl1", startDateTime.plusHours(4))
            .withEndDateTime(endDateTime.plusHours(4))
            .build();
    assertTrue(calendar.addEvent(simpleEvent1, true));
    assertTrue(calendar.addEvent(recur1, true));
    assertFalse(calendar.editEventProperty("startdatetime", startDateTime,
            endDateTime, "name", "2025-04-07T11:00"));
  }

  @Test
  public void editConflictingPropForRecur2() {
    Calendar calendar = new CalendarImpl();
    Event recur1 = new EventBuilder("recur1", startDateTime.minusHours(3))
            .withEndDateTime(endDateTime.minusHours(3))
            .withRepeatDays(repeatDays)
            .withRepeatCount(4)
            .build();
    Event simpleEvent1 = new EventBuilder("simpl1", startDateTime.plusHours(4))
            .withEndDateTime(endDateTime.plusHours(4))
            .build();
    assertTrue(calendar.addEvent(simpleEvent1, true));
    assertTrue(calendar.addEvent(recur1, true));
    assertFalse(calendar.editEventProperty("enddatetime", startDateTime,
            endDateTime, "name", "2025-04-07T19:00"));
  }

  @Test
  public void editConflictingPropWithNoClash() {
    Event simpleEvent1 = new EventBuilder("simpl1", startDateTime)
            .withEndDateTime(endDateTime)
            .build();

    Event recur1 = new EventBuilder("recur1", startDateTime.plusDays(2))
            .withEndDateTime(endDateTime.plusDays(2))
            .withRepeatDays(repeatDays)
            .withRepeatCount(4)
            .build();

    Calendar calendar = new CalendarImpl();
    assertTrue(calendar.addEvent(simpleEvent1, false));
    assertTrue(calendar.addEvent(recur1, false));
    assertFalse(calendar.editEventProperty("recur1", startDateTime.plusDays(2),
            endDateTime.plusDays(2), "startdatetime", startDateTime.plusDays(2)
                    .minusHours(1).toString()));
    assertFalse(calendar.editEventProperty("recur1", startDateTime.plusDays(2)
            .minusHours(1), endDateTime.plusDays(2), "enddatetime", endDateTime
            .plusDays(2).plusHours(1).toString()));
  }

  @Test
  public void testEditStartDateAfterEndDate() {
    Event simpleEvent1 = new EventBuilder("simpl1", startDateTime)
            .withEndDateTime(endDateTime)
            .build();
    assertTrue(calendar.addEvent(simpleEvent1, true));
    assertFalse(calendar.editEventProperty("simpl1", startDateTime, endDateTime,
            "startdatetime", endDateTime.plusMinutes(1).toString()));
  }

  @Test
  public void editSingleEventProp() {
    Event simpleEvent1 = new EventBuilder("simpl1", startDateTime)
            .withEndDateTime(endDateTime)
            .build();
    assertTrue(calendar.addEvent(simpleEvent1, true));
    assertFalse(calendar.editEventProperty("simpl1", startDateTime, endDateTime,
            "startdatetime", startDateTime.plusMinutes(1).toString()));
  }

  @Test
  public void editSingleEventPropInvalidFormat1() {
    Event simpleEvent1 = new EventBuilder("simpl1", startDateTime)
            .withEndDateTime(endDateTime)
            .build();
    assertTrue(calendar.addEvent(simpleEvent1, true));
    assertFalse(calendar.editEventProperty("simpl1", startDateTime, endDateTime,
            "startdatetime", startDateTime.plusMinutes(1).toString() + "s"));
  }

  @Test
  public void editSingleEventPropInvalidFormat2() {
    Event simpleEvent1 = new EventBuilder("simpl1", startDateTime)
            .withEndDateTime(endDateTime)
            .build();
    assertTrue(calendar.addEvent(simpleEvent1, true));
    assertFalse(calendar.editEventProperty("simpl1", startDateTime, endDateTime,
            "enddatetime", startDateTime.plusMinutes(1).toString() + "s"));
  }


  @Test
  public void editRecurringPropOfSingleEvent1() {
    Event simpleEvent5 = EventFactory.createSingleEvent("simple5", startDateTime,
            endDateTime, "", "", false);
    assertTrue(calendar.addEvent(simpleEvent5, true));
    assertFalse(calendar.editEventProperty("simple5", startDateTime, endDateTime,
            "repeatdays", "MTR"));
  }

  @Test
  public void editRecurringPropOfSingleEvent2() {
    Event simpleEvent5 = EventFactory.createSingleEvent("simple5", startDateTime,
            endDateTime, "", "", false);
    assertTrue(calendar.addEvent(simpleEvent5, true));
    assertFalse(calendar.editEventProperty("simple5", startDateTime, endDateTime,
            "repeatcount", "5"));
  }

  @Test
  public void editRecurringPropOfSingleEven3() {
    Event simpleEvent5 = EventFactory.createSingleEvent("simple5", startDateTime,
            endDateTime, "", "", false);
    assertTrue(calendar.addEvent(simpleEvent5, true));
    assertFalse(calendar.editEventProperty("simple5", startDateTime, endDateTime,
            "repeatuntil", endDateTime.plusDays(3).toString()));
  }

  @Test
  public void editSingleEventEndDateAfterDay() {
    Event simpleEvent5 = EventFactory.createSingleEvent("simple5", startDateTime,
            endDateTime, "", "", false);
    assertTrue(calendar.addEvent(simpleEvent5, true));
    assertFalse(calendar.editEventProperty("simple5", startDateTime, endDateTime,
            "enddatetime", endDateTime.plusSeconds(3).toString()));
  }

  @Test
  public void testEditStartDateRecurNextDay() {
    Event recur1 = new EventBuilder("recur1", startDateTime.plusDays(2))
            .withEndDateTime(endDateTime.plusDays(2))
            .withRepeatDays(repeatDays)
            .withRepeatCount(4)
            .build();

    assertTrue(calendar.addEvent(recur1, true));
    assertFalse(calendar.editEventProperty("recur1", startDateTime.plusDays(2),
            endDateTime.plusDays(2), "startdatetime", endDateTime.plusDays(2)
                    .plusDays(1).toString()));
  }

  @Test
  public void editEndDateBeforeStartDate() {
    Event simpleEvent5 = EventFactory.createSingleEvent("simple5", startDateTime,
            endDateTime, "", "", false);
    assertTrue(calendar.addEvent(simpleEvent5, true));
    assertFalse(calendar.editEventProperty("simple5", startDateTime, endDateTime,
            "enddatetime", startDateTime.minusSeconds(1).toString()));
    assertFalse(calendar.editEventProperty("simple5", startDateTime, endDateTime,
            "enddatetime", endDateTime.plusDays(1).toString()));
  }

  @Test
  public void testEditEndDateRecurNextDay1() {
    Event recur1 = new EventBuilder("recur1", startDateTime.plusDays(2))
            .withEndDateTime(endDateTime.plusDays(2))
            .withRepeatDays(repeatDays)
            .withRepeatCount(4)
            .build();

    assertTrue(calendar.addEvent(recur1, true));
    assertFalse(calendar.editEventProperty("recur1", startDateTime.plusDays(2),
            endDateTime.plusDays(2), "enddatetime", endDateTime.plusDays(2)
                    .plusDays(1).toString()));
  }

  @Test
  public void testEditEndDateRecurNextDay3() {
    Event recur1 = new EventBuilder("recur1", startDateTime.plusDays(2))
            .withEndDateTime(endDateTime.plusDays(2))
            .withRepeatDays(repeatDays)
            .withRepeatCount(4)
            .build();

    assertTrue(calendar.addEvent(recur1, true));
    assertFalse(calendar.editEventProperty("recur1", startDateTime.plusDays(2),
            endDateTime.plusDays(2), "enddatetime", endDateTime.plusDays(2)
                    .plusDays(1).toString()));
  }

  @Test
  public void testEditEndDateRecurNextDay4() {
    Event recur1 = new EventBuilder("recur1", startDateTime.plusDays(2))
            .withEndDateTime(endDateTime.plusDays(2))
            .withRepeatDays(repeatDays)
            .withRepeatCount(4)
            .build();
    calendar = new CalendarImpl();
    assertTrue(calendar.addEvent(recur1, true));
    assertFalse(calendar.editEventProperty("recur1", startDateTime.plusDays(2),
            endDateTime.plusDays(2), "enddatetime", endDateTime.plusDays(2)
                    .plusSeconds(1).toString()));
    //assertEquals(recur1.getEndDateTime(), endDateTime.plusDays(2).plusSeconds(1));
    assertNotEquals(calendar.getEventsOnDate(startDateTime.plusDays(2)
            .toLocalDate()).get(0).getEndDateTime(), endDateTime.plusDays(2).plusSeconds(1));
  }

  @Test
  public void testRepeatDaysEditInvalidDay() {
    Event recur1 = new EventBuilder("recur1", startDateTime.plusDays(2))
            .withEndDateTime(endDateTime.plusDays(2))
            .withRepeatDays(repeatDays) // m,r,u
            .withRepeatCount(4)
            .build();
    calendar = new CalendarImpl();
    assertTrue(calendar.addEvent(recur1, true));
    assertFalse(calendar.editEventProperty("recur1", startDateTime.plusDays(2),
            endDateTime.plusDays(2), "repeatdays", "X"));

  }

  @Test
  public void testRepeatDaysEdit1() {
    Event recur1 = new EventBuilder("recur1", startDateTime.plusDays(2))
            .withEndDateTime(endDateTime.plusDays(2))
            .withRepeatDays(repeatDays) // m,r,u
            .withRepeatCount(4)
            .build();
    calendar = new CalendarImpl();
    assertTrue(calendar.addEvent(recur1, true));
    assertTrue(calendar.editRecurringEventsWithSameName("recur1",
            "repeatdays", "W"));
    Set<DayOfWeek> days = new HashSet<>();
    List<Event> events = calendar.getEventsInDateRange(startDateTime, endDateTime.plusYears(1));
    for (Event e : events) {
      days.add(e.getStartDateTime().getDayOfWeek());
    }
    System.out.println("recur1.get " + recur1.getRepeatDays() + " " + days);
    assertEquals(days.contains(DayOfWeek.MONDAY), true);
  }

  @Test
  public void testRepeatDaysEdit2() {
    Event recur1 = new EventBuilder("recur1", startDateTime.plusDays(2))
            .withEndDateTime(endDateTime.plusDays(2))
            .withRepeatDays(repeatDays) // m,r,u
            .withRepeatCount(4)
            .build();
    calendar = new CalendarImpl();
    assertTrue(calendar.addEvent(recur1, true));
    assertTrue(calendar.editRecurringEventsWithSameName("recur1",
            "repeatdays", "MTWRFSU"));
    Set<DayOfWeek> days = new HashSet<>();
    List<Event> events = calendar.getEventsInDateRange(startDateTime, endDateTime.plusYears(1));
    for (Event e : events) {
      days.add(e.getStartDateTime().getDayOfWeek());
    }
    //System.out.println("recur1.get " + recur1.getRepeatDays() + " " + days);
    assertEquals(days.contains(DayOfWeek.MONDAY), true);
  }

  @Test
  public void testRepeatcountEdit1() {
    Event recur1 = new EventBuilder("recur1", startDateTime.plusDays(2))
            .withEndDateTime(endDateTime.plusDays(2))
            .withRepeatDays(repeatDays) // m,r,u
            .withRepeatCount(4)
            .build();
    calendar = new CalendarImpl();
    assertTrue(calendar.addEvent(recur1, true));
    assertFalse(calendar.editRecurringEventsWithSameName("recur1",
            "repeatcount", "-1"));
  }

  @Test
  public void testRepeatcountEdit2() {
    Event recur1 = new EventBuilder("recur1", startDateTime.plusDays(2))
            .withEndDateTime(endDateTime.plusDays(2))
            .withRepeatDays(repeatDays) // m,r,u
            .withRepeatCount(4)
            .build();
    calendar = new CalendarImpl();
    assertTrue(calendar.addEvent(recur1, true));
    assertFalse(calendar.editRecurringEventsWithSameName("recur1",
            "repeatcount", "0"));
  }

  @Test
  public void testRepeatcountEdit3() {
    Event recur1 = new EventBuilder("recur1", startDateTime.plusDays(2))
            .withEndDateTime(endDateTime.plusDays(2))
            .withRepeatDays(repeatDays) // m,r,u
            .withRepeatCount(4)
            .build();
    calendar = new CalendarImpl();
    assertTrue(calendar.addEvent(recur1, true));
    assertFalse(calendar.editRecurringEventsWithSameName("recur1",
            "repeatcount", "1a.12"));
  }

  @Test
  public void testRepeatUntilEdit4() {
    Event recur1 = new EventBuilder("recur1", startDateTime.plusDays(2))
            .withEndDateTime(endDateTime.plusDays(2))
            .withRepeatDays(repeatDays) // m,r,u
            .withRepeatUntil(endDateTime.plusYears(1))
            .buildRecurringEvent();
    calendar = new CalendarImpl();
    assertTrue(calendar.addEvent(recur1, true));
    assertFalse(calendar.editRecurringEventsWithSameName("recur1",
            "repeatuntil", "0" + endDateTime.plusDays(2)
                    .plusDays(2).plusSeconds(1).toString()));
  }

  @Test
  public void testRepeatUntilEdit5() {
    Event recur1 = new EventBuilder("recur1", startDateTime.plusDays(2))
            .withEndDateTime(endDateTime.plusDays(2))
            .withRepeatDays(repeatDays) // m,r,u
            .withRepeatUntil(endDateTime.plusMonths(1))
            .build();
    calendar = new CalendarImpl();
    assertTrue(calendar.addEvent(recur1, true));
    assertFalse(calendar.editRecurringEventsWithSameName("recur1",
            "repeatuntil", endDateTime.plusYears(1).plusSeconds(1).toString()));
  }

  @Test
  public void testEditWithStartTime1() {
    Event recur1 = new EventBuilder("recur1", startDateTime.plusDays(2))
            .withEndDateTime(endDateTime.plusDays(2))
            .withRepeatDays(repeatDays) // m,r,u
            .withRepeatUntil(endDateTime.plusYears(1))
            .build();
    calendar = new CalendarImpl();
    //assertTrue(calendar.addEvent(recur1, true));
    assertFalse(calendar.editRecurringEventsWithStartDateTime("recur1",
            startDateTime, "name", "newname"));
  }

  @Test
  public void testEditWithStartTime2() {
    Event recur1 = new EventBuilder("recur1", startDateTime.plusDays(2))
            .withEndDateTime(endDateTime.plusDays(2))
            .withRepeatDays(repeatDays) // m,r,u
            .withRepeatUntil(endDateTime.plusYears(1))
            .build();
    calendar = new CalendarImpl();
    assertTrue(calendar.addEvent(recur1, true));
    assertTrue(calendar.editRecurringEventsWithStartDateTime("recur1",
            startDateTime.plusDays(2), "name", "newname"));
  }

  @Test
  public void testRepeatUntilEdit6() {
    Event recur1 = new EventBuilder("recur1", startDateTime.plusDays(2))
            .withEndDateTime(endDateTime.plusDays(2))
            .withRepeatDays(repeatDays) // m,r,u
            .withRepeatUntil(endDateTime.plusMonths(1))
            .build();
    calendar = new CalendarImpl();
    assertTrue(calendar.addEvent(recur1, true));
    try {
      assertFalse(calendar.editRecurringEventsWithSameName("recur1",
              "repeatuntil", endDateTime.plusYears(1).plusSeconds(1).toString()));
    } catch (Exception e) {
      System.out.println(e);
    }
  }

  @Test
  public void testRepeatcountEdit5() {
    Event recur1 = new EventBuilder("recur1", startDateTime.plusDays(2))
            .withEndDateTime(endDateTime.plusDays(2))
            .withRepeatDays(repeatDays) // m,r,u
            .withRepeatCount(4)
            .build();
    calendar = new CalendarImpl();
    assertTrue(calendar.addEvent(recur1, true));
    assertFalse(calendar.editRecurringEventsWithSameName("recur1",
            "repeatuntil", "123"));
  }

  @Test
  public void testUserBusy() {
    assertFalse(calendar.isUserBusy(null));
  }

  @Test
  public void testUserBusyallday() {
    Event simpleEvent5 = EventFactory.createSingleEvent("simple5",
            startDateTime, endDateTime, "", "", false);
    assertTrue(calendar.addEvent(simpleEvent5, true));
    assertTrue(calendar.isUserBusy(startDateTime.plusHours(2)));
  }

  @Test
  public void testUserBusyallday2() {
    Event simpleEvent5 = EventFactory.createSingleEvent("simple5",
            startDateTime, endDateTime, "", "", false);
    assertTrue(calendar.addEvent(simpleEvent5, true));
    assertFalse(calendar.isUserBusy(startDateTime.plusDays(2)));
  }


  @Test
  public void testRepeatuntilEdit6() {
    Event simpleEvent5 = EventFactory.createSingleEvent("simple5",
            startDateTime, endDateTime, "", "", false);
    calendar = new CalendarImpl();
    System.out.println(simpleEvent5.getRepeatUntil());
    assertTrue(calendar.addEvent(simpleEvent5, true));
    assertFalse(calendar.editRecurringEventsWithSameName("simple5",
            "repeatuntil", "123"));
  }

  @Test
  public void testRepeatuntilEdit7() {
    Event recur1 = new EventBuilder("recur1", startDateTime.plusDays(2))
            .withEndDateTime(endDateTime.plusDays(2))
            .withRepeatDays(repeatDays) // m,r,u
            .withRepeatUntil(endDateTime.plusYears(1))
            .build();
    calendar = new CalendarImpl();
    //    System.out.println(simpleEvent5.getRepeatUntil());
    assertTrue(calendar.addEvent(recur1, true));
    assertFalse(calendar.editEventProperty("recur1", startDateTime.plusDays(2),
            endDateTime.plusDays(2), "repeatUntil", "123"));
  }

  @Test
  public void testRepeatuntilEdit8() {
    Event recur1 = new EventBuilder("recur1", startDateTime.plusDays(2))
            .withEndDateTime(endDateTime.plusDays(2))
            .withRepeatDays(repeatDays) // m,r,u
            .withRepeatUntil(endDateTime.plusYears(1))
            .build();
    calendar = new CalendarImpl();
    //    System.out.println(simpleEvent5.getRepeatUntil());
    assertTrue(calendar.addEvent(recur1, true));
    assertFalse(calendar.editEventProperty("recur1", startDateTime.plusDays(2),
            endDateTime.plusDays(2), "repeatUntil",
            endDateTime.plusYears(1).plusDays(1).toLocalDate().toString()));
  }

  @Test
  public void testExport() {
    Event simpleEvent5 = EventFactory.createSingleEvent("simple5", startDateTime,
            endDateTime, "", "", false);
    calendar = new CalendarImpl();
    CalendarService service = new CalendarServiceImpl(calendar);
    calendar.addEvent(simpleEvent5, true);
    assertEquals("D:\\MSCS - work\\Sem1\\CalendarAppV2\\simple6.csv",
            service.exportCalendar("simple6.csv"));
  }

  @Test
  public void testUserCreateCalendar() {
    User userModel = new UserImpl();
    userModel.createCalendar("calendar for f1", TimeZone.getTimeZone("Asia/Kolkata"));
    assertNull(userModel.useCalendar("calendar for motogp")); // no calendar with this name exists
    assertNotNull(userModel.useCalendar("calendar for f1"));
  }

  @Test
  public void testUserEditCalendarName() {
    User userModel = new UserImpl();
    userModel.createCalendar("calendar for f1", TimeZone.getTimeZone("Asia/Kolkata"));
    assertNull(userModel.useCalendar("calendar for motogp")); // no calendar with this name exists
    assertNotNull(userModel.useCalendar("calendar for f1"));

    //edit cal
    userModel.editCalendar("calendar for f1", "name", "calendar for f2");
    assertNull(userModel.useCalendar("calendar for f1")); // no calendar with this name exists
    assertNotNull(userModel.useCalendar("calendar for f2")); // updated cal name
  }

  @Test
  public void testUserEditCalendarTimeZone() {
    User userModel = new UserImpl();
    userModel.createCalendar("calendar for f1", TimeZone.getTimeZone("Asia/Kolkata"));
    assertNull(userModel.useCalendar("calendar for motogp")); // no calendar with this name exists
    assertNotNull(userModel.useCalendar("calendar for f1"));

    //edit cal
    userModel.editCalendar("calendar for f1", "name", "calendar for f2");
    assertNull(userModel.useCalendar("calendar for f1")); // no calendar with this name exists
    assertNotNull(userModel.useCalendar("calendar for f2")); // updated cal name

    // add events to cal
    Calendar calendar = userModel.useCalendar("calendar for f2");
    assertNotNull(calendar);
    Event simpleEvent5 = EventFactory.createSingleEvent("simple5", startDateTime,
            endDateTime, "", "", false);
    assertTrue(calendar.addEvent(simpleEvent5, true)); //autodec always true
    List<Event> fetchedEvents = calendar.getEventsInDateRange(startDateTime.minusDays(12),
            endDateTime.plusYears(1));
    assertFalse(fetchedEvents.isEmpty()); // should not be empty

    AbstractEvent e1 = (AbstractEvent) fetchedEvents.get(0);
    assertTrue(e1.getStartDateTime().equals(startDateTime));

    // now we update time zone
    userModel.editCalendar("calendar for f2", "timezone", "Africa/Cairo");
    fetchedEvents = calendar.getEventsInDateRange(startDateTime.minusDays(12),
            endDateTime.plusYears(1));
    // now, event should have updated time

    e1 = (AbstractEvent) fetchedEvents.get(0);
    // convert startdatetime to new time as per Africa/Cairo timezone. to compare
    ZoneId oldzone = TimeZone.getTimeZone("Asia/Kolkata").toZoneId();
    ZoneId newzonid = TimeZone.getTimeZone("Africa/Cairo").toZoneId();

    ZonedDateTime olddatestart = ZonedDateTime.of(startDateTime, oldzone);
    ZonedDateTime olddateend = ZonedDateTime.of(endDateTime, oldzone);

    ZonedDateTime newdatestart = olddatestart.withZoneSameInstant(newzonid);
    ZonedDateTime newdateend = olddateend.withZoneSameInstant(newzonid);

    assertTrue(newdatestart.toLocalDateTime().equals(e1.getStartDateTime()));
    assertTrue(newdateend.toLocalDateTime().equals(e1.getEndDateTime()));
  }

  @Test
  public void testCalModel() {
    Event simpleEvent5 = EventFactory.createSingleEvent("simple5", endDateTime.plusSeconds(1),
            endDateTime, "", "", false);
    calendar = new CalendarImpl();
    assertFalse(calendar.addEvent(simpleEvent5, true));
  }

  @Test
  public void testCalModel2() {
    Event recur1 = new EventBuilder("e1", startDateTime).withEndDateTime(endDateTime)
            .withRepeatUntil(null).withRepeatCount(12).withRepeatDays(repeatDays).build();
    calendar = new CalendarImpl();
    assertTrue(calendar.addEvent(recur1, true));
  }

  @Test
  public void testCalModel3() {
    Event recur1 = new EventBuilder("e1", startDateTime).withEndDateTime(endDateTime)
            .withRepeatUntil(null).withRepeatCount(12).withRepeatDays(repeatDays).build();
    calendar = new CalendarImpl();
    assertTrue(calendar.addEvent(recur1, true));
    System.out.println(calendar.getEventsInDateRange(startDateTime.minusYears(1),
            endDateTime.plusYears(1)).get(0).getStartDateTime());

    assertTrue(calendar.editEventProperty("e1", startDateTime.plusDays(2),
            endDateTime.plusDays(2), "name", "updatedname"));
    assertEquals("updatedname",
            calendar.getEventsOnDate(startDateTime.toLocalDate().
                    plusDays(2)).get(0).getName());
  }

  @Test
  public void testCalModel4() {
    Event recur1 = new EventBuilder("e1", startDateTime).withEndDateTime(endDateTime)
            .withRepeatUntil(null).withRepeatCount(12).withRepeatDays(repeatDays).build();
    Event simpleEvent5 = EventFactory.createSingleEvent("simple5", startDateTime.plusDays(2),
            endDateTime.plusDays(2), "", "", false);
    calendar = new CalendarImpl();
    assertTrue(calendar.addEvent(simpleEvent5, true));
    assertFalse(calendar.addEvent(recur1, true));
  }

  @Test
  public void testBusyUser() {
    Event allday = new EventBuilder("allday", startDateTime).build();
    calendar = new CalendarImpl();
    assertTrue(calendar.addEvent(allday, true));
    assertTrue(calendar.isUserBusy(startDateTime.minusMinutes(23)));
  }

  @Test
  public void recurEventRepeatsUntil() {
    Event recur1 = new EventBuilder("e1", startDateTime).withEndDateTime(endDateTime)
            .withRepeatUntil(startDateTime.plusMonths(2).plusDays(1))
            .withRepeatDays(repeatDays).build();
    calendar = new CalendarImpl();
    assertTrue(calendar.addEvent(recur1, true));
    assertTrue(calendar.isUserBusy(startDateTime.plusMonths(2)));
  }

  @Test
  public void testEventsSameTime() {
    Event simpleEvent1 = new EventBuilder("simpl1", startDateTime)
            .withEndDateTime(endDateTime)
            .build();
    Event simpleEvent2 = new EventBuilder("simpl2", startDateTime)
            .withEndDateTime(endDateTime)
            .build();
    Event simpleEvent3 = new EventBuilder("simpl3", startDateTime.plusHours(10))
            .withEndDateTime(endDateTime.plusHours(10))
            .build();
    calendar = new CalendarImpl();
    assertTrue(calendar.addEvent(simpleEvent1, true));
    assertFalse(calendar.addEvent(simpleEvent2, true));
    assertTrue(calendar.addEvent(simpleEvent3, true));
  }
}
