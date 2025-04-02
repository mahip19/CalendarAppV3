import org.junit.Before;
import org.junit.Test;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;
import java.util.TimeZone;

import model.calendar.AbstractEvent;
import model.calendar.AdapterCalendar;
import model.calendar.Calendar;
import model.calendar.Event;
import model.calendar.EventBuilder;
import model.calendar.EventFactory;
import model.user.User;
import model.user.UserImpl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * This test file tests methods and logic presented in the user model class.
 */
public class TestForUserModel {
  LocalDateTime startDateTime; // 2025-03-04T12:00
  LocalDateTime endDateTime; // 2025-03-04T18:00
  Set<DayOfWeek> repeatDays; // monday, thursday, sunday

  @Before
  public void setUp() throws Exception {
    startDateTime = LocalDateTime.of(2025, 3, 4, 12, 0);
    endDateTime = LocalDateTime.of(2025, 3, 4, 18, 0);
    repeatDays = Set.of(DayOfWeek.MONDAY, DayOfWeek.THURSDAY, DayOfWeek.SUNDAY);
  }

  @Test
  public void testUserCreateCalendar() {
    User userModel = new UserImpl();
    userModel.createCalendar("calendar for f1",
            TimeZone.getTimeZone("Asia/Kolkata"));
    assertNull(userModel.useCalendar("calendar for motogp"));
    // no calendar with this name exists
    assertNotNull(userModel.useCalendar("calendar for f1"));
  }

  @Test
  public void testUserEditCalendarName() {
    User userModel = new UserImpl();
    userModel.createCalendar("calendar for f1",
            TimeZone.getTimeZone("Asia/Kolkata"));
    assertNull(userModel.useCalendar("calendar for motogp"));
    // no calendar with this name exists
    assertNotNull(userModel.useCalendar("calendar for f1"));

    //edit cal
    userModel.editCalendar("calendar for f1", "name",
            "calendar for f2");
    assertNull(userModel.useCalendar("calendar for f1"));
    // no calendar with this name exists
    assertNotNull(userModel.useCalendar("calendar for f2")); // updated cal name
  }

  @Test
  public void testUserEditCalendarTimeZone() {
    User userModel = new UserImpl();
    userModel.createCalendar("calendar for f1",
            TimeZone.getTimeZone("Asia/Kolkata"));
    assertNull(userModel.useCalendar("calendar for motogp"));
    // no calendar with this name exists
    assertNotNull(userModel.useCalendar("calendar for f1"));

    //edit cal
    userModel.editCalendar("calendar for f1", "name",
            "calendar for f2");
    assertNull(userModel.useCalendar("calendar for f1"));
    // no calendar with this name exists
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
    userModel.editCalendar("calendar for f2", "timezone",
            "Africa/Cairo");
    fetchedEvents = calendar.getEventsInDateRange(startDateTime.minusDays(12),
            endDateTime.plusYears(1));
    // now, event should have updated time

    e1 = (AbstractEvent) fetchedEvents.get(0);
    // convert startdatetime to new time as per Africa/Cairo timezone. to compare
    ZoneId oldzone = TimeZone.getTimeZone("Asia/Kolkata").toZoneId();
    ZoneId newzonid = TimeZone.getTimeZone("Africa/Cairo").toZoneId();

    ZonedDateTime olddate = ZonedDateTime.of(startDateTime, oldzone);
    ZonedDateTime newdate = olddate.withZoneSameInstant(newzonid);

    assertTrue(newdate.toLocalDateTime().equals(e1.getStartDateTime()));
  }

