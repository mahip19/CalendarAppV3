package view.components;

import java.awt.Color;
import java.awt.Font;

import javax.swing.JLabel;
import javax.swing.SwingConstants;

/**
 * Component representing the header row with day names in the calendar.
 */
public class CalendarHeaderPanel {
  private final JLabel[] dayLabels;

  public CalendarHeaderPanel() {
    String[] dayNames = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
    dayLabels = new JLabel[dayNames.length];

    for (int i = 0; i < dayNames.length; i++) {
      JLabel dayLabel = new JLabel(dayNames[i], SwingConstants.CENTER);
      dayLabel.setFont(new Font(dayLabel.getFont().getName(), Font.BOLD, dayLabel.getFont().getSize()));

      // Style weekend headers differently
      if (i == 0 || i == 6) { // Sunday or Saturday
        dayLabel.setForeground(new Color(192, 0, 0)); // Dark red for weekends
      }

      dayLabels[i] = dayLabel;
    }
  }

  public JLabel[] getDayLabels() {
    return dayLabels;
  }
}