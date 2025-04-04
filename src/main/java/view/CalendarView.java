package view;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

import controller.CalendarControllerV3;
import controller.service.UserService;
import model.calendar.AdapterCalendar;
import model.calendar.Calendar;
import model.calendar.Event;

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
  private List<ActionListener> actionListeners = new ArrayList<>();
  private EventActionListener eventActionListener;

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
              + ((AdapterCalendar) activeCalendar).getName());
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

    // add event
    if (choice == 0) {
      Map<String, Object> eventDetails = showAddEventDialog(date);
      // System.out.println("event details : " + eventDetails[0]);
      if (!eventDetails.isEmpty()) {
        eventActionListener.onAddEvent(date, eventDetails);
      }
    } else if (choice == 1 && onEditEvent != null) {
      String eventToEdit = JOptionPane.showInputDialog(this,
              "Enter Event Name to Edit:");
      if (eventToEdit != null && !eventToEdit.trim().isEmpty()) {
        onEditEvent.accept(date, eventToEdit);
      }
    }
  }

  private JButton createAddEventButton(LocalDate date, String eventDetail) {
    JButton button = new JButton("Add Event");
    button.setActionCommand("AddEvent-" + date + "-" + eventDetail);
    return button;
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

  /**
   * Sets the active calendar
   */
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
  public Map<String, Object> showAddEventDialog(LocalDate date) {
    // Create main panel with GridBagLayout for better control
    JPanel panel = new JPanel(new GridBagLayout());
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.insets = new Insets(5, 5, 5, 5);

    // Title field
    JLabel titleLabel = new JLabel("Title:");
    JTextField titleField = new JTextField(20);

    gbc.gridx = 0;
    gbc.gridy = 0;
    panel.add(titleLabel, gbc);

    gbc.gridx = 1;
    gbc.gridwidth = 2;
    panel.add(titleField, gbc);

    // Description field
    JLabel descriptionLabel = new JLabel("Description:");
    JTextArea descriptionField = new JTextArea(3, 20);
    descriptionField.setLineWrap(true);
    descriptionField.setWrapStyleWord(true);
    JScrollPane descriptionScrollPane = new JScrollPane(descriptionField);

    gbc.gridx = 0;
    gbc.gridy = 1;
    gbc.gridwidth = 1;
    panel.add(descriptionLabel, gbc);

    gbc.gridx = 1;
    gbc.gridwidth = 2;
    panel.add(descriptionScrollPane, gbc);

    // Location field
    JLabel locationLabel = new JLabel("Location:");
    JTextField locationField = new JTextField(20);

    gbc.gridx = 0;
    gbc.gridy = 2;
    gbc.gridwidth = 1;
    panel.add(locationLabel, gbc);

    gbc.gridx = 1;
    gbc.gridwidth = 2;
    panel.add(locationField, gbc);

    // Public/Private setting
    JLabel visibilityLabel = new JLabel("Visibility:");
    JRadioButton privateRadio = new JRadioButton("Private");
    JRadioButton publicRadio = new JRadioButton("Public");

    ButtonGroup visibilityGroup = new ButtonGroup();
    visibilityGroup.add(privateRadio);
    visibilityGroup.add(publicRadio);
    privateRadio.setSelected(true);  // Default to private

    JPanel visibilityPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    visibilityPanel.add(privateRadio);
    visibilityPanel.add(publicRadio);

    gbc.gridx = 0;
    gbc.gridy = 3;
    gbc.gridwidth = 1;
    panel.add(visibilityLabel, gbc);

    gbc.gridx = 1;
    gbc.gridwidth = 2;
    panel.add(visibilityPanel, gbc);

    // Start datetime
    JLabel startLabel = new JLabel("Start:");
    JSpinner startDateSpinner = createDateTimeSpinner(date);

    gbc.gridx = 0;
    gbc.gridy = 4;
    gbc.gridwidth = 1;
    panel.add(startLabel, gbc);

    gbc.gridx = 1;
    gbc.gridwidth = 2;
    panel.add(startDateSpinner, gbc);

    // End datetime
    JLabel endLabel = new JLabel("End:");
    JSpinner endDateSpinner = createDateTimeSpinner(date);

    gbc.gridx = 0;
    gbc.gridy = 5;
    gbc.gridwidth = 1;
    panel.add(endLabel, gbc);

    gbc.gridx = 1;
    gbc.gridwidth = 2;
    panel.add(endDateSpinner, gbc);

    // All day checkbox
    JCheckBox allDayCheckBox = new JCheckBox("All day");

    gbc.gridx = 0;
    gbc.gridy = 6;
    gbc.gridwidth = 3;
    panel.add(allDayCheckBox, gbc);

    // Repeats checkbox
    JCheckBox repeatsCheckBox = new JCheckBox("Repeats");

    gbc.gridx = 0;
    gbc.gridy = 7;
    gbc.gridwidth = 3;
    panel.add(repeatsCheckBox, gbc);

    // Panel for repeat options (initially invisible)
    JPanel repeatPanel = new JPanel(new GridBagLayout());
    GridBagConstraints repeatGbc = new GridBagConstraints();
    repeatGbc.fill = GridBagConstraints.HORIZONTAL;
    repeatGbc.insets = new Insets(2, 5, 2, 5);

    // Weekday checkboxes
    JLabel daysLabel = new JLabel("Days:");
    repeatGbc.gridx = 0;
    repeatGbc.gridy = 0;
    repeatPanel.add(daysLabel, repeatGbc);

    String[] weekdays = {"M", "T", "W", "Th", "F", "Sa", "Su"};
    JCheckBox[] dayCheckboxes = new JCheckBox[weekdays.length];

    JPanel weekdaysPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    for (int i = 0; i < weekdays.length; i++) {
      dayCheckboxes[i] = new JCheckBox(weekdays[i]);
      weekdaysPanel.add(dayCheckboxes[i]);
    }

    repeatGbc.gridx = 1;
    repeatGbc.gridwidth = 2;
    repeatPanel.add(weekdaysPanel, repeatGbc);

    // Ends options
    JLabel endsLabel = new JLabel("Ends:");
    repeatGbc.gridx = 0;
    repeatGbc.gridy = 1;
    repeatGbc.gridwidth = 1;
    repeatPanel.add(endsLabel, repeatGbc);

    // Radio buttons for end options
    JRadioButton endOnDateRadio = new JRadioButton("On");
    JRadioButton endAfterCountRadio = new JRadioButton("After");

    ButtonGroup endGroup = new ButtonGroup();
    endGroup.add(endOnDateRadio);
    endGroup.add(endAfterCountRadio);
    endOnDateRadio.setSelected(true);

    // End date spinner
    JSpinner endOnDateSpinner = createDateSpinner(date.plusMonths(1));

    // End after count spinner
    SpinnerNumberModel countModel = new SpinnerNumberModel(1, 1, 10, 1);
    JSpinner endAfterCountSpinner = new JSpinner(countModel);
    JLabel occurrencesLabel = new JLabel("occurrences");

    // End on date panel
    JPanel endOnDatePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    endOnDatePanel.add(endOnDateRadio);
    endOnDatePanel.add(endOnDateSpinner);

    repeatGbc.gridx = 1;
    repeatGbc.gridy = 1;
    repeatGbc.gridwidth = 2;
    repeatPanel.add(endOnDatePanel, repeatGbc);

    // End after count panel
    JPanel endAfterCountPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    endAfterCountPanel.add(endAfterCountRadio);
    endAfterCountPanel.add(endAfterCountSpinner);
    endAfterCountPanel.add(occurrencesLabel);

    repeatGbc.gridx = 1;
    repeatGbc.gridy = 2;
    repeatGbc.gridwidth = 2;
    repeatPanel.add(endAfterCountPanel, repeatGbc);

    // Add repeat panel to main panel (initially invisible)
    gbc.gridx = 0;
    gbc.gridy = 8;
    gbc.gridwidth = 3;
    repeatPanel.setVisible(false);
    panel.add(repeatPanel, gbc);

    // Set up action listeners

    // All day checkbox listener
    allDayCheckBox.addActionListener(e -> {
      boolean isAllDay = allDayCheckBox.isSelected();
      endDateSpinner.setEnabled(!isAllDay);

      if (isAllDay) {
        // Set end time to end of day
        endDateSpinner.setValue(startDateSpinner.getValue());
      }
    });

    // Repeats checkbox listener
    repeatsCheckBox.addActionListener(e -> {
      repeatPanel.setVisible(repeatsCheckBox.isSelected());
      // Resize the dialog
      SwingUtilities.getWindowAncestor(panel).pack();
    });

    // Radio button listeners to enable/disable appropriate spinners
    endOnDateRadio.addActionListener(e -> {
      endOnDateSpinner.setEnabled(true);
      endAfterCountSpinner.setEnabled(false);
    });

    endAfterCountRadio.addActionListener(e -> {
      endOnDateSpinner.setEnabled(false);
      endAfterCountSpinner.setEnabled(true);
    });

    // Show the dialog box
    int result = JOptionPane.showConfirmDialog(this, panel,
            "Add Event for " + date, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

    if (result == JOptionPane.OK_OPTION) {
      // Collect all event information
      SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
      DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
      String title = titleField.getText().trim();
      String description = descriptionField.getText().trim();
      String location = locationField.getText().trim();
      boolean isPublic = publicRadio.isSelected();

      LocalDateTime start = LocalDateTime.parse(sdf.format(startDateSpinner.getValue()), formatter);
      LocalDateTime end = LocalDateTime.parse(sdf.format(endDateSpinner.getValue()), formatter);
      boolean isAllDay = allDayCheckBox.isSelected();
      boolean repeats = repeatsCheckBox.isSelected();

      Map<String, Object> eventDetails = new HashMap<>();
      eventDetails.put("title", title);
      eventDetails.put("description", description);
      eventDetails.put("location", location);
      eventDetails.put("public", isPublic);
      eventDetails.put("start", start);
      eventDetails.put("end", end);
      eventDetails.put("allday", isAllDay);
      eventDetails.put("repeats", repeats);

      LocalDateTime repeatUntil = null;
      Integer repeatCount = null;
      Set<DayOfWeek> repeatDays = null;
      if (repeats) {
        // Add weekday information
        repeatDays = new HashSet<>();
        for (int i = 0; i < weekdays.length; i++) {
          if (dayCheckboxes[i].isSelected()) {
            switch (weekdays[i]) {
              case "M":
                repeatDays.add(DayOfWeek.MONDAY);
                break;
              case "T":
                repeatDays.add(DayOfWeek.TUESDAY);
                break;
              case "W":
                repeatDays.add(DayOfWeek.WEDNESDAY);
                break;
              case "Th":
                repeatDays.add(DayOfWeek.THURSDAY);
                break;
              case "F":
                repeatDays.add(DayOfWeek.FRIDAY);
                break;
              case "Sa":
                repeatDays.add(DayOfWeek.SATURDAY);
                break;
              case "Su":
                repeatDays.add(DayOfWeek.SUNDAY);
                break;
              default:
            }
          }
        }
        eventDetails.put("repeatdays", repeatDays);

        // Add end information
        if (endOnDateRadio.isSelected()) {
          SimpleDateFormat dateSdf = new SimpleDateFormat("yyyy-MM-dd");
          Date repeatUntilD = (Date) endOnDateSpinner.getValue();
          repeatUntil = (LocalDateTime.ofInstant(repeatUntilD.toInstant(), ZoneId.systemDefault()));
          eventDetails.put("repeatuntil", repeatUntil);
        } else {
          repeatCount = (Integer) endAfterCountSpinner.getValue();
          eventDetails.put("repeatcount", repeatCount);
        }
      }

      return eventDetails;
    }

    return null;
  }


  public void setEventActionListener(EventActionListener listener) {
    this.eventActionListener = listener;
  }

  /**
   * Creates a date spinner initialized with the given date
   *
   * @param date The date to initialize the spinner with
   * @return A configured JSpinner for date input
   */
  private JSpinner createDateSpinner(LocalDate date) {
    // Create a date model for date only
    SpinnerDateModel model = new SpinnerDateModel();
    JSpinner spinner = new JSpinner(model);
    spinner.setEditor(new JSpinner.DateEditor(spinner, "yyyy-MM-dd"));
    return spinner;
  }

  /**
   * Creates a date and time spinner initialized with the given date
   *
   * @param date The date to initialize the spinner with
   * @return A configured JSpinner for date and time input
   */
  private JSpinner createDateTimeSpinner(LocalDate date) {
    // Create a date model with hours and minutes
    SpinnerDateModel model = new SpinnerDateModel();
    JSpinner spinner = new JSpinner(model);
    spinner.setEditor(new JSpinner.DateEditor(spinner, "yyyy-MM-dd HH:mm"));
    return spinner;
  }

  @Override
  public void addActionListener(ActionListener listener) {
    addCalendarButton.addActionListener(listener);
    actionListeners.add(listener);
  }

  private void notifyActionListeners(String actionCommand) {
    ActionEvent event = new ActionEvent(this, ActionEvent.ACTION_PERFORMED, actionCommand);
    for (ActionListener listener : actionListeners) {
      listener.actionPerformed(event);
    }
  }

  /**
   * Updates the calendar dropdown with available calendars
   */
  @Override
  public void updateCalendarDropdown(List<Calendar> calendars) {
    calendarDropdown.removeAllItems();
    for (Calendar cal : calendars) {
      calendarDropdown.addItem(((AdapterCalendar) cal).getName());
    }
  }

  /**
   * Event handlers
   */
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