  @Test
  public void testUserCopySingleEvent() {
    User userModel = new UserImpl();
    userModel.createCalendar("calendar for f1",
            TimeZone.getTimeZone("Asia/Kolkata"));
    assertNull(userModel.useCalendar("calendar for motogp"));
    // no calendar with this name exists
    assertNotNull(userModel.useCalendar("calendar for f1"));

    userModel.createCalendar("calendar for motogp",
            TimeZone.getTimeZone("Africa/Cairo"));
    assertNotNull(userModel.useCalendar("calendar for motogp"));

    AdapterCalendar motogpcal = userModel.useCalendar("calendar for motogp");

    Event simpleEvent = EventFactory.createSingleEvent("simple", startDateTime, endDateTime,
            "", "", false);


    assertTrue(motogpcal.addEvent(simpleEvent, true));
    System.out.println(motogpcal.getEventsOnDate(startDateTime.toLocalDate()));
    assertTrue(userModel.copySingleEvent("simple", startDateTime,
            "calendar for f1", startDateTime.plusDays(2)));
    AdapterCalendar f1cal = userModel.useCalendar("calendar for f1");
    System.out.println(f1cal.getEventsOnDate(startDateTime.toLocalDate().plusDays(2)));
    // updated cal name
  }

  // ##############

  // Creating a calendar with an invalid time zone.
  @Test
  public void testUserCreateCalendarWithInvalidTimeZone() {
    User userModel = new UserImpl();
    assertNull(userModel.createCalendar("invalid calendar",
            TimeZone.getTimeZone("Invalid/TimeZone")));
  }

  // Creating multiple calendars with the same name.
  @Test
  public void testUserCreateDuplicateCalendar() {
    User userModel = new UserImpl();
    userModel.createCalendar("duplicate calendar",
            TimeZone.getTimeZone("Asia/Kolkata"));
    assertNull(userModel.createCalendar("duplicate calendar",
            TimeZone.getTimeZone("America/New_York")));
  }

  // Editing the name of a calendar to an existing calendar name.
  @Test
  public void testUserEditCalendarNameToExistingName() {
    User userModel = new UserImpl();
    userModel.createCalendar("calendar1", TimeZone.getTimeZone("Asia/Kolkata"));
    userModel.createCalendar("calendar2",
            TimeZone.getTimeZone("America/New_York"));
    assertFalse(userModel.editCalendar("calendar1", "name",
            "calendar2")); // Should fail
  }

  // Editing the time zone of a calendar to an invalid time zone.
  @Test
  public void testUserEditCalendarToInvalidTimeZone() {
    User userModel = new UserImpl();
    userModel.createCalendar("calendar1", TimeZone.getTimeZone("Asia/Kolkata"));
    assertFalse(userModel.editCalendar("calendar1", "timezone",
            "Invalid/TimeZone")); // Should fail
  }

  // Creating a single event with a valid time range.
  @Test
  public void testCreateSingleEvent() {
    User userModel = new UserImpl();
    userModel.createCalendar("calendar1", TimeZone.getTimeZone("Asia/Kolkata"));
    Calendar calendar = userModel.useCalendar("calendar1");
    Event event = EventFactory.createSingleEvent("event1", startDateTime,
            endDateTime, "", "", false);
    assertTrue(calendar.addEvent(event, true));
  }

  // Create a recurring event with valid repeat days, repeat count, and repeat until date.
  @Test
  public void testCreateRecurringEvent() {
    // Create a user and a calendar
    User userModel = new UserImpl();
    userModel.createCalendar("calendar1", TimeZone.getTimeZone("Asia/Kolkata"));
    Calendar calendar = userModel.useCalendar("calendar1");

    // Define the repeat days (Monday, Thursday, Sunday)
    Set<DayOfWeek> repeatDays = Set.of(DayOfWeek.MONDAY, DayOfWeek.THURSDAY, DayOfWeek.SUNDAY);

    // Define the repeat count (e.g., repeat 5 times)
    int repeatCount = 5;

    // Define the repeat until date (e.g., until March 31, 2025)
    LocalDateTime repeatUntil = LocalDateTime.of(2025, 3,
            31, 23, 59);

    // Create a recurring event
    Event event = EventFactory.createRecurringEvent(
            "event1", // Event name
            startDateTime, // Start date and time
            endDateTime, // End date and time
            "Weekly meeting", // Description
            "Conference Room", // Location
            false, // Is public
            repeatDays, // Repeat days
            repeatCount, // Repeat count
            repeatUntil // Repeat until date
    );

    // Add the event to the calendar
    assertTrue(calendar.addEvent(event, true)); // auto-decision set to true

    // Verify that the event was added successfully
    List<Event> fetchedEvents = calendar.getEventsInDateRange(
            startDateTime.minusDays(1), repeatUntil.plusDays(1));
    assertFalse(fetchedEvents.isEmpty()); // Ensure events were added
    assertEquals(repeatCount, fetchedEvents.size()); // Ensure correct number of events were created
  }

