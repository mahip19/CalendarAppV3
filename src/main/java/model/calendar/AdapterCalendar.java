package model.calendar;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.TimeZone;

/**
 * This calendar class extends the old calendar implementation while implementing
 * the newer AdvanceCalendar.
 */
public class AdapterCalendar extends CalendarImpl implements AdvanceCalendar {
  private String name;
  private TimeZone timezone;

  /**
   * Getter for name.
   * @return name of calendar.
   */
  public String getName() {
    return this.name;
  }

  /**
   * Setter for name.
   * @param name updated name.
   */
  public void setName(String name) {
    this.name = name;
  }

  /**
   * Getters for timezone.
   * @return the time zone.
   */
  public TimeZone getTimeZone() {
    return this.timezone;
  }

  /**
   * Setter for time zone.
   * @param timezone the new time zone.
   */
  public void setTimeZone(TimeZone timezone) {
    TimeZone oldTimezone = this.timezone;
    this.timezone = timezone;

    // if this calendar has events, we update their time, else do nothing
    if (!this.getEvents().isEmpty()) {
      ZoneId oldZoneId = oldTimezone.toZoneId();
      ZoneId newZoneId = timezone.toZoneId();

      // iterate through all the events
      for (Event event : this.getEvents()) {
        LocalDateTime start = event.getStartDateTime();
        LocalDateTime end = event.getEndDateTime();

        ZonedDateTime startZoned = start.atZone(oldZoneId);
        ZonedDateTime endZoned = end.atZone(oldZoneId);

        // to new time zone
        ZonedDateTime newStartZoned = startZoned.withZoneSameInstant(newZoneId);
        ZonedDateTime newEndZoned = endZoned.withZoneSameInstant(newZoneId);

        // update event times
        // System.out.println("event: " + event.getName() + " " + event.getStartDateTime()
        //         + " " + event.getEndDateTime());
        // System.out.println("updated start: " + newStartZoned.toLocalDateTime() + " end: "
        //         + newEndZoned.toLocalDateTime());
        event.setStartDateTime(newStartZoned.toLocalDateTime());
        event.setEndDateTime(newEndZoned.toLocalDateTime());
        // System.out.println("event times set");
      }
    }
  }
}