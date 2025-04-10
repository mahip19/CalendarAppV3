package controller;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;

import controller.service.CalendarService;
import controller.service.CalendarServiceImpl;
import controller.service.UserService;
import model.calendar.Calendar;
import model.calendar.Event;
import model.calendar.EventFactory;
import util.ExceptionHandler;
import view.IView;
import view.listeners.CalendarViewListener;

public class CalendarControllerV3 extends CalendarController implements CalendarViewListener {
  private final IView view;
  private final UserService userService;
  protected Calendar calendar = null;

  public CalendarControllerV3(UserService userService, Readable readable, Appendable appendable, IView view) {
    super(userService, readable, appendable);
    this.view = view;
    this.userService = userService;
    if (userService != null) {
      initializeDefaultCalendar();
    }
    view.addCalendarViewListener(this);
  }

  /**
   * Override to handle insufficient args differently in V3.
   * This method is called when no arguments are provided (just "java CalendarApp")
   * or when fewer than required arguments are provided.
   */
  @Override
  protected void handleInsufficientArgs(String[] args) {
    // Launch the GUI by default when called with no arguments
    this.view.makeVisible();
    this.view.setActiveCalendar(calendar);
    initializeView();
    this.view.updateCalendarDropdown(userService.getActiveCalendars());
  }

  private void initializeDefaultCalendar() {
    TimeZone defaultTimeZone = TimeZone.getDefault();
    String defaultCalName = "Default Calendar";
    this.userService.createCalendar("Default Calendar", defaultTimeZone);
    this.calendar = this.userService.useCalendar(defaultCalName);
    System.out.println("default calendar created");
  }

  private void initializeView() {
    List<Calendar> calendars = this.userService.getActiveCalendars();
    this.view.updateCalendarDropdown(calendars);
    if (!calendars.isEmpty()) {
      Calendar firstCalendar = (Calendar) calendars.get(0);
      this.view.setActiveCalendar(firstCalendar);
    }

    this.view.makeVisible();
  }

  private void setActiveCalendar(Calendar calendar) {
    this.view.setActiveCalendar(calendar);
    Map<LocalDate, List<Event>> eventsMap = this.getListOfEventsOnDay(calendar);
    this.view.setEventsMap(eventsMap);
    this.view.updateCalendarView();
  }

  private Calendar findCalendarByName(String calendarName) {
    return this.userService.useCalendar(calendarName);
  }

  private Map<LocalDate, List<Event>> getListOfEventsOnDay(Calendar theCalendar) {
    Map<LocalDate, List<Event>> listOfEventsOnDay = new HashMap<>();
    List<Event> events = theCalendar.getEvents();
    for (Event event : events) {
      LocalDate eventDate = event.getStartDateTime().toLocalDate();
      if (!listOfEventsOnDay.containsKey(eventDate)) {
        listOfEventsOnDay.put(eventDate, new ArrayList<>());
      }
      listOfEventsOnDay.get(eventDate).add(event);
    }
    return listOfEventsOnDay;
  }

  @Override
  public void onCalendarSelected(String calendarName) {
    Calendar calendar = this.findCalendarByName(calendarName);
    if (calendar != null) {
      this.setActiveCalendar(calendar);
    }

  }

  @Override
  public void onAddCalendar(String name, String timezone) {
    if (userService.createCalendar(name, TimeZone.getTimeZone(timezone))) {
      Calendar newCalendar = this.userService.useCalendar(name);
      List<Calendar> calendars = this.userService.getActiveCalendars();
      this.view.updateCalendarDropdown(calendars);
      this.setActiveCalendar(newCalendar);
      this.view.showMessage("Calendar '" + name + "' created successfully.");
    } else {
      System.out.println("Calendar '" + name + "' already exists.");
      view.showErrorMessage("Calendar '" + name + "' already exists.");
    }
  }

  @Override
  public void onMonthChanged(YearMonth newMonth) {
    Calendar activeCalendar = view.getActiveCalendar();
    if (activeCalendar != null) {
      Map<LocalDate, List<Event>> eventsMap = this.getListOfEventsOnDay(activeCalendar);
      this.view.setEventsMap(eventsMap);
    }

  }

