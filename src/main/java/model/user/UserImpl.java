package model.user;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.TimeZone;

import model.calendar.AdapterCalendar;
import model.calendar.Calendar;
import model.calendar.Event;
import model.calendar.EventFactory;

/**
 * Implementation of the User interface that manages calendars and their events.
 * This class maintains a list of calendars and tracks the currently active calendar,
 * providing methods to create, select, and edit calendars, as well as copy events
 * between calendars with timezone adjustments.
 */
public class UserImpl implements User {
  private final List<AdapterCalendar> calendarList;
  private Calendar calendar;

  public UserImpl() {
    calendarList = new ArrayList<AdapterCalendar>();
    calendar = new AdapterCalendar();
  }

  @Override
  public AdapterCalendar createCalendar(String name, TimeZone timeZone) {
    //System.out.println("total calendars created: " + calendarList.size());
    if (name == null || name.isEmpty()) {
      // System.out.println("name is null");
      return null;
    }
    if (invalidTimeZone(timeZone)) {
      return null;
    }
    AdapterCalendar ac = new AdapterCalendar();
    ac.setName(name);
    ac.setTimeZone(timeZone);
    calendar = ac;
    if (calendarList.isEmpty()) {
      //System.out.println("list was empty");
      calendarList.add(ac);
      return ac;
    }

    for (AdapterCalendar calendar1 : calendarList) {
      if (calendar1.getName().equals(name)) {
        //System.out.println("calendar with same name already exists");
        return null;
      }
    }
    calendarList.add(ac);
    //System.out.println("now total calendars " + calendarList.size());
    return ac;
  }

  @Override
  public AdapterCalendar useCalendar(String calendarName) {
    if (calendarList.isEmpty()) {
      //System.out.println("User has no calendars. Create one before using one.");
      return null;
    }
    for (AdapterCalendar cal : calendarList) {
      //System.out.println("cal " + cal.getName() + "with events " + cal.events);
      if (cal.getName().equals(calendarName)) {
        calendar = cal;
        return cal;
      }
    }
    //System.out.println("No calendar with name " + calendarName + " exists");
    return null;
  }

  @Override
  public boolean editCalendar(String calendarName, String property, String value) {
    if (calendarList.isEmpty()) {
      //System.out.println("User has no calendars. Create one before using one.");
      return false;
    }

    if (property == null || value == null || property.isEmpty() || value.isEmpty()
            || calendarName == null || calendarName.isEmpty()) {
      //System.out.println("property or value is null");
      return false;
    }

    // run a check if a calendar already exists with name value
    if (property.equals("name")) {
      for (AdapterCalendar cal : calendarList) {
        if (cal.getName().equals(value)) {
          //System.out.println("calendar with same name already exists");
          return false;
        }
      }
    }

    if (property.equals("timezone")) {
      if (invalidTimeZone(TimeZone.getTimeZone(value))) {
        return false;
      }
    }

    for (AdapterCalendar calendar : calendarList) {
      if (calendar.getName().equals(calendarName)) {
        if (property.equals("name")) {
          calendar.setName(value);
          //System.out.println("edited calendar with name " + value);
        } else if (property.equals("timezone")) {
          // editing timezone will change time of all events happening in that cal
          calendar.setTimeZone(TimeZone.getTimeZone(value));
          //System.out.println("edited calendar with timezone " + value);
        }
      }
    }
    return true;
  }

