
package view;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import model.calendar.Calendar;
import model.calendar.Event;
import view.listeners.CalendarViewListener;

/**
 * A mock implementation of the IView interface for testing purposes.
 * <p>
 * This class provides a non-GUI implementation of the view interface that tracks method calls,
 * stores parameters, and simulates user interactions. It enables unit testing of controllers
 * and other components that interact with the view without requiring an actual graphical interface.
 * <p>
 * Key features:
 * - Tracks method invocations with counters and flags
 * - Stores parameters passed to view methods for later verification
 * - Provides simulation methods for triggering listener callbacks
 * - Maintains a collection of registered listeners
 * - Offers reset functionality for test isolation
 * <p>
 * This mock is particularly useful for verifying controller behavior in response to
 * user interface events and ensuring proper communication between system components.
 */
public class MockView implements IView {
  private boolean makeVisibleCalled = false;
  private boolean updateCalendarViewCalled = false;
  private String lastErrorMessage = null;
  private String lastInfoMessage = null;
  private Calendar activeCalendar = null;
  private Map<LocalDate, List<Event>> eventsMap = null;
  private List<Calendar> calendarsForDropdown = null;
  private final List<CalendarViewListener> listeners = new ArrayList<>();
  private int errorMessageCount = 0;
  private int infoMessageCount = 0;
  private int setActiveCalendarCount = 0;
  private int updateCalendarViewCount = 0;
  private int updateDropdownCount = 0;

// todo: add comments to methods

  public void makeVisible() {
    System.out.println("Make visible called");
    this.makeVisibleCalled = true;
  }

  public void updateCalendarView() {
    this.updateCalendarViewCalled = true;
    ++this.updateCalendarViewCount;
    System.out.println(this.updateCalendarViewCount);
  }

  public void showErrorMessage(String message) {
    this.lastErrorMessage = message;
    ++this.errorMessageCount;
    System.out.println(this.errorMessageCount);
  }

  public void showMessage(String message) {
    this.lastInfoMessage = message;
    ++this.infoMessageCount;
    System.out.println("msg count " + this.infoMessageCount);
  }

  public void setActiveCalendar(Calendar calendar) {
    this.activeCalendar = calendar;
    ++this.setActiveCalendarCount;
    System.out.println(this.setActiveCalendarCount);
  }

  public void setEventsMap(Map<LocalDate, List<Event>> eventsMap) {
    System.out.println("Set eventsMap " + eventsMap.getClass());
    this.eventsMap = eventsMap;
  }

  public void updateCalendarDropdown(List<Calendar> calendars) {
    this.calendarsForDropdown = calendars;
    ++updateDropdownCount;
    System.out.println("updateDropdownCount " + this.updateDropdownCount);
  }

  public void addCalendarViewListener(CalendarViewListener listener) {
    System.out.println("Add CalendarViewListener called with " + listener.getClass().getName());
    if (!this.listeners.contains(listener)) {
      this.listeners.add(listener);
    }

  }

  public Calendar getActiveCalendar() {
    System.out.println("fetching active calendar");
    return this.activeCalendar;
  }

  public void simulateCalendarSelection(String calendarName) {
    System.out.println("select calendar " + calendarName);

    for(CalendarViewListener listener : this.listeners) {
      listener.onCalendarSelected(calendarName);
    }

  }

  public void simulateAddCalendar(String calendarName, String timezone) {
    System.out.println("add calendar " + calendarName + " " + timezone);

    for(CalendarViewListener listener : this.listeners) {
      listener.onAddCalendar(calendarName, timezone);
    }
  }

  public void simulateEditCalendar(String calendarName, String newname, String timezone) {
    System.out.println("edit calendar " + calendarName + " " + newname + " " + timezone);

    for(CalendarViewListener listener : this.listeners) {
      listener.onEditCalendar(calendarName, newname, timezone);
    }
  }

  public void simulateAddEvent(LocalDate date, Map<String, Object> eventDetails) {
    for(CalendarViewListener listener : this.listeners) {
      listener.onAddEvent(date, eventDetails);
    }

  }

  public void simulateEditEvent(String eventName, LocalDateTime start, LocalDateTime end,
                                Map<String, Object> updatedDetails) {
    System.out.println("editing event: " + eventName + " " + start + " " + end);

    for(CalendarViewListener listener : this.listeners) {
      listener.onEditEvent(eventName, start, end, updatedDetails);
    }

  }

  public void simulateMonthChange(YearMonth newMonth) {
    System.out.println("month change " + newMonth.toString());

    for(CalendarViewListener listener : this.listeners) {
      listener.onMonthChanged(newMonth);
    }

  }

  public void simulateImportCalendar(File file) {
    for(CalendarViewListener listener : this.listeners) {
      listener.onImportCalendar(file);
    }

  }

  public void simulateExportCalendar(String filename) {
    System.out.println("export cal to " + filename);
    for(CalendarViewListener listener : this.listeners) {
      listener.onExportCalendar(filename);
    }
  }

  public boolean wasMakeVisibleCalled() {
    return this.makeVisibleCalled;
  }

  public boolean wasUpdateCalendarViewCalled() {
    return this.updateCalendarViewCalled;
  }

  public String getLastErrorMessage() {
    return this.lastErrorMessage;
  }

  public String getLastInfoMessage() {
    return this.lastInfoMessage;
  }

  public Calendar getActiveCalendarSet() {
    return this.activeCalendar;
  }

  public Map<LocalDate, List<Event>> getEventsMap() {
    return this.eventsMap;
  }

  public List<Calendar> getCalendarsForDropdown() {
    return this.calendarsForDropdown;
  }

  public List<CalendarViewListener> getRegisteredListeners() {
    return new ArrayList(this.listeners);
  }

  public int getErrorMessageCount() {
    return this.errorMessageCount;
  }

  public int getInfoMessageCount() {
    return this.infoMessageCount;
  }

  public int getSetActiveCalendarCount() {
    return this.setActiveCalendarCount;
  }

  public int getUpdateCalendarViewCount() {
    return this.updateCalendarViewCount;
  }

  public int getUpdateDropdownCount() {
    return updateDropdownCount;
  }

  public void reset() {
    this.makeVisibleCalled = false;
    this.updateCalendarViewCalled = false;
    this.lastErrorMessage = null;
    this.lastInfoMessage = null;
    this.activeCalendar = null;
    this.eventsMap = null;
    this.calendarsForDropdown = null;
    this.errorMessageCount = 0;
    this.infoMessageCount = 0;
    this.setActiveCalendarCount = 0;
    this.updateCalendarViewCount = 0;
    this.updateDropdownCount = 0;
  }
}
