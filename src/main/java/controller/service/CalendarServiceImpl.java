package controller.service;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import model.calendar.Calendar;
import model.calendar.Event;
import model.calendar.EventBuilder;

/**
 * This service class connects the controller with the model of our application.
 * To separate out logic, this service in specifically will communicate with Calendar model.
 * Connects model with controller. handles the main exchange of info between the two.
 */
public class CalendarServiceImpl implements CalendarService {
  private final Calendar calendarModel;

  /**
   * The constructor of this service will initialize the model so that it can connect with it.
   *
   * @param calendarModel the model.
   */
  public CalendarServiceImpl(Calendar calendarModel) {
    this.calendarModel = calendarModel;
  }


  @Override
  public boolean createEvent(Event event, boolean autoDecline) {
    return calendarModel.addEvent(event, true);
  }

  @Override
  public boolean editSingleInstanceOfEvent(String eventName, LocalDateTime startDateTime,
                                           LocalDateTime endDateTime, String property,
                                           String value) {
    return calendarModel.editEventProperty(eventName, startDateTime, endDateTime, property, value);
  }

  @Override
  public boolean editEventsFromStartDateTime(String eventName, LocalDateTime startDateTime,
                                             String property, String value) {
    return calendarModel.editRecurringEventsWithStartDateTime(eventName, startDateTime,
            property, value);
  }

  @Override
  public boolean editEventsWithSameName(String eventName, String property, String value) {
    return calendarModel.editRecurringEventsWithSameName(eventName, property, value);
  }

  @Override
  public List<Event> getEventsOnDate(LocalDate date) {
    return calendarModel.getEventsOnDate(date);
  }

  @Override
  public List<Event> getEventsInDateRange(LocalDateTime start, LocalDateTime end) {
    return calendarModel.getEventsInDateRange(start, end);
  }

  @Override
  public boolean showUserStatus(LocalDateTime date) {
    return calendarModel.isUserBusy(date);
  }

  @Override
  public String exportCalendar(String filename) {
    if (filename.isEmpty()) {
      System.out.println("Error: filename is empty");
      return null;
    }
    List<Event> events = calendarModel.getEvents();

    if (!filename.endsWith(".csv")) {
      filename += ".csv";
    }

    File csvFile = new File(filename);

    try (FileWriter writer = new FileWriter(csvFile)) {
      // Write CSV header
      writer.write("Subject,Start Date,Start Time,End Date,End Time,All Day Event,"
              + "Description,Location,Private\n");

      DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");
      DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");

      for (Event event : events) {
        StringBuilder line = new StringBuilder();

        // Get event details


        // Subject
        line.append((event.getName())).append(",");

        // Start Date
        line.append(event.getStartDateTime().format(dateFormatter)).append(",");

        // Start Time (skip for all-day event)
        if (event.isAllDayEvent()) {
          line.append(",");
        } else {
          line.append(event.getStartDateTime().format(timeFormatter)).append(",");
        }

        // End Date
        line.append(event.getEndDateTime() != null
                ? event.getEndDateTime().format(dateFormatter)
                : event.getStartDateTime().format(dateFormatter)).append(",");

        // End Time (skip for all-day event)
        if (event.isAllDayEvent()) {
          line.append(",");
        } else {
          line.append(event.getEndDateTime() != null
                  ? event.getEndDateTime().format(timeFormatter)
                  : "").append(",");
        }

        // All Day Event
        line.append(event.isAllDayEvent() ? "True" : "False").append(",");

        // Description
        line.append((event.getDescription())).append(",");

        // Location
        line.append((event.getLocation())).append(",");

        // Private
        line.append(!event.isPublicEvent() ? "True" : "False").append("\n");

        writer.write(line.toString());
      }

      // bsolute path
      return csvFile.getAbsolutePath();
    } catch (IOException e) {
      return null;
    }
  }

  @Override
  public Event buildEvent(String eventName, LocalDateTime start, LocalDateTime end,
                          boolean isAllDay, boolean isRecurring, Set<DayOfWeek> repeatDays,
                          Integer repeatCount, LocalDateTime repeatUntil, String description,
                          String location, boolean isPublicEvent) {
    EventBuilder builder = new EventBuilder(eventName, start)
            .withDescription(description)
            .withLocation(location)
            .withPublicStatus(isPublicEvent);

    if (!isAllDay) {
      builder.withEndDateTime(end);
    }

    if (isRecurring) {
      if (repeatCount != null && repeatCount > 0) {
        builder.withRepeatDays(repeatDays).withRepeatCount(repeatCount);
      } else if (repeatUntil != null) {
        builder.withRepeatDays(repeatDays).withRepeatUntil(repeatUntil);
      }
    }

    return builder.build();
  }

  // implement relevant classes as required

  /**
   * Parses a string of weekday characters into a set of DayOfWeek.
   * M - Monday, T - Tuesday, W - Wednesday, R - Thursday, F - Friday, S - Saturday, U - Sunday
   *
   * @param daysString string representing days of week
   * @return set of DayOfWeek
   */
  public static Set<DayOfWeek> parseDaysOfWeek(String daysString) {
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
          throw new IllegalArgumentException("Invalid day character: " + c);
      }
    }
    return days;
  }
}