  @Override
  public boolean copySingleEvent(String eventName, LocalDateTime eventTime,
                                 String targetCalendarName,
                                 LocalDateTime targetEventTime) {
    // if not events in current cal, return false
    if (noCalendarOrEvents()) {
      return false;
    }

    if (targetCalendarName.equals(((AdapterCalendar) calendar).getName())) {
      //System.out.println("target calendar is the same as current calendar");
      return true;
    }
    // find an event from event list
    List<Event> targetEvents = new ArrayList<>();
    for (Event event : ((AdapterCalendar) calendar).getEvents()) {
      if (event.getName().equals(eventName) && event.getStartDateTime().equals(eventTime)) {
        targetEvents.add(event);
        break;
      }
    }
    if (targetEvents.isEmpty()) {
      //System.out.println("No event found with name " + eventName + " and time " + eventTime
      //        + " in calendar "
      //        + ((AdapterCalendar) calendar).getName());
      return false;
    }

    // find target calendar
    Calendar targetCalendar = findTargetCalendar(targetCalendarName);
    if (targetCalendar == null) {
      //System.out.println("No calendar found with name " + targetCalendarName);
      return false;
    }

    // now we gotta add this target event to target calendar
    // but before that, we convert this event to timezone of target calendar
    Event e = targetEvents.get(0);
    Duration duration = Duration.between(e.getStartDateTime(), e.getEndDateTime());
    Event copy = EventFactory.createSingleEvent(e.getName(), targetEventTime,
            targetEventTime.plus(duration), e.getDescription(), e.getLocation(), e.isPublicEvent());

    return targetCalendar.addEvent(copy, true);
  }

  @Override
  public boolean copyEventsOnDate(LocalDate startDate, String targetCalendarName,
                                  LocalDate targetDate) {
    if (noCalendarOrEvents()) {
      return false;
    }

    // if both calendars are same, return true and no need to copy.
    if (targetCalendarName.equals(((AdapterCalendar) calendar).getName())) {
      //System.out.println("target calendar is the same as current calendar");
      return true;
    }

    // get events on date in a list
    // which events ? events whose startdate or enddate is the same as given
    List<Event> targetEvents = new ArrayList<>();
    for (Event event : ((AdapterCalendar) calendar).getEvents()) {
      if ((event.getStartDateTime().toLocalDate().equals(startDate))
              || event.getEndDateTime().toLocalDate().equals(startDate)) {
        targetEvents.add(event);
      }
    }

    return convertEventsAndAddToTargetCalendar(targetEvents, targetCalendarName, targetDate);
  }

  @Override
  public boolean copyEventsInDateRange(LocalDate startDate, LocalDate endDate,
                                       String targetCalendarName, LocalDate targetDate) {

    if (noCalendarOrEvents()) {
      return false;
    }

    // if both calendars are same, return true and no need to copy.
    if (targetCalendarName.equals(((AdapterCalendar) calendar).getName())) {
      //System.out.println("target calendar is the same as current calendar");
      return true;
    }

    // get events on date in a list
    // which events ? events whose startdate or enddate is the same as given
    List<Event> targetEvents = new ArrayList<>();
    for (Event event : ((AdapterCalendar) calendar).getEvents()) {
      // events whose startdate is on of after sd
      // events whose enddate is on or before ed
      LocalDateTime startDateTime = event.getStartDateTime();
      LocalDateTime endDateTime = event.getEndDateTime();
      if (!(startDateTime.toLocalDate().isAfter(endDate)
              || endDateTime.toLocalDate().isBefore(startDate))) {
        targetEvents.add(event);
      }
    }
    return convertEventsAndAddToTargetCalendar(targetEvents, targetCalendarName, targetDate);
  }

  /**
   * Helper method to find target calendar from list of calendars.
   *
   * @param calendarName the target calendar name.
   * @return null if no matching calendar found.
   */
  private Calendar findTargetCalendar(String calendarName) {
    for (AdapterCalendar calendar : calendarList) {
      if (calendar.getName().equals(calendarName)) {
        return calendar;
      }
    }
    return null;
  }

