import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;

import controller.service.CalendarService;
import controller.service.CalendarServiceImpl;
import model.calendar.Calendar;
import model.calendar.CalendarImpl;
import model.calendar.Event;
import model.calendar.EventBuilder;
import model.calendar.EventFactory;

import static controller.service.CalendarServiceImpl.parseDaysOfWeek;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * This test file tests the service class responsible to connect controller to calendar model.
 */
public class TestForService {

  Calendar calendar;
  LocalDateTime startDateTime; // 2025-03-04T12:00
  LocalDateTime endDateTime; // 2025-03-04T18:00
  Set<DayOfWeek> repeatDays; // monday, thursday, sunday
  CalendarService service;

  @Before
  public void setUp() throws Exception {
    calendar = new CalendarImpl();
    service = new CalendarServiceImpl(calendar);
    startDateTime = LocalDateTime.of(2025, 3, 4, 12, 0);
    endDateTime = LocalDateTime.of(2025, 3, 4, 18, 0);
    repeatDays = Set.of(DayOfWeek.MONDAY, DayOfWeek.THURSDAY, DayOfWeek.SUNDAY);
  }

  @Test
  public void testforServices() {
    Event simpleEvent5 = EventFactory.createSingleEvent("simple5", startDateTime,
            endDateTime, "", "", false);
    calendar = new CalendarImpl();
    assertTrue(service.createEvent(simpleEvent5, true));
    assertFalse(service.createEvent(simpleEvent5, false));
  }

  @Test
  public void testEditsingle() {
    Event simpleEvent5 = EventFactory.createSingleEvent("simple5", startDateTime,
            endDateTime, "", "", false);
    calendar = new CalendarImpl();
    assertTrue(service.createEvent(simpleEvent5, true));
    assertTrue(service.editSingleInstanceOfEvent("simple5", startDateTime,
            endDateTime, "name", "simple51"));
    assertFalse(service.editSingleInstanceOfEvent("simple5", startDateTime,
            endDateTime, "name", "simple51"));
  }

  @Test
  public void testEditFromDate() {
    Event simpleEvent5 = EventFactory.createSingleEvent("simple5", startDateTime,
            endDateTime, "", "", false);
    calendar = new CalendarImpl();
    service = new CalendarServiceImpl(calendar);

    assertFalse(service.editEventsFromStartDateTime("simple5", startDateTime,
            "name", "simple51"));
    assertTrue(service.createEvent(simpleEvent5, true));
    assertTrue(service.editEventsFromStartDateTime("simple5", startDateTime,
            "name", "simple51"));
  }

  @Test
  public void testEditFromSameName() {
    Event recur1 = new EventBuilder("recur1", startDateTime.plusDays(2))
            .withEndDateTime(endDateTime.plusDays(2))
            .withRepeatDays(repeatDays) // m,r,u
            .withRepeatUntil(endDateTime.plusYears(1))
            .build();
    calendar = new CalendarImpl();
    service = new CalendarServiceImpl(calendar);

    assertFalse(service.editEventsWithSameName("recur1", "name",
            "simple51"));
    assertTrue(service.createEvent(recur1, false));

    //System.out.println(service.editEventsWithSameName("recur1", "name", "simple51"));
  }

  @Test
  public void testUserBusyallday() {
    Event simpleEvent5 = EventFactory.createSingleEvent("simple5", startDateTime,
            endDateTime, "", "", false);
    assertTrue(service.createEvent(simpleEvent5, true));
    assertTrue(service.showUserStatus(startDateTime.plusHours(2)));
  }

  @Test
  public void testUserBusyallday2() {
    Event simpleEvent5 = EventFactory.createSingleEvent("simple5", startDateTime,
            endDateTime, "", "", false);
    assertTrue(service.createEvent(simpleEvent5, true));
    assertFalse(service.showUserStatus(startDateTime.plusDays(2)));
  }

  @Test
  public void testGetEventsOnDate() {
    Event simpleEvent5 = EventFactory.createSingleEvent("simple5", startDateTime,
            endDateTime, "", "", false);
    assertTrue(service.createEvent(simpleEvent5, true));
    assertEquals(0, service.getEventsOnDate(startDateTime.plusDays(2).toLocalDate())
            .size());
    assertEquals(1, service.getEventsOnDate(startDateTime.toLocalDate()).size());
  }

