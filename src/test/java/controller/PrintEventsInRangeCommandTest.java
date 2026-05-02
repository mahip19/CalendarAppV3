package controller;

import model.Calendar;
import model.CalendarManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.ZoneId;

import static org.junit.Assert.fail;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertEquals;

/**
 * This class contains unit tests for the PrintEventsInRangeCommand class.
 */
public class PrintEventsInRangeCommandTest {
  private CalendarManager cm;
  private PrintEventsInRangeCommand command;
  private ByteArrayOutputStream outContent;
  private PrintStream originalOut;

  @Before
  public void setUp() throws Exception {
    cm = new CalendarManager();
    cm.createCalendar("WorkCal", ZoneId.of("Asia/Kolkata"));
    cm.setCurrentCalendar("WorkCal");
    new CreateEventCommand(cm).execute("create event Meeting from 2025-03-24T09:00 "
            + "to 2025-03-24T10:00", cm, "interactive");
    command = new PrintEventsInRangeCommand(cm);
    outContent = new ByteArrayOutputStream();
    originalOut = System.out;
    System.setOut(new PrintStream(outContent));
  }

  @After
  public void tearDown() {
    System.setOut(originalOut);
  }

  @Test
  public void testExecuteValid() throws Exception {
    command.execute("print events from 2025-03-24T08:00 to 2025-03-24T11:00",
            cm, "interactive");
    String output = outContent.toString();
    assertTrue(output.contains("Events between"));
    assertTrue(output.contains("Meeting from 2025-03-24T09:00[Asia/Kolkata]"));
  }

  @Test
  public void testExecuteNoEvents() throws Exception {
    command.execute("print events from 2025-03-25T08:00 to 2025-03-25T11:00",
            cm, "interactive");
    String output = outContent.toString();
    assertTrue(output.contains("No events between"));
  }

  @Test
  public void testExecuteInvalidTimeRange() {
    try {
      command.execute("print events from 2025-03-24T11:00 to 2025-03-24T08:00",
              cm, "interactive");
      fail("Expected exception for invalid time range");
    } catch (Exception e) {
      assertEquals("End time '2025-03-24T08:00' before start '2025-03-24T11:00'",
              e.getMessage());
    }
  }

  @Test
  public void testShowDashboard() throws Exception {
    ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    PrintStream originalOut = System.out;
    System.setOut(new PrintStream(outContent));
    CreateEventCommand command = new CreateEventCommand(cm);

    ShowDashboardCommand showDashboard = new ShowDashboardCommand(cm);
    try {
      command.execute("create event recur2 from 2025-03-01T18:00 to "
              + "2025-03-01T18:00 repeats MTWRFSU for 4 times", cm, "interactive");
      Calendar cal = cm.getCurrentCalendar();
      assertEquals(5, cal.getEventScheduler().retrieveAllEvents().size());
      String output = outContent.toString().trim();
      assertEquals("Recurring event created: 4 instances", output);

      EditMultipleEventsCommand editEvents = new EditMultipleEventsCommand(cm);
      editEvents.execute("edit events location recur2 online", cm, "interactive");



      showDashboard.execute("show calendar dashboard from 2025-03-01 to 2025-04-01", cm,
              "interactive");
      output = outContent.toString().trim();
      assertEquals("Recurring event created: 4 instances\n" +
              "4 event(s) property \"location\" updated with \"online\"\n" +
              "Dashboard summary\n" +
              "------------------------\n" +
              "Total number of events: 5\n" +
              "\n" +
              "Total number of events by weekdays:\n" +
              "  MONDAY: 2\n" +
              "  TUESDAY: 1\n" +
              "  SATURDAY: 1\n" +
              "  SUNDAY: 1\n" +
              "\n" +
              "Total number of events by name:\n" +
              "  recur2: 4\n" +
              "  Meeting: 1\n" +
              "\n" +
              "Average number of events per day: 0.16\n" +
              "\n" +
              "Busiest day: 2025-03-01 with 1 events.\n" +
              "Least busy day: 2025-03-01 with 1 events.\n" +
              "\n" +
              "Percentage of events that were online and not online:\n" +
              "  Online: 80.00%\n" +
              "  Not online: 20.00%", output.trim().replace("\r\n", "\n"));
    } finally {
      System.setOut(originalOut);
    }
  }