  /**
   * Helper method which converts the time of events in list to specified timezone.
   *
   * @param events          list of events.
   * @param timeZone        the timezone.
   * @param targetStartDate start time of events in target calendar.
   * @return list of events with converted time.
   */
  private List<Event> convertEventsToTimeZone(List<Event> events, TimeZone timeZone,
                                              LocalDate targetStartDate) {
    List<Event> convertedEvents = new ArrayList<>();
    ZoneId currentZoneId = ((AdapterCalendar) calendar).getTimeZone().toZoneId();

    LocalDate earliestEventDate = events.stream()
            .map(event -> event.getStartDateTime().toLocalDate())
            .min(LocalDate::compareTo)
            .orElse(LocalDate.now());

    for (Event event : events) {
      LocalDateTime originalStart = event.getStartDateTime();
      LocalDateTime originalEnd = event.getEndDateTime();
      Duration duration = Duration.between(originalStart, originalEnd);

      long daysSinceEarliest = ChronoUnit.DAYS.between(earliestEventDate,
              originalStart.toLocalDate());

      // Calculate new date which starts from target date while preserving relative date gap.
      LocalDate newDate = targetStartDate.plusDays(daysSinceEarliest);

      // Create a new datetime with the new date but original time
      LocalDateTime shiftedStart = LocalDateTime.of(
              newDate,
              originalStart.toLocalTime()
      );

      // Convert to target timezone
      ZonedDateTime originalStartZoned = shiftedStart.atZone(currentZoneId);
      ZonedDateTime newStartZoned = originalStartZoned.withZoneSameInstant(timeZone.toZoneId());

      LocalDateTime newStart = newStartZoned.toLocalDateTime();
      LocalDateTime newEnd = newStart.plus(duration);

      Event copy = EventFactory.createSingleEvent(
              event.getName(),
              newStart,
              newEnd,
              event.getDescription(),
              event.getLocation(),
              event.isPublicEvent()
      );
      convertedEvents.add(copy);
    }
    return convertedEvents;
  }

  /**
   * Helper method to check if calendars or events are empty.
   *
   * @return true if either calendar or events are empty.
   */
  private boolean noCalendarOrEvents() {
    //System.out.println("cal or events is empty");
    return calendarList.isEmpty() || ((AdapterCalendar) calendar).getEvents().isEmpty();
  }

  /**
   * Helper method which converts dates to target Calendar timezone and adds copies to that
   * calendar.
   *
   * @param targetEvents       list of events to be copied.
   * @param targetCalendarName name of the target calendar.
   * @param targetDate         date on which events are supposed to be added in target calendar.
   * @return true if copy was a success.
   */
  private boolean convertEventsAndAddToTargetCalendar(List<Event> targetEvents,
                                                      String targetCalendarName,
                                                      LocalDate targetDate) {
    //System.out.println("target events size " + targetEvents.size());
    // find target calendar
    Calendar targetCalendar = findTargetCalendar(targetCalendarName);
    if (targetCalendar == null) {
      //System.out.println("No calendar found with name " + targetCalendarName);
      return false;
    }

    // convert these events to a list of events with target cal time zone
    List<Event> convertedEvents = convertEventsToTimeZone(targetEvents,
            ((AdapterCalendar) targetCalendar).getTimeZone(), targetDate);
    // convert events to a list of events with target timezone and targetdate as interval start.

    //System.out.println("convertedEvents size " + convertedEvents.size());
    // now iterate list and keep adding events
    int copiedEvents = 0;
    for (Event convertedEvent : convertedEvents) {
      if (!targetCalendar.addEvent(convertedEvent, true)) {
        //System.out.println("cannot add " + convertedEvent.getName() + " to "
        //        + targetCalendarName + " calendar");
        copiedEvents++;
      }
    }
    //System.out.println("Successfully copied " + (convertedEvents.size() - copiedEvents)
    //        + " events");
    return true;
  }

  /**
   * This helper method checks if the provided timezone is a valid timezone or not.
   * @param timeZone the timezone.
   * @return false if the timezone is invalid.
   */
  private boolean invalidTimeZone(TimeZone timeZone) {
    //System.out.println("invalid timezone format. area/location is required");
    return "GMT".equals(timeZone.getID());
  }
}
