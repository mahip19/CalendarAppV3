package model.calendar;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A concrete implementation of the Calendar interface that provides complete event management
 * functionality.
 *
 * <p>This implementation manages a collection of events (both single and recurring) and enforces
 * calendar rules such as conflict detection, event property validation, and date-based retrieval.
 * Key features include:
 * - Adding events with conflict detection
 * - Editing properties of single events or series of recurring events
 * - Finding events by date or date range
 * - Managing recurring event occurrences
 * - Checking user availability at specific times
 *
 * <p>The class handles complex calendar operations such as resolving conflicts between
 * events, managing recurring event patterns, and enforcing business rules for event modifications.
 */
public class CalendarImpl implements Calendar {

  private List<Event> events;

  /**
   * Constructor initializes list of events.
   */
  public CalendarImpl() {
    this.events = new ArrayList<>();
  }

  @Override
  public boolean addEvent(Event event, boolean autoDecline) {
    if (event == null) {
      return false;
    }

    // end should not be bfore start
    if (event.getStartDateTime().isAfter(event.getEndDateTime())) {
      return false;
    }

    // if no events till now, add simply
    if (events.isEmpty()) {
      return collectAndAddEvents(event);
    }

    // iterate through all events if both events are the same, return false
    for (Event e : events) {
      if (event.equals(e)) {
        return false;
      }
    }
    // event check for conficts in these cases:
    // event check for conficts in these cases:
    // autodecline is true
    // event to be added is recurring event

    // if autodecline, check for conflicts

    for (Event e : events) {
      if (event.equals(e) || ((AbstractEvent) event).isConflicting(e)) {
        return false;
      }
    }

    // else add
    return collectAndAddEvents(event);
  }

  /**
   * Collects occurrences of an event and add them to calendar.
   *
   * @param event event to be added.
   */
  private boolean collectAndAddEvents(Event event) {
    if (event.isRecurringEvent()) {
      List<LocalDateTime[]> occurances = generateRecurringEventOccurances(event);
      List<Event> recurringEvents = new ArrayList<>();
      // System.out.println("with occurances " + occurances);
      for (LocalDateTime[] occurance : occurances) {
        LocalDateTime start = occurance[0];
        LocalDateTime end = occurance[1];
        int repeatcount = event.getRepeatCount() == null ? 0 : event.getRepeatCount();
        LocalDateTime repeatuntil = event.getRepeatUntil() == null ? end : event.getRepeatUntil();
        Event re = EventFactory.createRecurringEvent(event.getName(), start,
                end, event.getDescription(), event.getLocation(),
                event.isPublicEvent(), event.getRepeatDays(), repeatcount,
                repeatuntil);
        if (!events.isEmpty()) {
          for (Event e : events) {
            if (re.equals(e) || ((AbstractEvent) re).isConflicting(e)) {
              return false;
            }
          }
        }
        recurringEvents.add(re);
      }
      events.addAll(recurringEvents);
    } else {
      events.add(event);
    }
    return true;
  }

  @Override
  public boolean editEventProperty(String eventName, LocalDateTime startDateTime,
                                   LocalDateTime endDateTime, String property, String value) {
    if (events.isEmpty()) {
      return true;
    }
    //int count = 0;
    Event targetEvent = null;
    // used to change a single event
    for (Event currentEvent : events) {
      //  An event in the calendar is identified with its subject, start (and end) date/time slots
      if (eventName.equals(currentEvent.getName())
              && startDateTime.equals(currentEvent.getStartDateTime())
              && endDateTime.equals(currentEvent.getEndDateTime())) {

        targetEvent = currentEvent;
        break;
      }

    }
    if (targetEvent == null) {
      return false;
    }
    //System.out.println("matching events " + count);

    boolean isAConflictingProp = property.equals("startdatetime") || property.equals("enddatetime");
    if (!isAConflictingProp) {
      return editSingleEventProperty(((AbstractEvent) targetEvent), property, value);
    }
    Event tmpEvent = createCopyOfUpdatedEvent(targetEvent, property, value);

    // if event cannot be updated
    if (tmpEvent == null) {
      return false;
    }

    // check for conflicts with other events
    for (Event currentEvent : events) {
      if (currentEvent.equals(targetEvent)) {
        continue;
      }
      if (currentEvent.equals(tmpEvent)
              || ((AbstractEvent) tmpEvent).isConflicting(currentEvent)) {
        return false;
      }
    }
    return editSingleEventProperty(((AbstractEvent) targetEvent), property, value);
  }

