package view.dialogs;

import java.awt.*;
import java.time.LocalDate;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;

import model.calendar.Event;

/**
 * Dialog for showing events on a specific day.
 */
public class EventsDialog {
  public static final int ADD_EVENT = 0;
  public static final int EDIT_EVENT = 1;
  public static final int CLOSE = 2;

  private final Component parent;
  private final LocalDate date;
  private final List<Event> events;
  private JList<String> eventList;

  public EventsDialog(Component parent, LocalDate date, List<Event> events) {
    this.parent = parent;
    this.date = date;
    this.events = events;
  }

  public int showDialog() {
    // Create event list
    String[] eventNames = new String[events.size()];
    for (int i = 0; i < events.size(); i++) {
      eventNames[i] = events.get(i).getName();
    }

    eventList = new JList<>(eventNames);
    JScrollPane scrollPane = new JScrollPane(eventList);

    String[] options = {"Add Event", "Edit Event", "Close"};
    return JOptionPane.showOptionDialog(parent, scrollPane,
            "Events on " + date, JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
            null, options, options[2]);
  }

  public String getSelectedEventName() {
    if (eventList.getSelectedValue() != null) {
      return eventList.getSelectedValue();
    } else if (events.size() > 0) {
      // No selection, but prompt for event name
      String[] eventNames = new String[events.size()];
      for (int i = 0; i < events.size(); i++) {
        eventNames[i] = events.get(i).getName();
      }

      return (String) JOptionPane.showInputDialog(
              parent,
              "Select event to edit:",
              "Edit Event",
              JOptionPane.QUESTION_MESSAGE,
              null,
              eventNames,
              eventNames[0]);
    }

    return null;
  }
}
