import org.junit.Before;
import org.junit.Test;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.HashSet;
import java.util.Set;

import model.calendar.Calendar;
import model.calendar.CalendarImpl;
import model.calendar.Event;
import model.calendar.EventBuilder;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Test file for event editing.
 */
public class TestForEditingEvents {

  private Calendar calendar;
  private LocalDateTime start1;
  private LocalDateTime end1;
  private LocalDateTime start2;
  private LocalDateTime end2;

  @Before
  public void setUp() {
    calendar = new CalendarImpl();
    // Event 1: 10 AM - 12 PM
    start1 = LocalDateTime.of(2024, Month.MARCH, 1, 10, 0);
    end1 = LocalDateTime.of(2024, Month.MARCH, 1, 12, 0);
    // Event 2: 11 AM - 1 PM (overlaps with Event 1)
    start2 = LocalDateTime.of(2024, Month.MARCH, 1, 11, 0);
    end2 = LocalDateTime.of(2024, Month.MARCH, 1, 13, 0);
  }

  // edit single event
  @Test
  public void editSingleEventName() {
    Event event = new EventBuilder("Meeting", start1)
            .withEndDateTime(end1)
            .build();

    assertTrue(calendar.addEvent(event, false));

    boolean success = calendar.editEventProperty(
            "Meeting", start1, end1, "name", "New Meeting");
    assertTrue(success);
    assertEquals("New Meeting", event.getName());
  }

  @Test
  public void editSingleEventDescription() {
    Event event = new EventBuilder("Meeting", start1)
            .withEndDateTime(end1)
            .withDescription("Team Sync")
            .build();
    calendar.addEvent(event, false);

    boolean success = calendar.editEventProperty(
            "Meeting", start1, end1, "description", "Updated Description");
    assertTrue(success);
    assertEquals("Updated Description", event.getDescription());
  }

  @Test
  public void editSingleEventLocation() {
    Event event = new EventBuilder("Meeting", start1)
            .withEndDateTime(end1)
            .withLocation("Office")
            .build();
    calendar.addEvent(event, false);

    boolean success = calendar.editEventProperty(
            "Meeting", start1, end1, "location", "Home");
    assertTrue(success);
    assertEquals("Home", event.getLocation());
  }

  @Test
  public void editSingleEventPublicStatus() {
    Event event = new EventBuilder("Meeting", start1)
            .withEndDateTime(end1)
            .withPublicStatus(true)
            .build();
    calendar.addEvent(event, false);

    boolean success = calendar.editEventProperty(
            "Meeting", start1, end1, "public", "false");
    assertTrue(success);
    assertFalse(event.isPublicEvent());
  }

  // single event not exists
  @Test
  public void editNonExistentEventFails() {
    Event event = new EventBuilder("Meeting", start1)
            .withEndDateTime(end1)
            .buildSingleEvent();
    calendar.addEvent(event, false);

    boolean success = calendar.editEventProperty(
            "gulzar", start1, end1, "name", "New Name");
    assertFalse(success);
  }

  @Test
  public void editConflictingSingleEvent() {
    Event event = new EventBuilder("Meeting", start1)
            .withEndDateTime(end1)
            .build();

    Event event2 = new EventBuilder("Meeting2", start1.plusDays(2))
            .withEndDateTime(end1.plusDays(2))
            .build();

    assertTrue(calendar.addEvent(event, true));
    assertTrue(calendar.addEvent(event2, true));

    assertFalse(calendar.editEventProperty("Meeting", start1, end1, "", "New Name"));
  }

  // edit single instance of recurring event
  // conflicting and non-conflicting

  // edit recurring events from date
  // conflicting and non-conflicting

  // edit recurring events of name
  // conflicting and non-conflicting

  // events not in recurring series must be unchanged,
  // conflicting and non-conflicting
  // Test editing a single instance of a recurring event
  @Test
  public void editSingleInstanceOfRecurringEvent() {
    Set<DayOfWeek> repeatDays = new HashSet<>();
    repeatDays.add(start1.getDayOfWeek());
    repeatDays.add(DayOfWeek.TUESDAY);
    repeatDays.add(DayOfWeek.THURSDAY);

    Event event = new EventBuilder("Recurring Meeting", start1)
            .withEndDateTime(end1)
            .withRepeatDays(repeatDays)
            .withRepeatCount(5)
            .build();

    assertTrue(calendar.addEvent(event, false));

    // Edit the first instance of the recurring event
    boolean success = calendar.editEventProperty(
            "Recurring Meeting", start1, end1, "name",
            "Updated Recurring Meeting");
    assertTrue(success);
  }

  // Test editing all instances of a recurring event starting from a specific date
  @Test
  public void editRecurringEventsFromDate() {
    Set<DayOfWeek> repeatDays = new HashSet<>();
    repeatDays.add(DayOfWeek.MONDAY);
    repeatDays.add(DayOfWeek.WEDNESDAY);

    Event event = new EventBuilder("Recurring Meeting", start1)
            .withEndDateTime(end1)
            .withRepeatDays(repeatDays)
            .withRepeatCount(5)
            .buildRecurringEvent();

    assertTrue(calendar.addEvent(event, false));

    // Edit all instances starting from the second occurrence
    boolean success = calendar.editRecurringEventsWithStartDateTime(
            "Recurring Meeting", start1, "name",
            "Updated Recurring Meeting");
    assertTrue(success);
  }

