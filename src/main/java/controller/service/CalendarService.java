package controller.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import model.calendar.Event;

/**
 * This represents service interface which can be utilized by the controller to process tasks.
 */
public interface CalendarService {

  /**
   * This method will be used to create an event.
   * @param event the event to be created.
   * @param autoDecline boolean value of autoDecline
   * @return true if event is created successfully.
   */
  boolean createEvent(Event event, boolean autoDecline);

  /**
   * This method will be used to edit a single instance of an event.
   * @param eventName event name
   * @param startDateTime event start time
   * @param endDateTime event end time
   * @param property event property to be changed
   * @param value new value of property
   * @return true if editing was a success.
   */
  boolean editSingleInstanceOfEvent(String eventName, LocalDateTime startDateTime,
                                    LocalDateTime endDateTime, String property, String value);

  /**
   * This method will be used to edit a multiple instances of events starting from a given time.
   * @param eventName event name
   * @param startDateTime event start time
   * @param property event property to be changed
   * @param value new value of property
   * @return true if editing was a success.
   */
  boolean editEventsFromStartDateTime(String eventName, LocalDateTime startDateTime,
                                      String property, String value);

  /**
   * This method will be used to edit multiple instances of events sharing the same name.
   * @param eventName event name
   * @param property event property to be changed
   * @param value new value of property
   * @return true if editing was a success.
   */
  boolean editEventsWithSameName(String eventName, String property, String value);

  /**
   * Gets list of events which start on give date time.
   * @param date starting date/time
   * @return list of events.
   */
  List<Event> getEventsOnDate(LocalDate date);

  /**
   * Gets list of events which falls in given range of time and date.
   * @param start starting date/time
   * @param end ending date/time
   * @return list of events.
   */
  List<Event> getEventsInDateRange(LocalDateTime start, LocalDateTime end);

  /**
   * Shows the availability of user on given time.
   * @param date the given datetime
   * @return true if an event is happening at that moment.
   */
  boolean showUserStatus(LocalDateTime date);

  /**
   * Exports the calendar to a csv file wth given name.
   * @param filename the file name
   * @return true if the save was a success.
   */
  String exportCalendar(String filename);

  /**
   * Builds event on the basis of provided params.
   * @param eventName event name
   * @param start event start time
   * @param end event end time
   * @param isAllDay event allday event
   * @param isRecurring event recurring or not
   * @param repeatDays event repeating week days
   * @param repeatCount event repeat count
   * @param repeatUntil event repet until
   * @param description event description
   * @param location event location
   * @param isPublicEvent event public or private
   * @return built event
   */
  Event buildEvent(String eventName,
                   LocalDateTime start,
                   LocalDateTime end,
                   boolean isAllDay,
                   boolean isRecurring,
                   Set<DayOfWeek> repeatDays,
                   Integer repeatCount,
                   LocalDateTime repeatUntil,
                   String description,
                   String location,
                   boolean isPublicEvent);

}
