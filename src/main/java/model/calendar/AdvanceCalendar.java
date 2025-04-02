package model.calendar;

import java.util.TimeZone;

/**
 * This advance calendar interface represents the newer version of Calendar.
 * This calendar will have a name and a timezone along with added functionalities.
 */
public interface AdvanceCalendar extends Calendar {
  /**
   * Getter for name.
   * @return name of calendar.
   */
  String getName();

  /**
   * Setter for name.
   * @param name updated name.
   */
  void setName(String name);

  /**
   * Getters for timezone.
   * @return the time zone.
   */
  TimeZone getTimeZone();

  /**
   * Setter for time zone.
   * @param timezone the new time zone.
   */
  void setTimeZone(TimeZone timezone);
}
