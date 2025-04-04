package view.components;

import java.awt.Color;
import java.awt.Font;
import java.time.LocalDate;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;

/**
 * Component representing a single day in the calendar grid.
 */
public class CalendarDayPanel extends JPanel {
  private final JButton dayButton;
  private boolean hasEvents = false;

  public CalendarDayPanel(int day, LocalDate date, LocalDate today) {
    dayButton = new JButton(String.valueOf(day));

    // Style current day
    if (date.equals(today)) {
      dayButton.setBackground(new Color(173, 216, 230)); // Light blue for today
      dayButton.setForeground(Color.BLACK);
      dayButton.setBorder(BorderFactory.createLineBorder(Color.BLUE, 2));
    }

    // Style weekends
    int dayOfWeek = date.getDayOfWeek().getValue() % 7;
    if (dayOfWeek == 0 || dayOfWeek == 6) { // Sunday or Saturday
      dayButton.setForeground(new Color(192, 0, 0)); // Dark red for weekends
    }

    add(dayButton);
  }

  public JButton getDayButton() {
    return dayButton;
  }

  public void setHasEvents(boolean hasEvents) {
    this.hasEvents = hasEvents;
    if (hasEvents) {
      // Indicate that this day has events (e.g., bold text, dot indicator)
      Font currentFont = dayButton.getFont();
      dayButton.setFont(new Font(currentFont.getName(), Font.BOLD, currentFont.getSize()));
      dayButton.setText(dayButton.getText() + "•");
    }
  }
}