  @Override
  public void onAddEvent(LocalDate date, Map<String, Object> eventDetails) {
    Calendar activeCalendar = this.view.getActiveCalendar();
    if (activeCalendar != null) {
      try {
        boolean eventCreated = false;
        boolean repeats = (Boolean) eventDetails.get("repeats");
        String eventName = eventDetails.get("title").toString();
        String eventDescription = eventDetails.get("description").toString();
        String eventLocation = eventDetails.get("location").toString();
        boolean eventPublic = (Boolean) eventDetails.get("public");
        LocalDateTime start = (LocalDateTime) eventDetails.get("start");
        LocalDateTime end = (LocalDateTime) eventDetails.get("end");
        boolean isAllDay = (Boolean) eventDetails.get("allday");
        String repeatDays_str = null;
        if (eventDetails.get("repeatdays") != null) {
          repeatDays_str = eventDetails.get("repeatdays").toString();
        }

        Set<DayOfWeek> repeatDays = new HashSet<>();
        if (repeatDays_str != null) {
          repeatDays = this.parseWeekdays(repeatDays_str);
        }

        Integer repeatCount = null;
        if (eventDetails.get("repeatcount") != null) {
          repeatCount = (Integer) eventDetails.get("repeatcount");
        }

        LocalDateTime repeatUntil = null;
        if (eventDetails.get("repeatuntil") != null) {
          System.out.println(eventDetails.get("repeatuntil"));
          repeatUntil = (LocalDateTime) eventDetails.get("repeatuntil");
        }

        CalendarService calendarService = new CalendarServiceImpl(activeCalendar);
        Event event = calendarService.buildEvent(eventName, start, end, isAllDay, repeats,
                repeatDays, repeatCount, repeatUntil, eventDescription, eventLocation, eventPublic);
        if (calendarService.createEvent(event, true)) {
          eventCreated = true;
        }

        if (eventCreated) {
          System.out.println("Event created successfully.");
          this.view.showMessage("Event '" + eventName + "' created successfully.");
        } else {
          System.out.println("Event not created successfully.");
          this.view.showMessage("Event '" + eventName + "' cannot be created.");
        }

        Map<LocalDate, List<Event>> eventsMap = getListOfEventsOnDay(activeCalendar);
        view.setEventsMap(eventsMap);
        view.updateCalendarView();
      } catch (Exception e) {
        ExceptionHandler.handleInvalidCommandException(e);
        this.view.showErrorMessage("Failed to create event: " + e.getMessage());
      }
    }

  }

  private Set<DayOfWeek> parseWeekdays(String weekdaysString) {
    assert weekdaysString != null;
    Map<String, DayOfWeek> dayMap = Map.of("M", DayOfWeek.MONDAY, "T", DayOfWeek.TUESDAY,
            "W", DayOfWeek.WEDNESDAY, "Th", DayOfWeek.THURSDAY, "F", DayOfWeek.FRIDAY,
            "Sa", DayOfWeek.SATURDAY, "Su", DayOfWeek.SUNDAY);
    Set<DayOfWeek> result = new HashSet<>();
    String[] weekdays = weekdaysString.split(",");

    for (String day : weekdays) {
      DayOfWeek dow = (DayOfWeek) dayMap.get(day.trim());
      if (dow != null) {
        result.add(dow);
      }
    }

    return result;
  }

  @Override
  public void onEditEvent(String eventName, LocalDateTime start, LocalDateTime end,
                          Map<String, Object> updatedEventDetails) {
    Calendar activeCalendar = this.view.getActiveCalendar();
    System.out.println("editing event: " + eventName + " " + start + " " + end);

    for (Map.Entry<String, Object> entry : updatedEventDetails.entrySet()) {
      System.out.println(entry.getKey() + ": " + entry.getValue());
    }

    CalendarService calendarService = new CalendarServiceImpl(activeCalendar);
    boolean editSuccess = true;
    boolean isRecurring = updatedEventDetails.containsKey("repeats")
            && (Boolean) updatedEventDetails.get("repeats");
    String[] properties = new String[]{"name", "description", "location", "public",
            "startdatetime", "enddatetime"};
    if (!isRecurring) {
      for (String property : properties) {
        if (updatedEventDetails.containsKey(property)) {
          String value = updatedEventDetails.get(property).toString();
          if (!value.isEmpty()) {
            System.out.println("eventname " + eventName + " property: " + property + " value: "
                    + value);
            boolean editstatus = calendarService.editSingleInstanceOfEvent(eventName, start,
                    end, property, value);
            if (editstatus && property.equals("name")) {
              eventName = value;
            }

            System.out.println("editstatus: " + editstatus);
            editSuccess &= editstatus;
          }
        }
      }
    } else {
      boolean editAllInstances = updatedEventDetails.containsKey("editAllInstances")
              && (Boolean) updatedEventDetails.get("editAllInstances");
      boolean editThisAndFollowing = updatedEventDetails.containsKey("editThisAndFollowing")
              && (Boolean) updatedEventDetails.get("editThisAndFollowing");
      boolean editOnlyThis = updatedEventDetails.containsKey("editOnlyThis")
              && (Boolean) updatedEventDetails.get("editOnlyThis");
      boolean conflictingProp = false;

      for (String property : properties) {
        conflictingProp = property.equals("startdatetime") || property.equals("enddatetime");
        if (updatedEventDetails.containsKey(property)) {
          String value = updatedEventDetails.get(property).toString();
          if (editAllInstances && !conflictingProp) {
            boolean one = calendarService.editEventsWithSameName(eventName, property, value);
            if (one && property.equals("name")) {
              eventName = value;
            }

            System.out.println("one " + one + " " + eventName + " " + property + "  " + value);
            editSuccess &= one;
          } else if (editThisAndFollowing && !conflictingProp) {
            boolean two = calendarService.editEventsFromStartDateTime(eventName, start, property,
                    value);
            if (two && property.equals("name")) {
              eventName = value;
            }

            System.out.println("two " + two + " " + eventName + " " + property + "  " + value);
            editSuccess &= two;
          } else if (editOnlyThis) {
            boolean three = calendarService.editSingleInstanceOfEvent(eventName, start, end,
                    property, value);
            if (three && property.equals("name")) {
              eventName = value;
            }

            System.out.println("three " + three + " " + eventName + " " + property + "  " + value);
            editSuccess &= three;
          }
        }
      }
    }

    if (editSuccess) {
      this.view.showMessage("Event updated successfully!");
      Map<LocalDate, List<Event>> eventsMap = this.getListOfEventsOnDay(activeCalendar);
      this.view.setEventsMap(eventsMap);
      this.view.updateCalendarView();
    } else {
      System.out.println("error");
      this.view.showErrorMessage("Failed to update one or more event properties.");
    }

  }

