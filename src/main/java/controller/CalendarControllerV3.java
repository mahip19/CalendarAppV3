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
import view.IView;

public class CalendarControllerV3 extends CalendarController {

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
      if (day==2) {
        Event e = EventFactory.createSingleEvent("single1", LocalDateTime.now(),
                LocalDateTime.now().plusHours(1), "", "", false);
        Event e2 = EventFactory.createSingleEvent("single2", LocalDateTime.now().plusHours(2),
                LocalDateTime.now().plusHours(3), "", "", false);
        Event e3 = EventFactory.createSingleEvent("single1", LocalDateTime.now().plusHours(4),
                LocalDateTime.now().plusHours(5), "", "", false);
        Event e4 = EventFactory.createSingleEvent("single1", LocalDateTime.now().minusHours(4),
                LocalDateTime.now().minusHours(3), "", "", false);
        System.out.println(calendar.addEvent(e, true));
        System.out.println(calendar.addEvent(e2, true));
        System.out.println(calendar.addEvent(e3, true));
        System.out.println(calendar.addEvent(e4, true));
      }
      List<Event> eventsOnDay = calendar.getEventsOnDate(date);
      if (!eventsOnDay.isEmpty()) {
        System.out.println("Events on day: (controller)" + eventsOnDay.size() + (calendar==null));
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

    ButtonListener daySelectionListener = new ButtonListener() {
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
    daySelectionListener.setButtonClickedActionMap(buttonClickedMap);
    buttonListener.setButtonClickedActionMap(buttonClickedMap);
    this.view.addActionListener(buttonListener);
  }

  /**
   * The go method of the application. The main class will pass control to this method
   * and the rest of program execution begins from this method.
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

  /**
   * Helper method to retrieve events for a specific date from the active calendar
   */
  private List<Event> getEventsForDate(LocalDate date) {
    // This implementation depends on your Calendar model's API
    return calendar.getEventsOnDate(date);
  }
}

