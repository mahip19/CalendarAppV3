package view.dialogs;

import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.FlowLayout;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.swing.JTextField;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JRadioButton;
import javax.swing.SwingUtilities;
import javax.swing.JSpinner;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.ButtonGroup;
import javax.swing.SpinnerNumberModel;
import javax.swing.SpinnerDateModel;

/**
 * Dialog for adding a new event.
 */
public class AddEventDialog extends Component {
  private final LocalDate date;

  // Form components
  private JTextField titleField;
  private JTextArea descriptionField;
  private JTextField locationField;
  private JRadioButton publicRadio;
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
  private final Component parent;

  /**
   * Initializes the parent component of this dialog and the date on which this dialog appears.
   * @param parent the parent dialog.
   * @param date the selected date.
   */
  public AddEventDialog(Component parent, LocalDate date) {
    this.date = date;
    this.parent = parent;
  }

  /**
   * This public method returns a map of objects which includes all details of newly created event.
   * @return a map of objects where each key represents an event property.
   */
  public Map<String, Object> showDialog() {
    JPanel panel = createMainPanel();
    setupActionListeners();

    // Show the dialog box
    int result = JOptionPane.showConfirmDialog(this, panel, "Add Event for "
            + date, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

    return (result == JOptionPane.OK_OPTION) ? collectEventDetails() : null;
  }

  /**
   * Creates the main panel for the event dialog with all input fields and options.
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
   * Adds basic event information fields to the dialog panel.
   * Includes title, description, location, and visibility settings.
   *
   * @param panel The panel to add components to
   * @param gbc The grid bag constraints for component layout
   */
  private void addBasicInfoFields(JPanel panel, GridBagConstraints gbc) {
    // Title field
    titleField = new JTextField(20);
    addLabelAndComponent(panel, gbc, 0, "Title:", titleField);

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
    JRadioButton privateRadio = new JRadioButton("Private");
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
   * Adds date and time selection fields to the dialog panel.
   * Includes start date/time, end date/time, all-day option, and repeats option.
   *
   * @param panel The panel to add components to
   * @param gbc The grid bag constraints for component layout
   */
  private void addDateTimeFields(JPanel panel, GridBagConstraints gbc) {
    // Start datetime
    startDateSpinner = createDateTimeSpinner(date);
    addLabelAndComponent(panel, gbc, 4, "Start:", startDateSpinner);

    // End datetime
    endDateSpinner = createDateTimeSpinner(date);
    addLabelAndComponent(panel, gbc, 5, "End:", endDateSpinner);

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
   * Adds repeating event options to the main panel.
   * This includes days of the week and end condition options.
   *
   * @param panel The panel to add components to
   * @param gbc The grid bag constraints for component layout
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
   * Creates the panel containing all the repeating event options.
   *
   * @return A configured panel with repeating event options
   */
  private JPanel createRepeatOptionsPanel() {
    JPanel repeatPanel = new JPanel(new GridBagLayout());
    GridBagConstraints repeatGbc = new GridBagConstraints();
    repeatGbc.fill = GridBagConstraints.HORIZONTAL;
    repeatGbc.insets = new Insets(2, 5, 2, 5);

    // Weekday checkboxes
    addWeekdayCheckboxes(repeatPanel, repeatGbc);

    // End options
    addEndOptions(repeatPanel, repeatGbc);

    return repeatPanel;
  }

  /**
   * Adds weekday selection checkboxes to the repeat options panel.
   *
   * @param repeatPanel The panel to add components to
   * @param repeatGbc The grid bag constraints for component layout
   */
  private void addWeekdayCheckboxes(JPanel repeatPanel, GridBagConstraints repeatGbc) {
    JLabel daysLabel = new JLabel("Days:");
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
   * Allows selecting between ending on a specific date or after a number of occurrences.
   *
   * @param repeatPanel The panel to add components to
   * @param repeatGbc The grid bag constraints for component layout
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

    // End date spinner
    endOnDateSpinner = createDateSpinner(date.plusMonths(1));

    // End after count spinner
    SpinnerNumberModel countModel = new SpinnerNumberModel(1, 1, 10,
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
   * Helper method to add a label and its associated component to a panel.
   *
   * @param panel The panel to add components to
   * @param gbc The grid bag constraints for component layout
   * @param row The row index in the grid
   * @param labelText The text for the label
   * @param component The component to be added next to the label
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
   * Sets up action listeners for interactive components in the dialog.
   * Handles checkbox and radio button state changes.
   */
  private void setupActionListeners() {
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
      SwingUtilities.getWindowAncestor(repeatPanel).pack();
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
  }

  /**
   * Collects all event details from the dialog fields and validates required inputs.
   *
   * @return A map containing all event details, or null if validation fails
   */
  private Map<String, Object> collectEventDetails() {
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // Basic event details
    String title = titleField.getText().trim();
    String description = descriptionField.getText().trim();
    String location = locationField.getText().trim();
    boolean isPublic = publicRadio.isSelected();

    // Date and time
    LocalDateTime start = LocalDateTime.parse(sdf.format(startDateSpinner.getValue()), formatter);
    LocalDateTime end = LocalDateTime.parse(sdf.format(endDateSpinner.getValue()), formatter);
    boolean isAllDay = allDayCheckBox.isSelected();
    boolean repeats = repeatsCheckBox.isSelected();

    System.out.println("in add event dialog : title : " + title.isEmpty());

    if (title.isEmpty()) {
      MessageDialogs.showError(parent, "Calendar name cannot be empty!");
      return null;
    }

    // Create event details map
    Map<String, Object> eventDetails = new HashMap<>();
    eventDetails.put("title", title);
    eventDetails.put("description", description);
    eventDetails.put("location", location);
    eventDetails.put("public", isPublic);
    eventDetails.put("start", start);
    eventDetails.put("end", end);
    eventDetails.put("allday", isAllDay);
    eventDetails.put("repeats", repeats);

    // Add repeating event details if applicable
    if (repeats) {
      if (!addRepeatDetails(eventDetails)) {
        return null;
      }
    }

    return eventDetails;
  }

  /**
   * Adds repeating event details to the event details map and validates them.
   *
   * @param eventDetails The map to add repeat details to
   * @return true if successful, false if validation fails
   */
  private boolean addRepeatDetails(Map<String, Object> eventDetails) {
    // Get selected weekdays
    String repeatDays = getSelectedWeekdays();
    if (repeatDays == null) {
      return false;
    }
    eventDetails.put("repeatdays", repeatDays);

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
    return true;
  }

  /**
   * Gets the selected weekdays for a recurring event and validates the selection.
   *
   * @return A comma-separated string of selected weekdays, or null if validation fails
   */
  private String getSelectedWeekdays() {
    String[] weekdays = {"M", "T", "W", "Th", "F", "Sa", "Su"};
    StringBuilder sb = new StringBuilder();
    boolean noRepeatDays = true;
    for (int i = 0; i < weekdays.length; i++) {
      if (dayCheckboxes[i].isSelected()) {
        noRepeatDays = false;
        sb.append(weekdays[i]).append(",");
      }
    }
    if (noRepeatDays) {
      MessageDialogs.showError(parent,
              "A recurring event must have at least on repeat day!");
      return null;

    }
    sb.deleteCharAt(sb.length() - 1);
    return sb.toString();
  }

  /**
   * Creates a date spinner initialized with the given date.
   *
   * @param date The date to initialize the spinner with
   * @return A configured JSpinner for date input
   */
  private JSpinner createDateSpinner(LocalDate date) {
    Date initialDate = Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
    SpinnerDateModel model = new SpinnerDateModel(initialDate, null, null,
            Calendar.DAY_OF_MONTH);
    JSpinner spinner = new JSpinner(model);
    spinner.setEditor(new JSpinner.DateEditor(spinner, "yyyy-MM-dd"));
    return spinner;
  }

  /**
   * Creates a date and time spinner initialized with the given date.
   *
   * @param date The date to initialize the spinner with
   * @return A configured JSpinner for date and time input
   */
  private JSpinner createDateTimeSpinner(LocalDate date) {
    Date initialDate = Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
    SpinnerDateModel model = new SpinnerDateModel(initialDate, null, null,
            Calendar.DAY_OF_MONTH);
    JSpinner spinner = new JSpinner(model);
    spinner.setEditor(new JSpinner.DateEditor(spinner, "yyyy-MM-dd HH:mm"));
    return spinner;
  }
}