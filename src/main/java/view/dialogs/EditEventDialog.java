package view.dialogs;


import java.awt.Component;
import java.awt.Frame;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.Set;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;

import javax.swing.JTextField;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JButton;
import javax.swing.JRadioButton;
import javax.swing.SwingUtilities;
import javax.swing.JSpinner;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JDialog;
import javax.swing.JScrollPane;
import javax.swing.ButtonGroup;
import javax.swing.SpinnerNumberModel;
import javax.swing.SpinnerDateModel;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Dialog for editing an existing event.
 */
public class EditEventDialog {
  private final Component parent;
  private final String eventName;
  private final LocalDateTime startDateTime;
  private final LocalDateTime endDateTime;
  private boolean saveClicked = false;
  private final boolean isRecurring;
  private final Map<String, Object> originalEventDetails;

  // Form components
  private JTextField titleField;
  private JTextArea descriptionField;
  private JTextField locationField;
  private JRadioButton publicRadio;
  private JRadioButton privateRadio;
  private JSpinner startDateSpinner;
  private JSpinner endDateSpinner;
  private JCheckBox allDayCheckBox;
  private JCheckBox repeatsCheckBox;
  private JPanel repeatPanel;
  private JCheckBox[] dayCheckboxes;
  private JRadioButton endOnDateRadio;
  private JRadioButton endAfterCountRadio;
  private JSpinner endOnDateSpinner;
  private JSpinner endAfterCountSpinner;

  // Validation
  private JLabel errorLabel;

  /**
   * Creates a new EditEventDialog with basic event details.
   *
   * @param parent Parent component
   * @param eventName Event name
   * @param startDateTime Start date/time
   * @param endDateTime End date/time
   */
  public EditEventDialog(Component parent, String eventName, LocalDateTime startDateTime,
                         LocalDateTime endDateTime, Map<String, Object> eventDetails) {
    this.parent = parent;
    this.eventName = eventName;
    this.startDateTime = startDateTime;
    this.endDateTime = endDateTime;
    System.out.println("eventdetails " + eventDetails);
    this.isRecurring = eventDetails.containsKey("repeats") && (Boolean) eventDetails.get("repeats");
    this.originalEventDetails = eventDetails;
  }

  /**
   * This method will be called by controller to fetch the updated details of an event.
   * @return a map of updated event details where each key represents an event property.
   */
  public Map<String, Object> showDialog() {
    System.out.println("originalEventDetails: " + originalEventDetails);
    for (Map.Entry<String, Object> entry : originalEventDetails.entrySet()) {
      System.out.println(entry.getKey() + ": " + entry.getValue());
    }
    // Create a custom dialog directly (not using JOptionPane)
    JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(parent),
            "Edit Event: " + eventName, true);
    dialog.setLayout(new BorderLayout());

    // Create content panel
    JPanel contentPanel = new JPanel(new BorderLayout());
    contentPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

    // Create form panel
    JPanel formPanel = createMainPanel();
    contentPanel.add(formPanel, BorderLayout.CENTER);

    // Error message label
    errorLabel = new JLabel("");
    errorLabel.setForeground(Color.RED);
    errorLabel.setVisible(false);
    contentPanel.add(errorLabel, BorderLayout.SOUTH);

    // Button panel
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    JButton saveButton = new JButton("Save");
    JButton cancelButton = new JButton("Cancel");

    // Add action listeners
    saveButton.addActionListener(e -> {
      if (validateInput()) {
        saveClicked = true;
        dialog.dispose();
      }
    });

    cancelButton.addActionListener(e -> {
      System.out.println("Cancel clicked in edit event");
      dialog.dispose();
    });

    buttonPanel.add(saveButton);
    buttonPanel.add(cancelButton);

    // Add components to dialog
    dialog.add(contentPanel, BorderLayout.CENTER);
    dialog.add(buttonPanel, BorderLayout.SOUTH);

    // Set up action listeners
    setupActionListeners();

    // Pre-fill form with existing values
    populateForm();

    // Initial validation
    SwingUtilities.invokeLater(this::validateInput);

    // Configure dialog
    dialog.pack();
    dialog.setLocationRelativeTo(parent);
    dialog.setMinimumSize(new Dimension(400, 450));
    dialog.setResizable(true);

