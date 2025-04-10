package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Font;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.function.Consumer;

import javax.swing.JPanel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.SwingConstants;
import javax.swing.JFileChooser;
import javax.swing.BorderFactory;

import model.calendar.AdapterCalendar;
import model.calendar.Calendar;
import model.calendar.Event;
import view.delegates.EventDialogDelegate;
import view.dialogs.AddCalendarDialog;
import view.dialogs.AddEventDialog;
import view.dialogs.EditCalendarDialog;
import view.dialogs.EditEventDialog;
import view.dialogs.EventsDialog;
import view.dialogs.ExportCalendarDialog;
import view.dialogs.MessageDialogs;
import view.listeners.CalendarViewListener;

/**
 * The main view for the Calendar application following MVC architecture.
 * This class is responsible for the overall UI structure but delegates specific
 * functionality to specialized components.
 */
public class CalendarView extends JFrame implements IView {
  private final JComboBox<String> calendarDropdown;
  private final JLabel monthLabel;
  private final JPanel calendarPanel;
  private final JButton addCalendarButton;
  private final JButton editCalendarButton;
  private final JButton prevMonthButton;
  private final JButton nextMonthButton;
  private final JButton importButton;
  private final JButton exportButton;

  private Calendar activeCalendar;
  private YearMonth currentMonth;
  private Map<LocalDate, List<Event>> eventsMap;
  private final List<CalendarViewListener> listeners;

  /**
   * Constructs the Calendar GUI.
   */
  public CalendarView() {
    setTitle("Calendar Application");
    setSize(600, 600);
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setLayout(new BorderLayout());

    listeners = new ArrayList<>();
    currentMonth = YearMonth.now();
    EventDialogDelegate eventDialogDelegate = new EventDialogDelegate(this);

    // Create top control panel
    JPanel topPanel = new JPanel(new FlowLayout());

    // Initialize components
    addCalendarButton = new JButton("Add Calendar");
    editCalendarButton = new JButton("Edit Calendar");
    prevMonthButton = new JButton("<");
    nextMonthButton = new JButton(">");
    monthLabel = new JLabel("", SwingConstants.CENTER);
    calendarDropdown = new JComboBox<>();
    importButton = new JButton("Import");
    exportButton = new JButton("Export");

    // Set up action listeners
    setupActionListeners();

    // Add components to the top panel
    topPanel.add(addCalendarButton);
    topPanel.add(editCalendarButton);
    topPanel.add(prevMonthButton);
    topPanel.add(monthLabel);
    topPanel.add(nextMonthButton);
    topPanel.add(calendarDropdown);
    topPanel.add(importButton);
    topPanel.add(exportButton);

    add(topPanel, BorderLayout.NORTH);

    // Main Calendar Panel - using GridLayout for the days
    calendarPanel = new JPanel(new GridLayout(0, 7));
    add(calendarPanel, BorderLayout.CENTER);
  }

