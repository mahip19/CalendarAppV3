package controller;

import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

import controller.service.UserService;
import model.calendar.Event;
import model.calendar.EventFactory;
import view.ButtonListener;
import view.CalendarView;
import view.EventActionListener;
import view.IView;

public class CalendarControllerV3 extends CalendarController implements EventActionListener {

  IView view;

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
    configureButtonListener();
  }

  private Map<LocalDate, List<Event>> getListOfEventsOnDay() {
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
      List<Event> eventsOnDay = calendar.getEventsOnDate(date);
      if (!eventsOnDay.isEmpty()) {
        System.out.println("Events on day: (controller)" + eventsOnDay.size() + (calendar == null));
      }
      listOfEventsOnDay.put(date, eventsOnDay);
    }
    return listOfEventsOnDay;
  }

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
    this.view.addActionListener(buttonListener);
    this.view.addActionListener(customListener);
    if (view instanceof CalendarView) {
      ((CalendarView) view).setEventActionListener(this);
    }
  }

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
      this.view.setListOfEventsOnDay(this.getListOfEventsOnDay());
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
  public void onAddEvent(LocalDate date, Map<String, Object> eventDetails) {
    new AddEventAction(date, eventDetails).run();
  }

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

  /**
   * Helper method to retrieve events for a specific date from the active calendar
   */
  private List<Event> getEventsForDate(LocalDate date) {
    // This implementation depends on your Calendar model's API
    return calendar.getEventsOnDate(date);
  }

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


        // Parse event details (format: title|start|end|isAllDay|[days]|[endType]|[endValue])
//        String[] parts = eventDetails.split("\\|");
//
//        if (parts.length < 4) {
//          view.showErrorMessage("Invalid event format");
//          return;
//        }
//
//        String title = parts[0];
//
//        // Parse start and end times
//        LocalDateTime startDateTime = LocalDateTime.parse(parts[1].replace(" ", "T"));
//        LocalDateTime endDateTime = LocalDateTime.parse(parts[2].replace(" ", "T"));
//
//        boolean isAllDay = Boolean.parseBoolean(parts[3]);
//
//        // Check if this is a repeating event
//        boolean isRepeating = parts.length > 4;
//
//        Event newEvent;
//
//        if (isRepeating) {
//          // Handle repeating event
//          String selectedDays = parts[4]; // e.g., "M,W,F"
//          String endType = parts[5];      // "on" or "after"
//          String endValue = parts[6];     // date string or count
//
//          // Convert days of week to a format your EventFactory can use
//          String days = convertToEventFactoryDaysFormat(selectedDays);
//
//          // Set end date or occurrence count
//          LocalDateTime endDate = null;
//          int occurrences = 0;
//
//          if ("on".equals(endType)) {
//            // End on specific date
//            endDate = LocalDateTime.parse(endValue.concat("T00:00:00"));
//          } else {
//            // End after occurrences
//            occurrences = Integer.parseInt(endValue);
//          }
//
//          // Create a recurring event based on your model's capabilities
//          // This will depend on your EventFactory's API
//          if (endDate != null) {
//            newEvent = EventFactory.createRecurringEvent(
//                    title, startDateTime, endDateTime, days, "", isAllDay, endDate);
//          } else {
//            newEvent = EventFactory.createRecurringEventWithOccurrences(
//                    title, startDateTime, endDateTime, days, "", isAllDay, occurrences);
//          }
//        } else {
//          // Create a single event
//          newEvent = EventFactory.createSingleEvent(
//                  title, startDateTime, endDateTime, "", "", isAllDay);
//        }
//
//        // Add event to calendar
//        boolean success = calendar.addEvent(newEvent, true);
//
//        if (success) {
//          view.showMessage("Event added successfully!");
//          // Update the view to reflect the new event
//          view.setListOfEventsOnDay(getListOfEventsOnDay());
//          view.updateCalendarView();
//        } else {
//          view.showErrorMessage("Failed to add event to calendar.");
//        }

      } catch (Exception e) {
        view.showErrorMessage("Error creating event: " + e.getMessage());
        e.printStackTrace();
      }
    }
  }

  /**
   * Converts the days format from the UI (e.g., "M,T,W") to the format used by EventFactory
   * This needs to be adapted to match your EventFactory's requirements
   */
  private String convertToEventFactoryDaysFormat(String days) {
    // This is a placeholder - implement according to your EventFactory requirements
    // Example implementation:
    StringBuilder result = new StringBuilder();

    if (days.contains("M")) result.append("1,");
    if (days.contains("T")) result.append("2,");
    if (days.contains("W")) result.append("3,");
    if (days.contains("Th")) result.append("4,");
    if (days.contains("F")) result.append("5,");
    if (days.contains("Sa")) result.append("6,");
    if (days.contains("Su")) result.append("7,");

    // Remove trailing comma if present
    if (result.length() > 0) {
      result.deleteCharAt(result.length() - 1);
    }

    return result.toString();
  }

}

