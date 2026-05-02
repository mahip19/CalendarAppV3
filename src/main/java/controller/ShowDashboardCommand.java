package controller;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

import model.Calendar;
import model.EventAnalytics;
import model.ICalendarManager;
import model.IEvent;
import model.IEventManager;

/**
 * This class extends the ACommand interface and connects with the model to fetch list of
 * events. It does the post-processing from the list of events to filter events by date, day and
 * other operations. Finally, it shows the dashboard summary to the user.
 */
public class ShowDashboardCommand extends ACommand {

  private static final DateTimeFormatter TIME_FORMAT =
          DateTimeFormatter.ofPattern("yyyy-MM-dd");

  public ShowDashboardCommand(ICalendarManager calendarManager) {
    super(calendarManager);
  }

  @Override
  public void execute(String command, ICalendarManager calendarManager, String mode)
          throws Exception {
    Calendar calendar = getCurrentCalendar();
    IEventManager scheduler = calendar.getEventScheduler();
    ZoneId timezone = calendar.getTimezone();
    String[] partsAfterFrom = splitCommand(command, " from ");
    if (partsAfterFrom.length < 2) {
      throw new Exception("Missing 'from' in '" + command + "'");
    }
    String[] partsAfterTo = partsAfterFrom[1].split(" to ", 2);
    if (partsAfterTo.length < 2) {
      throw new Exception("Missing 'to' in '" + command + "'");
    }
    try {
      // start = date_to_mintime, end = date_to_maxtime
      ZonedDateTime start = LocalDate.parse(partsAfterTo[0], TIME_FORMAT).atStartOfDay(timezone);
      ZonedDateTime end = LocalDate.parse(partsAfterTo[1], TIME_FORMAT)
              .atTime(LocalTime.MAX).atZone(timezone);
      validateDateRange(start, end, partsAfterTo[0], partsAfterTo[1]);
      // 1. get all events in date range
      List<IEvent> events = scheduler.fetchEventsInRange(start, end);


      if (events.isEmpty()) {
        writeLine("No events between " + start.toLocalDate() + " and " + end.toLocalDate());
        return;
      }
      // 2. convert it to a map -> key = date, value = list of events on that day.
      Map<LocalDate, List<IEvent>> eventsByDate = EventAnalytics.getEventsByDate(events);

      // i. total events
      int totalEvents = events.size();

      // ii. total number of events by weekday
      Map<DayOfWeek, Integer> eventsByDay = EventAnalytics.getEventsByDay(eventsByDate);

      // iii. events by name
      Map<String, Integer> eventsByName = EventAnalytics.getEventsByName(events);

      // iv. avg events per day
      double averageEventsPerDay = EventAnalytics
              .getAverageEventsPerDay(events, start.toLocalDate(), end.toLocalDate());

      // v. busiest day and least busiest day
      String mostAndLeastBusiestDay = EventAnalytics.
              getBusiestAndLeisureDay(eventsByDate);

      // vi. percentage of events online and offline
      Double[] ratioOfEvents = EventAnalytics.getRatioOfEventsByLoc(events);

      // show dashboard
      writeLine("Dashboard summary");

      writeLine("------------------------");

      writeLine("Total number of events: " + totalEvents);

      // Total events by weekdays
      writeLine("\nTotal number of events by weekdays:");
      for (Map.Entry<DayOfWeek, Integer> entry : eventsByDay.entrySet()) {
        writeLine("  " + entry.getKey() + ": " + entry.getValue());
      }

      // Total events by name
      writeLine("\nTotal number of events by name:");
      for (Map.Entry<String, Integer> entry : eventsByName.entrySet()) {
        writeLine("  " + entry.getKey() + ": " + entry.getValue());
      }

      writeLine("\nAverage number of events per day: "
              + String.format("%.2f", averageEventsPerDay));


      // Busiest and least busy day
      writeLine(mostAndLeastBusiestDay);

      // Ratio of online/offline events
      writeLine("\nPercentage of events that were online and not online:");
      writeLine("  Online: " + String.format("%.2f", ratioOfEvents[0]) + "%");
      writeLine("  Not online: " + String.format("%.2f", ratioOfEvents[1]) + "%");

    } catch (DateTimeParseException e) {
      throw new Exception("Invalid date/time format: " + e.getParsedString());
    }
  }

  private void validateDateRange(ZonedDateTime start, ZonedDateTime end,
                                 String startStr, String endStr) throws Exception {
    if (end.isBefore(start)) {
      throw new Exception("End time '" + endStr.trim() + "' before start '"
              + startStr.trim() + "'");
    }
  }
}
