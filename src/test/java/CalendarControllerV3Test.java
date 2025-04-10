
import controller.CalendarControllerV3;
import controller.service.UserService;
import controller.service.UserServiceImpl;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.PrintStream;
import java.io.StringReader;
import java.io.StringWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;
import model.user.User;
import model.user.UserImpl;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import view.MockView;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * This test file contains comprehensive tests for the interactions happening between
 * ControllerV3 and MockView. It uses simulation methods present in mockView to replicate
 * actions in controller.
 */
public class CalendarControllerV3Test {
  private final PrintStream originalOut;
  private final ByteArrayOutputStream outContent;
  private MockView mockView;
  private CalendarControllerV3 controller;
  private UserService userService;
  private StringWriter appendable;

  /**
   * Initializes output stream for checking correct flow of execution.
   */
  public CalendarControllerV3Test() {
    originalOut = System.out;
    outContent = new ByteArrayOutputStream();
  }

  @Before
  public void setUp() {
    mockView = new MockView();
    User user = new UserImpl();
    userService = new UserServiceImpl(user);
    appendable = new StringWriter();
    System.setOut(new PrintStream(outContent));
  }

  @After
  public void restoreStreams() {
    System.setOut(originalOut);
  }

  @Test
  public void testConstructorWithValidParameters() {
    controller = new CalendarControllerV3(userService, new StringReader(""), appendable,
            mockView);
    assertNotNull(controller);
    assertEquals("default calendar created\n" +
                    "Add CalendarViewListener called with controller.CalendarControllerV3",
            outContent.toString().trim().replace("\r\n", "\n"));
    assertNull(mockView.getLastInfoMessage());
    assertNull(mockView.getLastErrorMessage());
  }

  @Test
  public void testConstructor() {
    controller = new CalendarControllerV3(null, new StringReader(""), appendable,
            mockView);
    assertNotNull(controller);
  }

  @Test
  public void testInitializeView() {
    controller = new CalendarControllerV3(userService, new StringReader("mode"), appendable,
            mockView);
    controller.abracadabra(new String[0]);
    assertNotNull(controller);
    assertEquals(2, mockView.getUpdateDropdownCount());
    assertTrue(mockView.wasMakeVisibleCalled());
    assertEquals("default calendar created\n" +
                    "Add CalendarViewListener called with controller.CalendarControllerV3\n" +
                    "Make visible called\n" +
                    "1\n" +
                    "updateDropdownCount 1\n" +
                    "2\n" +
                    "Make visible called\n" +
                    "updateDropdownCount 2",
            outContent.toString().trim().replace("\r\n", "\n"));
    assertNull(mockView.getLastInfoMessage());
    assertNull(mockView.getLastErrorMessage());
  }

