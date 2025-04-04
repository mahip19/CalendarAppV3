package view.dialogs;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import javax.swing.*;

import model.calendar.Event;

/**
 * Dialog for showing events on a specific day.
 */
public class EventsDialog {
  public static final int ADD_EVENT = 0;
  public static final int CLOSE = 1;
  public static final int EDIT_EVENT = 2;

  private final Component parent;
  private final LocalDate date;
  private final List<Event> events;
  private JList<String> eventList;
  private Event selectedEvent = null;
  private int result = CLOSE;

  private Map<String, Object> eventDetails = null;

  public EventsDialog(Component parent, LocalDate date, List<Event> events) {
    this.parent = parent;
    this.date = date;
    this.events = events;
  }

  public int showDialog() {
    // Create the content panel
    JPanel contentPanel = createContentPanel();

    // Show the dialog with Add Event and Close buttons
    String[] options = {"Add Event", "Close"};
    JOptionPane optionPane = new JOptionPane(
            contentPanel,
            JOptionPane.PLAIN_MESSAGE,
            JOptionPane.DEFAULT_OPTION,
            null,
            options,
            options[1]);

    JDialog dialog = optionPane.createDialog(parent, "Events on " + date);
    dialog.setResizable(true);
    dialog.setVisible(true);

    Object selectedValue = optionPane.getValue();

    // If the dialog was closed without clicking a button
    if (selectedValue == null) {
      return result;  // Use the result from event details if available
    }

    // If Add Event was clicked
    if (selectedValue.equals(options[0])) {
      return ADD_EVENT;
    }

    // If we get here, Close was clicked or dialog was closed
    return result;
  }

  private JPanel createContentPanel() {
    // Create event list
    String[] eventNames = new String[events.size()];
    for (int i = 0; i < events.size(); i++) {
      eventNames[i] = events.get(i).getName();
    }

    eventList = new JList<>(eventNames);
    JScrollPane scrollPane = new JScrollPane(eventList);
    scrollPane.setPreferredSize(new Dimension(300, 200));

    // Add instructions label
    JLabel instructionsLabel = new JLabel("Double-click an event to view details");
    instructionsLabel.setForeground(Color.DARK_GRAY);
    instructionsLabel.setHorizontalAlignment(SwingConstants.CENTER);

    JPanel contentPanel = new JPanel(new BorderLayout(0, 5));
    contentPanel.add(instructionsLabel, BorderLayout.NORTH);
    contentPanel.add(scrollPane, BorderLayout.CENTER);

    // Add double-click listener
    eventList.addMouseListener(new MouseAdapter() {
      public void mouseClicked(MouseEvent e) {
        if (e.getClickCount() == 2) {
          int index = eventList.locationToIndex(e.getPoint());
          if (index >= 0 && index < events.size()) {
            // Show event details
            Event event = events.get(index);
            EventDetailsDialog detailsDialog = new EventDetailsDialog(parent, event);
            Map<String, Object> details = detailsDialog.showDialog();

            if (details != null) {
              // Edit was requested
              eventDetails = details;
              result = EDIT_EVENT;

              // Close the parent dialog
              Window window = SwingUtilities.getWindowAncestor(eventList);
              if (window != null) {
                window.dispose();
              }
            }
          }
        }
      }
    });

    return contentPanel;
  }

  /**
   * Returns the selected event for editing
   * @return The Event object that was selected for editing
   */
  public Event getSelectedEvent() {
    return selectedEvent;
  }

  public Map<String, Object> getEventDetails() {
    return eventDetails;
  }
}