  // Creating an event with an invalid time range (end time before start time).
  @Test
  public void testCreateEventWithInvalidTimeRange() {
    User userModel = new UserImpl();
    userModel.createCalendar("calendar1", TimeZone.getTimeZone("Asia/Kolkata"));
    Calendar calendar = userModel.useCalendar("calendar1");
    Event event = EventFactory.createSingleEvent("event1", endDateTime,
            startDateTime, "", "", false);
    assertFalse(calendar.addEvent(event, true)); // Should fail
  }

  //  Editing the time of an event to a valid time.
  @Test
  public void testEditEventTime() {
    User userModel = new UserImpl();
    userModel.createCalendar("calendar1", TimeZone.getTimeZone("Asia/Kolkata"));
    Calendar calendar = userModel.useCalendar("calendar1");
    Event event = EventFactory.createSingleEvent("event1", startDateTime,
            endDateTime, "", "", false);
    calendar.addEvent(event, true);

    LocalDateTime newStartDateTime = startDateTime.plusHours(1);
    LocalDateTime newEndDateTime = endDateTime.plusHours(1);
    event.setStartDateTime(newStartDateTime);
    event.setEndDateTime(newEndDateTime);

    List<Event> fetchedEvents = calendar.getEventsInDateRange(newStartDateTime.minusDays(1),
            newEndDateTime.plusDays(1));
    assertEquals(newStartDateTime, fetchedEvents.get(0).getStartDateTime());
  }

  // Editing the time of an event to clash with another event (if clashing is not allowed).
  @Test
  public void testEditEventTimeToClash() {
    User userModel = new UserImpl();
    userModel.createCalendar("calendar1", TimeZone.getTimeZone("Asia/Kolkata"));
    Calendar calendar = userModel.useCalendar("calendar1");

    Event event1 = EventFactory.createSingleEvent("event1", startDateTime, endDateTime,
            "", "", false);
    Event event2 = EventFactory.createSingleEvent("event2", startDateTime.plusHours(1),
            endDateTime.plusHours(1), "", "", false);
    calendar.addEvent(event1, true);
    calendar.addEvent(event2, true);

    assertFalse(calendar.editEventProperty("event2", event2.getStartDateTime(),
            event2.getEndDateTime(), "startdatetime", startDateTime.toString()));
    //System.out.println(event2.getStartDateTime());
    // Should clash with event1
  }

  // Create a recurring event with repeatUntil but no repeatCount.
  @Test
  public void testCreateRecurringEventWithRepeatUntil() {
    User userModel = new UserImpl();
    userModel.createCalendar("calendar1", TimeZone.getTimeZone("Asia/Kolkata"));
    Calendar calendar = userModel.useCalendar("calendar1");

    Set<DayOfWeek> repeatDays = Set.of(DayOfWeek.MONDAY, DayOfWeek.THURSDAY, DayOfWeek.SUNDAY);
    LocalDateTime repeatUntil = endDateTime.plusYears(2);

    Event event = new EventBuilder(
            "event1", startDateTime)
            .withEndDateTime(endDateTime)
            .withRepeatDays(repeatDays)
            .withRepeatUntil(repeatUntil).build();// repeatCount = 0 (only repeatUntil is used

    assertTrue(calendar.addEvent(event, true));

    List<Event> fetchedEvents = calendar.getEventsInDateRange(startDateTime.minusYears(1),
            repeatUntil.plusYears(1));
    System.out.println(fetchedEvents);
    assertFalse(fetchedEvents.isEmpty()); // Ensureing events were added
  }

