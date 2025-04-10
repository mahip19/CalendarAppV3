import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDateTime;
import java.util.TimeZone;

import controller.commands.CommandHandler;
import controller.commands.CopyEventsCalendarHandler;
import controller.commands.CreateCalendarHandler;
import controller.commands.CreateEventHandler;
import controller.commands.EditCalendarHandler;
import controller.commands.EditEventHandler;
import controller.commands.ExportCalendarHandler;
import controller.commands.UseCalendarHandler;
import controller.commands.UserStatusHandler;
import controller.service.CalendarService;
import controller.service.CalendarServiceImpl;
import controller.service.UserService;
import controller.service.UserServiceImpl;
import model.calendar.Calendar;
import model.calendar.Event;
import model.calendar.EventFactory;
import model.user.User;
import model.user.UserImpl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * This test file tests the command handler class which delegates the control to different
 * command handlers.
 */
public class TestForCommandHandler {
  private final PrintStream originalOut = System.out;
  private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
  private String[] command;
  private CalendarService calendarService;
  private UserService userService;
  private Calendar calendar;
  private User user;

  @Before
  public void setUp() {
    System.setOut(new PrintStream(outContent));
  }

  @After
  public void restoreStreams() {
    System.setOut(originalOut);
  }

  private void initializeUserAndCalendar(String calendarName) {
    user = new UserImpl();
    userService = new UserServiceImpl(user);
    user.createCalendar(calendarName, TimeZone.getTimeZone("Asia/Kolkata"));
    calendar = user.useCalendar(calendarName);
    calendarService = new CalendarServiceImpl(calendar);
  }

  @Test
  public void testUserStatusCommand_ValidInput() {
    command = new String[]{"show", "status", "on", "2024-02-02T10:00"};
    initializeUserAndCalendar("cal");
    CommandHandler handler = new UserStatusHandler(command);
    handler.execute(calendarService, userService);
    assertEquals("Available", outContent.toString().trim());
  }

  @Test
  public void testUserStatusCommand_InvalidDateFormat() {
    command = new String[]{"show", "status", "on", "2024-02-02T1000:00"};
    initializeUserAndCalendar("cal");
    CommandHandler handler = new UserStatusHandler(command);
    handler.execute(calendarService, userService);
    assertEquals("Invalid date/time format! Please enter a valid format.",
            outContent.toString().trim());
  }

  @Test
  public void testUseCalendarHandler() {
    command = new String[]{"use", "calendar", "--name", "cal"};
    initializeUserAndCalendar("cal1");
    CommandHandler handler = new UseCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertNull(((UseCalendarHandler) handler).getCalendar(userService));
    assertEquals("", outContent.toString().trim());

    command = new String[]{"use", "calendar", "--name", "cal1"};
    initializeUserAndCalendar("cal1");
    handler = new UseCalendarHandler(command);
    assertNotNull(((UseCalendarHandler) handler).getCalendar(userService));

    command = new String[]{"use", "calendar", "cal1"};
    initializeUserAndCalendar("cal1");
    handler = new UseCalendarHandler(command);
    assertNull(((UseCalendarHandler) handler).getCalendar(userService));
    assertEquals("--name required", outContent.toString().trim());
  }

