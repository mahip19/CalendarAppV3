package view;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import model.calendar.Calendar;
import model.calendar.Event;
import view.listeners.CalendarViewListener;

/**
 * Interface defining the contract for Calendar View components.
 * Follows the Interface Segregation Principle by providing a focused interface.
 */
public interface IView {
  /**
   * Makes the view visible to the user.
   */
  void makeVisible();

  /**
   * Updates the calendar display.
   */
  void updateCalendarView();

  /**
   * Displays an error message.
   * @param message The error message to display
   */
  void showErrorMessage(String message);

  /**
   * Displays an informational message.
   * @param message The message to display
   */
  void showMessage(String message);

  /**
   * Sets the active calendar to be displayed.
   * @param calendar The calendar to set as active
   */
  void setActiveCalendar(Calendar calendar);

  /**
   * Sets the map of events organized by date.
   * @param eventsMap A map of dates to lists of events
   */
  void setEventsMap(Map<LocalDate, List<Event>> eventsMap);

  /**
   * Updates the dropdown of available calendars.
   * @param calendars The list of available calendars
   */
  void updateCalendarDropdown(List<Calendar> calendars);

  /**
   * Gets the currently active calendar.
   * @return The active calendar
   */
  Calendar getActiveCalendar();

  /**
   * Adds a listener for calendar view events.
   * @param listener The listener to add
   */
  void addCalendarViewListener(CalendarViewListener listener);

  /**
   * Removes a listener for calendar view events.
   * @param listener The listener to remove
   */
  void removeCalendarViewListener(CalendarViewListener listener);
}