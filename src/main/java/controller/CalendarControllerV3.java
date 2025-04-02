package controller;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;

import controller.service.UserService;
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

  private void configureButtonListener() {
    // buttons - their actions
    Map<String, Runnable> buttonClickedMap = new HashMap<String, Runnable>();
    ButtonListener buttonListener = new ButtonListener();

    buttonClickedMap.put("Add Calendar", new AddCalendarAction());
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
}