  @Test
  public void testExportCalHandler_ValidInput() {
    command = new String[]{"export", "cal", "filename.csv"};
    initializeUserAndCalendar("cal");
    CommandHandler handler = new ExportCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Calendar exported to: D:\\MSCS - work\\Sem1\\CalendarAppV3\\filename.csv",
            outContent.toString().trim());
  }

  @Test
  public void testExportCalHandler_InValidInput() {
    command = new String[]{"export", "filename.csv"};
    initializeUserAndCalendar("cal");
    CommandHandler handler = new ExportCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals("Invalid command. Index 2 out of bounds for length 2",
            outContent.toString().trim());
  }

  @Test
  public void testEditEventHandler1() {
    command = new String[]{
        "edit", "event", "name", "e1", "from", "2024-02-02T10:00", "to",
        "2024-02-02T11:00", "with", "newname"
    };
    initializeUserAndCalendar("cal");
    CommandHandler handler = new EditEventHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Editing from: 2024-02-02T10:00 to: 2024-02-02T11:00, new Value: newname\n"
                    + "Extracted new Value with from-to-with structure: newname\n"
                    + "Editing a single event.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testEditEventHandler2() {
    command = new String[]{
        "edit", "events", "name", "e1", "from", "2024-02-02T10:00",
        "with", "newname"
    };
    initializeUserAndCalendar("cal");
    CommandHandler handler = new EditEventHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Editing from: 2024-02-02T10:00, new Value: newname\n"
                    + "Extracted newValue with from-with structure: newname\n"
                    + "Editing all events with or after start date.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testEditEventHandler3() {
    command = new String[]{
        "edit", "events", "name", "e1", "newname", "is this"
    };
    initializeUserAndCalendar("cal");
    CommandHandler handler = new EditEventHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Editing all events with new Value: newname\n"
                    + "Extracted new Value for all events: newname is this\n"
                    + "Editing all events with same name.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testEditEventHandler4() {
    command = new String[]{"edit", "events", "name", "e1"};
    initializeUserAndCalendar("cal");
    CommandHandler handler = new EditEventHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Invalid command. Index 4 out of bounds for length 4",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testEditEventHandler5() {
    command = new String[]{"edit", "events", "name", "e1", "from", "as", "with", "to"};
    initializeUserAndCalendar("cal");
    CommandHandler handler = new EditEventHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Invalid command. Text 'as' could not be parsed at index 0",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testEditCalHandler() {
    command = new String[]{"edit", "calendar", "name", "e1", "from", "as", "with", "to"};
    initializeUserAndCalendar("cal");
    CommandHandler handler = new EditCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "invalid command. --name required",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testEditCalHandler2() {
    command = new String[]{"edit", "calendar", "--name", "e1", "from", "as", "with", "to"};
    initializeUserAndCalendar("cal");
    CommandHandler handler = new EditCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "invalid command. --property required",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testEditCalHandler3() {
    command = new String[]{"edit", "calendar", "--name", "cal", "--timezone", ""};
    initializeUserAndCalendar("cal");
    CommandHandler handler = new EditCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "invalid command. --property required",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testEditCalHandler4() {
    command = new String[]{"edit", "calendar", "--name", "cal", "--property", "Asia/Kolkata"};
    initializeUserAndCalendar("cal");
    CommandHandler handler = new EditCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Invalid command. Index 6 out of bounds for length 6",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testEditCalHandler6() {
    command = new String[]{
        "edit", "calendar", "--name", "cal", "--property",
        "timezone", "Asia/Kolkata"
    };
    initializeUserAndCalendar("cal");
    CommandHandler handler = new EditCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "calendar edited successfully",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testEditCalHandler7() {
    command = new String[]{
        "edit", "calendar", "--name", "", "--property", "timezone", "Asia/Kolkata"
    };
    initializeUserAndCalendar("cal");
    CommandHandler handler = new EditCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "calendar edit failed",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testEditCalHandler5() {
    command = new String[]{"edit", "calendar"};
    initializeUserAndCalendar("cal");
    CommandHandler handler = new EditCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "invalid command",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCreateCalendarHandler() {
    command = new String[]{"create", "calendar"};
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CreateCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Invalid command. Index 2 out of bounds for length 2",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCreateCalendarHandler2() {
    command = new String[]{"create", "calendar", "name", "c1", "timezone", ""};
    //initializeUserAndCalendar("cal");
    CommandHandler handler = new CreateCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "invalid command. --name required",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCreateCalendarHandler3() {
    command = new String[]{"create", "calendar", "--name", "c1", "timezone", ""};
    //initializeUserAndCalendar("cal");
    CommandHandler handler = new CreateCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "invalid command. --timezone required",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCreateCalendarHandler4() {
    command = new String[]{"create", "calendar", "--name", "c1", "--timezone", ""};
    //initializeUserAndCalendar("cal");
    CommandHandler handler = new CreateCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "invalid timezone format. area/location is required",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCreateCalendarHandler5() {
    initializeUserAndCalendar("cal");
    command = new String[]{"create", "calendar", "--name", "cal", "--timezone", "Asia/Kolkata"};
    CommandHandler handler = new CreateCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Creating Calendar cal with timezone Asia/Kolkata\n"
                    + "Calendar creation failed.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCreateCalendarHandler6() {
    command = new String[]{"create", "calendar", "--name", "c1", "--timezone", "Asia/Kolkata"};
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CreateCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Creating Calendar c1 with timezone Asia/Kolkata\n"
                    + "Calendar created.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCopyEventHandler() {
    command = new String[]{"copy", "calendar", "--name", "c1", "--timezone", ""};
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CopyEventsCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Invalid copy command",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCopyEventHandler2() {
    command = new String[]{"copy", "calendar"};
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CopyEventsCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Invalid command. Index 2 out of bounds for length 2",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCopyEventHandler3() {
    command = new String[]{"copy", "events", "--name", "c1", "--timezone", "Asia/Kolkata"};
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CopyEventsCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Invalid copy command",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCopyEventHandler4() {
    command = new String[]{"copy", "event", "from", "c1", "--timezone", "Asia/Kolkata"};
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CopyEventsCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "invalid command. \"on\"  is missing.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCopyEventHandler5() {
    command = new String[]{"copy", "event", "e1", "on", "2302", "--timezone", "Asia/Kolkata"};
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CopyEventsCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Invalid command. Text '2302' could not be parsed at index 4",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCopyEventHandler6() {
    command = new String[]{
        "copy", "event", "e1", "on", "2023-01-01T11:00", "--timezone",
        "Asia/Kolkata"
    };
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CopyEventsCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "invalid command. \"--target\"  is missing.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCopyEventHandler7() {
    command = new String[]{
        "copy", "event", "e1", "on", "2023-01-01T11:00", "--target",
        "target", "2024-01-01T11:00"
    };
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CopyEventsCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "invalid command. \"to\"  is missing.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCopyEventHandler8() {
    command = new String[]{
        "copy", "event", "e1", "on", "2023-01-01T11:00", "--target",
        "target", "to", "2024-01-01T11:00"
    };
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CopyEventsCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Event could not be copied.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCopyEventHandler9() {
    command = new String[]{
        "copy", "event", "e1", "on", "2023-01-01T11:00", "--target",
        "cal1", "to", "2024-01-01T11:00"
    };
    user = new UserImpl();
    userService = new UserServiceImpl(user);
    user.createCalendar("cal1", TimeZone.getTimeZone("Asia/Kolkata"));
    calendar = user.useCalendar("cal1");
    calendarService = new CalendarServiceImpl(calendar);
    Event e = EventFactory.createSingleEvent("e1", LocalDateTime.of(2023, 1,
            1, 11, 0), LocalDateTime.of(2023, 1,
            1, 11, 0), "", "", false);
    assertTrue(calendar.addEvent(e, true));
    CommandHandler handler = new CopyEventsCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Event copied successfully.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCopyEventHandler10() {
    command = new String[]{
        "copy", "events", "e1", "on", "2023-01-01T11:00", "--target",
        "cal1", "to", "2024-01-01T11:00"
    };
    user = new UserImpl();
    userService = new UserServiceImpl(user);
    user.createCalendar("cal1", TimeZone.getTimeZone("Asia/Kolkata"));
    calendar = user.useCalendar("cal1");
    calendarService = new CalendarServiceImpl(calendar);
    Event e = EventFactory.createSingleEvent("e1", LocalDateTime.of(2023, 1,
            1, 11, 0), LocalDateTime.of(2023, 1,
            1, 11, 0), "", "", false);
    assertTrue(calendar.addEvent(e, true));
    CommandHandler handler = new CopyEventsCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Invalid copy command",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCopyEventHandler11() {
    command = new String[]{
        "copy", "events", "noton", "2023-01-01T11:00", "--target",
        "cal1", "to", "2024-01-01T11:00"
    };
    user = new UserImpl();
    userService = new UserServiceImpl(user);
    user.createCalendar("cal1", TimeZone.getTimeZone("Asia/Kolkata"));
    calendar = user.useCalendar("cal1");
    calendarService = new CalendarServiceImpl(calendar);
    Event e = EventFactory.createSingleEvent("e1", LocalDateTime.of(2023, 1,
            1, 11, 0), LocalDateTime.of(2023, 1,
            1, 11, 0), "", "", false);
    assertTrue(calendar.addEvent(e, true));
    CommandHandler handler = new CopyEventsCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Invalid copy command",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCopyEventHandler12() {
    command = new String[]{
        "copy", "events", "on", "2023-01-01T1:00", "--target",
        "cal1", "to", "2024-01-01T11:00"
    };
    user = new UserImpl();
    userService = new UserServiceImpl(user);
    user.createCalendar("cal1", TimeZone.getTimeZone("Asia/Kolkata"));
    calendar = user.useCalendar("cal1");
    calendarService = new CalendarServiceImpl(calendar);
    Event e = EventFactory.createSingleEvent("e1", LocalDateTime.of(2023, 1,
            1, 11, 0), LocalDateTime.of(2023, 1,
            1, 11, 0), "", "", false);
    assertTrue(calendar.addEvent(e, true));
    CommandHandler handler = new CopyEventsCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Invalid command. Text '2023-01-01T1:00' could not be parsed, "
                    + "unparsed text found at index 10",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCopyEventHandler13() {
    command = new String[]{
        "copy", "events", "on", "2023-01-01", "target",
        "cal1", "to", "2024-01-01"
    };
    user = new UserImpl();
    userService = new UserServiceImpl(user);
    user.createCalendar("cal1", TimeZone.getTimeZone("Asia/Kolkata"));
    calendar = user.useCalendar("cal1");
    calendarService = new CalendarServiceImpl(calendar);
    Event e = EventFactory.createSingleEvent("e1", LocalDateTime.of(2023, 1,
            1, 11, 0), LocalDateTime.of(2023, 1,
            1, 11, 0), "", "", false);
    assertTrue(calendar.addEvent(e, true));
    CommandHandler handler = new CopyEventsCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "invalid command. \"--target\"  is missing.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCopyEventHandler14() {
    command = new String[]{
        "copy", "events", "on", "2023-01-01", "--target",
        "cal1", "notto", "2024-01-01"
    };
    user = new UserImpl();
    userService = new UserServiceImpl(user);
    user.createCalendar("cal1", TimeZone.getTimeZone("Asia/Kolkata"));
    calendar = user.useCalendar("cal1");
    calendarService = new CalendarServiceImpl(calendar);
    Event e = EventFactory.createSingleEvent("e1", LocalDateTime.of(2023, 1,
            1, 11, 0), LocalDateTime.of(2023, 1,
            1, 11, 0), "", "", false);
    assertTrue(calendar.addEvent(e, true));
    CommandHandler handler = new CopyEventsCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "invalid command. \"to\"  is missing.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCopyEventHandler15() {
    command = new String[]{
        "copy", "events", "on", "2023-01-01", "--target",
        "cal1", "to", "2024-01-01T1:00"
    };
    user = new UserImpl();
    userService = new UserServiceImpl(user);
    user.createCalendar("cal1", TimeZone.getTimeZone("Asia/Kolkata"));
    calendar = user.useCalendar("cal1");
    calendarService = new CalendarServiceImpl(calendar);
    Event e = EventFactory.createSingleEvent("e1", LocalDateTime.of(2023, 1,
            1, 11, 0), LocalDateTime.of(2023, 1,
            1, 11, 0), "", "", false);
    assertTrue(calendar.addEvent(e, true));
    CommandHandler handler = new CopyEventsCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Invalid command. Text '2024-01-01T1:00' could not be parsed, "
                    + "unparsed text found at index 10",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCopyEventHandler16() {
    command = new String[]{
        "copy", "events", "on", "2023-01-01", "--target",
        "cal1", "to", "2024-01-01"
    };
    user = new UserImpl();
    userService = new UserServiceImpl(user);
    user.createCalendar("cal1", TimeZone.getTimeZone("Asia/Kolkata"));
    calendar = user.useCalendar("cal1");
    calendarService = new CalendarServiceImpl(calendar);
    Event e = EventFactory.createSingleEvent("e1", LocalDateTime.of(2023, 1,
            1, 11, 0), LocalDateTime.of(2023, 1,
            1, 11, 0), "", "", false);
    assertTrue(calendar.addEvent(e, true));
    CommandHandler handler = new CopyEventsCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Events copied successfully.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCopyEventHandler17() {
    command = new String[]{
        "copy", "events", "on", "2023-01-01", "--target",
        "cal1", "to", "2024-01-01"
    };
    user = new UserImpl();
    userService = new UserServiceImpl(user);
    user.createCalendar("cal1", TimeZone.getTimeZone("Asia/Kolkata"));
    calendar = user.useCalendar("cal1");
    calendarService = new CalendarServiceImpl(calendar);
    Event e = EventFactory.createSingleEvent("e1", LocalDateTime.of(2023, 1,
            1, 11, 0), LocalDateTime.of(2023, 1,
            1, 11, 0), "", "", false);
    //assertTrue(calendar.addEvent(e, true));
    CommandHandler handler = new CopyEventsCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Events could not be copied.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCopyEventHandler18() {
    command = new String[]{
        "copy", "events", "between", "2023-01-01", "--target",
        "cal1", "to", "2024-01-01"
    };
    user = new UserImpl();
    userService = new UserServiceImpl(user);
    user.createCalendar("cal1", TimeZone.getTimeZone("Asia/Kolkata"));
    calendar = user.useCalendar("cal1");
    calendarService = new CalendarServiceImpl(calendar);
    Event e = EventFactory.createSingleEvent("e1", LocalDateTime.of(2023, 1,
            1, 11, 0), LocalDateTime.of(2023, 1,
            1, 11, 0), "", "", false);
    //assertTrue(calendar.addEvent(e, true));
    CommandHandler handler = new CopyEventsCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "invalid command. \"and\"  is missing.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCopyEventHandler19() {
    command = new String[]{
        "copy", "events", "between", "2023-01-01", "and",
        "2023-04-01", "to", "2024-01-01"
    };
    user = new UserImpl();
    userService = new UserServiceImpl(user);
    user.createCalendar("cal1", TimeZone.getTimeZone("Asia/Kolkata"));
    calendar = user.useCalendar("cal1");
    calendarService = new CalendarServiceImpl(calendar);
    Event e = EventFactory.createSingleEvent("e1", LocalDateTime.of(2023, 1,
            1, 11, 0), LocalDateTime.of(2023, 1,
            1, 11, 0), "", "", false);
    //assertTrue(calendar.addEvent(e, true));
    CommandHandler handler = new CopyEventsCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "invalid command. \"--target\"  is missing.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCopyEventHandler20() {
    command = new String[]{
        "copy", "events", "between", "2023-01-01", "and",
        "2023-04-01", "--target", "cal1", "notto"
    };
    user = new UserImpl();
    userService = new UserServiceImpl(user);
    user.createCalendar("cal1", TimeZone.getTimeZone("Asia/Kolkata"));
    calendar = user.useCalendar("cal1");
    calendarService = new CalendarServiceImpl(calendar);
    Event e = EventFactory.createSingleEvent("e1", LocalDateTime.of(2023, 1,
            1, 11, 0), LocalDateTime.of(2023, 1,
            1, 11, 0), "", "", false);
    //assertTrue(calendar.addEvent(e, true));
    CommandHandler handler = new CopyEventsCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "invalid command. \"to\"  is missing.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCopyEventHandler21() {
    command = new String[]{
        "copy", "events", "between", "2023-01-01", "and",
        "2023-04-01", "--target", "cal1", "to", "2024-01-01"
    };
    user = new UserImpl();
    userService = new UserServiceImpl(user);
    user.createCalendar("cal1", TimeZone.getTimeZone("Asia/Kolkata"));
    calendar = user.useCalendar("cal1");
    calendarService = new CalendarServiceImpl(calendar);
    Event e = EventFactory.createSingleEvent("e1", LocalDateTime.of(2023, 1,
            1, 11, 0), LocalDateTime.of(2023, 1,
            1, 11, 0), "", "", false);
    //assertTrue(calendar.addEvent(e, true));
    CommandHandler handler = new CopyEventsCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Events could not be copied.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCopyEventHandler22() {
    command = new String[]{
        "copy", "events", "between", "2023-01-01", "and",
        "2023-04-01", "--target", "cal1", "to", "2024-01-01"
    };
    user = new UserImpl();
    userService = new UserServiceImpl(user);
    user.createCalendar("cal1", TimeZone.getTimeZone("Asia/Kolkata"));
    calendar = user.useCalendar("cal1");
    calendarService = new CalendarServiceImpl(calendar);
    Event e = EventFactory.createSingleEvent("e1", LocalDateTime.of(2023, 1,
            1, 11, 0), LocalDateTime.of(2023, 1,
            1, 11, 0), "", "", false);
    assertTrue(calendar.addEvent(e, true));
    CommandHandler handler = new CopyEventsCalendarHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Events copied successfully.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCreateEventHandler() {
    command = new String[]{"create", "event", "e1", "on", "2302", "--timezone", "Asia/Kolkata"};
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CreateEventHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Invalid command. Text '2302' could not be parsed at index 4",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCreateEventHandler2() {
    command = new String[]{"create", "event", "e1", "to", "2302", "--timezone", "Asia/Kolkata"};
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CreateEventHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Invalid date/time format! Please enter a valid format.\n"
                    + "Invalid date/time format! Please enter a valid format.\n"
                    + "inspect your command.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCreateEventHandler3() {
    command = new String[]{
        "create", "event", "e1", "from", "2024-02-02", "--timezone",
        "Asia/Kolkata"
    };
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CreateEventHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Invalid date/time format! Please enter a valid format.\n"
                    + "inspect your command.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCreateEventHandler4() {
    command = new String[]{
        "create", "event", "e1", "from", "2024-02-02T12:00", "--timezone",
        "Asia/Kolkata"
    };
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CreateEventHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Invalid date/time format! Please enter a valid format.\n"
                    + "inspect your command.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCreateEventHandler5() {
    command = new String[]{"create", "event", "e1", "from", "2024-02-02", "to", "Asia/Kolkata"};
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CreateEventHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Invalid date/time format! Please enter a valid format.\n"
                    + "inspect your command.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCreateEventHandler6() {
    command = new String[]{
        "create", "event", "e1", "from", "2024-02-02T12:00", "to",
        "2024-02-02T13:00"
    };
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CreateEventHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Event created: e1",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCreateEventHandler7() {
    command = new String[]{
        "create", "event", "e1", "from", "2024-02-02T12:00", "to",
        "2024-02-02T13:00", "repeats", "MRT", "for", "4", "times"
    };
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CreateEventHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Event created: e1",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCreateEventHandler8() {
    command = new String[]{
        "create", "event", "e1", "from", "2024-02-02T12:00", "to",
        "2024-02-02T13:00", "repeats", "MRT", "until", "2024-04-02T13:00"
    };
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CreateEventHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Event created: e1",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCreateEventHandler9() {
    command = new String[]{
        "create", "event", "e1", "from", "2024-02-02T12:00", "to",
        "2024-02-02T13:00", "repeats", "MRT", "notfororuntil", "2024-04-02T13:00"
    };
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CreateEventHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Event created: e1",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCreateEventHandler10() {
    command = new String[]{
        "create", "event", "e1", "from", "2024-02-02T12:00", "to",
        "2024-02-02T11:00", "repeats", "MRT", "notfororuntil", "2024-04-02T13:00"
    };
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CreateEventHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "e1 cannot be created.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCreateEventHandler11() {
    command = new String[]{
        "create", "create", "event", "e1", "on", "2024-02-02T12:00", "to",
        "2024-02-02T11:00", "repeats", "MRT", "notfororuntil", "2024-04-02T13:00"
    };
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CreateEventHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Invalid date/time format! Please enter a valid format.\n"
                    + "Invalid date/time format! Please enter a valid format.\n"
                    + "inspect your command.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCreateEventHandler12() {
    command = new String[]{
        "create", "event", "--autoDecline", "e1", "on", "2302", "--timezone",
        "Asia/Kolkata"
    };
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CreateEventHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Invalid command. Text '2302' could not be parsed at index 4",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCreateEventHandler13() {
    command = new String[]{
        "create", "event", "--autoDecline", "e1", "to", "2302", "--timezone",
        "Asia/Kolkata"
    };
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CreateEventHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Invalid date/time format! Please enter a valid format.\n"
                    + "Invalid date/time format! Please enter a valid format.\n"
                    + "inspect your command.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCreateEventHandler14() {
    command = new String[]{
        "create", "event", "--autoDecline", "e1", "from", "2024-02-02",
        "--timezone", "Asia/Kolkata"
    };
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CreateEventHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Invalid date/time format! Please enter a valid format.\n"
                    + "inspect your command.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCreateEventHandler15() {
    command = new String[]{
        "create", "event", "--autoDecline", "e1", "from", "2024-02-02T12:00",
        "--timezone", "Asia/Kolkata"
    };
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CreateEventHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Invalid date/time format! Please enter a valid format.\n"
                    + "inspect your command.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCreateEventHandler16() {
    command = new String[]{
        "create", "event", "--autoDecline", "e1", "from", "2024-02-02", "to",
        "Asia/Kolkata"
    };
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CreateEventHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Invalid date/time format! Please enter a valid format.\n"
                    + "inspect your command.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCreateEventHandler17() {
    command = new String[]{
        "create", "event", "--autoDecline", "e1", "from", "2024-02-02T12:00",
        "to",
        "2024-02-02T13:00"
    };
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CreateEventHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Event created: e1",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCreateEventHandler18() {
    command = new String[]{
        "create", "event", "--autoDecline", "e1", "from", "2024-02-02T12:00",
        "to",
        "2024-02-02T13:00", "repeats", "MRT", "for", "4", "times"
    };
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CreateEventHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Event created: e1",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCreateEventHandler19() {
    command = new String[]{
        "create", "event", "--autoDecline", "e1", "from", "2024-02-02T12:00",
        "to",
        "2024-02-02T13:00", "repeats", "MRT", "until", "2024-04-02T13:00"
    };
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CreateEventHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Event created: e1",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCreateEventHandler20() {
    command = new String[]{
        "create", "event", "--autoDecline", "e1", "from", "2024-02-02T12:00",
        "to",
        "2024-02-02T13:00", "repeats", "MRT", "notfororuntil", "2024-04-02T13:00"
    };
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CreateEventHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Event created: e1",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCreateEventHandler21() {
    command = new String[]{
        "create", "event", "--autoDecline", "e1", "from", "2024-02-02T12:00",
        "to",
        "2024-02-02T11:00", "repeats", "MRT", "notfororuntil", "2024-04-02T13:00"
    };
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CreateEventHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "e1 cannot be created.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCreateEventHandler22() {
    command = new String[]{
        "create", "create", "event", "--autoDecline", "e1", "on",
        "2024-02-02T12:00", "to",
        "2024-02-02T11:00", "repeats", "MRT", "notfororuntil", "2024-04-02T13:00"
    };
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CreateEventHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Invalid date/time format! Please enter a valid format.\n"
                    + "inspect your command.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCreateEventHandler23() {
    command = new String[]{
        "create", "create", "event", "--autoDecline", "e1", "on",
        "2024-02-02", "to",
        "2024-02-02"
    };
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CreateEventHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Invalid date/time format! Please enter a valid format.\n"
                    + "inspect your command.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForCreateEventHandler24() {
    command = new String[]{
        "create", "create", "event", "--autoDecline", "e1", "from",
        "2024-02-02T12:00", "to",
        "2024-02-02T13:00"
    };
    initializeUserAndCalendar("cal");
    CommandHandler handler = new CreateEventHandler(command);
    handler.execute(calendarService, userService);
    assertEquals(
            "Invalid date/time format! Please enter a valid format.\n"
                    + "inspect your command.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

}