package view;

import model.calendar.AdapterCalendar;
import model.calendar.Calendar;

/**
 * Utility class for calendar-related operations.
 */
public class CalendarUtils {
  /**
   * Gets the name of a calendar.
   * @param calendar The calendar
   * @return The name of the calendar
   */
  public static String getCalendarName(Calendar calendar) {
    if (calendar instanceof AdapterCalendar) {
      return ((AdapterCalendar) calendar).getName();
    }
    return calendar.toString();
  }
}