  /**
   * Creates a copy of an event with a specific property updated.
   *
   * @param event    The event to copy
   * @param property The property to update
   * @param value    The new value
   * @return A copy of the event with the updated property
   */
  private Event createCopyOfUpdatedEvent(Event event, String property, String value) {
    Event copyEvent = event.isRecurringEvent()
            ? EventFactory.createRecurringEvent(
            event.getName(),
            event.getStartDateTime(),
            event.getEndDateTime(),
            event.getDescription(),
            event.getLocation(),
            event.isPublicEvent(),
            event.getRepeatDays(),
            event.getRepeatCount(),
            event.getRepeatUntil()
    )
            : EventFactory.createSingleEvent(
            event.getName(),
            event.getStartDateTime(),
            event.getEndDateTime(),
            event.getDescription(),
            event.getLocation(),
            event.isPublicEvent()
    );
    // Update the property
    if (!editSingleEventProperty((AbstractEvent) copyEvent, property, value)) {
      return null;
    }
    return copyEvent;
  }

  /**
   * Private method to update properties of current event.
   *
   * @param event    the present evnet.
   * @param property property to change.
   * @param value    updated value.
   * @return true if properties are changed successfully.
   */
  private boolean editSingleEventProperty(AbstractEvent event, String property, String value) {
    switch (property.toLowerCase()) {
      case "subject":
      case "name":
        event.setName(value);
        return true;
      case "description":
        event.setDescription(value);
        return true;
      case "location":
        event.setLocation(value);
        return true;
      case "public":
        event.setPublicEvent(Boolean.parseBoolean(value));
        return true;
      case "startdatetime":
        try {
          LocalDateTime newStartDateTime = LocalDateTime.parse(value);

          // start date should not be on some other day
          if (!newStartDateTime.toLocalDate().equals(event.getStartDateTime().toLocalDate())) {
            return false;
          }

          // start date times should not be after end date time
          if (newStartDateTime.isAfter(event.getEndDateTime())) {
            return false;
          }

          event.setStartDateTime(newStartDateTime);
          return true;
        } catch (Exception e) {
          return false;
        }
      case "enddatetime":
        try {
          LocalDateTime newEndDateTime = LocalDateTime.parse(value);

          // end date time should not be before event start date time
          if (newEndDateTime.isBefore(event.getStartDateTime())) {
            return false;
          }

          // end date should be on the same day as start
          if (newEndDateTime.isAfter(event.getStartDateTime()
                  .toLocalDate().atTime(LocalTime.MAX))) {
            return false;
          }

          // Set the new end date time
          event.setEndDateTime(newEndDateTime);
          return true;
        } catch (Exception e) {
          return false;
        }
      case "repeatdays":
        if (event.getRepeatDays() == null) {
          return false;
        }
        if (!isValidRepeatDays(value)) {
          return false;
        }
        Set<DayOfWeek> daysofweek = parseDaysOfWeek(value);
        if (daysofweek == null) {
          return false;
        }
        event.setRepeatDays(parseDaysOfWeek(value));
        return true;
      case "repeatcount":
        if (event.getRepeatCount() == null) {
          return false;
        }
        try {
          int count = Integer.parseInt(value);
          if (count <= 0) {
            return false;
          }
          event.setRepeatCount(count);
          return true;
        } catch (NumberFormatException e) {

          return false;
        }
      case "repeatuntil":
        if (event.getRepeatUntil() == null) {
          return false;
        }
        try {
          LocalDate repeatUntil = LocalDate.parse(value);
          event.setRepeatUntil(repeatUntil.atStartOfDay());
          return true;
        } catch (Exception e) {
          return false;
        }
      default:
        return false;
    }
  }