  //Create a recurring event with repeatCount but no repeatUntil.
  @Test
  public void testCreateRecurringEventWithRepeatCount() {
    User userModel = new UserImpl();
    userModel.createCalendar("calendar1", TimeZone.getTimeZone("Asia/Kolkata"));
    Calendar calendar = userModel.useCalendar("calendar1");

    Set<DayOfWeek> repeatDays = Set.of(DayOfWeek.MONDAY, DayOfWeek.THURSDAY, DayOfWeek.SUNDAY);
    int repeatCount = 5;

    Event event = EventFactory.createRecurringEvent(
            "event1", startDateTime, endDateTime, "Weekly meeting",
            "Conference Room", false,
            repeatDays, repeatCount, null // repeatUntil = null (only repeatCount is used)
    );

    assertTrue(calendar.addEvent(event, true));

    List<Event> fetchedEvents = calendar.getEventsInDateRange(startDateTime.minusDays(1),
            endDateTime.plusDays(30));
    assertFalse(fetchedEvents.isEmpty()); // Ensuring events were added
    // Ensuring correct number of events were created
    assertEquals(repeatCount, fetchedEvents.size());
  }

  //Create a recurring event with both repeatCount and repeatUntil.
  @Test
  public void testCreateRecurringEventWithBothRepeatCountAndRepeatUntil() {
    User userModel = new UserImpl();
    userModel.createCalendar("calendar1", TimeZone.getTimeZone("Asia/Kolkata"));
    Calendar calendar = userModel.useCalendar("calendar1");

    Set<DayOfWeek> repeatDays = Set.of(DayOfWeek.MONDAY, DayOfWeek.THURSDAY, DayOfWeek.SUNDAY);
    int repeatCount = 5;
    LocalDateTime repeatUntil = LocalDateTime.of(2025, 3, 31,
            23, 59);

    Event event = EventFactory.createRecurringEvent(
            "event1", startDateTime, endDateTime, "Weekly meeting",
            "Conference Room", false,
            repeatDays, repeatCount, repeatUntil // Both repeatCount and repeatUntil are used
    );

    assertTrue(calendar.addEvent(event, true));

    List<Event> fetchedEvents = calendar.getEventsInDateRange(startDateTime.minusDays(1),
            repeatUntil.plusDays(1));
    assertFalse(fetchedEvents.isEmpty()); // Ensuring events were added
    // Ensuring the number of events does not exceed repeatCount
    assertTrue(fetchedEvents.size() <= repeatCount);
  }

  // Changing the time zone of a calendar and verify that events are adjusted correctly.
  @Test
  public void testUserEditCalendarTimeZone2() {
    User userModel = new UserImpl();
    userModel.createCalendar("calendar for f1",
            TimeZone.getTimeZone("Asia/Kolkata"));
    assertNull(userModel.useCalendar(
            "calendar for motogp")); // no calendar with this name exists
    assertNotNull(userModel.useCalendar("calendar for f1"));

    //edit cal
    userModel.editCalendar("calendar for f1",
            "name", "calendar for f2");
    assertNull(userModel.useCalendar(
            "calendar for f1")); // no calendar with this name exists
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
    userModel.editCalendar("calendar for f2",
            "timezone", "Africa/Cairo");
    fetchedEvents = calendar.getEventsInDateRange(startDateTime.minusDays(12),
            endDateTime.plusYears(1));
    // now, event should have updated time

    e1 = (AbstractEvent) fetchedEvents.get(0);
    // convert startdatetime to new time as per Africa/Cairo timezone. to compare
    ZoneId oldzone = TimeZone.getTimeZone("Asia/Kolkata").toZoneId();
    ZoneId newzonid = TimeZone.getTimeZone("Africa/Cairo").toZoneId();

    ZonedDateTime olddate = ZonedDateTime.of(startDateTime, oldzone);
    ZonedDateTime newdate = olddate.withZoneSameInstant(newzonid);

    assertTrue(newdate.toLocalDateTime().equals(e1.getStartDateTime()));
  }

