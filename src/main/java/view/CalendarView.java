package view;

import controller.service.UserService;
import model.calendar.AdapterCalendar;
import model.calendar.Calendar;
import model.calendar.Event;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionListener;
import java.io.File;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * The GUI implementation of the calendar view.
 */
public class CalendarView extends JFrame implements IView {
  private JComboBox<String> calendarDropdown;
  private JLabel monthLabel;
  private JPanel calendarPanel;
  private Calendar activeCalendar;
  private LocalDate selectedDate = LocalDate.now();
  private YearMonth currentMonth;
  private Consumer<String> onCalendarSelection;
  private JButton addCalendarButton;
  private Runnable onAddCalendar, onPreviousMonth, onNextMonth, onExportCalendar;
  private Consumer<File> onImportCalendar;
  private Consumer<LocalDate> onDaySelected;
  private BiConsumer<LocalDate, String> onAddEvent, onEditEvent;
  private UserService service;
  private Map<LocalDate, List<Event>> listOfEventsOnDay;

  /**
   * Constructs the Calendar GUI.
   */
  public CalendarView() {
    setTitle("Calendar Application");
    setSize(600, 600);
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setLayout(new BorderLayout());

    currentMonth = YearMonth.now();
    listOfEventsOnDay = new HashMap<>();

    // Top Panel
    JPanel topPanel = new JPanel(new FlowLayout());
    addCalendarButton = new JButton("Add Calendar");
    JButton prevMonthButton = new JButton("<");
    JButton nextMonthButton = new JButton(">");
    monthLabel = new JLabel("", SwingConstants.CENTER);
    calendarDropdown = new JComboBox<>();
    JButton importButton = new JButton("Import");
    JButton exportButton = new JButton("Export");

    // Add action listeners
    //addCalendarButton.addActionListener(e -> {
    //  if (onAddCalendar != null) onAddCalendar.run();
    //});

    prevMonthButton.addActionListener(e -> changeMonth(-1));
    nextMonthButton.addActionListener(e -> changeMonth(1));


    importButton.addActionListener(e -> {
      JFileChooser fileChooser = new JFileChooser();
      fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files", "csv"));
      int returnValue = fileChooser.showOpenDialog(this);
      if (returnValue == JFileChooser.APPROVE_OPTION) {
        File selectedFile = fileChooser.getSelectedFile();
        if (onImportCalendar != null) onImportCalendar.accept(selectedFile);
      }
    });

    exportButton.addActionListener(e -> {
      if (onExportCalendar != null) onExportCalendar.run();
    });

    // Add components to the top panel
    topPanel.add(addCalendarButton);
    topPanel.add(prevMonthButton);
    topPanel.add(monthLabel);
    topPanel.add(nextMonthButton);
    topPanel.add(calendarDropdown);
    topPanel.add(importButton);
    topPanel.add(exportButton);

    add(topPanel, BorderLayout.NORTH);

    // Main Calendar Panel
    calendarPanel = new JPanel(new GridLayout(0, 7));
    add(calendarPanel, BorderLayout.CENTER);

    updateCalendarView();
  }

  private void changeMonth(int offset) {
    currentMonth = currentMonth.plusMonths(offset);
    updateCalendarView();
  }

  @Override
  public void makeVisible() {
    this.setVisible(true);
  }

  /**
   * Updates the calendar display.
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

  private JButton getJButton(int day, LocalDate date, LocalDate today) {
    JButton dayButton = getDayButton(day, date, today);
    dayButton.addActionListener(e -> {
      System.out.println("day clicked " + date + " in cal : "
              + ((AdapterCalendar)activeCalendar).getName());
      showEventsDialog(date, listOfEventsOnDay.get(date));
    });
    return dayButton;
  }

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
   * Prompts the user to enter a calendar name.
   */
  @Override
  public String promptForCalendarName() {
    return JOptionPane.showInputDialog(this, "Enter Calendar Name:");
  }

