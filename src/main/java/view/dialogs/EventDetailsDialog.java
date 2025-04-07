package view.dialogs;

import model.calendar.Event;

import java.awt.Component;
import java.awt.Frame;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Font;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JButton;
import javax.swing.SwingUtilities;
import javax.swing.JLabel;
import javax.swing.JDialog;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;


/**
 * Dialog for displaying event details and providing options to edit or close.
 */
public class EventDetailsDialog {
  private final Component parent;
  private final Event event;
  private boolean editRequested = false;

  /**
   * Creates a new EventDetailsDialog.
   *
   * @param parent The parent component
   * @param event The event to display details for
   */
  public EventDetailsDialog(Component parent, Event event) {
    this.parent = parent;
    this.event = event;
  }

  /**
   * Shows the dialog and returns event information if edit was requested.
   *
   * @return Map containing event information if edit was requested, null otherwise
   */
  public Map<String, Object> showDialog() {
    // Create a panel to display event details
    JPanel detailsPanel = new JPanel(new BorderLayout(10, 10));
    detailsPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

    // Title at the top
    JLabel titleLabel = new JLabel(event.getName());
    titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 16));
    detailsPanel.add(titleLabel, BorderLayout.NORTH);

    // Event details in the center
    JPanel infoPanel = new JPanel(new GridBagLayout());
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.anchor = GridBagConstraints.WEST;
    gbc.insets = new Insets(5, 5, 5, 5);

    // Define a formatter for date and time
    DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // Add event details
    addDetailRow(infoPanel, gbc, 0, "Start:",
            event.getStartDateTime().format(dateTimeFormatter));
    addDetailRow(infoPanel, gbc, 1, "End:",
            event.getEndDateTime().format(dateTimeFormatter));

    // Add more event properties if available
    if (event.getDescription() != null && !event.getDescription().isEmpty()) {
      addDetailRow(infoPanel, gbc, 2, "Description:", event.getDescription());
    }

    if (event.getLocation() != null && !event.getLocation().isEmpty()) {
      addDetailRow(infoPanel, gbc, 3, "Location:", event.getLocation());
    }

    // Add "All Day" status if applicable
    addDetailRow(infoPanel, gbc, 4, "All Day:", event.isAllDayEvent() ? "Yes" : "No");

    // Add recurring information if available
    if (event.isRecurringEvent()) {
      addDetailRow(infoPanel, gbc, 5, "Recurring:", "Yes");
      // Add specific recurring information if your Event class provides it
    } else {
      addDetailRow(infoPanel, gbc, 5, "Recurring:", "No");
    }

    // Add visibility status if applicable
    addDetailRow(infoPanel, gbc, 6, "Visibility:",
            event.isPublicEvent() ? "Public" : "Private");

    // Wrap info panel in a scroll pane in case there are many details
    JScrollPane scrollPane = new JScrollPane(infoPanel);
    scrollPane.setBorder(null); // Remove border
    detailsPanel.add(scrollPane, BorderLayout.CENTER);

    // Button panel at the bottom
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    JButton editButton = new JButton("Edit");
    JButton closeButton = new JButton("Close");

    // Create and setup the dialog first
    JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(parent),
            "Event Details", true);

    editButton.addActionListener(e -> {
      editRequested = true;
      dialog.dispose();
    });

    closeButton.addActionListener(e -> {
      dialog.dispose();
    });

    buttonPanel.add(editButton);
    buttonPanel.add(closeButton);
    detailsPanel.add(buttonPanel, BorderLayout.SOUTH);

    // Configure and show dialog
    dialog.setContentPane(detailsPanel);
    dialog.pack();
    dialog.setLocationRelativeTo(parent);
    dialog.setResizable(true);
    dialog.setMinimumSize(new Dimension(350, 300));
    dialog.setVisible(true);

    // Return event details if edit was requested
    if (editRequested) {
      Map<String, Object> eventInfo = new HashMap<>();
      eventInfo.put("name", event.getName());
      eventInfo.put("start", event.getStartDateTime());
      eventInfo.put("end", event.getEndDateTime());
      return eventInfo;
    } else {
      return null;
    }
  }

  /**
   * Helper method to add a row of information to the details panel.
   */
  private void addDetailRow(JPanel panel, GridBagConstraints gbc, int row, String label,
                            String value) {
    gbc.gridx = 0;
    gbc.gridy = row;
    gbc.gridwidth = 1;
    gbc.weightx = 0.0;
    JLabel labelComponent = new JLabel(label);
    labelComponent.setFont(labelComponent.getFont().deriveFont(Font.BOLD));
    panel.add(labelComponent, gbc);

    gbc.gridx = 1;
    gbc.weightx = 1.0;

    // For potentially long text, use a text area that wraps
    if (value != null && value.length() > 30) {
      JTextArea textArea = new JTextArea(value);
      textArea.setLineWrap(true);
      textArea.setWrapStyleWord(true);
      textArea.setEditable(false);
      textArea.setBackground(panel.getBackground());
      textArea.setFont(new JLabel().getFont());
      textArea.setBorder(null);
      panel.add(textArea, gbc);
    } else {
      panel.add(new JLabel(value != null ? value : ""), gbc);
    }
  }
}