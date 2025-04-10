package view.dialogs;

import javax.swing.JTextField;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JDialog;
import javax.swing.JComboBox;
import javax.swing.JFrame;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.TimeZone;

/**
 * Dialog for editing an existing calendar.
 * This dialog allows users to modify the name and timezone of an existing calendar.
 */
public class EditCalendarDialog extends JDialog implements ActionListener {
  private final JTextField nameField;
  private final JComboBox<String> timezoneComboBox;
  private final JButton saveButton;
  private final JButton cancelButton;
  private String[] result = null;

  /**
   * Creates a new dialog for editing a calendar.
   *
   * @param parent The parent frame
   * @param currentName The current name of the calendar
   * @param currentTimezone The current timezone of the calendar
   */
  public EditCalendarDialog(JFrame parent, String currentName, String currentTimezone) {
    super(parent, "Edit Calendar", true);
    setLayout(new BorderLayout());

    // Create form panel with GridBagLayout for better control
    JPanel formPanel = new JPanel(new GridBagLayout());
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.insets = new Insets(5, 5, 5, 5);

    // Calendar name
    gbc.gridx = 0;
    gbc.gridy = 0;
    formPanel.add(new JLabel("Calendar Name:"), gbc);

    gbc.gridx = 1;
    gbc.gridy = 0;
    gbc.weightx = 1.0;
    nameField = new JTextField(currentName, 20);
    formPanel.add(nameField, gbc);

    // Timezone
    gbc.gridx = 0;
    gbc.gridy = 1;
    gbc.weightx = 0.0;
    formPanel.add(new JLabel("Timezone:"), gbc);

    gbc.gridx = 1;
    gbc.gridy = 1;
    gbc.weightx = 1.0;
    String[] timezones = getAvailableTimezones();
    timezoneComboBox = new JComboBox<>(timezones);
    timezoneComboBox.setSelectedItem(currentTimezone);
    formPanel.add(timezoneComboBox, gbc);

    // Buttons panel
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    saveButton = new JButton("Save");
    cancelButton = new JButton("Cancel");
    saveButton.addActionListener(this);
    cancelButton.addActionListener(this);
    buttonPanel.add(saveButton);
    buttonPanel.add(cancelButton);

    // Add panels to dialog
    add(formPanel, BorderLayout.CENTER);
    add(buttonPanel, BorderLayout.SOUTH);

    // Set dialog properties
    pack();
    setResizable(false);
    setLocationRelativeTo(parent);
  }

  /**
   * Get an array of available timezones.
   *
   * @return String array of timezone IDs
   */
  private String[] getAvailableTimezones() {
    String[] availableTimezones = TimeZone.getAvailableIDs();
    java.util.Arrays.sort(availableTimezones);
    return availableTimezones;
  }

  /**
   * Shows the dialog and returns the result.
   *
   * @return String array with [name, timezone] or null if canceled
   */
  public String[] showDialog() {
    setVisible(true);
    return result;
  }

  @Override
  public void actionPerformed(ActionEvent e) {
    if (e.getSource() == saveButton) {
      String name = nameField.getText().trim();
      String timezone = (String) timezoneComboBox.getSelectedItem();

      if (name.isEmpty()) {
        JOptionPane.showMessageDialog(this,
                "Please enter a calendar name.",
                "Validation Error",
                JOptionPane.ERROR_MESSAGE);
        return;
      }

      result = new String[]{name, timezone};
      dispose();
    } else if (e.getSource() == cancelButton) {
      result = null;
      dispose();
    }
  }
}