  /**
   * Validates if passed string is a valid day of week.
   *
   * @param value the passed days.
   * @return false if day is invalid.
   */
  private boolean isValidRepeatDays(String value) {
    Set<Character> validDays = new HashSet<>();
    for (char c : "MTWRFSU".toCharArray()) {
      validDays.add(c);
    }
    for (char c : value.toUpperCase().toCharArray()) {
      if (!validDays.contains(c)) {
        return false;
      }
    }
    return true;
  }

  @Override
  public boolean editRecurringEventsWithStartDateTime(String eventName,
                                                      LocalDateTime startDateTime,
                                                      String property, String value) {
    if (events.isEmpty()) {
      return false;
    }
    int count = 0;
    //    Modify all events in the series, starting at a specific date/time
    // edit events <property> <eventName> from <dateStringTtimeString> with <NewPropertyValue>
    List<Event> matchingEvents = new ArrayList<>();
    boolean isAConflictingProp = property.equals("startdatetime") || property.equals("enddatetime");
    for (Event e : events) {
      // now, we include all events which start on or after startdatetime
      if (e.getName().equals(eventName)
              && (e.getStartDateTime().equals(startDateTime)
              || e.getStartDateTime().isAfter(startDateTime))) {
        matchingEvents.add(e);
      }
    }
    boolean flag = true;
    for (Event e : matchingEvents) {
      if (!editSingleEventProperty(((AbstractEvent) e), property, value)) {
        flag = false;
      }
    }
    return flag;
  }

  @Override
  public boolean editRecurringEventsWithSameName(String eventName, String property, String value) {
    if (events.isEmpty()) {
      return false;
    }
    int count = 0;
    //    Modify all events in the series, having the same name
    // edit events <property> <eventName> from <dateStringTtimeString> with <NewPropertyValue>
    List<Event> matchingEvents = new ArrayList<>();
    for (Event event : events) {
      if (eventName.equals(event.getName())) {
        matchingEvents.add(event);
      }
    }

    if (matchingEvents.isEmpty()) {
      return false;
    }
    // Create temporary copies with updated properties to check for conflicts
    List<Event> tempUpdatedEvents = new ArrayList<>();
    for (Event event : matchingEvents) {

      Event tempEvent = createCopyOfUpdatedEvent(event, property, value);

      if (tempEvent == null) {
        return false;
      }
      tempUpdatedEvents.add(tempEvent);
    }
    // Check for conflicts between updated events and existing events
    for (Event updatedEvent : tempUpdatedEvents) {
      for (Event existingEvent : events) {
        // Skip comparing with events that will be updated
        if (matchingEvents.contains(existingEvent)) {
          continue;
        }
        boolean isAConflictingProp = property.equals("startdatetime")
                || property.equals("enddatetime");
        if (((AbstractEvent) updatedEvent).isConflicting(existingEvent)) {
          return false;
        }
      }
    }

    // Apply the changes to all matching events
    boolean allSuccessful = true;
    int totalmatches = matchingEvents.size();
    int totalupdatedevent = 0;
    for (Event event : matchingEvents) {
      if (!editSingleEventProperty((AbstractEvent) event, property, value)) {
        allSuccessful = false;
      } else {
        totalupdatedevent++;
      }
    }
    return allSuccessful;
  }

  @Override
  public List<Event> getEventsOnDate(LocalDate date) {
    if (date == null) {
      return List.of();
    }
    List<Event> eventOnDate = new ArrayList<>();
    for (Event event : events) {
      if (event.getStartDateTime().toLocalDate().equals(date)) {
        eventOnDate.add(event);
      }
    }
    return eventOnDate;
  }