  @Test
  public void testShowDashboardNoOnline() throws Exception {
    ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    PrintStream originalOut = System.out;
    System.setOut(new PrintStream(outContent));
    CreateEventCommand command = new CreateEventCommand(cm);

    ShowDashboardCommand showDashboard = new ShowDashboardCommand(cm);
    try {
      command.execute("create event Weekly from 2025-03-24T14:00 to "
              + "2025-03-24T15:00 repeats MTWRFSU for 13 times", cm, "interactive");
      Calendar cal = cm.getCurrentCalendar();
      assertEquals(14, cal.getEventScheduler().retrieveAllEvents().size());
      String output = outContent.toString().trim();
      assertEquals("Recurring event created: 13 instances", output);

      showDashboard.execute("show calendar dashboard from 2025-03-01 to 2025-04-01", cm,
              "interactive");
      output = outContent.toString().trim();
      assertEquals("Recurring event created: 13 instances\n" +
              "Dashboard summary\n" +
              "------------------------\n" +
              "Total number of events: 10\n" +
              "\n" +
              "Total number of events by weekdays:\n" +
              "  MONDAY: 3\n" +
              "  TUESDAY: 2\n" +
              "  WEDNESDAY: 1\n" +
              "  THURSDAY: 1\n" +
              "  FRIDAY: 1\n" +
              "  SATURDAY: 1\n" +
              "  SUNDAY: 1\n" +
              "\n" +
              "Total number of events by name:\n" +
              "  Meeting: 1\n" +
              "  Weekly: 9\n" +
              "\n" +
              "Average number of events per day: 0.31\n" +
              "\n" +
              "Busiest day: 2025-03-24 with 2 events.\n" +
              "Least busy day: 2025-03-25 with 1 events.\n" +
              "\n" +
              "Percentage of events that were online and not online:\n" +
              "  Online: 0.00%\n" +
              "  Not online: 100.00%", output.trim().replace("\r\n", "\n"));
    } finally {
      System.setOut(originalOut);
    }
  }

  @Test
  public void testShowDashboardNoEvents() throws Exception {
    ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    PrintStream originalOut = System.out;
    System.setOut(new PrintStream(outContent));
    CreateEventCommand command = new CreateEventCommand(cm);

    ShowDashboardCommand showDashboard = new ShowDashboardCommand(cm);
    try {
      command.execute("create event recur2 from 2025-03-01T18:00 to "
              + "2025-03-01T18:00 repeats MTWRFSU for 4 times", cm, "interactive");
      Calendar cal = cm.getCurrentCalendar();
      assertEquals(5, cal.getEventScheduler().retrieveAllEvents().size());
      String output = outContent.toString().trim();
      assertEquals("Recurring event created: 4 instances", output);

      EditMultipleEventsCommand editEvents = new EditMultipleEventsCommand(cm);
      editEvents.execute("edit events location recur2 online", cm, "interactive");



      showDashboard.execute("show calendar dashboard from 2026-03-01 to 2026-04-01", cm,
              "interactive");
      output = outContent.toString().trim();
      assertEquals("Recurring event created: 4 instances\n" +
              "4 event(s) property \"location\" updated with \"online\"\n" +
              "No events between 2026-03-01 and 2026-04-01", output.trim().replace("\r\n", "\n"));
    } finally {
      System.setOut(originalOut);
    }
  }

  @Test
  public void testShowDashboardSingleEvent() throws Exception {
    ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    PrintStream originalOut = System.out;
    System.setOut(new PrintStream(outContent));
    CreateEventCommand command = new CreateEventCommand(cm);

    ShowDashboardCommand showDashboard = new ShowDashboardCommand(cm);
    try {
      command.execute("create event single from 2025-03-01T18:00 to "
              + "2025-03-01T18:00", cm, "interactive");
      Calendar cal = cm.getCurrentCalendar();
      assertEquals(2, cal.getEventScheduler().retrieveAllEvents().size());
      String output = outContent.toString().trim();
      //assertEquals("Recurring event created: 4 instances", output);

      EditMultipleEventsCommand editEvents = new EditMultipleEventsCommand(cm);
      editEvents.execute("edit events location single online", cm, "interactive");



      showDashboard.execute("show calendar dashboard from 2025-03-01 to 2025-03-02", cm,
              "interactive");
      output = outContent.toString().trim();
      assertEquals("Event created: single from 2025-03-01T18:00[Asia/Kolkata] " +
              "to 2025-03-01T18:00[Asia/Kolkata], Public\n" +
              "1 event(s) property \"location\" updated with \"online\"\n" +
              "Dashboard summary\n" +
              "------------------------\n" +
              "Total number of events: 1\n" +
              "\n" +
              "Total number of events by weekdays:\n" +
              "  SATURDAY: 1\n" +
              "\n" +
              "Total number of events by name:\n" +
              "  single: 1\n" +
              "\n" +
              "Average number of events per day: 0.50\n" +
              "\n" +
              "Busiest day: 2025-03-01 with 1 events.\n" +
              "Least busy day: 2025-03-01 with 1 events.\n" +
              "\n" +
              "Percentage of events that were online and not online:\n" +
              "  Online: 100.00%\n" +
              "  Not online: 0.00%", output.trim().replace("\r\n", "\n"));
    } finally {
      System.setOut(originalOut);
    }
  }
}