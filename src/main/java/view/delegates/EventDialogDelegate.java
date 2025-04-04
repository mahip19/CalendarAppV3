package view.delegates;

import java.awt.*;
import java.time.LocalDate;
import java.util.Map;

import javax.swing.JComponent;

import view.dialogs.AddEventDialog;

/**
 * Delegate class for handling event dialog operations.
 */
public class EventDialogDelegate {
  private final Component parent;

  public EventDialogDelegate(Component parent) {
    this.parent = parent;
  }

  public Map<String, Object> showAddEventDialog(LocalDate date) {
    AddEventDialog dialog = new AddEventDialog(parent, date);
    return dialog.showDialog();
  }
}
