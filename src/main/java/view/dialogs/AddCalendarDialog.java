package view.dialogs;

import java.awt.Component;
import java.awt.GridLayout;

import java.util.TimeZone;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JLabel;
import javax.swing.JComboBox;



/**
 * Dialog for adding a new calendar.
 */
public class AddCalendarDialog {
  private final Component parent;

  /**
   * This initializes the parent component.
   * @param parent the parent component.
   */
  public AddCalendarDialog(Component parent) {
    this.parent = parent;
  }

  /**
   * This method will be called by controller to fetch the two input data given by user.
   * calendar name and calendar timezone.
   * @return an array containing calendar name and timezone.
   */
  public String[] showDialog() {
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

    int result = JOptionPane.showConfirmDialog(parent, panel,
            "Create New Calendar", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

    if (result == JOptionPane.OK_OPTION) {
      String name = nameField.getText().trim();
      String timezone = (String) timezoneComboBox.getSelectedItem();

      if (name.isEmpty()) {
        MessageDialogs.showError(parent, "Calendar name cannot be empty!");
        return null;
      }

      return new String[]{name, timezone};
    }

    return null;
  }
}
