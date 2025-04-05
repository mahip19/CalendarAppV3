package view.dialogs;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Dialog for exporting a calendar.
 */
public class ExportCalendarDialog {
  private final Component parent;
  private JTextField filenameField;
  private boolean exportConfirmed = false;

  public ExportCalendarDialog(Component parent) {
    this.parent = parent;
  }

  public String showDialog() {
    // Create custom dialog
    JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(parent),
            "Export Calendar", true);
    dialog.setLayout(new BorderLayout());

    // Create content panel
    JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
    contentPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

    // Create form panel
    JPanel formPanel = new JPanel(new GridLayout(2, 1, 5, 5));
    JLabel instructionLabel = new JLabel("Enter filename for calendar export:");
    filenameField = new JTextField(20);

    formPanel.add(instructionLabel);
    formPanel.add(filenameField);

    contentPanel.add(formPanel, BorderLayout.CENTER);

    // Create buttons panel
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    JButton exportButton = new JButton("Export");
    JButton cancelButton = new JButton("Cancel");

    exportButton.addActionListener(e -> {
      String filename = filenameField.getText().trim();
      if (filename.isEmpty()) {
        JOptionPane.showMessageDialog(dialog,
                "Please enter a filename",
                "Error",
                JOptionPane.ERROR_MESSAGE);
        return;
      }

      // Add .csv extension if not present
      if (!filename.toLowerCase().endsWith(".csv")) {
        filename = filename + ".csv";
        filenameField.setText(filename);
      }

      exportConfirmed = true;
      dialog.dispose();
    });

    cancelButton.addActionListener(e -> dialog.dispose());

    buttonPanel.add(exportButton);
    buttonPanel.add(cancelButton);

    dialog.add(contentPanel, BorderLayout.CENTER);
    dialog.add(buttonPanel, BorderLayout.SOUTH);

    // Set focus to filename field
    dialog.addWindowListener(new java.awt.event.WindowAdapter() {
      public void windowOpened(java.awt.event.WindowEvent evt) {
        filenameField.requestFocus();
      }
    });

    // Configure dialog
    dialog.pack();
    dialog.setLocationRelativeTo(parent);
    dialog.setResizable(false);
    dialog.setVisible(true);

    // Return filename if export was confirmed
    if (exportConfirmed) {
      return filenameField.getText().trim();
    }

    return null;
  }
}