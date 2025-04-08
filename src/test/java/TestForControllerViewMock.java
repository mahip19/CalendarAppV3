import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertNotNull;


import java.io.File;
import java.io.StringReader;
import java.io.StringWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import controller.CalendarControllerV3;
import controller.service.UserService;
import controller.service.UserServiceImpl;
import model.calendar.CalendarImpl;
import model.user.User;
import model.user.UserImpl;
import view.MockView;

/**
 * This file tests mock view with controller to make sure controller callbacks are called
 * when required.
 */
public class TestForControllerViewMock {
  private MockView mockView;

  @Before
  public void setUp() {
    mockView = new MockView();
    User model = new UserImpl();
    UserService userService = new UserServiceImpl(model); // Or create a mock user service
    CalendarControllerV3 controller = new CalendarControllerV3(userService,
            new StringReader(""), new StringWriter(), mockView);

    // Reset the mock before each test
    mockView.reset();
  }

  @Test
  public void testAddCalendar() {
    // Act - simulate adding a calendar
    mockView.simulateAddCalendar("Test Calendar", "America/New_York");

    // Assert
    assertTrue("View should be updated after adding calendar",
            mockView.wasUpdateCalendarViewCalled());
    assertNotNull("Active calendar should be set", mockView.getActiveCalendarSet());
    assertEquals("Calendar dropdown should be updated", 1,
            mockView.getUpdateDropdownCount());
  }

  @Test
  public void testAddEvent() {
    // Arrange - create a calendar first
    //mockView.simulateAddCalendar("Test Calendar", "America/New_York");
    //mockView.reset(); // Reset tracking for the next action
    mockView.setActiveCalendar(new CalendarImpl());
    // Act - simulate adding an event
    LocalDate today = LocalDate.now();
    LocalDateTime start = today.atStartOfDay();
    LocalDateTime end = start.plusHours(1);
    Map<String, Object> eventDetails = new HashMap<>();
    eventDetails.put("title", "Test Event");
    eventDetails.put("start", start);
    eventDetails.put("end", end);
    eventDetails.put("description", "Test Description");
    eventDetails.put("allday", false);
    eventDetails.put("public", false);
    eventDetails.put("repeats", false);
    eventDetails.put("location", "");

    mockView.simulateAddEvent(today, eventDetails);

    // Assert
    assertTrue("View should be updated after adding event",
            mockView.wasUpdateCalendarViewCalled());
    assertNotNull("Events map should be set", mockView.getEventsMap());
    assertTrue("Success message should be shown",
            mockView.getInfoMessageCount() > 0);
  }

  @Test
  public void testEditEvent() {
    // create a calendar and an event
    //mockView.simulateAddCalendar("Test Calendar", "America/New_York");
    mockView.setActiveCalendar(new CalendarImpl());
    LocalDate today = LocalDate.now();
    LocalDateTime start = today.atStartOfDay();
    LocalDateTime end = start.plusHours(1);

    Map<String, Object> eventDetails = new HashMap<>();
    eventDetails.put("title", "Original Event");
    eventDetails.put("start", start);
    eventDetails.put("end", end);

    mockView.simulateAddEvent(today, eventDetails);
    //mockView.reset(); // Reset

    // simulate editing the event
    Map<String, Object> updatedDetails = new HashMap<>();
    updatedDetails.put("name", "Updated Event");
    updatedDetails.put("start", start);
    updatedDetails.put("end", end.plusHours(1));

    mockView.simulateEditEvent("Original Event", start, end, updatedDetails);

    assertTrue("View should be updated after editing event",
            mockView.wasUpdateCalendarViewCalled());
    assertNotNull("Events map should be set", mockView.getEventsMap());
    assertTrue("Success message should be shown",
            mockView.getInfoMessageCount() > 0);
  }

  @Test
  public void testExportCalendar() {
    // create a calendar to export
    mockView.setActiveCalendar(new CalendarImpl());
    // simulate adding an event
    LocalDate today = LocalDate.now();
    LocalDateTime start = today.atStartOfDay();
    LocalDateTime end = start.plusHours(1);
    Map<String, Object> eventDetails = new HashMap<>();
    eventDetails.put("title", "Test Event");
    eventDetails.put("start", start);
    eventDetails.put("end", end);
    eventDetails.put("description", "Test Description");
    eventDetails.put("allday", false);
    eventDetails.put("public", false);
    eventDetails.put("repeats", false);
    eventDetails.put("location", "");

    mockView.simulateAddEvent(today, eventDetails);

    // simulate exporting the calendar
    String filename = "test_export.csv";
    mockView.simulateExportCalendar(filename);

    assertTrue("Success message should be shown",
            mockView.getInfoMessageCount() > 0);
    assertTrue("Success message should mention export or path",
            mockView.getLastInfoMessage().contains("exported") ||
                    mockView.getLastInfoMessage().contains("Calendar"));
  }

  @Test
  public void testImportCalendar() {
    // set up a calendar to import into
    mockView.setActiveCalendar(new CalendarImpl());
    //mockView.reset(); // Reset tracking counters

    // Create a test file
    File testFile = new File(
        "D:\\MSCS - work\\Sem1\\CalendarAppV3\\src\\main\\java\\dekh.csv");

    // simulate importing a calendar
    mockView.simulateImportCalendar(testFile);

    assertTrue("View should be updated after importing calendar",
            mockView.wasUpdateCalendarViewCalled());
    assertNotNull("Events map should be set after import",
            mockView.getEventsMap());
    assertTrue("Success message should be shown",
            mockView.getInfoMessageCount() > 0);
    assertTrue("Success message should mention import",
            mockView.getLastInfoMessage().contains("imported"));
  }

  @Test
  public void testControllerListeners() {
    mockView.setActiveCalendar(new CalendarImpl());
    // onCalendarSelected
    // onCalendarAdded
    // onMonthChanged
    // onAddEvent
    // onEditEvent
    // onImportCalendar
    // onExportCalendar
  }

}