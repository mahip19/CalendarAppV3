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
  //private CalendarService calendarService;

  /**
   * Initializes the service part of application.
   *
   * @param userService the service.
   * @param readable
   * @param appendable
   */
  public CalendarControllerV3(UserService userService, Readable readable, Appendable appendable,
                              IView view) {
    super(userService, readable, appendable);
    this.view = view;
    this.userService = userService;
    //this.calendarService = calendarService;
    view.addCalendarViewListener(this);

    //configureButtonListener();
  }

  /**
   * Initializes the view with data from the model.
   */
  private void initializeView() {
    // Load available calendars
    List<Calendar> calendars = userService.getActiveCalendars();
    view.updateCalendarDropdown(calendars);

    // Set first calendar as active if available
    if (!calendars.isEmpty()) {
      Calendar firstCalendar = calendars.get(0);
      view.setActiveCalendar(firstCalendar);
    }

    // Display the view
    view.makeVisible();
  }

  /**
   * Sets the active calendar and updates the view.
   *
   * @param calendar The calendar to set as active
   */
  private void setActiveCalendar(Calendar calendar) {
    view.setActiveCalendar(calendar);

    // Load events for the active calendar
    Map<LocalDate, List<Event>> eventsMap = getListOfEventsOnDay(calendar);
    view.setEventsMap(eventsMap);

    // Update the view
    view.updateCalendarView();
  }

  /**
   * Finds a calendar by name.
   *
   * @param calendarName The name of the calendar to find
   * @return The found calendar or null if not found
   */
  private Calendar findCalendarByName(String calendarName) {
    return userService.useCalendar(calendarName);
  }


  private Map<LocalDate, List<Event>> getListOfEventsOnDay(Calendar theCalendar) {
    Map<LocalDate, List<Event>> listOfEventsOnDay = new HashMap<>();
    YearMonth month = YearMonth.from(LocalDate.now());
    for (int day = 1; day <= month.lengthOfMonth(); day++) {
      LocalDate date = month.atDay(day);
      if (day == 2) {
        Event e = EventFactory.createSingleEvent("single1", LocalDateTime.now(),
                LocalDateTime.now().plusHours(1), "", "", false);
        Event e2 = EventFactory.createSingleEvent("single2", LocalDateTime.now().plusHours(2),
                LocalDateTime.now().plusHours(3), "", "", false);
        Event e3 = EventFactory.createSingleEvent("single3", LocalDateTime.now().plusHours(4),
                LocalDateTime.now().plusHours(5), "", "", false);
        Event e4 = EventFactory.createSingleEvent("single4", LocalDateTime.now().minusHours(4),
                LocalDateTime.now().minusHours(3), "", "", false);
        System.out.println(calendar.addEvent(e, true));
        System.out.println(calendar.addEvent(e2, true));
        System.out.println(calendar.addEvent(e3, true));
        System.out.println(calendar.addEvent(e4, true));
      }
      List<Event> eventsOnDay = theCalendar.getEventsOnDate(date);
      if (!eventsOnDay.isEmpty()) {
        System.out.println("Events on day: (controller)" + eventsOnDay.size() + (calendar == null));
      }
      listOfEventsOnDay.put(date, eventsOnDay);
    }
    return listOfEventsOnDay;
  }

    /*
    private void configureButtonListener() {
      // buttons - their actions
      Map<String, Runnable> buttonClickedMap = new HashMap<String, Runnable>();
      ButtonListener buttonListener = new ButtonListener();

      buttonClickedMap.put("Add Calendar", new AddCalendarAction());

      ButtonListener customListener = new ButtonListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
          String actionCommand = e.getActionCommand();

          // Check if this is a day selection action
          if (actionCommand.startsWith("DaySelected-")) {
            // Extract the date from the action command
            String dateStr = actionCommand.substring("DaySelected-".length());
            LocalDate selectedDate = LocalDate.parse(dateStr);

            // Create and run the day selected action
            new DaySelectedAction(selectedDate).run();
          } else {
            // For other actions, use the standard mechanism
            super.actionPerformed(e);
          }
        }
      };
      customListener.setButtonClickedActionMap(buttonClickedMap);
      buttonListener.setButtonClickedActionMap(buttonClickedMap);
      //this.view.addActionListener(buttonListener);
      //this.view.addActionListener(customListener);
      //      if (view instanceof CalendarView) {
      //        ((CalendarView) view).setEventActionListener(this);
      //      }
    }
    */

  /**
   * The go method of the application. The main class will pass control to this method
   * and the rest of program execution begins from this method.
   *
   * @param args the command line arguments passed from the main method.
   */
  public void abracadabra(String[] args) {
    // Check if the minimum number of arguments is provided
    if (args.length < 2) {
      this.view.makeVisible();
      this.view.setActiveCalendar(calendar);
      initializeView();
      //this.view.setListOfEventsOnDay(this.getListOfEventsOnDay());
      this.view.updateCalendarDropdown(userService.getActiveCalendars());
      return;
    }

    // Parse the mode argument (case-insensitive)
    String mode = args[0].toLowerCase();
    if (!mode.equals("--mode")) {
      printUsage();
      return;
    }

    // Determine the mode and run the application accordingly
    String modeType = args[1].toLowerCase();
    switch (modeType) {
      case "interactive":
        // Run in interactive mode
        interactiveMode();
        break;
      case "headless":
        // Check if the file path is provided for headless mode
        if (args.length < 3) {
          writeMessage("Error: File path is required for headless mode.\n");
          printUsage();
          return;
        }
        String filepath = args[2];
        // Run in headless mode
        headlessMode(filepath);
        break;
      default:
        System.out.println("Error: Invalid mode specified.");
        printUsage();
        break;
    }
  }

  @Override
  public void onCalendarSelected(String calendarName) {
    Calendar calendar = findCalendarByName(calendarName);
    if (calendar != null) {
      setActiveCalendar(calendar);
    }
  }

  @Override
  public void onAddCalendar(String name, String timezone) {
    try {
      boolean addCal = userService.createCalendar(name,
              TimeZone.getTimeZone(timezone));
      Calendar newCalendar = userService.useCalendar(name);
      // Update dropdown and set as active
      List<Calendar> calendars = userService.getActiveCalendars();
      view.updateCalendarDropdown(calendars);
      setActiveCalendar(newCalendar);

      view.showMessage("Calendar '" + name + "' created successfully.");
    } catch (Exception e) {
      view.showErrorMessage("Failed to create calendar: " + e.getMessage());
    }
  }

  @Override
  public void onMonthChanged(YearMonth newMonth) {
    Calendar activeCalendar = view.getActiveCalendar();
    if (activeCalendar != null) {
      // Optionally refresh events if needed
      Map<LocalDate, List<Event>> eventsMap = getListOfEventsOnDay(activeCalendar);
      view.setEventsMap(eventsMap);
    }
  }

  @Override
  public void onDaySelected(LocalDate date) {
    // todo
  }

  @Override
  public void onAddEvent(LocalDate date, Map<String, Object> eventDetails) {
    Calendar activeCalendar = view.getActiveCalendar();
    System.out.println(activeCalendar);
    if (activeCalendar != null) {
      try {

        System.out.println("data from view in controller - add event");
        for (Map.Entry<String, Object> entry : eventDetails.entrySet()) {
          System.out.println(entry.getKey() + ": " + entry.getValue());
        }
        boolean eventCreated = false;
        Event event = null;
        boolean repeats = (boolean) eventDetails.get("repeats");
        String eventName = eventDetails.get("title").toString();
        String eventDescription = eventDetails.get("description").toString();
        String eventLocation = eventDetails.get("location").toString();
        boolean eventPublic = (boolean) eventDetails.get("public");
        LocalDateTime start = (LocalDateTime) eventDetails.get("start");
        LocalDateTime end = (LocalDateTime) eventDetails.get("end");
        boolean isAllDay = (boolean) eventDetails.get("allday");
        String repeatDays_str = null;
        if (eventDetails.get("repeatdays") != null) {
          repeatDays_str = eventDetails.get("repeatdays").toString();
        }
        Set<DayOfWeek> repeatDays = new HashSet<>();
        if (repeatDays_str != null) {
          repeatDays = parseWeekdays(repeatDays_str);
        }

        Integer repeatCount = null;
        if (eventDetails.get("repeatcount") != null) {
          repeatCount = (Integer) eventDetails.get("repeatcount");
        }
        LocalDateTime repeatUntil = null;
        if (eventDetails.get("repeatuntil") != null) {
          repeatUntil = (LocalDateTime) eventDetails.get("repeatuntil");
        }

        CalendarService calendarService = new CalendarServiceImpl(activeCalendar);
        event = calendarService.buildEvent(eventName, start, end, isAllDay, repeats, repeatDays,
                repeatCount, repeatUntil, eventDescription, eventLocation, eventPublic);
        System.out.println(event);
        if (calendarService.createEvent(event, true)) {
          eventCreated = true;
        }

        if (eventCreated) {
          System.out.println("Event created successfully.");
          view.showMessage("Event '" + eventName + "' created successfully.");
        } else {
          System.out.println("Event not created successfully.");
          view.showMessage("Event '" + eventName + "' cannot be created.");
        }

        // Update events map and refresh view
        Map<LocalDate, List<Event>> eventsMap = getListOfEventsOnDay(activeCalendar);
        view.setEventsMap(eventsMap);
        view.updateCalendarView();
      } catch (Exception e) {
        ExceptionHandler.handleInvalidCommandException(e);
        view.showErrorMessage("Failed to create event: " + e.getMessage());
      }
    }
  }

  /**
   * Converts string of weekdays to a hashset.
   *
   * @param weekdaysString string of weekdays.
   * @return set of weekdays.
   */
  private Set<DayOfWeek> parseWeekdays(String weekdaysString) {
    Map<String, DayOfWeek> dayMap = Map.of(
            "M", DayOfWeek.MONDAY,
            "T", DayOfWeek.TUESDAY,
            "W", DayOfWeek.WEDNESDAY,
            "Th", DayOfWeek.THURSDAY,
            "F", DayOfWeek.FRIDAY,
            "Sa", DayOfWeek.SATURDAY,
            "Su", DayOfWeek.SUNDAY
    );

    Set<DayOfWeek> result = new HashSet<>();
    String[] weekdays = weekdaysString.split(",");
    for (String day : weekdays) {
      DayOfWeek dow = dayMap.get(day.trim());
      if (dow != null) {
        result.add(dow);
      }
    }
    return result;
  }


  @Override
  public void onEditEvent(String eventName, LocalDateTime start, LocalDateTime end,
                          Map<String, Object> updatedEventDetails) {
    Calendar activeCalendar = view.getActiveCalendar();
    //try {
    System.out.println("editing event: " + eventName + " " + start + " " + end);
    for (Map.Entry<String, Object> entry : updatedEventDetails.entrySet()) {
      System.out.println(entry.getKey() + ": " + entry.getValue());
    }

    CalendarService calendarService = new CalendarServiceImpl(activeCalendar);
    boolean editSuccess = true;
    boolean isRecurring = updatedEventDetails.containsKey("repeats") &&
            (boolean) updatedEventDetails.get("repeats");
    // List of supported properties that can be edited
    String[] properties = {"name", "description", "location", "public",
            "startdatetime", "enddatetime"};

    // Handle based on recurring status and edit options
    if (!isRecurring) {
      // For single events, update each property individually
      for (String property : properties) {
        if (updatedEventDetails.containsKey(property)) {
          String value = updatedEventDetails.get(property).toString();
          if (value.isEmpty()) {
            continue;
          }
          System.out.println("eventname " + eventName + " property: " + property + " value: " + value);
          boolean editstatus = calendarService.editSingleInstanceOfEvent(
                  eventName, start, end, property, value);

          if (editstatus && property.equals("name")) {
            eventName = value;
          }
          System.out.println("editstatus: " + editstatus);
          editSuccess &= editstatus;
        }
      }
    } else {
      // For recurring events, check which edit mode was selected
      boolean editAllInstances = updatedEventDetails.containsKey("editAllInstances") &&
              (boolean) updatedEventDetails.get("editAllInstances");
      boolean editThisAndFollowing = updatedEventDetails.containsKey("editThisAndFollowing") &&
              (boolean) updatedEventDetails.get("editThisAndFollowing");
      boolean editOnlyThis = updatedEventDetails.containsKey("editOnlyThis") &&
              (boolean) updatedEventDetails.get("editOnlyThis");
      boolean conflictingProp = false;
      for (String property : properties) {
        conflictingProp = property.equals("startdatetime") || property.equals("enddatetime");
        if (updatedEventDetails.containsKey(property)) {
          String value = updatedEventDetails.get(property).toString();

          if (editAllInstances && !conflictingProp) {
            // Edit all events with the same name
            boolean one = calendarService.editEventsWithSameName(eventName, property, value);
            if (one && property.equals("name")) {
              eventName = value;
            }
            System.out.println("one " + one + " " + eventName + " " + property + "  " + value);
            editSuccess &= one;
          } else if (editThisAndFollowing && !conflictingProp) {
            // Edit this and following events
            boolean two = calendarService
                    .editEventsFromStartDateTime(eventName, start, property, value);
            if (two && property.equals("name")) {
              eventName = value;
            }
            System.out.println("two " + two + " " + eventName + " " + property + "  " + value);
            editSuccess &= two;
          } else if (editOnlyThis) {
            // Edit only this instance
            boolean three = calendarService
                    .editSingleInstanceOfEvent(eventName, start, end, property, value);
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
      System.out.println("editsuccess" + editSuccess);
      view.showMessage("Event updated successfully!");
      Map<LocalDate, List<Event>> eventsMap = getListOfEventsOnDay(activeCalendar);
      view.setEventsMap(eventsMap);
      view.updateCalendarView();
    } else {
      view.showErrorMessage("Failed to update one or more event properties.");
    }
    //} catch (Exception e) {
    //  ExceptionHandler.handleInvalidCommandException(e);
    // view.showErrorMessage("Failed to edit event: " + e.getMessage());
    //}
  }

  @Override
  public void onImportCalendar(File file) {
    System.out.println("in controller onImportCalendar " + file.getName());
    Calendar activeCalendar = view.getActiveCalendar();
    CalendarService calendarService = new CalendarServiceImpl(activeCalendar);
    List<Event> eventsFromFile = createEventsFromFile(file);
    if (eventsFromFile.isEmpty()) {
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
      view.showMessage("Error exporting calendar");
    }
  }

    /*
    class AddCalendarAction implements Runnable {
      public void run() {
        // get name, timezone from view component
        String[] data = view.showCreateCalDialog();
        if (data != null) {
          String calendarName = data[0];
          String timezone = data[1];
          boolean canAddCalendar = userService.createCalendar(calendarName,
                  TimeZone.getTimeZone(timezone));
          if (canAddCalendar) {
            view.showMessage("Calendar '" + calendarName + "' created successfully!");
            calendar = userService.useCalendar(calendarName);
            view.setActiveCalendar(calendar);
            view.updateCalendarDropdown(userService.getActiveCalendars());
            view.updateCalendarView();
          } else {
            view.showErrorMessage("Failed to create calendar. Calendar might already exist.");
          }
        }
      }
    }
    */

  /**
   * Helper method to retrieve events for a specific date from the active calendar
   */
  private List<Event> getEventsForDate(LocalDate date) {
    // This implementation depends on your Calendar model's API
    return calendar.getEventsOnDate(date);
  }

    /*
    class DaySelectedAction implements Runnable {
      private LocalDate date;

      public DaySelectedAction(LocalDate date) {
        this.date = date;
      }

      public void run() {
        // Get events for the selected date from the active calendar
        if (calendar != null) {
          List<Event> events = getEventsForDate(date);
          view.showEventsDialog(date, events);
        } else {
          view.showErrorMessage("No calendar is active. Please create or select a calendar first.");
        }
      }
    }
    */

    /*
    class AddEventAction implements Runnable {
      private LocalDate date;
      private Map<String, Object> eventDetails;

      public AddEventAction(LocalDate date, Map<String, Object> eventDetails) {
        this.date = date;
        this.eventDetails = eventDetails;
      }

      @Override
      public void run() {
        if (calendar == null) {
          view.showErrorMessage("No calendar is active. Please create or select a calendar first.");
          return;
        }
        try {
          System.out.println("data from view in controller - add event");
          for (Map.Entry<String, Object> entry : eventDetails.entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue());
          }
        } catch (Exception e) {
          view.showErrorMessage("Error creating event: " + e.getMessage());
          e.printStackTrace();
        }
      }
    }
    */

}