  @Override
  public List<Event> getEventsInDateRange(LocalDateTime startDate, LocalDateTime endDate) {
    if (startDate == null || endDate == null || startDate.isAfter(endDate)) {
      return List.of();
    }

    List<Event> eventsInDateRange = new ArrayList<>();
    LocalDateTime current = startDate;
    while (!current.isAfter(endDate)) {
      eventsInDateRange.addAll(getEventsOnDate(LocalDate.from(current)));
      // day++
      current = current.plusDays(1);
    }
    return eventsInDateRange;
  }

  @Override
  public boolean isUserBusy(LocalDateTime dateTime) {
    if (dateTime == null) {
      return false;
    }
    for (Event event : events) {
      LocalDateTime eventStartDateTime = event.getStartDateTime();
      LocalDateTime eventEndDateTime = event.getEndDateTime();
      if (dateTime.equals(eventStartDateTime) || (dateTime.isAfter(eventStartDateTime)
              && dateTime.isBefore(eventEndDateTime))) {
        return true;
      }
      if (event.isAllDayEvent() && dateTime.toLocalDate()
              .equals(eventStartDateTime.toLocalDate())) {
        return true;
      }

      // regular event:
      // user is busy if its not all day event but
      //  is  currently in between an events time duration
      if (!event.isAllDayEvent() && !event.isRecurringEvent()
              && !dateTime.isBefore(eventStartDateTime)
              && !dateTime.isAfter(eventEndDateTime)) {
        return true;
      }
    }
    return false;
  }

  /**
   * Generates all occurrences of a recurring event with their start end time.
   *
   * @param event the recurring event.
   * @return List of start and end time of occurrences.
   */
  private List<LocalDateTime[]> generateRecurringEventOccurances(Event event) {
    List<LocalDateTime[]> occurances = new ArrayList<>();
    LocalDateTime start = event.getStartDateTime();
    LocalDateTime end = event.getEndDateTime();
    Integer eventRepeatCount = event.getRepeatCount();
    Set<DayOfWeek> repeatDays = event.getRepeatDays();
    if (eventRepeatCount != null) {
      int count = 0;
      while (count < event.getRepeatCount()) {
        // check if current day falls under repeat days
        if (repeatDays.contains(start.getDayOfWeek())) {
          occurances.add(new LocalDateTime[]{start, end});
          count++;
        }
        // increment day++
        start = start.plusDays(1);
        end = end.plusDays(1);
      }
    } else if (event.getRepeatUntil() != null) {
      // until date
      while (!start.isAfter(event.getRepeatUntil())) {
        if (repeatDays.contains(start.getDayOfWeek())) {
          if (end.isAfter(event.getRepeatUntil())) {
            break;
          }
          //System.out.println("here");
          occurances.add(new LocalDateTime[]{start, end});
        }
        start = start.plusDays(1);
        end = end.plusDays(1);
      }
    }
    return occurances;
  }

  @Override
  public List<Event> getEvents() {
    return events;
  }

  /**
   * Parses a string of weekday characters into a set of DayOfWeek.
   * M - Monday, T - Tuesday, W - Wednesday, R - Thursday, F - Friday, S - Saturday, U - Sunday
   *
   * @param daysString string representing days of week
   * @return set of DayOfWeek
   */
  private static Set<DayOfWeek> parseDaysOfWeek(String daysString) {
    //System.out.println("days of week: " + daysString);

    Set<DayOfWeek> days = new HashSet<>();


    for (char c : daysString.toCharArray()) {

      switch (c) {
        case 'M':
          days.add(DayOfWeek.MONDAY);
          break;
        case 'T':
          days.add(DayOfWeek.TUESDAY);
          break;
        case 'W':
          days.add(DayOfWeek.WEDNESDAY);
          break;
        case 'R':
          days.add(DayOfWeek.THURSDAY);
          break;
        case 'F':
          days.add(DayOfWeek.FRIDAY);
          break;
        case 'S':
          days.add(DayOfWeek.SATURDAY);
          break;
        case 'U':
          days.add(DayOfWeek.SUNDAY);
          break;
        default:
          System.out.println("invalid day char: " + c);
          return null;
      }
    }
    return days;
  }
}
