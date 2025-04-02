import org.junit.Before;
import org.junit.Test;

import java.time.LocalDateTime;
import java.util.TimeZone;

import controller.service.CalendarService;
import controller.service.CalendarServiceImpl;
import controller.service.UserService;
import controller.service.UserServiceImpl;
import model.calendar.Calendar;
import model.calendar.Event;
import model.calendar.EventFactory;
import model.user.User;
import model.user.UserImpl;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * This test file tests methods of user service class which carries out the responsibility of
 * connecting controller with model.
 */
public class TestForUserService {
  User user;
  UserService userService;

  @Before
  public void setUp() throws Exception {
    user = new UserImpl();
    userService = new UserServiceImpl(user);
  }

  @Test
  public void testUserService() {
    assertTrue(userService.createCalendar("cal", TimeZone.getTimeZone("Asia/Kolkata")));
    assertFalse(userService.createCalendar("cal", TimeZone.getTimeZone("Asia/Kolkata")));
    assertFalse(userService.createCalendar("", TimeZone.getTimeZone("Asia/Kolkata")));
  }

  @Test
  public void testUserServiceUseCal() {
    assertNull(userService.useCalendar("no cal"));
    assertTrue(userService.createCalendar("cal", TimeZone.getTimeZone("Asia/Kolkata")));
    assertNotNull(userService.useCalendar("cal"));
  }

  @Test
  public void testUserServiceUseCal2() {
    assertTrue(userService.createCalendar("cal", TimeZone.getTimeZone("Asia/Kolkata")));
    assertNotNull(userService.useCalendar("cal"));
    assertFalse(userService.editCalendar(null, "name", "updatedname"));
    assertFalse(userService.editCalendar("cal", "name", ""));
    assertTrue(userService.editCalendar("cal", "name", "updatedname"));
  }

  @Test
  public void testUserServiceUseCal3() {
    assertTrue(userService.createCalendar("cal1", TimeZone.getTimeZone("Asia/Kolkata")));
    assertTrue(userService.createCalendar("cal for test", TimeZone.getTimeZone("Asia/Kolkata")));

    LocalDateTime startDateTime = LocalDateTime.of(2025, 1, 1, 8, 0);
    LocalDateTime endDateTime = startDateTime.plusHours(1);
    assertFalse(userService.copySingleEvent("event1", startDateTime,
            "cal1", startDateTime));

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

    Calendar cal = (userService.useCalendar("cal1"));
    CalendarService calService = new CalendarServiceImpl(cal);
    calService.createEvent(event, true);

    assertFalse(userService.copySingleEvent("event2", startDateTime,
            "cal for test", startDateTime));
    assertTrue(userService.copySingleEvent("event1", startDateTime,
            "cal for test", startDateTime));
  }

  @Test
  public void testUserServiceCopyOnDate() {
    assertTrue(userService.createCalendar("cal1", TimeZone.getTimeZone("Asia/Kolkata")));
    assertTrue(userService.createCalendar("cal for test", TimeZone.getTimeZone("Asia/Kolkata")));

    LocalDateTime startDateTime = LocalDateTime.of(2025, 1, 1, 8, 0);
    LocalDateTime endDateTime = startDateTime.plusHours(1);
    assertFalse(userService.copyEventsOnDate(startDateTime.toLocalDate(),
            "cal1", startDateTime.toLocalDate()));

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

    Calendar cal = (userService.useCalendar("cal1"));
    CalendarService calService = new CalendarServiceImpl(cal);
    calService.createEvent(event, true);
    calService.createEvent(event2, true);
    calService.createEvent(event3, true);


    assertTrue(userService.copyEventsOnDate(startDateTime.toLocalDate(),
            "cal for test", startDateTime.toLocalDate()));
  }

  @Test
  public void testUserServiceCopyRange() {
    assertTrue(userService.createCalendar("cal1", TimeZone.getTimeZone("Asia/Kolkata")));
    assertTrue(userService.createCalendar("cal for test", TimeZone.getTimeZone("Asia/Kolkata")));

    LocalDateTime startDateTime = LocalDateTime.of(2025, 1, 1, 8, 0);
    LocalDateTime endDateTime = startDateTime.plusHours(1);
    assertFalse(userService.copyEventsInDateRange(startDateTime.toLocalDate(),
            endDateTime.toLocalDate(),
            "cal1", startDateTime.toLocalDate()));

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

    Calendar cal = (userService.useCalendar("cal1"));
    CalendarService calService = new CalendarServiceImpl(cal);
    calService.createEvent(event, true);
    calService.createEvent(event2, true);
    calService.createEvent(event3, true);


    assertTrue(userService.copyEventsInDateRange(startDateTime.toLocalDate(),
            startDateTime.toLocalDate().plusDays(3),
            "cal for test", startDateTime.toLocalDate()));
  }

  @Test
  public void testUserBusy() {
    user = new UserImpl();
    userService = new UserServiceImpl(user);
    assertTrue(userService.createCalendar("cal1", TimeZone.getTimeZone("Asia/Kolkata")));
    assertTrue(userService.createCalendar("cal for test", TimeZone.getTimeZone("Asia/Kolkata")));

    LocalDateTime startDateTime = LocalDateTime.of(2025, 1, 1, 8, 0);
    LocalDateTime endDateTime = startDateTime.plusHours(1);
    assertFalse(userService.isUsingACalendar());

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

    Calendar cal = (userService.useCalendar("cal1"));
    CalendarService calService = new CalendarServiceImpl(cal);
    calService.createEvent(event, true);
    calService.createEvent(event2, true);
    calService.createEvent(event3, true);


    assertTrue(userService.isUsingACalendar());
  }
}
