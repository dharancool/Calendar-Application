package calendar.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Encapsulates analytics calculations for calendar dashboard.
 * Computes metrics like event counts, busy days, and online event percentages
 * over a specified date range. Follows the Single Responsibility Principle.
 */
public class DashboardAnalytics {
  private final List<Ievent> events;
  private final LocalDate startDate;
  private final LocalDate endDate;

  /**
   * Creates a dashboard analytics calculator for events in the given range.
   *
   * @param events    all events from the calendar
   * @param startDate start date (inclusive)
   * @param endDate   end date (inclusive)
   * @throws IllegalArgumentException if dates are invalid
   */
  public DashboardAnalytics(List<Ievent> events, LocalDate startDate, LocalDate endDate) {
    if (startDate == null || endDate == null) {
      throw new IllegalArgumentException("Start and end dates cannot be null");
    }
    if (startDate.isAfter(endDate)) {
      throw new IllegalArgumentException("Start date must be before or equal to end date");
    }
    this.startDate = startDate;
    this.endDate = endDate;
    this.events = filterEventsInRange(events);
  }

  /**
   * Filters events to include only those within the date range.
   */
  private List<Ievent> filterEventsInRange(List<Ievent> allEvents) {
    List<Ievent> filtered = new ArrayList<>();
    ZonedDateTime rangeStart = startDate.atStartOfDay(allEvents.isEmpty()
        ? java.time.ZoneId.systemDefault()
        : allEvents.get(0).getStartDateTime().getZone());
    ZonedDateTime rangeEnd = endDate.plusDays(1).atStartOfDay(rangeStart.getZone());

    for (Ievent event : allEvents) {
      ZonedDateTime eventStart = event.getStartDateTime();
      if (!eventStart.isBefore(rangeStart) && eventStart.isBefore(rangeEnd)) {
        filtered.add(event);
      }
    }
    return filtered;
  }

  /**
   * Gets the total number of events in the range.
   *
   * @return total event count
   */
  public int getTotalEvents() {
    return events.size();
  }

  /**
   * Gets the count of events grouped by subject.
   *
   * @return map of subject to event count
   */
  public Map<String, Integer> getEventsBySubject() {
    Map<String, Integer> subjectCounts = new HashMap<>();
    for (Ievent event : events) {
      String subject = event.getSubject();
      subjectCounts.put(subject, subjectCounts.getOrDefault(subject, 0) + 1);
    }
    return subjectCounts;
  }

  /**
   * Gets the count of events grouped by weekday.
   *
   * @return map of day name to event count
   */
  public Map<String, Integer> getEventsByWeekday() {
    Map<String, Integer> weekdayCounts = new HashMap<>();
    for (Ievent event : events) {
      DayOfWeek dayOfWeek = event.getStartDateTime().getDayOfWeek();
      String dayName = dayOfWeek.toString();
      weekdayCounts.put(dayName, weekdayCounts.getOrDefault(dayName, 0) + 1);
    }
    return weekdayCounts;
  }

  /**
   * Gets the count of events grouped by week number.
   *
   * @return map of "Week X" to event count
   */
  public Map<String, Integer> getEventsByWeek() {
    Map<String, Integer> weekCounts = new HashMap<>();
    WeekFields weekFields = WeekFields.of(Locale.getDefault());

    for (Ievent event : events) {
      LocalDate eventDate = event.getStartDateTime().toLocalDate();
      int weekNum = eventDate.get(weekFields.weekOfWeekBasedYear());
      int year = eventDate.get(weekFields.weekBasedYear());
      String weekKey = "Week " + weekNum + " of " + year;
      weekCounts.put(weekKey, weekCounts.getOrDefault(weekKey, 0) + 1);
    }
    return weekCounts;
  }