  // Create an event in one time zone and change the calendar's time zone to another with
  // daylight saving time (DST).
  @Test
  public void testTimeZoneChangeWithDST() {
    User userModel = new UserImpl();
    userModel.createCalendar("calendar1", TimeZone.getTimeZone("America/New_York"));
    Calendar calendar = userModel.useCalendar("calendar1");

    LocalDateTime dstStartDateTime = LocalDateTime.of(
            2025, 3, 9, 2, 30); // DST starts on March 9, 2025
    Event event = EventFactory.createSingleEvent("event1", dstStartDateTime,
            dstStartDateTime.plusHours(1), "", "", false);
    calendar.addEvent(event, true);

    userModel.editCalendar("calendar1", "timezone",
            "America/Los_Angeles"); // Change to a time zone with DST
    List<Event> fetchedEvents = calendar.getEventsInDateRange(dstStartDateTime.minusDays(1),
            dstStartDateTime.plusDays(1));
    assertEquals(dstStartDateTime.minusHours(3),
            fetchedEvents.get(0).getStartDateTime()); // Adjusted for time zone difference
  }

  // Creating an event at the boundary of valid times (e.g., 23:59).
  @Test
  public void testCreateEventAtBoundaryTime() {
    User userModel = new UserImpl();
    userModel.createCalendar("calendar1", TimeZone.getTimeZone("Asia/Kolkata"));
    Calendar calendar = userModel.useCalendar("calendar1");

    LocalDateTime boundaryStartDateTime = LocalDateTime.of(
            2025, 3, 4, 23, 59);
    Event event = EventFactory.createSingleEvent("event1", boundaryStartDateTime,
            boundaryStartDateTime.plusMinutes(1), "", "", false);
    assertTrue(calendar.addEvent(event, true));
  }

  // Create an event with a very long name, description, or location.
  @Test
  public void testCreateEventWithLongDetails() {
    User userModel = new UserImpl();
    userModel.createCalendar("calendar1", TimeZone.getTimeZone("Asia/Kolkata"));
    Calendar calendar = userModel.useCalendar("calendar1");

    String longName = "A".repeat(1000);
    String longDescription = "B".repeat(1000);
    String longLocation = "C".repeat(1000);
    Event event = EventFactory.createSingleEvent(longName, startDateTime, endDateTime,
            longDescription, longLocation, false);
    assertTrue(calendar.addEvent(event, true));
  }

  // setting null name cal
  @Test
  public void InvalidCalName() {
    User user = new UserImpl();
    assertNull(user.createCalendar("", TimeZone.getTimeZone("Asia/Kolkata")));
  }

  @Test
  public void getTimeZoneCal() {
    User user = new UserImpl();
    assertNotNull(user.createCalendar("cal1", TimeZone.getTimeZone("Asia/Kolkata")));
    Calendar calendar = user.useCalendar("cal1");
    assertNotNull(calendar);
    assertNotNull(((AdapterCalendar) calendar).getTimeZone());

    Event event = EventFactory.createSingleEvent("event1", startDateTime,
            endDateTime.plusHours(1), "", "", false);

    assertTrue(calendar.addEvent(event, true));
    ((AdapterCalendar) calendar).setTimeZone(TimeZone.getTimeZone("Africa/Cairo"));
    Event e = calendar.getEventsOnDate(startDateTime.toLocalDate()).get(0);
    assertEquals(startDateTime.minusHours(3).minusMinutes(30), e.getStartDateTime());
  }

  @Test
  public void testCreateCalendar() {
    User user = new UserImpl();
    assertNotNull(user.createCalendar("calendar1", TimeZone.getTimeZone("Asia/Kolkata")));

    // 2nd cal with same name
    assertNull(user.createCalendar("calendar1",
            TimeZone.getTimeZone("Asia/Kolkata")));

    // 2nd cal with diff name
    assertNotNull(user.createCalendar("calendar2",
            TimeZone.getTimeZone("Asia/Kolkata")));

    // cal with empty name
    assertNull(user.createCalendar("", TimeZone.getTimeZone("Asia/Kolkata")));
    assertNull(user.createCalendar(null, TimeZone.getTimeZone("Asia/Kolkata")));

    // cal with invalid timezoen
    assertNull(user.createCalendar("calendar1",
            TimeZone.getTimeZone("Africa/Kolkata")));

    // check cal list size after creation
  }

