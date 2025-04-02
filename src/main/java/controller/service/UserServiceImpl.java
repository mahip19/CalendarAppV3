package controller.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

import model.calendar.AdapterCalendar;
import model.calendar.Calendar;
import model.user.User;

/**
 * This service class connects the controller with the model of our application.
 * To separate out logic, this service in specifically will communicate with User model.
 * Connects model with controller. handles the main exchange of info between the two.
 */
public class UserServiceImpl implements UserService {

  private final User userModel;
  private final Map<User, List<Calendar>> activeCalendars;
  private Calendar activeCalendar;

  /**
   * Initializes the user model, list of active calendars and the active calendar.
   * @param model the User model.
   */
  public UserServiceImpl(User model) {
    this.userModel = model;
    this.activeCalendars = new HashMap<>();
    this.activeCalendar = null;
  }

  @Override
  public boolean createCalendar(String name, TimeZone timeZone) {
    Calendar calendar = userModel.createCalendar(name, timeZone);
    if (calendar == null) {
      return false;
    }
    if (!activeCalendars.containsKey(userModel)) {
      activeCalendars.put(userModel, new ArrayList<>());
    }
    activeCalendars.get(userModel).add(calendar);
    return true;
  }


  @Override
  public AdapterCalendar useCalendar(String name) {
    AdapterCalendar targetCalendar = userModel.useCalendar(name);
    if (targetCalendar == null) {
      return null;
    }
    activeCalendar = targetCalendar;
    return (AdapterCalendar) activeCalendar;
  }

  @Override
  public boolean editCalendar(String calendarName, String property, String value) {
    return userModel.editCalendar(calendarName, property, value);
  }

  @Override
  public boolean copySingleEvent(String eventName, LocalDateTime eventTime,
                                 String targetCalendar, LocalDateTime targetEventTime) {
    return userModel.copySingleEvent(eventName, eventTime, targetCalendar, targetEventTime);
  }

  @Override
  public boolean copyEventsOnDate(LocalDate startDate, String targetCalendar,
                                  LocalDate targetDate) {
    return userModel.copyEventsOnDate(startDate, targetCalendar, targetDate);
  }

  @Override
  public boolean copyEventsInDateRange(LocalDate startDate, LocalDate endDate,
                                       String targetCalendar, LocalDate targetDate) {
    return userModel.copyEventsInDateRange(startDate, endDate, targetCalendar, targetDate);
  }

  @Override
  public boolean isUsingACalendar() {
    return activeCalendar != null;
  }

  public List<Calendar> getActiveCalendars() {
    return activeCalendars.get(userModel);
  }

  public Calendar getActiveCalendar() {
    return activeCalendar;
  }
}
