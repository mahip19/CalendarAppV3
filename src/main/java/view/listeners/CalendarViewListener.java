package view.listeners;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Map;

/**
 * Interface for listening to calendar view events.
 * Implements the Observer pattern to decouple the view from the controller.
 */
public interface CalendarViewListener {
  /**
   * Called when a calendar is selected from the dropdown.
   * @param calendarName The name of the selected calendar
   */
  void onCalendarSelected(String calendarName);

  /**
   * Called when the add calendar button is clicked.
   * @param name The name of the new calendar
   * @param timezone The timezone for the new calendar
   */
  void onAddCalendar(String name, String timezone);

  /**
   * Called when the month is changed.
   * @param newMonth The new month being displayed
   */
  void onMonthChanged(YearMonth newMonth);

  /**
   * Called when a day is selected.
   * @param date The selected date
   */
  void onDaySelected(LocalDate date);

  /**
   * Called when an event is to be added.
   * @param date The date for the new event
   * @param eventDetails The details of the event
   */
  void onAddEvent(LocalDate date, Map<String, Object> eventDetails);

  /**
   * Called when an event is to be edited.
   * @param eventName The name of the event to edit
   * @param start event start time
   * @param end event end time
   */
  void onEditEvent(String eventName, LocalDateTime start, LocalDateTime end,
                   Map<String, Object> updatedEventDetails);

  /**
   * Called when a calendar is to be imported.
   * @param file The file to import
   */
  void onImportCalendar(File file);

  /**
   * Called when the active calendar is to be exported.
   */
  void onExportCalendar(String filename);
}