  /**
   * Gets the count of events grouped by month.
   *
   * @return map of "Month Year" to event count
   */
  public Map<String, Integer> getEventsByMonth() {
    Map<String, Integer> monthCounts = new HashMap<>();
    for (Ievent event : events) {
      LocalDate eventDate = event.getStartDateTime().toLocalDate();
      String monthKey = eventDate.getMonth().toString() + " " + eventDate.getYear();
      monthCounts.put(monthKey, monthCounts.getOrDefault(monthKey, 0) + 1);
    }
    return monthCounts;
  }

  /**
   * Gets the average number of events per day in the range.
   *
   * @return average events per day
   */
  public double getAverageEventsPerDay() {
    long daysBetween = ChronoUnit.DAYS.between(startDate, endDate) + 1;
    if (daysBetween == 0) {
      return 0.0;
    }
    return (double) events.size() / daysBetween;
  }

  /**
   * Gets the busiest day (day with most events).
   *
   * @return map with "date" and "count" keys, or null if no events
   */
  public Map<String, String> getBusiestDay() {
    Map<LocalDate, Integer> dailyCounts = getDailyEventCounts();
    if (dailyCounts.isEmpty()) {
      return null;
    }

    LocalDate busiestDate = null;
    int maxCount = 0;
    for (Map.Entry<LocalDate, Integer> entry : dailyCounts.entrySet()) {
      if (entry.getValue() > maxCount) {
        maxCount = entry.getValue();
        busiestDate = entry.getKey();
      }
    }

    Map<String, String> result = new HashMap<>();
    result.put("date", busiestDate != null ? busiestDate.toString() : "N/A");
    result.put("count", String.valueOf(maxCount));
    return result;
  }

  /**
   * Gets the least busy day (day with fewest events, excluding days with zero events).
   *
   * @return map with "date" and "count" keys, or null if no events
   */
  public Map<String, String> getLeastBusyDay() {
    Map<LocalDate, Integer> dailyCounts = getDailyEventCounts();
    if (dailyCounts.isEmpty()) {
      return null;
    }

    LocalDate leastBusyDate = null;
    int minCount = Integer.MAX_VALUE;
    for (Map.Entry<LocalDate, Integer> entry : dailyCounts.entrySet()) {
      if (entry.getValue() < minCount) {
        minCount = entry.getValue();
        leastBusyDate = entry.getKey();
      }
    }

    Map<String, String> result = new HashMap<>();
    result.put("date", leastBusyDate != null ? leastBusyDate.toString() : "N/A");
    result.put("count", String.valueOf(minCount));
    return result;
  }

  /**
   * Helper method to count events per day.
   */
  private Map<LocalDate, Integer> getDailyEventCounts() {
    Map<LocalDate, Integer> dailyCounts = new HashMap<>();
    for (Ievent event : events) {
      LocalDate eventDate = event.getStartDateTime().toLocalDate();
      dailyCounts.put(eventDate, dailyCounts.getOrDefault(eventDate, 0) + 1);
    }
    return dailyCounts;
  }

  /**
   * Gets the percentage of online events vs non-online events.
   * An event is considered online if its location is "online" (case-insensitive).
   *
   * @return map with "online" and "notOnline" percentage keys
   */
  public Map<String, Double> getOnlineEventPercentage() {
    if (events.isEmpty()) {
      Map<String, Double> result = new HashMap<>();
      result.put("online", 0.0);
      result.put("notOnline", 0.0);
      return result;
    }

    int onlineCount = 0;
    for (Ievent event : events) {
      String location = event.getLocation();
      if (location != null && location.trim().equalsIgnoreCase("online")) {
        onlineCount++;
      }
    }

    int notOnlineCount = events.size() - onlineCount;
    double onlinePercentage = (onlineCount * 100.0) / events.size();
    double notOnlinePercentage = (notOnlineCount * 100.0) / events.size();

    Map<String, Double> result = new HashMap<>();
    result.put("online", onlinePercentage);
    result.put("notOnline", notOnlinePercentage);
    return result;
  }
}