  /**
   * Displays a dialog showing events for a selected day.
   */
  @Override
  public void showEventsDialog(LocalDate date, List<Event> events) {
    StringBuilder eventList = new StringBuilder();
    System.out.println("in view, events size on date : " + events.size() + " " + date);
    for (Event event : events) {
      eventList.append(event.getName()).append("\n");
    }

    String[] options = {"Add Event", "Edit Event", "Close"};
    int choice = JOptionPane.showOptionDialog(this, eventList.toString(),
            "Events on " + date, JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
            null, options, options[2]);

    if (choice == 0 && onAddEvent != null) {
      String newEvent = JOptionPane.showInputDialog(this, "Enter Event Details:");
      if (newEvent != null && !newEvent.trim().isEmpty()) {
        onAddEvent.accept(date, newEvent);
      }
    } else if (choice == 1 && onEditEvent != null) {
      String eventToEdit = JOptionPane.showInputDialog(this, "Enter Event Name to Edit:");
      if (eventToEdit != null && !eventToEdit.trim().isEmpty()) {
        onEditEvent.accept(date, eventToEdit);
      }
    }
  }

  /**
   * Displays an error message.
   */
  @Override
  public void showErrorMessage(String message) {
    JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
  }

  /**
   * Displays a success message.
   */
  @Override
  public void showMessage(String message) {
    JOptionPane.showMessageDialog(this, message, "Info", JOptionPane.INFORMATION_MESSAGE);
  }

  /** Sets the active calendar */
  @Override
  public void setActiveCalendar(Calendar calendar) {
    this.activeCalendar = calendar;
    if (calendar != null) {
      calendarDropdown.setSelectedItem(((AdapterCalendar) calendar).getName());
      // populate list of events on a day
    }
  }

  @Override
  public void setListOfEventsOnDay(Map<LocalDate, List<Event>> listOfEventsOnDay) {
    this.listOfEventsOnDay = listOfEventsOnDay;
  }

  @Override
  public void addActionListener(ActionListener listener) {
    addCalendarButton.addActionListener(listener);

  }

  /** Updates the calendar dropdown with available calendars */
  @Override
  public void updateCalendarDropdown(List<Calendar> calendars) {
    calendarDropdown.removeAllItems();
    for (Calendar cal : calendars) {
      calendarDropdown.addItem(((AdapterCalendar) cal).getName());
    }
  }

  /** Event handlers */
  @Override
  public void setOnCalendarSelection(Consumer<String> onCalendarSelection) {
    this.onCalendarSelection = onCalendarSelection;
  }


  @Override
  public void setOnAddCalendar(Runnable onAddCalendar) {
    this.onAddCalendar = onAddCalendar;
  }


  @Override
  public void setOnPreviousMonth(Runnable onPreviousMonth) {
    this.onPreviousMonth = onPreviousMonth;
  }

  @Override
  public void setOnNextMonth(Runnable onNextMonth) {
    this.onNextMonth = onNextMonth;
  }


  @Override
  public void setOnImportCalendar(Consumer<File> onImportCalendar) {
    this.onImportCalendar = onImportCalendar;
  }


  @Override
  public void setOnExportCalendar(Runnable onExportCalendar) {
    this.onExportCalendar = onExportCalendar;
  }


  @Override
  public void setOnDaySelected(Consumer<LocalDate> onDaySelected) {
    this.onDaySelected = onDaySelected;
  }


  @Override
  public void setOnAddEvent(BiConsumer<LocalDate, String> onAddEvent) {
    this.onAddEvent = onAddEvent;
  }


  @Override
  public void setOnEditEvent(BiConsumer<LocalDate, String> onEditEvent) {
    this.onEditEvent = onEditEvent;
  }

  @Override
  public String[] showCreateCalDialog() {
    JPanel panel = new JPanel(new GridLayout(0, 1));

    JTextField nameField = new JTextField(10);
    JComboBox<String> timezoneComboBox = new JComboBox<>();

    // Add available timezones to the combo box
    String[] availableTimezones = TimeZone.getAvailableIDs();
    for (String tzId : availableTimezones) {
      timezoneComboBox.addItem(tzId);
    }

    // Set default to system timezone
    timezoneComboBox.setSelectedItem(TimeZone.getDefault().getID());

    panel.add(new JLabel("Calendar Name:"));
    panel.add(nameField);
    panel.add(new JLabel("Timezone:"));
    panel.add(timezoneComboBox);

    int result = JOptionPane.showConfirmDialog(this, panel,
            "Create New Calendar", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

    if (result == JOptionPane.OK_OPTION) {
      String name = nameField.getText().trim();
      String timezone = (String) timezoneComboBox.getSelectedItem();

      if (name.isEmpty()) {
        showErrorMessage("Calendar name cannot be empty!");
        return null;
      }

      return new String[]{name, timezone};
    }

    return null;
  }
}