  @Override
  public void onEditCalendar(String originalName, String newName, String newTimezone) {
    try {
      // First, get the current calendar to check if it exists
      Calendar currentCalendar = findCalendarByName(originalName);
      if (currentCalendar == null) {
        view.showErrorMessage("The calendar you're trying to edit could not be found.");
        return;
      }

      boolean successful = true;

      // Check if name is changing
      if (!originalName.equals(newName)) {
        successful = userService.editCalendar(originalName, "name", newName);
        if (!successful) {
          view.showErrorMessage("Could not update calendar name. A calendar with the name '" +
                  newName + "' may already exist.");
          return;
        }
      }

      // Update timezone if needed
      String currentTimezone = TimeZone.getDefault().getID(); // Ideally get this from the calendar
      if (!currentTimezone.equals(newTimezone)) {
        userService.editCalendar(newName, "timezone", newTimezone);
      }

      // Refresh the calendar in the view
      Calendar updatedCalendar = findCalendarByName(newName);
      if (updatedCalendar != null) {
        // Update the dropdown and set the updated calendar as active
        List<Calendar> calendars = userService.getActiveCalendars();
        view.updateCalendarDropdown(calendars);
        setActiveCalendar(updatedCalendar);
      }

      view.showMessage("Calendar updated successfully.");
    } catch (Exception e) {
      view.showErrorMessage("Failed to update calendar: " + e.getMessage());
    }
  }

  @Override
  public void onImportCalendar(File file) {
    System.out.println("in controller onImportCalendar " + file.getName());
    Calendar activeCalendar = view.getActiveCalendar();
    CalendarService calendarService = new CalendarServiceImpl(activeCalendar);
    List<Event> eventsFromFile = createEventsFromFile(file);
    if (eventsFromFile.isEmpty()) {
      System.out.println("empty file");
      view.showMessage("No events were imported.");
      return;
    }
    int totalEvents = eventsFromFile.size();
    int importedEvents = 0;
    for (Event event : eventsFromFile) {
      if (calendarService.createEvent(event, true)) {
        importedEvents++;
      }
    }
    Map<LocalDate, List<Event>> eventsMap = getListOfEventsOnDay(activeCalendar);
    view.setEventsMap(eventsMap);
    view.updateCalendarView();
    view.showMessage(String.format("Successfully imported %d out of %d events.",
            importedEvents, totalEvents));
  }