  @Test
  public void testGetEventsOnDateRange() {
    Event simpleEvent5 = EventFactory.createSingleEvent("simple5", startDateTime,
            endDateTime, "", "", false);
    Event simpleEvent6 = EventFactory.createSingleEvent("simple6",
            startDateTime.plusMonths(1), endDateTime.plusMonths(1), "", "",
            false);

    assertTrue(service.createEvent(simpleEvent5, true));
    assertTrue(service.createEvent(simpleEvent6, true));

    assertEquals(0, service.getEventsInDateRange(startDateTime.minusDays(2),
            startDateTime.minusDays(1)).size());
    assertEquals(1, service.getEventsInDateRange(startDateTime,
            endDateTime.plusDays(3)).size());
    assertEquals(2, service.getEventsInDateRange(startDateTime,
            endDateTime.plusMonths(1)).size());
  }

  @Test
  public void testExport() {
    Event simpleEvent5 = EventFactory.createSingleEvent("simple9", startDateTime,
            endDateTime, "", "", false);

    assertTrue(service.createEvent(simpleEvent5, true));
    assertEquals("D:\\MSCS - work\\Sem1\\CalendarAppV2\\simple9.csv",
            service.exportCalendar("simple9.csv"));
  }

  @Test
  public void testBuildEvent() {
    Event e = service.buildEvent("e1", startDateTime, endDateTime,
            false, false, null, null,
            null, "", "", false);
    assertTrue(service.createEvent(e, true));

    Event e2 = service.buildEvent("e2", startDateTime,
            startDateTime.toLocalDate().atTime(LocalTime.MAX),
            true, false, null, null,
            null, "", "", false);
    assertFalse(service.createEvent(e2, true));

    Event e3 = service.buildEvent("e3", startDateTime.plusDays(1),
            endDateTime.plusDays(1),
            false, true, Set.of(DayOfWeek.MONDAY), 1,
            null, "", "", false);
    assertTrue(service.createEvent(e3, true));

    Event e4 = service.buildEvent("e4", startDateTime.plusMonths(1),
            endDateTime.plusMonths(1),
            false, true, Set.of(DayOfWeek.MONDAY), null,
            endDateTime.plusYears(1), "", "", false);
    assertTrue(service.createEvent(e4, true));
  }

  @Test
  public void testParseDays() {
    String days = "MTRWSUF";
    service = new CalendarServiceImpl(calendar);
    assertEquals(7, parseDaysOfWeek(days).size());
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseDays2() {
    String invalid = "XC";
    assertEquals(0, parseDaysOfWeek(invalid).size());
  }

  @Test
  public void testEditFail() {
    service = new CalendarServiceImpl(calendar);
    Event event = EventFactory.createSingleEvent("event1", startDateTime,
            endDateTime.plusHours(1), "", "", false);
    service.createEvent(event, true);
    assertTrue(service.editEventsWithSameName("event1", "name", "value"));
  }

  @Test
  public void testExport3() throws IOException {
    service = new CalendarServiceImpl(calendar);
    Event event = EventFactory.createSingleEvent("event1", startDateTime,
            endDateTime.plusHours(1), "", "", false);
    service.createEvent(event, true);
    String filename = service.exportCalendar("testfile.csv");
    assertNotNull(filename);
    File csvFile = new File(filename);
    assertTrue(csvFile.exists());
    List<String> lines = Files.readAllLines(csvFile.toPath());
    assertEquals(2, lines.size()); // Header + 1 events

    // Verify header
    assertEquals("Subject,Start Date,Start Time,End Date,End Time,All Day Event,"
                    + "Description,Location,Private",
            lines.get(0));

    // Verify events
    verifyEventInCSV(lines.get(1), event, false);
  }

  private void verifyEventInCSV(String csvLine, Event event, boolean isAllDay) {
    DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");

    String[] parts = csvLine.split(",", -1); // -1 to keep empty fields

    assertEquals(9, parts.length);
    assertEquals(event.getName(), parts[0]);
    assertEquals(event.getStartDateTime().format(dateFormatter), parts[1]);

    if (isAllDay) {
      assertEquals("", parts[2]); // Start time should be empty for all-day events
    } else {
      assertEquals(event.getStartDateTime().format(timeFormatter), parts[2]);
    }

    if (event.getEndDateTime() != null) {
      assertEquals("03/04/2025", parts[3]);

      if (!isAllDay) {
        assertEquals("07:00 PM", parts[4]);
      } else {
        assertEquals("", parts[4]); // End time should be empty for all-day events
      }
    } else {
      assertEquals(event.getStartDateTime().format(dateFormatter), parts[3]);
      assertEquals("", parts[4]); // No end time for null endDateTime
    }

    assertEquals("False", parts[5]);
    assertEquals("", parts[6]);

  }

}