  /**
   * Sets up action listeners for the UI components in the calendar view.
   * This includes navigation buttons, calendar dropdown, and import/export buttons.
   */
  private void setupActionListeners() {
    // Navigation buttons
    prevMonthButton.addActionListener(e -> changeMonth(-1));
    nextMonthButton.addActionListener(e -> changeMonth(1));

    // Calendar dropdown
    calendarDropdown.addActionListener(e -> {
      if (calendarDropdown.getSelectedItem() != null) {
        String calendarName = (String) calendarDropdown.getSelectedItem();
        notifyListeners(listener -> listener.onCalendarSelected(calendarName));
      }
    });

    // Calendar management buttons
    addCalendarButton.addActionListener(e -> {
      AddCalendarDialog dialog = new AddCalendarDialog(this);
      String[] result = dialog.showDialog();
      if (result != null) {
        notifyListeners(
            listener -> listener.onAddCalendar(result[0], result[1]));
      }
    });

    editCalendarButton.addActionListener(e -> {
      if (activeCalendar != null) {
        String currentName = CalendarUtils.getCalendarName(activeCalendar);
        // For simplicity, we'll use the default timezone string here
        // In a real app, you'd get the actual timezone from the calendar
        String currentTimezone = ((AdapterCalendar)activeCalendar).getTimeZone().getID();

        EditCalendarDialog dialog = new EditCalendarDialog(this, currentName,
                currentTimezone);
        String[] result = dialog.showDialog();
        if (result != null) {
          notifyListeners(
                  listener -> listener.onEditCalendar(currentName, result[0],
                          result[1]));
        }
      } else {
        showErrorMessage("Please select a calendar to edit.");
      }
    });

    // Import/Export buttons
    importButton.addActionListener(e -> {
      JFileChooser fileChooser = new JFileChooser();
      fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files",
              "csv"));
      fileChooser.setAcceptAllFileFilterUsed(false);
      int returnValue = fileChooser.showOpenDialog(this);
      if (returnValue == JFileChooser.APPROVE_OPTION) {
        File selectedFile = fileChooser.getSelectedFile();
        notifyListeners(listener -> listener.onImportCalendar(selectedFile));
      }
    });

    exportButton.addActionListener(e -> {
      ExportCalendarDialog dialog = new ExportCalendarDialog(this);
      String filename = dialog.showDialog();
      System.out.println("filename from export dialog: " + filename);

      // Now notify listeners with the filename
      notifyListeners(listener -> listener.onExportCalendar(filename));

    });
  }

  /**
   * Changes the displayed month by a specified offset and notifies listeners.
   *
   * @param offset The number of months to move forward (positive) or backward (negative)
   */
  private void changeMonth(int offset) {
    currentMonth = currentMonth.plusMonths(offset);
    updateCalendarView();
    notifyListeners(listener -> listener.onMonthChanged(currentMonth));
  }

  @Override
  public void makeVisible() {
    this.setVisible(true);
  }

  /**
   * Updates the calendar display with the current month view.
   */
  @Override
  public void updateCalendarView() {
    calendarPanel.removeAll();
    YearMonth yearMonth = currentMonth;
    LocalDate firstDayOfMonth = yearMonth.atDay(1);
    int startDayOfWeek = firstDayOfMonth.getDayOfWeek().getValue() % 7;  // Adjust Sunday as 0
    int daysInMonth = yearMonth.lengthOfMonth();
    LocalDate today = LocalDate.now();

    monthLabel.setText(yearMonth.getMonth() + " " + yearMonth.getYear());

    // Add day headers
    String[] dayNames = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
    for (int i = 0; i < dayNames.length; i++) {
      JLabel dayLabel = new JLabel(dayNames[i], SwingConstants.CENTER);
      dayLabel.setFont(new Font(dayLabel.getFont().getName(), Font.BOLD,
              dayLabel.getFont().getSize()));

      // Style weekend headers differently
      if (i == 0 || i == 6) { // Sunday or Saturday
        dayLabel.setForeground(new Color(192, 0, 0)); // Dark red for weekends
      }

      calendarPanel.add(dayLabel);
    }

    // Add empty spaces for alignment
    for (int i = 0; i < startDayOfWeek; i++) {
      calendarPanel.add(new JLabel()); // Empty labels for alignment
    }

    // Add numbered days
    for (int day = 1; day <= daysInMonth; day++) {
      LocalDate date = yearMonth.atDay(day);
      JButton dayButton = getJButton(day, date, today);
      calendarPanel.add(dayButton);
    }

    calendarPanel.revalidate();
    calendarPanel.repaint();
  }

  /**
   * Creates a day button with appropriate styling and event handlers.
   *
   * @param day The day number (1-31)
   * @param date The full date corresponding to the day
   * @param today Today's date for highlighting the current day
   * @return A configured JButton for the specified day
   */
  private JButton getJButton(int day, LocalDate date, LocalDate today) {
    JButton dayButton = getDayButton(day, date, today);
    dayButton.addActionListener(e -> {
      System.out.println("day clicked " + date + " in cal : "
              + ((AdapterCalendar) activeCalendar).getName());
      showEventsForDay(date);
    });
    return dayButton;
  }

  /**
   * Creates a styled button for a calendar day with appropriate visual formatting.
   *
   * @param day The day number (1-31)
   * @param date The full date corresponding to the day
   * @param today Today's date for highlighting the current day
   * @return A formatted JButton for the specified day
   */
  private static JButton getDayButton(int day, LocalDate date, LocalDate today) {
    JButton dayButton = new JButton(String.valueOf(day));

    // Style current day
    if (date.equals(today)) {
      dayButton.setBackground(new Color(173, 216, 230)); // Light blue for today
      dayButton.setForeground(Color.BLACK);
      dayButton.setBorder(BorderFactory.createLineBorder(Color.BLUE, 2));
    }

    // Style weekends
    int dayOfWeek = date.getDayOfWeek().getValue() % 7;
    if (dayOfWeek == 0 || dayOfWeek == 6) { // Sunday or Saturday
      dayButton.setForeground(new Color(192, 0, 0)); // Dark red for weekends
    }
    return dayButton;
  }

  /**
   * Shows events for a selected day and handles user actions on the events dialog.
   *
   * @param date The selected date to show events for
   */
  private void showEventsForDay(LocalDate date) {
    List<Event> events = eventsMap != null ? eventsMap.getOrDefault(date, new ArrayList<>()) :
            new ArrayList<>();
    System.out.println(events);

    EventsDialog dialog = new EventsDialog(this, date, events);
    int choice = dialog.showDialog();

    switch (choice) {
      case EventsDialog.ADD_EVENT:
        showAddEventDialog(date);
        break;
      case EventsDialog.EDIT_EVENT:
        Map<String, Object> eventDetails = dialog.getEventDetails();
        if (eventDetails != null) {
          showEditEventDialog(eventDetails, date);
        }
        break;
      default:
        // Dialog closed or cancelled
        break;
    }
  }

  /**
   * Shows the edit event dialog and notifies listeners if changes are made.
   *
   * @param eventDetails Details of the event to be edited
   * @param date The date of the event
   */
  private void showEditEventDialog(Map<String, Object> eventDetails, LocalDate date) {
    String name = eventDetails.get("name").toString();
    LocalDateTime start = (LocalDateTime) eventDetails.get("start");
    LocalDateTime end = (LocalDateTime) eventDetails.get("end");

    // call edit event dialog
    EditEventDialog dialog = new EditEventDialog(this, name, start, end, eventDetails);
    Map<String, Object> updatedEventDetails = dialog.showDialog();
    if (updatedEventDetails != null && !updatedEventDetails.isEmpty()) {
      notifyListeners(listener -> listener.onEditEvent(name, start, end,
              updatedEventDetails));
    }
  }

  /**
   * Shows the add event dialog and notifies listeners if a new event is created.
   *
   * @param date The date for which to add an event
   */
  private void showAddEventDialog(LocalDate date) {
    AddEventDialog dialog = new AddEventDialog(this, date);
    Map<String, Object> eventDetails = dialog.showDialog();
    if (eventDetails != null && !eventDetails.isEmpty()) {
      notifyListeners(listener -> listener.onAddEvent(date, eventDetails));
    }
  }

  @Override
  public void showErrorMessage(String message) {
    MessageDialogs.showError(this, message);
  }

  @Override
  public void showMessage(String message) {
    MessageDialogs.showInfo(this, message);
  }

  @Override
  public void setActiveCalendar(Calendar calendar) {
    this.activeCalendar = calendar;
    // Update UI to reflect the active calendar
    if (calendar != null) {
      String calendarName = CalendarUtils.getCalendarName(calendar);
      calendarDropdown.setSelectedItem(calendarName);
    }
  }

  @Override
  public void setEventsMap(Map<LocalDate, List<Event>> eventsMap) {
    this.eventsMap = eventsMap;
    // Update the view to show event indicators
    updateCalendarView();
  }

  @Override
  public void updateCalendarDropdown(List<Calendar> calendars) {
    calendarDropdown.removeAllItems();
    for (Calendar calendar : calendars) {
      calendarDropdown.addItem(CalendarUtils.getCalendarName(calendar));
    }
  }

  @Override
  public void addCalendarViewListener(CalendarViewListener listener) {
    if (!listeners.contains(listener)) {
      listeners.add(listener);
    }
  }

  /**
   * Notifies all registered listeners with a specified action.
   *
   * @param action The consumer function to execute on each listener
   */
  private void notifyListeners(Consumer<CalendarViewListener> action) {
    for (CalendarViewListener listener : listeners) {
      action.accept(listener);
    }
  }

  @Override
  public Calendar getActiveCalendar() {
    return activeCalendar;
  }
}