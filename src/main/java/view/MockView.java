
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

  /**
   * Makes the view visible to the user and logs this action.
   * This is a mock implementation that sets a flag to indicate the method was called.
   */
  public void makeVisible() {
    System.out.println("Make visible called");
    makeVisibleCalled = true;
  }

  /**
   * Updates the calendar view with the current data.
   * Increments the update counter and sets a flag indicating this method was called.
   */
  public void updateCalendarView() {
    updateCalendarViewCalled = true;
    ++updateCalendarViewCount;
    System.out.println(updateCalendarViewCount);
  }

  /**
   * Displays an error message to the user.
   * In this mock implementation, the message is stored for later verification
   * and the error message counter is incremented.
   *
   * @param message The error message to be displayed
   */
  public void showErrorMessage(String message) {
    lastErrorMessage = message;
    ++errorMessageCount;
    System.out.println(errorMessageCount);
  }

  /**
   * Displays an informational message to the user.
   * This mock implementation stores the message for later verification
   * and increments the info message counter.
   *
   * @param message The informational message to be displayed
   */
  public void showMessage(String message) {
    lastInfoMessage = message;
    ++infoMessageCount;
    System.out.println("msg count " + infoMessageCount);
  }

  /**
   * Sets the active calendar in the view.
   * Stores the calendar for later verification and increments the counter
   * tracking how many times this method has been called.
   *
   * @param calendar The calendar to set as active
   */
  public void setActiveCalendar(Calendar calendar) {
    activeCalendar = calendar;
    ++setActiveCalendarCount;
    System.out.println(setActiveCalendarCount);
  }

  /**
   * Sets the events map to be displayed in the calendar view.
   * This mock implementation stores the map for later verification.
   *
   * @param eventsMap A map of dates to lists of events occurring on those dates
   */
  public void setEventsMap(Map<LocalDate, List<Event>> eventsMap) {
    System.out.println("Set eventsMap " + eventsMap.getClass());
    this.eventsMap = eventsMap;
  }

  /**
   * Updates the calendar dropdown with a list of available calendars.
   * Stores the calendar list for later verification and increments the update counter.
   *
   * @param calendars The list of calendars to display in the dropdown
   */
  public void updateCalendarDropdown(List<Calendar> calendars) {
    this.calendarsForDropdown = calendars;
    ++updateDropdownCount;
    System.out.println("updateDropdownCount " + this.updateDropdownCount);
  }

  /**
   * Registers a listener for calendar view events.
   * Adds the listener to the collection if it's not already present.
   *
   * @param listener The calendar view listener to register
   */
  public void addCalendarViewListener(CalendarViewListener listener) {
    System.out.println("Add CalendarViewListener called with " + listener.getClass().getName());
    if (!this.listeners.contains(listener)) {
      this.listeners.add(listener);
    }

  }

  /**
   * Retrieves the currently active calendar.
   *
   * @return The active calendar
   */
  public Calendar getActiveCalendar() {
    System.out.println("fetching active calendar");
    return this.activeCalendar;
  }

  /**
   * Simulates a user selecting a calendar from the dropdown.
   * Notifies all registered listeners about this selection.
   *
   * @param calendarName The name of the selected calendar
   */
  public void simulateCalendarSelection(String calendarName) {
    System.out.println("select calendar " + calendarName);
    for (CalendarViewListener listener : this.listeners) {
      listener.onCalendarSelected(calendarName);
    }
  }

  /**
   * Simulates a user adding a new calendar.
   * Notifies all registered listeners about this action.
   *
   * @param calendarName The name of the new calendar
   * @param timezone     The timezone for the new calendar
   */
  public void simulateAddCalendar(String calendarName, String timezone) {
    System.out.println("add calendar " + calendarName + " " + timezone);
    for (CalendarViewListener listener : this.listeners) {
      listener.onAddCalendar(calendarName, timezone);
    }
  }

  /**
   * Simulates a user editing an existing calendar.
   * Notifies all registered listeners about this action.
   *
   * @param calendarName The current name of the calendar
   * @param newname      The new name for the calendar
   * @param timezone     The new timezone for the calendar
   */
  public void simulateEditCalendar(String calendarName, String newname, String timezone) {
    System.out.println("edit calendar " + calendarName + " " + newname + " " + timezone);
    for (CalendarViewListener listener : this.listeners) {
      listener.onEditCalendar(calendarName, newname, timezone);
    }
  }

  /**
   * Simulates a user adding a new event to the calendar.
   * Notifies all registered listeners about this action.
   *
   * @param date         The date for the new event
   * @param eventDetails A map containing the details of the event
   */
  public void simulateAddEvent(LocalDate date, Map<String, Object> eventDetails) {
    for (CalendarViewListener listener : this.listeners) {
      listener.onAddEvent(date, eventDetails);
    }
  }

  /**
   * Simulates a user editing an existing event.
   * Notifies all registered listeners about this action.
   *
   * @param eventName      The name of the event to edit
   * @param start          The original start time of the event
   * @param end            The original end time of the event
   * @param updatedDetails A map containing the updated details of the event
   */
  public void simulateEditEvent(String eventName, LocalDateTime start, LocalDateTime end,
                                Map<String, Object> updatedDetails) {
    System.out.println("editing event: " + eventName + " " + start + " " + end);
    for (CalendarViewListener listener : this.listeners) {
      listener.onEditEvent(eventName, start, end, updatedDetails);
    }
  }

  /**
   * Simulates a user changing the displayed month in the calendar.
   * Notifies all registered listeners about this action.
   *
   * @param newMonth The newly selected month
   */
  public void simulateMonthChange(YearMonth newMonth) {
    System.out.println("month change " + newMonth.toString());
    for (CalendarViewListener listener : this.listeners) {
      listener.onMonthChanged(newMonth);
    }
  }

  /**
   * Simulates a user importing a calendar from a file.
   * Notifies all registered listeners about this action.
   *
   * @param file The file containing the calendar to import
   */
  public void simulateImportCalendar(File file) {
    for (CalendarViewListener listener : this.listeners) {
      listener.onImportCalendar(file);
    }
  }

  /**
   * Simulates a user exporting a calendar to a file.
   * Notifies all registered listeners about this action.
   *
   * @param filename The name of the file to export the calendar to
   */
  public void simulateExportCalendar(String filename) {
    System.out.println("export cal to " + filename);
    for (CalendarViewListener listener : this.listeners) {
      listener.onExportCalendar(filename);
    }
  }

  /**
   * Checks whether the makeVisible method has been called.
   *
   * @return true if makeVisible has been called, false otherwise
   */
  public boolean wasMakeVisibleCalled() {
    return this.makeVisibleCalled;
  }

  /**
   * Checks whether the updateCalendarView method has been called.
   *
   * @return true if updateCalendarView has been called, false otherwise
   */
  public boolean wasUpdateCalendarViewCalled() {
    return this.updateCalendarViewCalled;
  }

  /**
   * Retrieves the last error message displayed to the user.
   *
   * @return The last error message, or null if no error message has been displayed
   */
  public String getLastErrorMessage() {
    return this.lastErrorMessage;
  }

  /**
   * Retrieves the last informational message displayed to the user.
   *
   * @return The last informational message, or null if no message has been displayed
   */
  public String getLastInfoMessage() {
    return this.lastInfoMessage;
  }

  /**
   * Retrieves the calendar that was set as active.
   *
   * @return The active calendar, or null if no calendar has been set
   */
  public Calendar getActiveCalendarSet() {
    return this.activeCalendar;
  }

  /**
   * Retrieves the events map that was set for display.
   *
   * @return The events map, or null if no events map has been set
   */
  public Map<LocalDate, List<Event>> getEventsMap() {
    return this.eventsMap;
  }

  /**
   * Retrieves the number of times showErrorMessage has been called.
   *
   * @return The error message counter
   */
  public int getInfoMessageCount() {
    return this.infoMessageCount;
  }

  /**
   * Retrieves the number of times showMessage has been called.
   *
   * @return The info message counter
   */
  public int getUpdateDropdownCount() {
    return updateDropdownCount;
  }

  /**
   * Resets all counters, flags, and stored values to their initial state.
   * This allows the mock to be reused across multiple test cases.
   */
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