  @Test
  public void testForActiveCalendar() {
    controller = new CalendarControllerV3(userService, new StringReader("mode"), appendable,
            mockView);
    controller.abracadabra(new String[0]);
    assertNotNull(controller);
    assertTrue(mockView.wasMakeVisibleCalled());
    mockView.simulateCalendarSelection("Default Calendar");
    assertEquals("default calendar created\n" +
                    "Add CalendarViewListener called with controller.CalendarControllerV3\n" +
                    "Make visible called\n" +
                    "1\n" +
                    "updateDropdownCount 1\n" +
                    "2\n" +
                    "Make visible called\n" +
                    "updateDropdownCount 2\n" +
                    "select calendar Default Calendar\n" +
                    "3\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "1",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForAddCalendar() {
    controller = new CalendarControllerV3(userService, new StringReader("mode"), appendable,
            mockView);
    controller.abracadabra(new String[0]);
    assertNotNull(controller);
    assertTrue(mockView.wasMakeVisibleCalled());
    mockView.simulateCalendarSelection("Default Calendar");
    mockView.simulateAddCalendar("cal", "Africa/Cairo");
    assertEquals("default calendar created\n" +
                    "Add CalendarViewListener called with controller.CalendarControllerV3\n" +
                    "Make visible called\n" +
                    "1\n" +
                    "updateDropdownCount 1\n" +
                    "2\n" +
                    "Make visible called\n" +
                    "updateDropdownCount 2\n" +
                    "select calendar Default Calendar\n" +
                    "3\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "1\n" +
                    "add calendar cal Africa/Cairo\n" +
                    "updateDropdownCount 3\n" +
                    "4\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "2\n" +
                    "msg count 1",
            outContent.toString().trim().replace("\r\n", "\n"));
    assertEquals("Calendar 'cal' created successfully.", mockView.getLastInfoMessage());
  }

  @Test
  public void testForMonthChange() {
    controller = new CalendarControllerV3(userService, new StringReader("mode"), appendable,
            mockView);
    controller.abracadabra(new String[0]);
    assertNotNull(controller);
    assertTrue(mockView.wasMakeVisibleCalled());
    mockView.simulateMonthChange(YearMonth.now().plusMonths(1L));
    assertEquals("default calendar created\n" +
                    "Add CalendarViewListener called with controller.CalendarControllerV3\n" +
                    "Make visible called\n" +
                    "1\n" +
                    "updateDropdownCount 1\n" +
                    "2\n" +
                    "Make visible called\n" +
                    "updateDropdownCount 2\n" +
                    "month change 2025-05\n" +
                    "fetching active calendar\n" +
                    "Set eventsMap class java.util.HashMap",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForAddEvent() {
    controller = new CalendarControllerV3(userService, new StringReader("mode"), appendable,
            mockView);
    controller.abracadabra(new String[0]);
    assertNotNull(controller);
    assertTrue(mockView.wasMakeVisibleCalled());
    LocalDate today = LocalDate.now();
    LocalDateTime start = today.atStartOfDay();
    LocalDateTime end = start.plusHours(1L);
    Map<String, Object> eventDetails = new HashMap();
    eventDetails.put("title", "Test Event");
    eventDetails.put("start", start);
    eventDetails.put("end", end);
    eventDetails.put("description", "Test Description");
    eventDetails.put("allday", false);
    eventDetails.put("public", false);
    eventDetails.put("repeats", false);
    eventDetails.put("location", "");
    mockView.simulateAddEvent(today, eventDetails);
    assertTrue("View should be updated after adding event",
            mockView.wasUpdateCalendarViewCalled());
    assertNotNull("Events map should be set", mockView.getEventsMap());
    assertTrue("Success message should be shown",
            mockView.getInfoMessageCount() > 0);
    assertEquals("default calendar created\n" +
                    "Add CalendarViewListener called with controller.CalendarControllerV3\n" +
                    "Make visible called\n" +
                    "1\n" +
                    "updateDropdownCount 1\n" +
                    "2\n" +
                    "Make visible called\n" +
                    "updateDropdownCount 2\n" +
                    "fetching active calendar\n" +
                    "Event created successfully.\n" +
                    "msg count 1\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "1",
            outContent.toString().trim().replace("\r\n", "\n"));
    assertEquals("Event 'Test Event' created successfully.",
            mockView.getLastInfoMessage());
  }

  @Test
  public void testForAddEvent2() {
    controller = new CalendarControllerV3(userService, new StringReader("mode"), appendable,
            mockView);
    controller.abracadabra(new String[0]);
    assertNotNull(controller);
    assertTrue(mockView.wasMakeVisibleCalled());
    LocalDate today = LocalDate.now();
    LocalDateTime start = today.atStartOfDay();
    LocalDateTime end = start.plusHours(1L);
    Map<String, Object> eventDetails = new HashMap();
    eventDetails.put("title", "Test Event");
    eventDetails.put("start", start);
    eventDetails.put("end", end);
    eventDetails.put("description", "Test Description");
    eventDetails.put("allday", true);
    eventDetails.put("public", true);
    eventDetails.put("repeats", true);
    eventDetails.put("repeatdays", "M,T,W,Th");
    eventDetails.put("repeatcount", "10");
    eventDetails.put("location", "");
    mockView.simulateAddEvent(today, eventDetails);
    assertEquals("default calendar created\n" +
                    "Add CalendarViewListener called with controller.CalendarControllerV3\n" +
                    "Make visible called\n" +
                    "1\n" +
                    "updateDropdownCount 1\n" +
                    "2\n" +
                    "Make visible called\n" +
                    "updateDropdownCount 2\n" +
                    "fetching active calendar\n" +
                    "Invalid command. class java.lang.String cannot be cast to class " +
                    "java.lang.Integer (java.lang.String and java.lang.Integer are in module " +
                    "java.base of loader 'bootstrap')\n" +
                    "1",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testForAddEvent3() {
    controller = new CalendarControllerV3(userService, new StringReader("mode"), appendable,
            mockView);
    controller.abracadabra(new String[0]);
    assertNotNull(controller);
    assertTrue(mockView.wasMakeVisibleCalled());
    LocalDate today = LocalDate.now();
    LocalDateTime start = today.atStartOfDay();
    LocalDateTime end = start.plusHours(1L);
    Map<String, Object> eventDetails = new HashMap();
    eventDetails.put("title", "Test Event");
    eventDetails.put("start", start);
    eventDetails.put("end", end);
    eventDetails.put("description", "Test Description");
    eventDetails.put("allday", true);
    eventDetails.put("public", true);
    eventDetails.put("repeats", true);
    eventDetails.put("repeatdays", "M,T,W,Th");
    eventDetails.put("repeatcount", 10);
    eventDetails.put("location", "");
    mockView.simulateAddEvent(today, eventDetails);
    assertEquals("default calendar created\n" +
                    "Add CalendarViewListener called with controller.CalendarControllerV3\n" +
                    "Make visible called\n" +
                    "1\n" +
                    "updateDropdownCount 1\n" +
                    "2\n" +
                    "Make visible called\n" +
                    "updateDropdownCount 2\n" +
                    "fetching active calendar\n" +
                    "Event created successfully.\n" +
                    "msg count 1\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "1",
            outContent.toString().trim().replace("\r\n", "\n"));
    assertEquals("Event 'Test Event' created successfully.",
            mockView.getLastInfoMessage());
  }

  @Test
  public void testForAddEvent4Conflict() {
    controller = new CalendarControllerV3(userService, new StringReader("mode"), appendable,
            mockView);
    controller.abracadabra(new String[0]);
    assertNotNull(controller);
    assertTrue(mockView.wasMakeVisibleCalled());

    //simulating adding two events with conflicting time.

    LocalDate today = LocalDate.now();
    LocalDateTime start = today.atStartOfDay();
    LocalDateTime end = start.plusHours(1L);
    Map<String, Object> recur = new HashMap();
    recur.put("title", "recur Event");
    recur.put("start", start);
    recur.put("end", end);
    recur.put("description", "Test Description");
    recur.put("allday", true);
    recur.put("public", true);
    recur.put("repeats", true);
    recur.put("repeatdays", "M,T,W,Th");
    recur.put("repeatuntil", end.plusMonths(1L));
    recur.put("location", "");
    mockView.simulateAddEvent(today, recur);
    Map<String, Object> simpleEvent = new HashMap();
    simpleEvent.put("title", "Test Event");
    simpleEvent.put("start", start);
    simpleEvent.put("end", end);
    simpleEvent.put("description", "Test Description");
    simpleEvent.put("allday", false);
    simpleEvent.put("public", false);
    simpleEvent.put("repeats", false);
    simpleEvent.put("location", "");
    mockView.simulateAddEvent(today, simpleEvent);
    assertEquals("default calendar created\n" +
                    "Add CalendarViewListener called with controller.CalendarControllerV3\n" +
                    "Make visible called\n" +
                    "1\n" +
                    "updateDropdownCount 1\n" +
                    "2\n" +
                    "Make visible called\n" +
                    "updateDropdownCount 2\n" +
                    "fetching active calendar\n" +
                    "2025-05-10T01:00\n" +
                    "Event created successfully.\n" +
                    "msg count 1\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "1\n" +
                    "fetching active calendar\n" +
                    "Event not created successfully.\n" +
                    "msg count 2\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "2",
            outContent.toString().trim().replace("\r\n", "\n"));
    assertEquals("Event 'Test Event' cannot be created.", mockView.getLastInfoMessage());
  }

  @Test
  public void testForAddEvent5() {
    controller = new CalendarControllerV3(userService, new StringReader("mode"), appendable,
            mockView);
    controller.abracadabra(new String[0]);
    assertNotNull(controller);
    assertTrue(mockView.wasMakeVisibleCalled());
    LocalDate today = LocalDate.now();
    LocalDateTime start = today.atStartOfDay();
    LocalDateTime end = start.plusHours(1);
    Map<String, Object> recur = new HashMap<>();
    recur.put("title", "recur1 Event");
    recur.put("repeatuntil", start.plusMonths(1));
    recur.put("start", start);
    recur.put("end", end);
    recur.put("description", "Test Description");
    recur.put("allday", true);
    recur.put("public", true);
    recur.put("repeats", true);
    recur.put("repeatdays", "M,T,W,Th");
    recur.put("location", "");
    mockView.simulateAddEvent(today, recur);
    assertEquals("default calendar created\n" +
                    "Add CalendarViewListener called with controller.CalendarControllerV3\n" +
                    "Make visible called\n" +
                    "1\n" +
                    "updateDropdownCount 1\n" +
                    "2\n" +
                    "Make visible called\n" +
                    "updateDropdownCount 2\n" +
                    "fetching active calendar\n" +
                    "2025-05-10T00:00\n" +
                    "Event created successfully.\n" +
                    "msg count 1\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "1",
            outContent.toString().trim().replace("\r\n", "\n"));
    assertEquals("Event 'recur1 Event' created successfully.",
            mockView.getLastInfoMessage());
  }

  @Test
  public void testForAddEvent6() {
    controller = new CalendarControllerV3(userService, new StringReader("mode"), appendable,
            mockView);
    controller.abracadabra(new String[0]);
    assertNotNull(controller);
    assertTrue(mockView.wasMakeVisibleCalled());
    LocalDate today = LocalDate.now();
    LocalDateTime start = today.atStartOfDay();
    LocalDateTime end = start.plusHours(1L);
    Map<String, Object> recur = new HashMap();
    recur.put("title", "recur1 Event");
    recur.put("repeatuntil", start.plusMonths(1L));
    recur.put("start", start);
    recur.put("end", end);
    recur.put("description", "Test Description");
    recur.put("allday", true);
    recur.put("public", true);
    recur.put("repeats", true);
    recur.put("repeatdays", "");
    recur.put("location", "");
    mockView.simulateAddEvent(today, recur);
    assertEquals("default calendar created\n" +
                    "Add CalendarViewListener called with controller.CalendarControllerV3\n" +
                    "Make visible called\n" +
                    "1\n" +
                    "updateDropdownCount 1\n" +
                    "2\n" +
                    "Make visible called\n" +
                    "updateDropdownCount 2\n" +
                    "fetching active calendar\n" +
                    "2025-05-10T00:00\n" +
                    "Event created successfully.\n" +
                    "msg count 1\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "1",
            outContent.toString().trim().replace("\r\n", "\n"));
    assertEquals("Event 'recur1 Event' created successfully.",
            mockView.getLastInfoMessage());
  }

  @Test
  public void testEditEvent() {
    controller = new CalendarControllerV3(userService, new StringReader("mode"), appendable,
            mockView);
    controller.abracadabra(new String[0]);
    assertNotNull(controller);
    assertTrue(mockView.wasMakeVisibleCalled());
    LocalDate today = LocalDate.now();
    LocalDateTime start = today.atStartOfDay();
    LocalDateTime end = start.plusHours(1L);
    Map<String, Object> eventDetails = new HashMap();
    eventDetails.put("title", "Original Event");
    eventDetails.put("start", start);
    eventDetails.put("end", end);
    mockView.simulateAddEvent(today, eventDetails);
    Map<String, Object> updatedDetails = new HashMap();
    updatedDetails.put("name", "Updated Event");
    updatedDetails.put("start", start);
    updatedDetails.put("end", end.plusHours(1L));
    mockView.simulateEditEvent("Original Event", start, end, updatedDetails);
    updatedDetails.put("description", "Test Description");
    updatedDetails.put("start", start);
    updatedDetails.put("end", end.plusHours(1L));
    mockView.simulateEditEvent("Updated Event", start, end, updatedDetails);
    assertTrue("View should be updated after editing event",
            mockView.wasUpdateCalendarViewCalled());
    assertNotNull("Events map should be set", mockView.getEventsMap());
    assertTrue("Success message should be shown",
            mockView.getInfoMessageCount() > 0);
    assertEquals("default calendar created\n" +
                    "Add CalendarViewListener called with controller.CalendarControllerV3\n" +
                    "Make visible called\n" +
                    "1\n" +
                    "updateDropdownCount 1\n" +
                    "2\n" +
                    "Make visible called\n" +
                    "updateDropdownCount 2\n" +
                    "fetching active calendar\n" +
                    "Invalid command. null\n" +
                    "1\n" +
                    "editing event: Original Event 2025-04-10T00:00 2025-04-10T01:00\n" +
                    "fetching active calendar\n" +
                    "editing event: Original Event 2025-04-10T00:00 2025-04-10T01:00\n" +
                    "name: Updated Event\n" +
                    "start: 2025-04-10T00:00\n" +
                    "end: 2025-04-10T02:00\n" +
                    "eventname Original Event property: name value: Updated Event\n" +
                    "editstatus: true\n" +
                    "msg count 1\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "1\n" +
                    "editing event: Updated Event 2025-04-10T00:00 2025-04-10T01:00\n" +
                    "fetching active calendar\n" +
                    "editing event: Updated Event 2025-04-10T00:00 2025-04-10T01:00\n" +
                    "name: Updated Event\n" +
                    "start: 2025-04-10T00:00\n" +
                    "description: Test Description\n" +
                    "end: 2025-04-10T02:00\n" +
                    "eventname Updated Event property: name value: Updated Event\n" +
                    "editstatus: true\n" +
                    "eventname Updated Event property: description value: Test Description\n" +
                    "editstatus: true\n" +
                    "msg count 2\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "2",
            outContent.toString().trim().replace("\r\n", "\n"));
    assertEquals("Event updated successfully!", mockView.getLastInfoMessage());
  }

  @Test
  public void testEditEvent3() {
    controller = new CalendarControllerV3(userService, new StringReader("mode"), appendable,
            mockView);
    controller.abracadabra(new String[0]);
    assertNotNull(controller);
    assertTrue(mockView.wasMakeVisibleCalled());
    LocalDate today = LocalDate.now();
    LocalDateTime start = today.atStartOfDay();
    LocalDateTime end = start.plusHours(1L);
    Map<String, Object> eventDetails = new HashMap<>();
    eventDetails.put("title", "s1");
    eventDetails.put("start", start);
    eventDetails.put("end", end);
    mockView.simulateAddEvent(today, eventDetails);
    Map<String, Object> updatedDetails = new HashMap<>();
    updatedDetails.put("name", "s12");
    updatedDetails.put("start", start);
    updatedDetails.put("end", end.plusHours(1L));
    mockView.simulateEditEvent("s1", start, end, updatedDetails);
    updatedDetails.put("description", "Test Description");
    updatedDetails.put("start", start);
    updatedDetails.put("end", end.plusHours(1L));
    mockView.simulateEditEvent("s12", start, end, updatedDetails);
    assertTrue("View should be updated after editing event",
            mockView.wasUpdateCalendarViewCalled());
    assertNotNull("Events map should be set", mockView.getEventsMap());
    assertTrue("Success message should be shown",
            mockView.getInfoMessageCount() > 0);
    assertEquals("default calendar created\n" +
                    "Add CalendarViewListener called with controller.CalendarControllerV3\n" +
                    "Make visible called\n" +
                    "1\n" +
                    "updateDropdownCount 1\n" +
                    "2\n" +
                    "Make visible called\n" +
                    "updateDropdownCount 2\n" +
                    "fetching active calendar\n" +
                    "Invalid command. null\n" +
                    "1\n" +
                    "editing event: s1 2025-04-10T00:00 2025-04-10T01:00\n" +
                    "fetching active calendar\n" +
                    "editing event: s1 2025-04-10T00:00 2025-04-10T01:00\n" +
                    "name: s12\n" +
                    "start: 2025-04-10T00:00\n" +
                    "end: 2025-04-10T02:00\n" +
                    "eventname s1 property: name value: s12\n" +
                    "editstatus: true\n" +
                    "msg count 1\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "1\n" +
                    "editing event: s12 2025-04-10T00:00 2025-04-10T01:00\n" +
                    "fetching active calendar\n" +
                    "editing event: s12 2025-04-10T00:00 2025-04-10T01:00\n" +
                    "name: s12\n" +
                    "start: 2025-04-10T00:00\n" +
                    "description: Test Description\n" +
                    "end: 2025-04-10T02:00\n" +
                    "eventname s12 property: name value: s12\n" +
                    "editstatus: true\n" +
                    "eventname s12 property: description value: Test Description\n" +
                    "editstatus: true\n" +
                    "msg count 2\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "2",
            outContent.toString().trim().replace("\r\n", "\n"));
    assertEquals("Event updated successfully!", mockView.getLastInfoMessage());
  }

  @Test
  public void testEditEvent4() {
    controller = new CalendarControllerV3(userService, new StringReader("mode"), appendable,
            mockView);
    controller.abracadabra(new String[0]);
    assertNotNull(controller);
    assertTrue(mockView.wasMakeVisibleCalled());

    // simulating to edit an event start time after end time.

    LocalDate today = LocalDate.now();
    LocalDateTime start = today.atStartOfDay();
    LocalDateTime end = start.plusHours(1);
    Map<String, Object> eventDetails = new HashMap<>();
    eventDetails.put("title", "s1");
    eventDetails.put("start", start); //00
    eventDetails.put("end", end); // 01
    eventDetails.put("description", "Test Description");
    eventDetails.put("location", "");
    eventDetails.put("allday", false);
    eventDetails.put("public", true);
    eventDetails.put("repeats", false);
    mockView.simulateAddEvent(today, eventDetails);

    Map<String, Object> updatedDetails = new HashMap<>();
    updatedDetails.put("startdatetime", end.plusHours(3)); // 4
    updatedDetails.put("enddatetime", end.plusHours(2)); // 3

    mockView.simulateEditEvent("s1", start, end, updatedDetails);

    assertTrue("View should be updated after editing event",
            mockView.wasUpdateCalendarViewCalled());
    assertNotNull("Events map should be set", mockView.getEventsMap());
    assertTrue("Success message should be shown",
            mockView.getInfoMessageCount() > 0);
    assertEquals("default calendar created\n" +
                    "Add CalendarViewListener called with controller.CalendarControllerV3\n" +
                    "Make visible called\n" +
                    "1\n" +
                    "updateDropdownCount 1\n" +
                    "2\n" +
                    "Make visible called\n" +
                    "updateDropdownCount 2\n" +
                    "fetching active calendar\n" +
                    "Event created successfully.\n" +
                    "msg count 1\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "1\n" +
                    "editing event: s1 2025-04-10T00:00 2025-04-10T01:00\n" +
                    "fetching active calendar\n" +
                    "editing event: s1 2025-04-10T00:00 2025-04-10T01:00\n" +
                    "enddatetime: 2025-04-10T03:00\n" +
                    "startdatetime: 2025-04-10T04:00\n" +
                    "eventname s1 property: enddatetime value: 2025-04-10T03:00\n" +
                    "editstatus: true\n" +
                    "eventname s1 property: startdatetime value: 2025-04-10T04:00\n" +
                    "1",
            outContent.toString().trim().replace("\r\n", "\n"));
    assertEquals("Failed to edit event. startdatetime: 2025-04-10T04:00 is invalid",
            mockView.getLastErrorMessage());
    assertEquals("Event 's1' created successfully.", mockView.getLastInfoMessage());
  }

  @Test
  public void testForEditEventRecur() {
    controller = new CalendarControllerV3(userService, new StringReader("mode"), appendable,
            mockView);
    controller.abracadabra(new String[0]);
    assertNotNull(controller);
    assertTrue(mockView.wasMakeVisibleCalled());
    LocalDate today = LocalDate.now();
    LocalDateTime start = today.atStartOfDay();
    LocalDateTime end = start.plusHours(1L);
    Map<String, Object> recur = new HashMap();
    recur.put("title", "recur1 Event");
    recur.put("repeatuntil", start.plusMonths(1L));
    recur.put("start", start);
    recur.put("end", end);
    recur.put("description", "Test Description");
    recur.put("allday", false);
    recur.put("public", true);
    recur.put("repeats", true);
    recur.put("repeatdays", "M,T,W,Th");
    recur.put("location", "");
    mockView.simulateAddEvent(today, recur);
    Map<String, Object> updatedDetails = new HashMap();
    updatedDetails.put("name", "Updated recur Event");
    updatedDetails.put("start", start);
    updatedDetails.put("end", end.plusHours(1L));
    mockView.simulateEditEvent("recur1 Event", start, end, updatedDetails);
    assertEquals("default calendar created\n" +
                    "Add CalendarViewListener called with controller.CalendarControllerV3\n" +
                    "Make visible called\n" +
                    "1\n" +
                    "updateDropdownCount 1\n" +
                    "2\n" +
                    "Make visible called\n" +
                    "updateDropdownCount 2\n" +
                    "fetching active calendar\n" +
                    "2025-05-10T00:00\n" +
                    "Event created successfully.\n" +
                    "msg count 1\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "1\n" +
                    "editing event: recur1 Event 2025-04-10T00:00 2025-04-10T01:00\n" +
                    "fetching active calendar\n" +
                    "editing event: recur1 Event 2025-04-10T00:00 2025-04-10T01:00\n" +
                    "name: Updated recur Event\n" +
                    "start: 2025-04-10T00:00\n" +
                    "end: 2025-04-10T02:00\n" +
                    "eventname recur1 Event property: name value: Updated recur Event\n" +
                    "editstatus: true\n" +
                    "msg count 2\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "2",
            outContent.toString().trim().replace("\r\n", "\n"));
    assertEquals("Event updated successfully!", mockView.getLastInfoMessage());
  }

  @Test
  public void testForEditEventRecur2() {
    controller = new CalendarControllerV3(userService, new StringReader("mode"), appendable,
            mockView);
    controller.abracadabra(new String[0]);
    assertNotNull(controller);
    assertTrue(mockView.wasMakeVisibleCalled());
    LocalDate today = LocalDate.now();
    LocalDateTime start = today.atStartOfDay();
    LocalDateTime end = start.plusHours(1L);
    Map<String, Object> recur = new HashMap();
    recur.put("title", "recur1 Event");
    recur.put("repeatuntil", start.plusMonths(1L));
    recur.put("start", start);
    recur.put("end", end);
    recur.put("description", "Test Description");
    recur.put("allday", false);
    recur.put("public", true);
    recur.put("repeats", true);
    recur.put("repeatdays", "M,T,W,Th");
    recur.put("location", "");
    mockView.simulateAddEvent(today, recur);
    Map<String, Object> updatedDetails = new HashMap();
    updatedDetails.put("name", "Updated recur Event");
    updatedDetails.put("repeats", true);
    updatedDetails.put("editAllInstances", true);
    updatedDetails.put("editThisAndFollowing", false);
    updatedDetails.put("editOnlyThis", false);
    mockView.simulateEditEvent("recur1 Event", start, end, updatedDetails);
    assertEquals("default calendar created\n" +
                    "Add CalendarViewListener called with controller.CalendarControllerV3\n" +
                    "Make visible called\n" +
                    "1\n" +
                    "updateDropdownCount 1\n" +
                    "2\n" +
                    "Make visible called\n" +
                    "updateDropdownCount 2\n" +
                    "fetching active calendar\n" +
                    "2025-05-10T00:00\n" +
                    "Event created successfully.\n" +
                    "msg count 1\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "1\n" +
                    "editing event: recur1 Event 2025-04-10T00:00 2025-04-10T01:00\n" +
                    "fetching active calendar\n" +
                    "editing event: recur1 Event 2025-04-10T00:00 2025-04-10T01:00\n" +
                    "editThisAndFollowing: false\n" +
                    "editOnlyThis: false\n" +
                    "repeats: true\n" +
                    "name: Updated recur Event\n" +
                    "editAllInstances: true\n" +
                    "one true Updated recur Event name  Updated recur Event\n" +
                    "msg count 2\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "2",
            outContent.toString().trim().replace("\r\n", "\n"));
    assertEquals("Event updated successfully!", mockView.getLastInfoMessage());
  }

  @Test
  public void testForEditEventRecur3() {
    controller = new CalendarControllerV3(userService, new StringReader("mode"), appendable,
            mockView);
    controller.abracadabra(new String[0]);
    assertNotNull(controller);
    assertTrue(mockView.wasMakeVisibleCalled());
    LocalDate today = LocalDate.now();
    LocalDateTime start = today.atStartOfDay();
    LocalDateTime end = start.plusHours(1L);
    Map<String, Object> recur = new HashMap();
    recur.put("title", "recur1 Event");
    recur.put("repeatuntil", start.plusMonths(1L));
    recur.put("start", start);
    recur.put("end", end);
    recur.put("description", "Test Description");
    recur.put("allday", false);
    recur.put("public", true);
    recur.put("repeats", true);
    recur.put("repeatdays", "M,T,W,Th");
    recur.put("location", "");
    mockView.simulateAddEvent(today, recur);
    Map<String, Object> updatedDetails = new HashMap();
    updatedDetails.put("name", "Updated recur Event");
    updatedDetails.put("repeats", true);
    updatedDetails.put("editAllInstances", false);
    updatedDetails.put("editThisAndFollowing", true);
    updatedDetails.put("editOnlyThis", false);
    mockView.simulateEditEvent("recur1 Event", start, end, updatedDetails);
    assertEquals("default calendar created\n" +
                    "Add CalendarViewListener called with controller.CalendarControllerV3\n" +
                    "Make visible called\n" +
                    "1\n" +
                    "updateDropdownCount 1\n" +
                    "2\n" +
                    "Make visible called\n" +
                    "updateDropdownCount 2\n" +
                    "fetching active calendar\n" +
                    "2025-05-10T00:00\n" +
                    "Event created successfully.\n" +
                    "msg count 1\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "1\n" +
                    "editing event: recur1 Event 2025-04-10T00:00 2025-04-10T01:00\n" +
                    "fetching active calendar\n" +
                    "editing event: recur1 Event 2025-04-10T00:00 2025-04-10T01:00\n" +
                    "editThisAndFollowing: true\n" +
                    "editOnlyThis: false\n" +
                    "repeats: true\n" +
                    "name: Updated recur Event\n" +
                    "editAllInstances: false\n" +
                    "two true Updated recur Event name  Updated recur Event\n" +
                    "msg count 2\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "2",
            outContent.toString().trim().replace("\r\n", "\n"));
    assertEquals("Event updated successfully!", mockView.getLastInfoMessage());
  }

  @Test
  public void testForEditEventRecur4() {
    controller = new CalendarControllerV3(userService, new StringReader("mode"), appendable,
            mockView);
    controller.abracadabra(new String[0]);
    assertNotNull(controller);
    assertTrue(mockView.wasMakeVisibleCalled());
    LocalDate today = LocalDate.now();
    LocalDateTime start = today.atStartOfDay();
    LocalDateTime end = start.plusHours(1L);
    Map<String, Object> recur = new HashMap();
    recur.put("title", "recur1 Event");
    recur.put("repeatuntil", start.plusMonths(1L));
    recur.put("start", start);
    recur.put("end", end);
    recur.put("description", "Test Description");
    recur.put("allday", false);
    recur.put("public", true);
    recur.put("repeats", true);
    recur.put("repeatdays", "M,T,W,Th");
    recur.put("location", "");
    mockView.simulateAddEvent(today, recur);
    Map<String, Object> updatedDetails = new HashMap();
    updatedDetails.put("name", "Updated recur Event");
    updatedDetails.put("description", "updated description");
    updatedDetails.put("repeats", true);
    updatedDetails.put("editAllInstances", false);
    updatedDetails.put("editThisAndFollowing", false);
    updatedDetails.put("editOnlyThis", true);
    mockView.simulateEditEvent("recur1 Event", start, end, updatedDetails);
    assertTrue("View should be updated after editing event",
            mockView.wasUpdateCalendarViewCalled());
    assertNotNull("Events map should be set", mockView.getEventsMap());
    assertTrue("Success message should be shown",
            mockView.getInfoMessageCount() > 0);
    assertEquals("default calendar created\n" +
                    "Add CalendarViewListener called with controller.CalendarControllerV3\n" +
                    "Make visible called\n" +
                    "1\n" +
                    "updateDropdownCount 1\n" +
                    "2\n" +
                    "Make visible called\n" +
                    "updateDropdownCount 2\n" +
                    "fetching active calendar\n" +
                    "2025-05-10T00:00\n" +
                    "Event created successfully.\n" +
                    "msg count 1\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "1\n" +
                    "editing event: recur1 Event 2025-04-10T00:00 2025-04-10T01:00\n" +
                    "fetching active calendar\n" +
                    "editing event: recur1 Event 2025-04-10T00:00 2025-04-10T01:00\n" +
                    "editThisAndFollowing: false\n" +
                    "editOnlyThis: true\n" +
                    "repeats: true\n" +
                    "name: Updated recur Event\n" +
                    "description: updated description\n" +
                    "editAllInstances: false\n" +
                    "three true Updated recur Event name  Updated recur Event\n" +
                    "three true Updated recur Event description  updated description\n" +
                    "msg count 2\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "2",
            outContent.toString().trim().replace("\r\n", "\n"));
    assertEquals("Event updated successfully!", mockView.getLastInfoMessage());
  }

  @Test
  public void testForEditEventRecur5Fail() {
    controller = new CalendarControllerV3(userService, new StringReader("mode"), appendable,
            mockView);
    controller.abracadabra(new String[0]);
    assertNotNull(controller);
    assertTrue(mockView.wasMakeVisibleCalled());
    LocalDate today = LocalDate.now();
    LocalDateTime start = today.atStartOfDay();
    LocalDateTime end = start.plusHours(1L);
    Map<String, Object> recur = new HashMap();
    recur.put("title", "recur1 Event");
    recur.put("repeatuntil", start.plusMonths(1L));
    recur.put("start", start);
    recur.put("end", end);
    recur.put("description", "Test Description");
    recur.put("allday", false);
    recur.put("public", true);
    recur.put("repeats", true);
    recur.put("repeatdays", "M,T,W,Th");
    recur.put("location", "");
    mockView.simulateAddEvent(today, recur);
    Map<String, Object> updatedDetails = new HashMap();
    updatedDetails.put("name", "Updated recur Event");
    updatedDetails.put("repeats", true);
    updatedDetails.put("editAllInstances", false);
    updatedDetails.put("editThisAndFollowing", false);
    updatedDetails.put("editOnlyThis", true);
    mockView.simulateEditEvent("recur1 Event", start, end, updatedDetails);
    assertTrue("View should be updated after editing event",
            mockView.wasUpdateCalendarViewCalled());
    assertNotNull("Events map should be set", mockView.getEventsMap());
    assertTrue("Success message should be shown",
            mockView.getInfoMessageCount() > 0);
    assertEquals("default calendar created\n" +
                    "Add CalendarViewListener called with controller.CalendarControllerV3\n" +
                    "Make visible called\n" +
                    "1\n" +
                    "updateDropdownCount 1\n" +
                    "2\n" +
                    "Make visible called\n" +
                    "updateDropdownCount 2\n" +
                    "fetching active calendar\n" +
                    "2025-05-10T00:00\n" +
                    "Event created successfully.\n" +
                    "msg count 1\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "1\n" +
                    "editing event: recur1 Event 2025-04-10T00:00 2025-04-10T01:00\n" +
                    "fetching active calendar\n" +
                    "editing event: recur1 Event 2025-04-10T00:00 2025-04-10T01:00\n" +
                    "editThisAndFollowing: false\n" +
                    "editOnlyThis: true\n" +
                    "repeats: true\n" +
                    "name: Updated recur Event\n" +
                    "editAllInstances: false\n" +
                    "three true Updated recur Event name  Updated recur Event\n" +
                    "msg count 2\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "2",
            outContent.toString().trim().replace("\r\n", "\n"));
    assertEquals("Event updated successfully!", mockView.getLastInfoMessage());
  }

  @Test
  public void testForEditEventRecur6Fail() {
    controller = new CalendarControllerV3(userService, new StringReader("mode"), appendable,
            mockView);
    controller.abracadabra(new String[0]);
    assertNotNull(controller);
    assertTrue(mockView.wasMakeVisibleCalled());
    LocalDate today = LocalDate.now();
    LocalDateTime start = today.atStartOfDay();
    LocalDateTime end = start.plusHours(1L);
    Map<String, Object> recur = new HashMap<>();
    recur.put("title", "recur1 Event");
    recur.put("repeatuntil", start.plusMonths(1L));
    recur.put("start", start);
    recur.put("end", end);
    recur.put("description", "Test Description");
    recur.put("allday", false);
    recur.put("public", true);
    recur.put("repeats", true);
    recur.put("repeatdays", "M,T,W,Th");
    recur.put("location", "");
    mockView.simulateAddEvent(today, recur);
    Map<String, Object> updatedDetails = new HashMap<>();
    updatedDetails.put("startdatetime", end.plusHours(3));
    updatedDetails.put("enddatetime", end.plusHours(1));
    updatedDetails.put("repeats", true);
    updatedDetails.put("editAllInstances", false);
    updatedDetails.put("editThisAndFollowing", false);
    updatedDetails.put("editOnlyThis", true);
    mockView.simulateEditEvent("recur1 Event", start, end, updatedDetails);
    assertTrue("View should be updated after editing event",
            mockView.wasUpdateCalendarViewCalled());
    assertNotNull("Events map should be set", mockView.getEventsMap());
    assertTrue("Success message should be shown",
            mockView.getInfoMessageCount() > 0);
    assertEquals("default calendar created\n" +
                    "Add CalendarViewListener called with controller.CalendarControllerV3\n" +
                    "Make visible called\n" +
                    "1\n" +
                    "updateDropdownCount 1\n" +
                    "2\n" +
                    "Make visible called\n" +
                    "updateDropdownCount 2\n" +
                    "fetching active calendar\n" +
                    "2025-05-10T00:00\n" +
                    "Event created successfully.\n" +
                    "msg count 1\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "1\n" +
                    "editing event: recur1 Event 2025-04-10T00:00 2025-04-10T01:00\n" +
                    "fetching active calendar\n" +
                    "editing event: recur1 Event 2025-04-10T00:00 2025-04-10T01:00\n" +
                    "editThisAndFollowing: false\n" +
                    "editOnlyThis: true\n" +
                    "repeats: true\n" +
                    "enddatetime: 2025-04-10T02:00\n" +
                    "startdatetime: 2025-04-10T04:00\n" +
                    "editAllInstances: false\n" +
                    "three true recur1 Event enddatetime  2025-04-10T02:00\n" +
                    "three false recur1 Event startdatetime  2025-04-10T04:00\n" +
                    "error\n" +
                    "1",
            outContent.toString().trim().replace("\r\n", "\n"));
    assertEquals("Event 'recur1 Event' created successfully.",
            mockView.getLastInfoMessage());
    assertEquals("Failed to update one or more event properties.",
            mockView.getLastErrorMessage());
  }

  @Test
  public void testEditEvent2() {
    controller = new CalendarControllerV3(userService, new StringReader("mode"), appendable,
            mockView);
    controller.abracadabra(new String[0]);
    assertNotNull(controller);
    assertTrue(mockView.wasMakeVisibleCalled());
    LocalDate today = LocalDate.now();
    LocalDateTime start = today.atStartOfDay();
    LocalDateTime end = start.plusHours(1L);
    Map<String, Object> eventDetails = new HashMap();
    eventDetails.put("title", "Original Event");
    eventDetails.put("start", start);
    eventDetails.put("end", end);
    eventDetails.put("description", "");
    eventDetails.put("allday", false);
    eventDetails.put("public", true);
    eventDetails.put("repeats", false);
    eventDetails.put("location", "");
    mockView.simulateAddEvent(today, eventDetails);
    Map<String, Object> updatedDetails = new HashMap();
    updatedDetails.put("startdatetime", start.plusHours(2L));
    updatedDetails.put("enddatetime", start);
    mockView.simulateEditEvent("Original Event", start, end, updatedDetails);
    assertTrue("View should be updated after editing event",
            mockView.wasUpdateCalendarViewCalled());
    assertNotNull("Events map should be set", mockView.getEventsMap());
    assertTrue("Success message should be shown",
            mockView.getInfoMessageCount() > 0);

    assertEquals("default calendar created\n" +
                    "Add CalendarViewListener called with controller.CalendarControllerV3\n" +
                    "Make visible called\n" +
                    "1\n" +
                    "updateDropdownCount 1\n" +
                    "2\n" +
                    "Make visible called\n" +
                    "updateDropdownCount 2\n" +
                    "fetching active calendar\n" +
                    "Event created successfully.\n" +
                    "msg count 1\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "1\n" +
                    "editing event: Original Event 2025-04-10T00:00 2025-04-10T01:00\n" +
                    "fetching active calendar\n" +
                    "editing event: Original Event 2025-04-10T00:00 2025-04-10T01:00\n" +
                    "enddatetime: 2025-04-10T00:00\n" +
                    "startdatetime: 2025-04-10T02:00\n" +
                    "eventname Original Event property: enddatetime value: 2025-04-10T00:00\n" +
                    "editstatus: true\n" +
                    "eventname Original Event property: startdatetime value: 2025-04-10T02:00\n" +
                    "1",
            outContent.toString().trim().replace("\r\n", "\n"));
    assertEquals("Event 'Original Event' created successfully.",
            mockView.getLastInfoMessage());
  }

  @Test
  public void testExportCalendar() {
    controller = new CalendarControllerV3(userService, new StringReader("mode"), appendable,
            mockView);
    controller.abracadabra(new String[0]);
    mockView.simulateExportCalendar("deletthislater.csv");

    assertEquals("default calendar created\n" +
                    "Add CalendarViewListener called with controller.CalendarControllerV3\n" +
                    "Make visible called\n" +
                    "1\n" +
                    "updateDropdownCount 1\n" +
                    "2\n" +
                    "Make visible called\n" +
                    "updateDropdownCount 2\n" +
                    "export cal to deletthislater.csv\n" +
                    "fetching active calendar\n" +
                    "msg count 1",
            outContent.toString().trim().replace("\r\n", "\n"));
    assertEquals(
            "Calendar exported to D:\\MSCS - work\\Sem1\\CalendarAppV3\\deletthislater.csv",
            mockView.getLastInfoMessage());
  }

  @Test
  public void testExportCalendar2() {
    controller = new CalendarControllerV3(userService, new StringReader("mode"), appendable,
            mockView);
    controller.abracadabra(new String[0]);
    mockView.simulateExportCalendar("");

    assertEquals("default calendar created\n" +
                    "Add CalendarViewListener called with controller.CalendarControllerV3\n" +
                    "Make visible called\n" +
                    "1\n" +
                    "updateDropdownCount 1\n" +
                    "2\n" +
                    "Make visible called\n" +
                    "updateDropdownCount 2\n" +
                    "export cal to \n" +
                    "fetching active calendar\n" +
                    "Error: filename is empty\n" +
                    "No exported calendar\n" +
                    "msg count 1",
            outContent.toString().trim().replace("\r\n", "\n"));
    assertEquals("Error exporting calendar", mockView.getLastInfoMessage());
  }

  @Test
  public void testCalendarImport() {
    controller = new CalendarControllerV3(userService, new StringReader("mode"), appendable,
            mockView);
    controller.abracadabra(new String[0]);
    File calexport = new File(
            "D:\\MSCS - work\\Sem1\\CalendarAppV3\\src\\main\\java\\eventsToImport.csv");
    mockView.simulateImportCalendar(calexport);

    assertEquals("Successfully imported 17 out of 17 events.",
            mockView.getLastInfoMessage());

    assertEquals("default calendar created\n" +
                    "Add CalendarViewListener called with controller.CalendarControllerV3\n" +
                    "Make visible called\n" +
                    "1\n" +
                    "updateDropdownCount 1\n" +
                    "2\n" +
                    "Make visible called\n" +
                    "updateDropdownCount 2\n" +
                    "in controller onImportCalendar eventsToImport.csv\n" +
                    "fetching active calendar\n" +
                    "single1\n" +
                    "04/05/2025\n" +
                    "05:08 PM\n" +
                    "04/05/2025\n" +
                    "06:08 PM\n" +
                    "False\n" +
                    "\n" +
                    "\n" +
                    "True\n" +
                    "single2\n" +
                    "04/05/2025\n" +
                    "07:08 PM\n" +
                    "04/05/2025\n" +
                    "08:08 PM\n" +
                    "False\n" +
                    "\n" +
                    "\n" +
                    "True\n" +
                    "single3\n" +
                    "04/05/2025\n" +
                    "09:08 PM\n" +
                    "04/05/2025\n" +
                    "10:08 PM\n" +
                    "False\n" +
                    "\n" +
                    "\n" +
                    "True\n" +
                    "single4\n" +
                    "04/05/2025\n" +
                    "01:08 PM\n" +
                    "04/05/2025\n" +
                    "02:08 PM\n" +
                    "False\n" +
                    "\n" +
                    "\n" +
                    "True\n" +
                    "s1\n" +
                    "04/01/2025\n" +
                    "12:00 AM\n" +
                    "04/01/2025\n" +
                    "12:00 AM\n" +
                    "False\n" +
                    "this is a single event\n" +
                    "\n" +
                    "False\n" +
                    "r1\n" +
                    "04/01/2025\n" +
                    "02:00 AM\n" +
                    "04/01/2025\n" +
                    "03:00 AM\n" +
                    "False\n" +
                    "this is a recurring event\n" +
                    "\n" +
                    "True\n" +
                    "r1\n" +
                    "04/02/2025\n" +
                    "02:00 AM\n" +
                    "04/02/2025\n" +
                    "03:00 AM\n" +
                    "False\n" +
                    "this is a recurring event\n" +
                    "\n" +
                    "True\n" +
                    "r1\n" +
                    "04/08/2025\n" +
                    "02:00 AM\n" +
                    "04/08/2025\n" +
                    "03:00 AM\n" +
                    "False\n" +
                    "this is a recurring event\n" +
                    "\n" +
                    "True\n" +
                    "r1\n" +
                    "04/09/2025\n" +
                    "02:00 AM\n" +
                    "04/09/2025\n" +
                    "03:00 AM\n" +
                    "False\n" +
                    "this is a recurring event\n" +
                    "\n" +
                    "True\n" +
                    "r1\n" +
                    "04/15/2025\n" +
                    "02:00 AM\n" +
                    "04/15/2025\n" +
                    "03:00 AM\n" +
                    "False\n" +
                    "this is a recurring event\n" +
                    "\n" +
                    "True\n" +
                    "r1\n" +
                    "04/16/2025\n" +
                    "02:00 AM\n" +
                    "04/16/2025\n" +
                    "03:00 AM\n" +
                    "False\n" +
                    "this is a recurring event\n" +
                    "\n" +
                    "True\n" +
                    "r1\n" +
                    "04/22/2025\n" +
                    "02:00 AM\n" +
                    "04/22/2025\n" +
                    "03:00 AM\n" +
                    "False\n" +
                    "this is a recurring event\n" +
                    "\n" +
                    "True\n" +
                    "r1\n" +
                    "04/23/2025\n" +
                    "02:00 AM\n" +
                    "04/23/2025\n" +
                    "03:00 AM\n" +
                    "False\n" +
                    "this is a recurring event\n" +
                    "\n" +
                    "True\n" +
                    "r1\n" +
                    "04/29/2025\n" +
                    "02:00 AM\n" +
                    "04/29/2025\n" +
                    "03:00 AM\n" +
                    "False\n" +
                    "this is a recurring event\n" +
                    "\n" +
                    "True\n" +
                    "r1\n" +
                    "04/30/2025\n" +
                    "02:00 AM\n" +
                    "04/30/2025\n" +
                    "03:00 AM\n" +
                    "False\n" +
                    "this is a recurring event\n" +
                    "\n" +
                    "True\n" +
                    "r2\n" +
                    "04/10/2025\n" +
                    "12:00 AM\n" +
                    "04/10/2025\n" +
                    "12:00 AM\n" +
                    "False\n" +
                    "this is a recurring event with repeat count = 2\n" +
                    "\n" +
                    "False\n" +
                    "r2\n" +
                    "04/11/2025\n" +
                    "12:00 AM\n" +
                    "04/11/2025\n" +
                    "12:00 AM\n" +
                    "False\n" +
                    "this is a recurring event with repeat count = 2\n" +
                    "\n" +
                    "False\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "1\n" +
                    "msg count 1",
            outContent.toString().trim().replace("\r\n", "\n"));

  }

  @Test
  public void testCalendarImportEmpty() {
    controller = new CalendarControllerV3(userService, new StringReader("mode"), appendable,
            mockView);
    controller.abracadabra(new String[0]);
    File calexport = new File(
            "D:\\MSCS - work\\Sem1\\CalendarAppV3\\src\\main\\java\\empty.csv");
    mockView.simulateImportCalendar(calexport);

    assertEquals("No events were imported.", mockView.getLastInfoMessage());

    assertEquals("default calendar created\n" +
                    "Add CalendarViewListener called with controller.CalendarControllerV3\n" +
                    "Make visible called\n" +
                    "1\n" +
                    "updateDropdownCount 1\n" +
                    "2\n" +
                    "Make visible called\n" +
                    "updateDropdownCount 2\n" +
                    "in controller onImportCalendar empty.csv\n" +
                    "fetching active calendar\n" +
                    "Error reading file: java.io.FileNotFoundException: D:\\MSCS - work\\Sem1\\" +
                    "CalendarAppV3\\src\\main\\java\\empty.csv (The system cannot find the file " +
                    "specified)\n" +
                    "empty file\n" +
                    "msg count 1",
            outContent.toString().trim().replace("\r\n", "\n"));

  }

  @Test
  public void testOnAddDuplicateCal() {
    controller = new CalendarControllerV3(userService, new StringReader("mode"), appendable,
            mockView);
    controller.abracadabra(new String[0]);
    assertNotNull(controller);
    assertTrue(mockView.wasMakeVisibleCalled());
    mockView.simulateCalendarSelection("Default Calendar");
    mockView.simulateAddCalendar("cal", "America/New_York");

    mockView.simulateAddCalendar("cal", "America/New_York");

    assertEquals("Calendar 'cal' created successfully.", mockView.getLastInfoMessage());
    assertEquals("Calendar 'cal' already exists.", mockView.getLastErrorMessage());

    assertEquals("default calendar created\n" +
                    "Add CalendarViewListener called with controller.CalendarControllerV3\n" +
                    "Make visible called\n" +
                    "1\n" +
                    "updateDropdownCount 1\n" +
                    "2\n" +
                    "Make visible called\n" +
                    "updateDropdownCount 2\n" +
                    "select calendar Default Calendar\n" +
                    "3\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "1\n" +
                    "add calendar cal America/New_York\n" +
                    "updateDropdownCount 3\n" +
                    "4\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "2\n" +
                    "msg count 1\n" +
                    "add calendar cal America/New_York\n" +
                    "Calendar 'cal' already exists.\n" +
                    "1",
            outContent.toString().trim().replace("\r\n", "\n"));

  }

  @Test
  public void testOnEditCal() {
    controller = new CalendarControllerV3(userService, new StringReader("mode"), appendable,
            mockView);
    controller.abracadabra(new String[0]);
    assertNotNull(controller);
    assertTrue(mockView.wasMakeVisibleCalled());
    mockView.simulateCalendarSelection("Default Calendar");
    mockView.simulateAddCalendar("cal", "America/New_York");

    mockView.simulateEditCalendar("cal", "cal", "Africa/Cairo");

    assertEquals("Calendar updated successfully.", mockView.getLastInfoMessage());
    assertEquals("default calendar created\n" +
                    "Add CalendarViewListener called with controller.CalendarControllerV3\n" +
                    "Make visible called\n" +
                    "1\n" +
                    "updateDropdownCount 1\n" +
                    "2\n" +
                    "Make visible called\n" +
                    "updateDropdownCount 2\n" +
                    "select calendar Default Calendar\n" +
                    "3\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "1\n" +
                    "add calendar cal America/New_York\n" +
                    "updateDropdownCount 3\n" +
                    "4\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "2\n" +
                    "msg count 1\n" +
                    "edit calendar cal cal Africa/Cairo\n" +
                    "updateDropdownCount 4\n" +
                    "5\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "3\n" +
                    "msg count 2",
            outContent.toString().trim().replace("\r\n", "\n"));

  }

  @Test
  public void testOnEditCal2() {
    controller = new CalendarControllerV3(userService, new StringReader("mode"), appendable,
            mockView);
    controller.abracadabra(new String[0]);
    assertNotNull(controller);
    assertTrue(mockView.wasMakeVisibleCalled());

    // simulating to edit a calendar with a name already taken.

    mockView.simulateCalendarSelection("Default Calendar");
    mockView.simulateAddCalendar("cal", "America/New_York");
    mockView.simulateAddCalendar("cal2", "America/New_York");
    mockView.simulateEditCalendar("cal", "cal2",
            "America/New_York");

    assertEquals("Could not update calendar name. A calendar with the name 'cal2' " +
            "may already exist.", mockView.getLastErrorMessage());

    assertEquals("default calendar created\n" +
                    "Add CalendarViewListener called with controller.CalendarControllerV3\n" +
                    "Make visible called\n" +
                    "1\n" +
                    "updateDropdownCount 1\n" +
                    "2\n" +
                    "Make visible called\n" +
                    "updateDropdownCount 2\n" +
                    "select calendar Default Calendar\n" +
                    "3\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "1\n" +
                    "add calendar cal America/New_York\n" +
                    "updateDropdownCount 3\n" +
                    "4\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "2\n" +
                    "msg count 1\n" +
                    "add calendar cal2 America/New_York\n" +
                    "updateDropdownCount 4\n" +
                    "5\n" +
                    "Set eventsMap class java.util.HashMap\n" +
                    "3\n" +
                    "msg count 2\n" +
                    "edit calendar cal cal2 America/New_York\n" +
                    "1",
            outContent.toString().trim().replace("\r\n", "\n"));
  }
}
