package model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.TreeMap;

/**
 * Provides utility methods for performing analytics on a list of events.
 * This includes aggregating events by date, day of the week, name, and location,
 * as well as computing statistics like average events per day and identifying the
 * busiest and least busy days.
 * This class is intended to be used by the controller to display dashboard summaries.
 */
public class EventAnalytics {

  /**
   * Groups events by each date they occur on. Handles multi-day events by assigning
   * the event to every date in its time span.
   *
   * @param events the list of events to analyze
   * @return a map where the key is a LocalDate and the value is a list of events on that date
   */
  public static Map<LocalDate, List<IEvent>> getEventsByDate(List<IEvent> events) {
    Map<LocalDate, List<IEvent>> res = new HashMap<>();
    for (IEvent event : events) {
      LocalDate start = LocalDate.from(event.getStart());
      LocalDate end = LocalDate.from(event.getEnd());
      for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
        res.computeIfAbsent(date, k -> new ArrayList<>()).add(event);
      }
    }
    return res;
  }

  /**
   * Aggregates the number of events that occur on each day of the week.
   *
   * @param eventsByDate a map of dates to their corresponding list of events
   * @return a map where the key is a DayOfWeek and the value is the count of events on that day
   */
  public static Map<DayOfWeek, Integer> getEventsByDay(Map<LocalDate, List<IEvent>> eventsByDate) {
    Map<DayOfWeek, Integer> result = new EnumMap<>(DayOfWeek.class);
    for (Map.Entry<LocalDate, List<IEvent>> entry : eventsByDate.entrySet()) {
      DayOfWeek day = entry.getKey().getDayOfWeek();
      result.put(day, result.getOrDefault(day, 0) + entry.getValue().size());
    }
    return result;
  }

  /**
   * Counts how many times each event name appears in the provided event list.
   *
   * @param events the list of events
   * @return a map where the key is the event name and the value is its occurrence count
   */
  public static Map<String, Integer> getEventsByName(List<IEvent> events) {
    Map<String, Integer> result = new HashMap<>();
    for (IEvent event : events) {
      result.put(event.getEventName(), result.getOrDefault(event.getEventName(), 0) + 1);
    }
    return result;
  }

  /**
   * Computes the average number of events per day over a given date range.
   *
   * @param events the list of events within the date range
   * @param start the start date of the range (inclusive)
   * @param end the end date of the range (inclusive)
   * @return the average number of events per day
   */
  public static double getAverageEventsPerDay(List<IEvent> events, LocalDate start, LocalDate end) {
    long days = ChronoUnit.DAYS.between(start, end) + 1;
    return days == 0 ? 0 : (double) events.size() / days;
  }

  /**
   * Determines the busiest and least busy day of the week based on number of events.
   *
   * @param eventsByDate a map of date to number of events
   * @return an array of size 2 where index 0 is the busiest day and index 1 is the least busy day
   */
  public static String getBusiestAndLeisureDay(Map<LocalDate,
          List<IEvent>> eventsByDate) {
    Map<LocalDate, Integer> countMap = new TreeMap<>();
    for (Map.Entry<LocalDate, List<IEvent>> entry : eventsByDate.entrySet()) {
      countMap.put(entry.getKey(), entry.getValue().size());
    }

    Map.Entry<LocalDate, Integer> busiest = Collections.max(countMap.entrySet(),
            Map.Entry.comparingByValue());
    Map.Entry<LocalDate, Integer> leastBusy = Collections.min(countMap.entrySet(),
            Map.Entry.comparingByValue());

    return "\nBusiest day: " + busiest.getKey() + " with " + busiest.getValue() + " events.\n"
            + "Least busy day: " + leastBusy.getKey() + " with " + leastBusy.getValue()
            + " events.";
  }

  /**
   * Calculates the percentage of online and offline events in the given list.
   *
   * @param events the list of events
   * @return a Double array of size 2: [0] = online %, [1] = offline %
   */
  public static Double[] getRatioOfEventsByLoc(List<IEvent> events) {
    if (events.isEmpty()) {
      return new Double[]{0.0, 0.0};
    }
    int online = 0;
    for (IEvent event : events) {
      if (event.getLocation().equalsIgnoreCase("online")) {
        online++;
      }
    }
    int offline = events.size() - online;
    Double[] ratioOfEvents = new Double[2];
    ratioOfEvents[0] = (double) online * 100 / events.size();
    ratioOfEvents[1] = (double) offline * 100 / events.size();
    return ratioOfEvents;
  }
}
