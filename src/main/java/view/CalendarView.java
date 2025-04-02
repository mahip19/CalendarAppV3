package view;

import controller.service.UserService;
import model.calendar.AdapterCalendar;
import model.calendar.Calendar;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionListener;
import java.io.File;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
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

  private Consumer<String> onCalendarSelection;
  private JButton addCalendarButton;
  private Runnable onAddCalendar, onPreviousMonth, onNextMonth, onExportCalendar;
  private Consumer<File> onImportCalendar;
  private Consumer<LocalDate> onDaySelected;
  private BiConsumer<LocalDate, String> onAddEvent, onEditEvent;
  private UserService service;

  /**
   * Constructs the Calendar GUI.
   */
  public CalendarView() {
    setTitle("Calendar Application");
    setSize(600, 600);
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setLayout(new BorderLayout());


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

    prevMonthButton.addActionListener(e -> {
      if (onPreviousMonth != null) onPreviousMonth.run();
    });

    nextMonthButton.addActionListener(e -> {
      if (onNextMonth != null) onNextMonth.run();
    });

    calendarDropdown.addActionListener(e -> {
      if (onCalendarSelection != null) {
        String selectedCalendar = (String) calendarDropdown.getSelectedItem();
        onCalendarSelection.accept(selectedCalendar);
      }
    });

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
    calendarPanel = new JPanel(new GridLayout(6, 7));
    add(calendarPanel, BorderLayout.CENTER);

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
    YearMonth yearMonth = YearMonth.from(selectedDate);
    LocalDate firstDayOfMonth = yearMonth.atDay(1);
    int startDayOfWeek = firstDayOfMonth.getDayOfWeek().getValue() % 7;  // Adjust Sunday as 0
    int daysInMonth = yearMonth.lengthOfMonth();

    monthLabel.setText(yearMonth.getMonth() + " " + yearMonth.getYear());

    for (int i = 0; i < startDayOfWeek; i++) {
      calendarPanel.add(new JLabel()); // Empty labels for alignment
    }

    for (int day = 1; day <= daysInMonth; day++) {
      LocalDate date = yearMonth.atDay(day);
      JButton dayButton = new JButton(String.valueOf(day));
      dayButton.addActionListener(e -> {
        if (onDaySelected != null) onDaySelected.accept(date);
      });

      calendarPanel.add(dayButton);
    }

    calendarPanel.revalidate();
    calendarPanel.repaint();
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
  public void showEventsDialog(LocalDate date, List<String> events) {
    StringBuilder eventList = new StringBuilder();
    for (String event : events) {
      eventList.append(event).append("\n");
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
    }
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