  // Test editing all instances of a recurring event with the same name
  @Test
  public void editRecurringEventsWithSameName() {
    Set<DayOfWeek> repeatDays = new HashSet<>();
    repeatDays.add(DayOfWeek.MONDAY);
    repeatDays.add(DayOfWeek.WEDNESDAY);

    Event event = new EventBuilder("Recurring Meeting", start1)
            .withEndDateTime(end1)
            .withRepeatDays(repeatDays)
            .withRepeatCount(5)
            .buildRecurringEvent();

    assertTrue(calendar.addEvent(event, false));

    // Edit all instances with the same name
    boolean success = calendar.editRecurringEventsWithSameName(
            "Recurring Meeting", "name",
            "Updated Recurring Meeting");
    assertTrue(success);
  }

  // Test that events not in the recurring series remain unchanged
  @Test
  public void editRecurringEventsDoesNotAffectOtherEvents() {
    Set<DayOfWeek> repeatDays = new HashSet<>();
    repeatDays.add(DayOfWeek.MONDAY);
    repeatDays.add(DayOfWeek.WEDNESDAY);

    Event recurringEvent = new EventBuilder("Recurring Meeting", start1)
            .withEndDateTime(end1)
            .withRepeatDays(repeatDays)
            .withRepeatCount(5)
            .buildRecurringEvent();

    Event singleEvent = new EventBuilder("Single Meeting", start1.minusHours(2))
            .withEndDateTime(end1.minusHours(2))
            .build();

    assertTrue(calendar.addEvent(recurringEvent, false));
    assertTrue(calendar.addEvent(singleEvent, true));

    // Edit all instances of the recurring event
    boolean success = calendar.editRecurringEventsWithSameName(
            "Recurring Meeting", "name",
            "Updated Recurring Meeting");
    assertTrue(success);

    // Ensure the single event remains unchanged
    assertEquals("Single Meeting", singleEvent.getName());
  }

  // Test editing an event with an invalid property
  @Test
  public void editEventWithInvalidProperty() {
    Event event = new EventBuilder("Meeting", start1)
            .withEndDateTime(end1)
            .build();

    assertTrue(calendar.addEvent(event, false));

    boolean success = calendar.editEventProperty(
            "Meeting", start1, end1, "invalidProperty", "New Value");
    assertFalse(success);
  }

  // Test editing an all-day event
  //  @Test
  //  public void editAllDayEvent() {
  //    Event event = new EventBuilder("All Day Meeting", start1)
  //            .build();
  //
  //    assertTrue(calendar.addEvent(event, false));
  //
  //    boolean success = calendar.editEventProperty("All Day Meeting", start1, null,
  //    "name", "New Name");
  //    assertTrue(success);
  //    assertEquals("Updated All Day Meeting", event.getName());
  //  }

  @Test
  public void testRecurringEventConflictsAnotherRecurringEvent() {
    Event recurEvent1 = new EventBuilder("recur 1", start1)
            .withEndDateTime(end1)
            .withRepeatCount(2)
            .withRepeatDays(Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.FRIDAY))
            .build();

    Event recurEvent2 = new EventBuilder("recur 2", start1.plusDays(16))
            .withRepeatCount(2)
            .withRepeatUntil(start1.plusMonths(2))
            .build();

    assertTrue(calendar.addEvent(recurEvent1, false));
    assertTrue(calendar.addEvent(recurEvent2, true));

    assertFalse(calendar.editEventProperty("recur 1", start1, end1,
            "startDateTime", end1.plusDays(10).toString()));
  }

  @Test
  public void editRecurringEventsWithSameName2() {
    start1 = LocalDateTime.of(2024, Month.MARCH, 1, 10, 0);
    end1 = LocalDateTime.of(2024, Month.MARCH, 1, 12, 0);
    Event recurEvent1 = new EventBuilder("ninja hattori",start1)
            .withEndDateTime(end1)
            .withRepeatDays(Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY)) // 3,4
            .withRepeatCount(4)
            .build();

    Event recurEvent2 = new EventBuilder("recur 2", start1.plusDays(16)) // 17
            .withRepeatCount(6)
            .withRepeatUntil(start1.plusMonths(2))
            .build();

    Event singleEvent = new EventBuilder("ninja hattori", start2.plusDays(1))
            .withEndDateTime(end2.plusDays(1))
            .build();

    assertTrue(calendar.addEvent(recurEvent1, false));
    assertTrue(calendar.addEvent(recurEvent2, true));
    assertTrue(calendar.addEvent(singleEvent, true));

    // updating recurring events with name ninja, but single event should not be updated
    assertTrue(calendar.editRecurringEventsWithSameName("ninja hattori",
            "name", "Updated Recurring Meeting"));
    assertEquals("Updated Recurring Meeting", singleEvent.getName());
    //assertEquals("Updated Recurring Meeting", recurEvent1.getName());
  }

  @Test
  public void editRecurringEventsWithSameStartDate() {
    Event recurEvent1 = new EventBuilder("ninja hattori", start1)
            .withEndDateTime(end1)
            .withRepeatCount(2)
            .withRepeatDays(Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.FRIDAY))
            .build();

    Event recurEvent2 = new EventBuilder("recur 2", start2.plusDays(16).minusHours(2))
            .withRepeatCount(2)
            .withRepeatUntil(start1.plusMonths(2))
            .build();

    Event singleEvent = new EventBuilder("ninja hattori", start1.minusHours(4))
            .withEndDateTime(end1.minusHours(4))
            .build();

    assertTrue(calendar.addEvent(recurEvent1, false));
    assertTrue(calendar.addEvent(recurEvent2, true));
    assertTrue(calendar.addEvent(singleEvent, true));

    // updating recurring events with name ninja, but single event should not be updated
    assertTrue(calendar.editRecurringEventsWithStartDateTime("ninja hattori",
            start1, "name", "Updated Recurring Meeting"));
    assertEquals("ninja hattori", singleEvent.getName());
    //assertEquals("Updated Recurring Meeting", recurEvent1.getName());
  }
}
