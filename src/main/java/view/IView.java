package view;

import controller.CalendarControllerV3;
import model.calendar.Calendar;
import model.calendar.Event;

import java.awt.event.ActionListener;
import java.io.File;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Interface for the Calendar View.
 */
public interface IView {
  void makeVisible();
  void updateCalendarView();
  void setActiveCalendar(Calendar calendar);
  void addActionListener(ActionListener listener);
  void updateCalendarDropdown(List<Calendar> calendarNames);
  void showEventsDialog(LocalDate date, List<Event> events);
  void showErrorMessage(String message);
  void showMessage(String message);
  String promptForCalendarName();

  // Event Handlers
  void setOnCalendarSelection(Consumer<String> onCalendarSelection);
  void setOnAddCalendar(Runnable onAddCalendar);
  void setOnPreviousMonth(Runnable onPreviousMonth);
  void setOnNextMonth(Runnable onNextMonth);
  void setOnImportCalendar(Consumer<File> onImportCalendar);
  void setOnExportCalendar(Runnable onExportCalendar);
  void setOnDaySelected(Consumer<LocalDate> onDaySelected);
  void setOnAddEvent(BiConsumer<LocalDate, String> onAddEvent);
  void setOnEditEvent(BiConsumer<LocalDate, String> onEditEvent);

  String[] showCreateCalDialog();

  void setListOfEventsOnDay(Map<LocalDate, List<Event>> listOfEventsOnDay);

  Map<String, Object> showAddEventDialog(LocalDate date);
}