  @Test
  public void testForEditCalendar() {
    User user = new UserImpl();
    //empty cal
    assertFalse(user.editCalendar("calendar1", "name", "newname"));

    assertNotNull(user.createCalendar("calendar1", TimeZone.getTimeZone("Asia/Kolkata")));

    // null prop or val
    assertFalse(user.editCalendar("calendar1", "", "newname"));
    assertFalse(user.editCalendar("calendar1", "", ""));
    assertFalse(user.editCalendar("calendar1", null, "newname"));
    assertFalse(user.editCalendar("calendar1", "", null));
    assertFalse(user.editCalendar("calendar1", null, null));
    assertFalse(user.editCalendar("calendar1", null, ""));

    // invalid timezone val
    assertFalse(user.editCalendar("calendar1", "timezone",
            "Africa/Kolkata"));
    assertFalse(user.editCalendar("calendar1", "timezone", "blahblah"));

    assertNotNull(user.createCalendar("cal2", TimeZone.getTimeZone("Asia/Kolkata")));

    assertFalse(user.editCalendar("cal2", "timezone", "blahblah"));
    assertFalse(user.editCalendar("cal2", "timezone",
            "Africa/Kolkata"));

    assertTrue(user.editCalendar("calendar1", "name", "cal1"));
  }

  @Test
  public void testForUseCalendar() {
    User user = new UserImpl();
    assertNull(user.useCalendar("calendar1"));
    assertNotNull(user.createCalendar("calendar1",
            TimeZone.getTimeZone("Asia/Kolkata")));
    assertNull(user.useCalendar("cal1"));
  }

  @Test
  public void copySingleEvent() {
    User user = new UserImpl();
    assertNull(user.useCalendar("calendar1"));
    // empty cal list
    assertFalse(user.copySingleEvent("e1", startDateTime, "cal1",
            startDateTime));

    assertNotNull(user.createCalendar("calendar1",
            TimeZone.getTimeZone("Asia/Kolkata")));
    user.createCalendar("cal for f1", TimeZone.getTimeZone("Europe/Berlin"));

    Calendar cal = (user.useCalendar("calendar1"));
    // empty event list
    assertFalse(user.copySingleEvent("e1", startDateTime, "cal1",
            startDateTime));

    Event event = EventFactory.createSingleEvent("event1", startDateTime,
            endDateTime.plusHours(1), "", "", false);

    // add event
    assertTrue(cal.addEvent(event, true));


    // no target events found
    assertFalse(user.copySingleEvent("d1", startDateTime, "cal for f1",
            startDateTime));

    // target == src
    assertTrue(user.copySingleEvent("event1", startDateTime, "calendar1",
            startDateTime));
    // no target cal found
    assertFalse(user.copySingleEvent("event1", startDateTime, "cal1",
            startDateTime));

    // success
    assertTrue(user.copySingleEvent("event1", startDateTime, "cal for f1",
            startDateTime));

    // trying to add invalid event or clashing event
    //    cal = user.useCalendar("cal for f1");
    //    assertTrue(cal.addEvent(event, true));
    // cal = user.useCalendar("calendar1");
    assertFalse(user.copySingleEvent("event1", startDateTime, "cal for f1",
            startDateTime));
  }