    // Set focus to title field
    dialog.addWindowListener(new java.awt.event.WindowAdapter() {
      public void windowOpened(java.awt.event.WindowEvent evt) {
        titleField.requestFocus();
      }
    });

    // Show dialog (blocks until closed)
    dialog.setVisible(true);

    // Return results if save was clicked
    if (saveClicked) {
      Map<String, Object> updatedEventDetails = collectEventDetails();

      // If this is a recurring event, ask how to apply changes
      if (isRecurring) {
        int option = showRecurringEditOptionsDialog();
        if (option != JOptionPane.CLOSED_OPTION) {
          // Add editing options to the map
          updatedEventDetails.put("editAllInstances", option == 0);
          updatedEventDetails.put("editThisAndFollowing", option == 1);
          updatedEventDetails.put("editOnlyThis", option == 2);
          return updatedEventDetails;
        } else {
          // User canceled the recurring options dialog
          return null;
        }
      }

      return updatedEventDetails;
    }

    return null;
  }

  /**
   * Shows a dialog asking how to apply changes to a recurring event.
   *
   * @return Selected option index (0=all, 1=this and following, 2=only this) or CLOSED_OPTION
   */
  private int showRecurringEditOptionsDialog() {
    String[] options = {
        "All events",
        "This and following events",
        "This event"
    };

    String message = "This is a recurring event. How would you like to apply your changes?";

    return JOptionPane.showOptionDialog(
            parent,
            message,
            "Recurring Event",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[0]
    );
  }

  /**
   * Populates the form with values from the original event details.
   */
  private void populateForm() {
    // Set basic fields
    titleField.setText(eventName);

    if (originalEventDetails.containsKey("description")) {
      descriptionField.setText((String) originalEventDetails.get("description"));
    }

    if (originalEventDetails.containsKey("location")) {
      locationField.setText((String) originalEventDetails.get("location"));
    }

    // Set visibility
    if (originalEventDetails.containsKey("public")) {
      boolean isPublic = (Boolean) originalEventDetails.get("public");
      publicRadio.setSelected(isPublic);
      privateRadio.setSelected(!isPublic);
    }

    // Set all-day
    if (originalEventDetails.containsKey("allday")) {
      boolean isAllDay = (Boolean) originalEventDetails.get("allday");
      allDayCheckBox.setSelected(isAllDay);
      endDateSpinner.setEnabled(!isAllDay);
    }

    System.out.println("is recur : " + originalEventDetails.get("repeats"));
    // Set repeating options
    if (originalEventDetails.containsKey("repeats")) {

      boolean repeats = (Boolean) originalEventDetails.get("repeats");
      repeatsCheckBox.setSelected(repeats);
      repeatPanel.setVisible(repeats);

      if (repeats) {
        // Set repeat days
        if (originalEventDetails.containsKey("repeatdays")) {
          Object repeatDaysObj = originalEventDetails.get("repeatdays");
          if (repeatDaysObj instanceof String) {
            String repeatDaysStr = (String) repeatDaysObj;
            selectDaysFromString(repeatDaysStr);
          } else if (repeatDaysObj instanceof Set) {
            @SuppressWarnings("unchecked")
            Set<DayOfWeek> repeatDays = (Set<DayOfWeek>) repeatDaysObj;
            selectDaysFromDayOfWeekSet(repeatDays);
          }
        }

        // Set end options
        if (originalEventDetails.get("repeatuntil") != null) {
          endOnDateRadio.setSelected(true);
          endAfterCountRadio.setSelected(false);
          LocalDateTime repeatUntil = (LocalDateTime) originalEventDetails.get("repeatuntil");
          setDateSpinner(endOnDateSpinner, repeatUntil.toLocalDate());
          endOnDateSpinner.setEnabled(true);
          endAfterCountSpinner.setEnabled(false);
        } else if (originalEventDetails.get("repeatcount") != null) {
          endOnDateRadio.setSelected(false);
          endAfterCountRadio.setSelected(true);
          Integer repeatCount = (Integer) originalEventDetails.get("repeatcount");
          endAfterCountSpinner.setValue(repeatCount == 0 ? 1 : repeatCount);
          endOnDateSpinner.setEnabled(false);
          endAfterCountSpinner.setEnabled(true);
        }
      }
    }
  }

  /**
   * Selects day checkboxes based on a string like "M,W,F".
   */
  private void selectDaysFromString(String daysString) {
    String[] days = daysString.split(",");
    for (String day : days) {
      day = day.trim();
      switch (day) {
        case "M":
          dayCheckboxes[0].setSelected(true);
          break;
        case "T":
          dayCheckboxes[1].setSelected(true);
          break;
        case "W":
          dayCheckboxes[2].setSelected(true);
          break;
        case "Th":
          dayCheckboxes[3].setSelected(true);
          break;
        case "F":
          dayCheckboxes[4].setSelected(true);
          break;
        case "Sa":
          dayCheckboxes[5].setSelected(true);
          break;
        case "Su":
          dayCheckboxes[6].setSelected(true);
          break;
        default:
          // do nothing
          break;
      }
    }
  }

  /**
   * Selects day checkboxes based on a Set of DayOfWeek values.
   */
  private void selectDaysFromDayOfWeekSet(Set<DayOfWeek> days) {
    for (DayOfWeek day : days) {
      switch (day) {
        case MONDAY:
          dayCheckboxes[0].setSelected(true);
          break;
        case TUESDAY:
          dayCheckboxes[1].setSelected(true);
          break;
        case WEDNESDAY:
          dayCheckboxes[2].setSelected(true);
          break;
        case THURSDAY:
          dayCheckboxes[3].setSelected(true);
          break;
        case FRIDAY:
          dayCheckboxes[4].setSelected(true);
          break;
        case SATURDAY:
          dayCheckboxes[5].setSelected(true);
          break;
        case SUNDAY:
          dayCheckboxes[6].setSelected(true);
          break;
      }
    }
  }

  /**
   * Sets a date spinner to a specific date.
   */
  private void setDateSpinner(JSpinner spinner, LocalDate date) {
    Calendar calendar = Calendar.getInstance();
    calendar.set(date.getYear(), date.getMonthValue() - 1, date.getDayOfMonth());
    spinner.setValue(calendar.getTime());
  }

  /**
   * Validates the input f`ields and displays error messages if required fields are missing.
   *
   * @return true if all inputs are valid, false otherwise
   */
  private boolean validateInput() {
    StringBuilder errors = new StringBuilder();

    // Check title (required)
    if (titleField.getText().trim().isEmpty()) {
      errors.append("• Title is required\n");
    }

    // If repeating event, check that at least one day is selected
    if (repeatsCheckBox.isSelected()) {
      boolean anyDaySelected = false;
      for (JCheckBox dayCheckbox : dayCheckboxes) {
        if (dayCheckbox.isSelected()) {
          anyDaySelected = true;
          break;
        }
      }

      if (!anyDaySelected) {
        errors.append("• Select at least one day for repeating events\n");
      }
    }

    // Update UI based on validation result
    boolean isValid = errors.length() == 0;

    if (isValid) {
      errorLabel.setVisible(false);
    } else {
      errorLabel.setText("<html>" + errors.toString().replace("\n", "<br>")
              + "</html>");
      errorLabel.setVisible(true);
    }

    return isValid;
  }

  /**
   * Creates the main panel for the dialog with all input fields.
   *
   * @return A configured panel containing all dialog components
   */
  private JPanel createMainPanel() {
    JPanel panel = new JPanel(new GridBagLayout());
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.insets = new Insets(5, 5, 5, 5);

    addBasicInfoFields(panel, gbc);
    addDateTimeFields(panel, gbc);
    addRepeatOptions(panel, gbc);

    return panel;
  }

  /**
   * Adds basic event information fields to the panel.
   * Includes title, description, location, and visibility settings.
   *
   * @param panel The panel to add components to
   * @param gbc The grid bag constraints for layout
   */
  private void addBasicInfoFields(JPanel panel, GridBagConstraints gbc) {
    // Title field (required)
    titleField = new JTextField(20);

    JLabel titleLabel = new JLabel("Title:*");
    titleLabel.setForeground(Color.BLACK);
    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.gridwidth = 1;
    panel.add(titleLabel, gbc);

    gbc.gridx = 1;
    gbc.gridwidth = 2;
    panel.add(titleField, gbc);

    // Description field
    descriptionField = new JTextArea(3, 20);
    descriptionField.setLineWrap(true);
    descriptionField.setWrapStyleWord(true);
    JScrollPane descriptionScrollPane = new JScrollPane(descriptionField);
    addLabelAndComponent(panel, gbc, 1, "Description:", descriptionScrollPane);

    // Location field
    locationField = new JTextField(20);
    addLabelAndComponent(panel, gbc, 2, "Location:", locationField);

    // Visibility settings
    privateRadio = new JRadioButton("Private");
    publicRadio = new JRadioButton("Public");

    ButtonGroup visibilityGroup = new ButtonGroup();
    visibilityGroup.add(privateRadio);
    visibilityGroup.add(publicRadio);
    privateRadio.setSelected(true);  // Default to private

    JPanel visibilityPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    visibilityPanel.add(privateRadio);
    visibilityPanel.add(publicRadio);

    addLabelAndComponent(panel, gbc, 3, "Visibility:", visibilityPanel);
  }

  /**
   * Adds date and time fields to the panel.
   * Includes start/end datetime fields and options for all-day and repeating events.
   *
   * @param panel The panel to add components to
   * @param gbc The grid bag constraints for layout
   */
  private void addDateTimeFields(JPanel panel, GridBagConstraints gbc) {
    // Start datetime (required)
    startDateSpinner = createDateTimeSpinner(startDateTime);
    JLabel startLabel = new JLabel("Start:*");
    gbc.gridx = 0;
    gbc.gridy = 4;
    gbc.gridwidth = 1;
    panel.add(startLabel, gbc);

    gbc.gridx = 1;
    gbc.gridwidth = 2;
    panel.add(startDateSpinner, gbc);

    // End datetime (required)
    endDateSpinner = createDateTimeSpinner(endDateTime);
    JLabel endLabel = new JLabel("End:*");
    gbc.gridx = 0;
    gbc.gridy = 5;
    gbc.gridwidth = 1;
    panel.add(endLabel, gbc);

    gbc.gridx = 1;
    gbc.gridwidth = 2;
    panel.add(endDateSpinner, gbc);

    // All day checkbox
    allDayCheckBox = new JCheckBox("All day");
    gbc.gridx = 0;
    gbc.gridy = 6;
    gbc.gridwidth = 3;
    panel.add(allDayCheckBox, gbc);

    // Repeats checkbox
    repeatsCheckBox = new JCheckBox("Repeats");
    gbc.gridx = 0;
    gbc.gridy = 7;
    gbc.gridwidth = 3;
    panel.add(repeatsCheckBox, gbc);
  }

  /**
   * Adds recurring event options to the panel.
   *
   * @param panel The panel to add components to
   * @param gbc The grid bag constraints for layout
   */
  private void addRepeatOptions(JPanel panel, GridBagConstraints gbc) {
    repeatPanel = createRepeatOptionsPanel();

    // Add repeat panel to main panel (initially invisible)
    gbc.gridx = 0;
    gbc.gridy = 8;
    gbc.gridwidth = 3;
    repeatPanel.setVisible(false);
    panel.add(repeatPanel, gbc);
  }

  /**
   * Creates a panel with options for recurring events.
   *
   * @return A panel containing repeating event options
   */
  private JPanel createRepeatOptionsPanel() {
    JPanel repeatPanel = new JPanel(new GridBagLayout());
    GridBagConstraints repeatGbc = new GridBagConstraints();
    repeatGbc.fill = GridBagConstraints.HORIZONTAL;
    repeatGbc.insets = new Insets(2, 5, 2, 5);

    // Weekday checkboxes (required if repeating)
    addWeekdayCheckboxes(repeatPanel, repeatGbc);

    // End options
    addEndOptions(repeatPanel, repeatGbc);

    return repeatPanel;
  }

  /**
   * Adds weekday checkboxes to the repeat options panel.
   *
   * @param repeatPanel The panel to add components to
   * @param repeatGbc The grid bag constraints for layout
   */
  private void addWeekdayCheckboxes(JPanel repeatPanel, GridBagConstraints repeatGbc) {
    JLabel daysLabel = new JLabel("Days:*");
    daysLabel.setForeground(Color.BLACK);
    repeatGbc.gridx = 0;
    repeatGbc.gridy = 0;
    repeatPanel.add(daysLabel, repeatGbc);

    String[] weekdays = {"M", "T", "W", "Th", "F", "Sa", "Su"};
    dayCheckboxes = new JCheckBox[weekdays.length];

    JPanel weekdaysPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    for (int i = 0; i < weekdays.length; i++) {
      dayCheckboxes[i] = new JCheckBox(weekdays[i]);
      weekdaysPanel.add(dayCheckboxes[i]);
    }

    repeatGbc.gridx = 1;
    repeatGbc.gridwidth = 2;
    repeatPanel.add(weekdaysPanel, repeatGbc);
  }

  /**
   * Adds end condition options to the repeat options panel.
   *
   * @param repeatPanel The panel to add components to
   * @param repeatGbc The grid bag constraints for layout
   */
  private void addEndOptions(JPanel repeatPanel, GridBagConstraints repeatGbc) {
    JLabel endsLabel = new JLabel("Ends:");
    repeatGbc.gridx = 0;
    repeatGbc.gridy = 1;
    repeatGbc.gridwidth = 1;
    repeatPanel.add(endsLabel, repeatGbc);

    // Radio buttons for end options
    endOnDateRadio = new JRadioButton("On");
    endAfterCountRadio = new JRadioButton("After");

    ButtonGroup endGroup = new ButtonGroup();
    endGroup.add(endOnDateRadio);
    endGroup.add(endAfterCountRadio);
    endOnDateRadio.setSelected(true);

    // End date spinner - default to a month later
    LocalDate defaultEndDate = startDateTime.toLocalDate().plusMonths(1);
    endOnDateSpinner = createDateSpinner(defaultEndDate);

    // End after count spinner
    SpinnerNumberModel countModel = new SpinnerNumberModel(1, 1, 100,
            1);
    endAfterCountSpinner = new JSpinner(countModel);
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
  }

  /**
   * Helper method to add a label and component to a panel.
   *
   * @param panel The panel to add components to
   * @param gbc The grid bag constraints for layout
   * @param row The row in the grid to place the components
   * @param labelText The text for the label
   * @param component The component to add next to the label
   */
  private void addLabelAndComponent(JPanel panel, GridBagConstraints gbc, int row,
                                    String labelText, Component component) {
    JLabel label = new JLabel(labelText);
    gbc.gridx = 0;
    gbc.gridy = row;
    gbc.gridwidth = 1;
    panel.add(label, gbc);

    gbc.gridx = 1;
    gbc.gridwidth = 2;
    panel.add(component, gbc);
  }

  /**
   * Sets up action listeners for form components to handle user interactions.
   */
  private void setupActionListeners() {
    // Add document listener to title field for validation
    titleField.getDocument().addDocumentListener(new DocumentListener() {
      @Override
      public void insertUpdate(DocumentEvent e) {
        validateInput();
      }

      @Override
      public void removeUpdate(DocumentEvent e) {
        validateInput();
      }

      @Override
      public void changedUpdate(DocumentEvent e) {
        validateInput();
      }
    });

    // All day checkbox listener
    allDayCheckBox.addActionListener(e -> {
      boolean isAllDay = allDayCheckBox.isSelected();
      endDateSpinner.setEnabled(!isAllDay);

      if (isAllDay) {
        // Set end time to end of day
        Date startDate = (Date) startDateSpinner.getValue();
        Calendar cal = Calendar.getInstance();
        cal.setTime(startDate);
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        endDateSpinner.setValue(cal.getTime());
      }
      validateInput();
    });

    // Repeats checkbox listener
    repeatsCheckBox.addActionListener(e -> {
      repeatPanel.setVisible(repeatsCheckBox.isSelected());
      // Get the root dialog
      Window window = SwingUtilities.getWindowAncestor(repeatPanel);
      if (window != null) {
        window.pack();
      }
      // Revalidate input since requirements change
      validateInput();
    });

    // Radio button listeners to enable/disable appropriate spinners
    endOnDateRadio.addActionListener(e -> {
      endOnDateSpinner.setEnabled(true);
      endAfterCountSpinner.setEnabled(false);
      validateInput();
    });

    endAfterCountRadio.addActionListener(e -> {
      endOnDateSpinner.setEnabled(false);
      endAfterCountSpinner.setEnabled(true);
      validateInput();
    });

    // Add action listeners to day checkboxes
    for (JCheckBox dayCheckbox : dayCheckboxes) {
      dayCheckbox.addActionListener(e -> validateInput());
    }
  }

  /**
   * Collects all event details from the dialog fields into a map.
   *
   * @return A map containing all event details from the form
   */
  private Map<String, Object> collectEventDetails() {
    // Basic event details
    String title = titleField.getText().trim();
    String description = descriptionField.getText().trim();
    String location = locationField.getText().trim();
    boolean isPublic = publicRadio.isSelected();

    // Date and time
    Date startDate = (Date) startDateSpinner.getValue();
    Date endDate = (Date) endDateSpinner.getValue();

    LocalDateTime start = startDate.toInstant()
            .atZone(ZoneId.systemDefault())
            .toLocalDateTime()
            .truncatedTo(ChronoUnit.SECONDS);

    LocalDateTime end = endDate.toInstant()
            .atZone(ZoneId.systemDefault())
            .toLocalDateTime()
            .truncatedTo(ChronoUnit.SECONDS);

    boolean isAllDay = allDayCheckBox.isSelected();
    boolean repeats = repeatsCheckBox.isSelected();

    // Create event details map
    Map<String, Object> eventDetails = new HashMap<>();
    eventDetails.put("name", title);
    eventDetails.put("description", description);
    eventDetails.put("location", location);
    eventDetails.put("public", isPublic);
    eventDetails.put("startdatetime", start);
    eventDetails.put("enddatetime", end);
    eventDetails.put("allday", isAllDay);
    eventDetails.put("repeats", repeats);

    // Add repeating event details if applicable
    if (repeats) {
      addRepeatDetails(eventDetails);
    }

    return eventDetails;
  }

  /**
   * Adds recurring event details to the event details map.
   *
   * @param eventDetails The map to add repeat details to
   */
  private void addRepeatDetails(Map<String, Object> eventDetails) {
    // Get selected weekdays
    Set<DayOfWeek> repeatDays = new HashSet<>();
    StringBuilder repeatDaysStr = new StringBuilder();
    String[] weekdays = {"M", "T", "W", "Th", "F", "Sa", "Su"};

    for (int i = 0; i < weekdays.length; i++) {
      if (dayCheckboxes[i].isSelected()) {
        if (repeatDaysStr.length() > 0) {
          repeatDaysStr.append(",");
        }
        repeatDaysStr.append(weekdays[i]);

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
            // do nothing
            break;
        }
      }
    }

    eventDetails.put("repeatdays", repeatDaysStr.toString());

    // Add end information
    if (endOnDateRadio.isSelected()) {
      Date repeatUntilD = (Date) endOnDateSpinner.getValue();
      LocalDateTime repeatUntil = LocalDateTime.ofInstant(repeatUntilD.toInstant(),
              ZoneId.systemDefault());
      eventDetails.put("repeatuntil", repeatUntil);
    } else {
      Integer repeatCount = (Integer) endAfterCountSpinner.getValue();
      eventDetails.put("repeatcount", repeatCount);
    }
  }

  /**
   * Creates a date spinner initialized with the given date.
   */
  private JSpinner createDateSpinner(LocalDate date) {
    Calendar calendar = Calendar.getInstance();
    calendar.set(date.getYear(), date.getMonthValue() - 1, date.getDayOfMonth(),
            0, 0, 0);
    Date initialDate = calendar.getTime();

    SpinnerDateModel model = new SpinnerDateModel(initialDate, null, null,
            Calendar.DAY_OF_MONTH);
    JSpinner spinner = new JSpinner(model);
    spinner.setEditor(new JSpinner.DateEditor(spinner, "yyyy-MM-dd"));
    return spinner;
  }

  /**
   * Creates a date and time spinner initialized with the given date/time.
   */
  private JSpinner createDateTimeSpinner(LocalDateTime dateTime) {
    Calendar calendar = Calendar.getInstance();
    calendar.set(dateTime.getYear(),
            dateTime.getMonthValue() - 1,
            dateTime.getDayOfMonth(),
            dateTime.getHour(),
            dateTime.getMinute(),
            0);
    Date initialDate = calendar.getTime();

    SpinnerDateModel model = new SpinnerDateModel(initialDate, null, null,
            Calendar.MINUTE);
    JSpinner spinner = new JSpinner(model);
    spinner.setEditor(new JSpinner.DateEditor(spinner, "yyyy-MM-dd HH:mm"));
    return spinner;
  }
}