  /**
   * Creates Event objects from a CSV file.
   *
   * @param file The CSV file to parse
   * @return List of Event objects
   */
  private List<Event> createEventsFromFile(File file) {
    List<Event> events = new ArrayList<>();

    try (BufferedReader br = new BufferedReader(new FileReader(file))) {
      String header = br.readLine();
      if (header == null) {
        throw new Exception("empty file");
      }

      String[] headers = header.split(",");

      String[] expectedheaders = new String[]{
              "Subject", "Start Date", "Start Time", "End Date", "End Time", "All Day Event",
              "Description", "Location", "Private"};
      for (int i = 0; i < headers.length; i++) {
        if (!headers[i].equals(expectedheaders[i])) {
          throw new Exception("invalid header: " + headers[i]);
        }
      }

      Map<String, Object> eventData = new HashMap<>();

      String line;
      while ((line = br.readLine()) != null) {
        // , seperated values
        String[] colData = splitCSVCol(line);

        // now, an event must have a title, start date, time, end date time
        if (colData.length != expectedheaders.length) {
          continue;
        }
        System.out.println("----");
        for (String col : colData) {
          System.out.println(col);
        }
        try {
          // title, start d, s t, e d, e t, allday, desc, loca, pvt
          String title = colData[0];
          String startDate = colData[1];
          String startTime = colData[2];
          String endDate = colData[3];
          String endTime = colData[4];
          boolean allDay = colData[5].equals("TRUE");
          String description = colData[6];
          String location = colData[7];
          boolean isPublic = colData[8].equals("public");

          // Define your formatters for the specific formats
          DateTimeFormatter dateFormatter1 = DateTimeFormatter.ofPattern("MM-dd-yyyy");
          DateTimeFormatter dateFormatter2 = DateTimeFormatter.ofPattern("MM/dd/yyyy");
          DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("h:mm a");

          // Parse start date
          LocalDate parsedStartDate = null;
          try {
            parsedStartDate = LocalDate.parse(startDate, dateFormatter1);
          } catch (DateTimeParseException e1) {
            try {
              parsedStartDate = LocalDate.parse(startDate, dateFormatter2);
            } catch (DateTimeParseException e2) {
              throw new Exception("Invalid start date format: " + startDate);
            }
          }

          // Parse end date
          LocalDate parsedEndDate = null;
          try {
            parsedEndDate = LocalDate.parse(endDate, dateFormatter1);
          } catch (DateTimeParseException e1) {
            try {
              parsedEndDate = LocalDate.parse(endDate, dateFormatter2);
            } catch (DateTimeParseException e2) {
              throw new Exception("Invalid end date format: " + endDate);
            }
          }

          // Parse times with defaults if empty
          LocalTime parsedStartTime = LocalTime.of(0, 0); // Default to midnight
          LocalTime parsedEndTime = LocalTime.of(23, 59); // Default to end of day

          if (startTime != null && !startTime.isEmpty()) {
            try {
              parsedStartTime = LocalTime.parse(startTime, timeFormatter);
            } catch (DateTimeParseException e) {
              System.out.println("Warning: Could not parse start time, using default");
            }
          }

          if (endTime != null && !endTime.isEmpty()) {
            try {
              parsedEndTime = LocalTime.parse(endTime, timeFormatter);
            } catch (DateTimeParseException e) {
              System.out.println("Warning: Could not parse end time, using default");
            }
          }

          // Create LocalDateTime objects by combining date and time
          LocalDateTime start = LocalDateTime.of(parsedStartDate, parsedStartTime);
          LocalDateTime end = LocalDateTime.of(parsedEndDate, parsedEndTime);

          // Handle all-day events
          if (allDay) {
            // For all-day events, set time to start of day for start and end of day for end
            start = LocalDateTime.of(parsedStartDate, LocalTime.of(0, 0));
            end = LocalDateTime.of(parsedEndDate, LocalTime.of(23, 59, 59));
          }

          Event e = EventFactory
                  .createSingleEvent(title, start, end, description, location, isPublic);

          events.add(e);
        } catch (Exception e) {
          System.out.println(e);
        }
      }

    } catch (Exception e) {
      System.out.println(e);
    }

    return events;
  }

  /**
   * Splits a CSV line properly by handling quoted values. And returns an array of values.
   *
   * @param line comma seperated line from file.
   * @return array of values.
   */
  private String[] splitCSVCol(String line) {
    List<String> res = new ArrayList<>();
    StringBuilder sb = new StringBuilder();
    boolean quote = false;
    for (int i = 0; i < line.length(); i++) {
      char c = line.charAt(i);
      if (c == '"') {
        quote = !quote;
      } else if (c == ',' && !quote) {
        res.add(sb.toString());
        sb = new StringBuilder();
      } else {
        sb.append(c);
      }
    }
    res.add(sb.toString());
    return res.toArray(new String[0]);
  }

  @Override
  public void onExportCalendar(String filename) {
    Calendar activeCalendar = view.getActiveCalendar();
    CalendarService calendarService = new CalendarServiceImpl(activeCalendar);
    String filepath = calendarService.exportCalendar(filename);
    if (filepath != null) {
      view.showMessage("Calendar exported to " + filepath);
    } else {
      System.out.println("No exported calendar");
      view.showMessage("Error exporting calendar");
    }
  }
}