  @Test
  public void testForCopyEventsOnDate() {
    User user = new UserImpl();
    // no cal
    startDateTime = LocalDateTime.of(2025, 1, 1, 8, 0);
    endDateTime = startDateTime.plusHours(1);
    assertFalse(user.copyEventsOnDate(startDateTime.toLocalDate(), "cal1",
            startDateTime.toLocalDate()));

    Event event = EventFactory.createSingleEvent("event1", startDateTime,
            endDateTime.plusHours(1), "", "", false);
    Event event2 = EventFactory.createSingleEvent("event2", startDateTime.plusHours(4),
            endDateTime.plusHours(4), "", "", false);
    Event event3 = EventFactory.createSingleEvent("event3", startDateTime.plusHours(6),
            endDateTime.plusHours(6), "", "", false);
    Event event4 = EventFactory.createSingleEvent("event4",
            startDateTime.plusDays(4).plusHours(8),
            endDateTime.plusDays(4).plusHours(8), "", "", false);
    Event event5 = EventFactory.createSingleEvent("event5", startDateTime.plusDays(4),
            endDateTime.plusDays(4), "", "", false);
    Event event6 = EventFactory.createSingleEvent("event6",
            startDateTime.plusDays(10).plusMinutes(1),
            endDateTime.plusDays(10).plusMinutes(1), "", "", false);
    Event event7 = EventFactory.createSingleEvent("event7",
            startDateTime.plusDays(11).plusMinutes(3),
            endDateTime.plusDays(11).plusMinutes(3), "", "", false);
    Event event8 = EventFactory.createSingleEvent("event8",
            startDateTime.minusDays(12).plusMinutes(45),
            endDateTime.minusDays(12).plusMinutes(45), "", "", false);

    assertNotNull(user.createCalendar("calendar1",
            TimeZone.getTimeZone("Asia/Kolkata")));
    user.createCalendar("cal for f1", TimeZone.getTimeZone("Europe/Berlin"));
    user.createCalendar("cal for f1", TimeZone.getTimeZone("Europe/Berlin"));

    Calendar cal = (user.useCalendar("calendar1"));

    // no events
    assertFalse(user.copyEventsOnDate(startDateTime.toLocalDate(), "cal1",
            startDateTime.toLocalDate()));

    // ADD EVENT
    cal.addEvent(event, true);
    cal.addEvent(event2, true);
    cal.addEvent(event3, true);
    cal.addEvent(event4, true);
    cal.addEvent(event5, true);
    cal.addEvent(event6, true);
    cal.addEvent(event7, true);
    cal.addEvent(event8, true);

    // no target events found
    //    assertFalse(user.copyEventsOnDate( startDateTime.toLocalDate(), "cal for f1",
    //            startDateTime.toLocalDate()));

    // target == src
    assertTrue(user.copyEventsOnDate(startDateTime.toLocalDate(), "calendar1",
            startDateTime.toLocalDate()));
    // no target cal found
    assertFalse(user.copyEventsOnDate(startDateTime.toLocalDate(), "cal1",
            startDateTime.toLocalDate()));

    assertTrue(user.copyEventsOnDate(startDateTime.toLocalDate(), "cal for f1",
            startDateTime.toLocalDate()));

    cal = user.useCalendar("cal for f1");
    List<Event> events = (cal.getEventsInDateRange(startDateTime.minusDays(1), endDateTime
            .plusYears(5)));
    for (Event e : events) {
      System.out.println("Event: " + e.getName());
    }
    assertEquals(3, cal.getEventsOnDate(startDateTime.toLocalDate()).size());
  }

