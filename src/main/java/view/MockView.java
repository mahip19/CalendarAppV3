package view;

import model.calendar.Calendar;
import model.calendar.Event;
import view.listeners.CalendarViewListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * A mock implementation of IView for testing purposes.
 * This class tracks method calls and parameters without creating actual GUI components.
 */
public class MockView implements IView {
  // Tracking variables for method calls
  private boolean makeVisibleCalled = false;
  private boolean updateCalendarViewCalled = false;
  private String lastErrorMessage = null;
  private String lastInfoMessage = null;
  private Calendar activeCalendar = null;
  private Map<LocalDate, List<Event>> eventsMap = null;
  private List<Calendar> calendarsForDropdown = null;

  // Keep track of listeners
  private final List<CalendarViewListener> listeners = new ArrayList<>();

  // Track notification counts for testing
  private int errorMessageCount = 0;
  private int infoMessageCount = 0;
  private int setActiveCalendarCount = 0;
  private int updateCalendarViewCount = 0;
  private int updateDropdownCount = 0;

  @Override
  public void makeVisible() {
    makeVisibleCalled = true;
  }

  @Override
  public void updateCalendarView() {
    updateCalendarViewCalled = true;
    updateCalendarViewCount++;
  }

  @Override
  public void showErrorMessage(String message) {
    lastErrorMessage = message;
    errorMessageCount++;
  }

  @Override
  public void showMessage(String message) {
    lastInfoMessage = message;
    infoMessageCount++;
  }

  @Override
  public void setActiveCalendar(Calendar calendar) {
    this.activeCalendar = calendar;
    setActiveCalendarCount++;
  }

  @Override
  public void setEventsMap(Map<LocalDate, List<Event>> eventsMap) {
    this.eventsMap = eventsMap;
  }

  @Override
  public void updateCalendarDropdown(List<Calendar> calendars) {
    this.calendarsForDropdown = calendars;
    updateDropdownCount++;
  }

  @Override
  public void addCalendarViewListener(CalendarViewListener listener) {
    if (!listeners.contains(listener)) {
      listeners.add(listener);
    }
  }

  @Override
  public Calendar getActiveCalendar() {
    return activeCalendar;
  }

  // Helper methods to simulate user actions in tests

  /**
   * Simulates selecting a calendar from the dropdown.
   */
  public void simulateCalendarSelection(String calendarName) {
    for (CalendarViewListener listener : listeners) {
      listener.onCalendarSelected(calendarName);
    }
  }

  /**
   * Simulates adding a new calendar.
   */
  public void simulateAddCalendar(String calendarName, String timezone) {
    for (CalendarViewListener listener : listeners) {
      listener.onAddCalendar(calendarName, timezone);
    }
  }

  /**
   * Simulates adding a new event.
   */
  public void simulateAddEvent(LocalDate date, Map<String, Object> eventDetails) {
    for (CalendarViewListener listener : listeners) {
      listener.onAddEvent(date, eventDetails);
    }
  }

  /**
   * Simulates editing an event.
   */
  public void simulateEditEvent(String eventName, LocalDateTime start, LocalDateTime end,
                                Map<String, Object> updatedDetails) {
    for (CalendarViewListener listener : listeners) {
      listener.onEditEvent(eventName, start, end, updatedDetails);
    }
  }

  /**
   * Simulates changing the month.
   */
  public void simulateMonthChange(YearMonth newMonth) {
    for (CalendarViewListener listener : listeners) {
      listener.onMonthChanged(newMonth);
    }
  }

  /**
   * Simulates importing a calendar.
   */
  public void simulateImportCalendar(java.io.File file) {
    for (CalendarViewListener listener : listeners) {
      listener.onImportCalendar(file);
    }
  }

  /**
   * Simulates exporting a calendar.
   */
  public void simulateExportCalendar(String filename) {
    for (CalendarViewListener listener : listeners) {
      listener.onExportCalendar(filename);
    }
  }

  // Getter methods for verifying method calls and parameters in tests.

  public boolean wasMakeVisibleCalled() {
    return makeVisibleCalled;
  }

  public boolean wasUpdateCalendarViewCalled() {
    return updateCalendarViewCalled;
  }

  public String getLastErrorMessage() {
    return lastErrorMessage;
  }

  public String getLastInfoMessage() {
    return lastInfoMessage;
  }

  public Calendar getActiveCalendarSet() {
    return activeCalendar;
  }

  public Map<LocalDate, List<Event>> getEventsMap() {
    return eventsMap;
  }

  public List<Calendar> getCalendarsForDropdown() {
    return calendarsForDropdown;
  }

  public List<CalendarViewListener> getRegisteredListeners() {
    return new ArrayList<>(listeners);
  }

  public int getErrorMessageCount() {
    return errorMessageCount;
  }

  public int getInfoMessageCount() {
    return infoMessageCount;
  }

  public int getSetActiveCalendarCount() {
    return setActiveCalendarCount;
  }

  public int getUpdateCalendarViewCount() {
    return updateCalendarViewCount;
  }

  public int getUpdateDropdownCount() {
    return updateDropdownCount;
  }

  // Method to reset all tracking variables for fresh tests

  /**
   * This method resets the flags of mock view.
   */
  public void reset() {
    makeVisibleCalled = false;
    updateCalendarViewCalled = false;
    lastErrorMessage = null;
    lastInfoMessage = null;
    activeCalendar = null;
    eventsMap = null;
    calendarsForDropdown = null;

    errorMessageCount = 0;
    infoMessageCount = 0;
    setActiveCalendarCount = 0;
    updateCalendarViewCount = 0;
    updateDropdownCount = 0;

    // Don't clear listeners as they might be needed across tests
  }
}