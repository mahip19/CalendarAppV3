package view.dialogs;

import java.awt.*;

import javax.swing.JComponent;
import javax.swing.JOptionPane;

/**
 * Utility class for showing common dialog messages.
 */
public class MessageDialogs {
  public static void showError(Component parent, String message) {
    JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
  }

  public static void showInfo(Component parent, String message) {
    JOptionPane.showMessageDialog(parent, message, "Info", JOptionPane.INFORMATION_MESSAGE);
  }

  public static void showWarning(Component parent, String message) {
    JOptionPane.showMessageDialog(parent, message, "Warning", JOptionPane.WARNING_MESSAGE);
  }
}