  @Test
  public void testForCopyEventsInDateRange() {
    User user = new UserImpl();
    // no cal
    startDateTime = LocalDateTime.of(2025, 1, 1, 8, 0);
    endDateTime = startDateTime.plusHours(1);
    assertFalse(user.copyEventsInDateRange(startDateTime.toLocalDate(), endDateTime
                    .toLocalDate().plusDays(5), "cal1",
            startDateTime.toLocalDate()));

    Event event = EventFactory.createSingleEvent("event1", startDateTime,
            endDateTime.plusHours(1), "", "", false);
    Event event2 = EventFactory.createSingleEvent("event2", startDateTime.plusHours(4),
            endDateTime.plusHours(4), "", "", false);
    Event event3 = EventFactory.createSingleEvent("event3", startDateTime.plusHours(6),
            endDateTime.plusHours(6), "", "", false);
    Event event4 = EventFactory.createSingleEvent("event4", startDateTime.plusDays(4),
            endDateTime.plusDays(4), "", "", false);
    Event event5 = EventFactory.createSingleEvent("event5",
            startDateTime.plusDays(4).plusHours(8),
            endDateTime.plusDays(4).plusHours(8), "", "", false);
    Event event6 = EventFactory.createSingleEvent("event6",
            startDateTime.plusDays(10).plusHours(10),
            endDateTime.plusDays(10).plusHours(10), "", "", false);
    Event event7 = EventFactory.createSingleEvent("event7",
            startDateTime.plusDays(11).plusHours(12),
            endDateTime.plusDays(11).plusHours(12), "", "", false);
    Event event8 = EventFactory.createSingleEvent("event7",
            startDateTime.minusDays(12).plusHours(14),
            endDateTime.minusDays(12).plusHours(14), "", "", false);


    assertNotNull(user.createCalendar("calendar1",
            TimeZone.getTimeZone("Asia/Kolkata")));
    user.createCalendar("cal for f1", TimeZone.getTimeZone("Europe/Berlin"));
    user.createCalendar("cal for testing", TimeZone.getTimeZone("Asia/Kolkata"));
    Calendar cal = (user.useCalendar("calendar1"));

    // no events
    assertFalse(user.copyEventsInDateRange(startDateTime.toLocalDate(), endDateTime
                    .toLocalDate().plusDays(5), "cal1",
            startDateTime.toLocalDate()));

    // ADD EVENT
    cal.addEvent(event, true);
    cal.addEvent(event2, true);
    cal.addEvent(event3, true);
    cal.addEvent(event4, true);
    cal.addEvent(event5, true);
    cal.addEvent(event6, true);
    cal.addEvent(event7, true);
    cal.addEvent(event8, true);

    // no target events found
    //    assertFalse(user.copyEventsInDateRange()( startDateTime.toLocalDate(), "cal for f1",
    //            startDateTime.toLocalDate()));

    // target == src
    assertTrue(user.copyEventsInDateRange(startDateTime.toLocalDate(), endDateTime
                    .toLocalDate().plusDays(5), "calendar1",
            startDateTime.toLocalDate()));
    // no target cal found
    assertFalse(user.copyEventsInDateRange(startDateTime.toLocalDate(), endDateTime
                    .toLocalDate().plusDays(5), "cal1",
            startDateTime.toLocalDate()));

    assertTrue(user.copyEventsInDateRange(startDateTime.toLocalDate().minusDays(1), endDateTime
                    .toLocalDate().plusDays(5), "cal for f1",
            startDateTime.toLocalDate()));

    assertTrue(user.copyEventsInDateRange(startDateTime.toLocalDate().minusDays(1), endDateTime
                    .toLocalDate().plusDays(5), "cal for testing",
            startDateTime.toLocalDate()));

    List<Event> events1 = (cal.getEventsInDateRange(startDateTime.minusDays(12), endDateTime
            .plusYears(5)));
    for (Event e : events1) {
      System.out.println("Event: " + e.getName());
    }
    System.out.println("cal for f1");
    cal = user.useCalendar("cal for f1");
    List<Event> events = (cal.getEventsInDateRange(startDateTime.minusDays(12), endDateTime
            .plusYears(5)));

    cal = user.useCalendar("cal for testing");
    List<Event> events3 = (cal.getEventsInDateRange(startDateTime.minusDays(12), endDateTime
            .plusYears(5)));
    for (Event e : events3) {
      System.out.println(e.getName() + " " + e.getStartDateTime() + " " + e.getEndDateTime());
    }
    //1,2,3,5
    assertTrue(event.equals(events3.get(0)));
    assertTrue(event2.equals(events3.get(1)));
    assertTrue(event3.equals(events3.get(2)));

    assertEquals(4, events.size());

    assertFalse(user.copySingleEvent("event1", startDateTime, "calendar1",
            startDateTime));
  }
}
