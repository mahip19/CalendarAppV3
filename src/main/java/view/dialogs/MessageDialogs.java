package view.dialogs;

import java.awt.Component;

import javax.swing.JOptionPane;

/**
 * Utility class for showing common dialog messages.
 */
public class MessageDialogs {
  /**
   * Shows error message dialog.
   * @param parent parent component.
   * @param message error message.
   */
  public static void showError(Component parent, String message) {
    JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
  }

  /**
   * Shows info message dialog.
   * @param parent parent component.
   * @param message info message.
   */
  public static void showInfo(Component parent, String message) {
    JOptionPane.showMessageDialog(parent, message, "Info", JOptionPane.INFORMATION_MESSAGE);
  }
}