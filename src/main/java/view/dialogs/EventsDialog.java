package view.dialogs;

import java.awt.Component;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Window;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.JLabel;
import javax.swing.JDialog;
import javax.swing.JScrollPane;
import javax.swing.JList;
import javax.swing.SwingConstants;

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

  private Map<String, Object> eventDetails = new HashMap<>();

  /**
   * Initializes this dialog along with its parent component, the date on which this dialog appears
   * and the list of events on that day.
   * @param parent the parent component.
   * @param date the date.
   * @param events events happening on that date.
   */
  public EventsDialog(Component parent, LocalDate date, List<Event> events) {
    this.parent = parent;
    this.date = date;
    this.events = events;
  }

  /**
   * This is a public facing method which returns the choice made by user back to controller.
   * @return choice - 1 if add event was clicked.
   */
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

  /**
   * Creates the main content panel for the dialog.
   * This panel includes an events list with a double-click listener for showing event details
   * and an instructions label.
   *
   * @return A configured panel containing the event list and instructions
   */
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
              String targetEventName = (String) details.get("name");
              LocalDateTime targetEventStart = (LocalDateTime) details.get("start");
              LocalDateTime targetEventEnd = (LocalDateTime) details.get("end");
              Event targetEvent = null;
              for (Event ievent : events) {
                if (ievent.getName().equals(targetEventName)
                        && ievent.getStartDateTime().equals(targetEventStart)
                        && ievent.getEndDateTime().equals(targetEventEnd)) {
                  targetEvent = ievent;
                  break;
                }
              }
              if (targetEvent != null) {
                eventDetails.put("name", targetEventName);
                eventDetails.put("start", targetEvent.getStartDateTime());
                eventDetails.put("end", targetEvent.getEndDateTime());
                eventDetails.put("description", targetEvent.getDescription());
                eventDetails.put("location", targetEvent.getLocation());
                eventDetails.put("public", targetEvent.isPublicEvent());
                eventDetails.put("repeats", targetEvent.isRecurringEvent());
                eventDetails.put("allday", targetEvent.isAllDayEvent());
                eventDetails.put("repeatcount", targetEvent.getRepeatCount());
                eventDetails.put("repeatdays", targetEvent.getRepeatDays());
                eventDetails.put("repeatuntil", targetEvent.getRepeatUntil());
              }
              //eventDetails = details;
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
   * Gets the details of the event selected for editing.
   * This method is called when EDIT_EVENT is returned from showDialog.
   *
   * @return A map containing details of the selected event, or an empty map if no event
   * was selected
   */
  public Map<String, Object> getEventDetails() {
    return eventDetails;
  }
}