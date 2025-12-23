package calendar.controller.commands;

import calendar.controller.CommandContext;
import calendar.controller.IcalendarCommand;
import calendar.model.DashboardAnalytics;
import calendar.model.Icalendar;
import calendar.model.Ievent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Command to display calendar analytics dashboard for a specified date range.
 * Shows metrics like total events, events by subject/weekday/week/month,
 * average events per day, busiest/least busy days, and online event percentage.
 */
public class ShowCalendarDashboardCommand implements IcalendarCommand {
  private static final Pattern PATTERN = Pattern.compile(
      "show calendar dashboard from (\\d{4}-\\d{2}-\\d{2}) to (\\d{4}-\\d{2}-\\d{2})");
  private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

  private final CommandContext context;
  private final LocalDate startDate;
  private final LocalDate endDate;

  /**
   * Parses and creates a ShowCalendarDashboardCommand.
   *
   * @param command the command string
   * @param context the command context
   * @return a new ShowCalendarDashboardCommand
   * @throws IllegalArgumentException if parsing fails
   */
  public static ShowCalendarDashboardCommand parse(String command, CommandContext context) {
    Matcher matcher = PATTERN.matcher(command);
    if (!matcher.matches()) {
      throw new IllegalArgumentException(
          "Invalid syntax. Use: show calendar dashboard from YYYY-MM-DD to YYYY-MM-DD");
    }

    try {
      LocalDate startDate = LocalDate.parse(matcher.group(1), DATE_FORMAT);
      LocalDate endDate = LocalDate.parse(matcher.group(2), DATE_FORMAT);
      return new ShowCalendarDashboardCommand(context, startDate, endDate);
    } catch (DateTimeParseException e) {
      throw new IllegalArgumentException("Invalid date format. Use YYYY-MM-DD");
    }
  }

  private ShowCalendarDashboardCommand(CommandContext context,
                                       LocalDate startDate, LocalDate endDate) {
    this.context = context;
    this.startDate = startDate;
    this.endDate = endDate;
  }

  @Override
  public void execute() {
    Icalendar calendar = context.getCalendarManager().getActiveCalendar();
    if (calendar == null) {
      throw new IllegalArgumentException("No active calendar. Use 'use calendar' first.");
    }
    StringBuilder output = new StringBuilder();
    output.append("\n========================================\n");
    output.append("Calendar Dashboard: ").append(startDate).append(" to ").append(endDate);
    output.append("\n========================================\n\n");
    List<Ievent> allEvents = calendar.getAllEvents();
    DashboardAnalytics analytics = new DashboardAnalytics(allEvents, startDate, endDate);
    output.append("Total Number of Events: ").append(analytics.getTotalEvents()).append("\n\n");


    output.append("Events by Subject:\n");
    Map<String, Integer> bySubject = analytics.getEventsBySubject();
    if (bySubject.isEmpty()) {
      output.append("  No events\n");
    } else {
      bySubject.forEach((subject, count) ->
          output.append("  - ").append(subject).append(": ").append(count).append("\n"));
    }
    output.append("\n");


    output.append("Events by Weekday:\n");
    Map<String, Integer> byWeekday = analytics.getEventsByWeekday();
    if (byWeekday.isEmpty()) {
      output.append("  No events\n");
    } else {
      byWeekday.forEach((day, count) ->
          output.append("  - ").append(day).append(": ").append(count).append("\n"));
    }
    output.append("\n");

    // Events by week
    output.append("Events by Week:\n");
    Map<String, Integer> byWeek = analytics.getEventsByWeek();
    if (byWeek.isEmpty()) {
      output.append("  No events\n");
    } else {
      byWeek.forEach((week, count) ->
          output.append("  - ").append(week).append(": ").append(count).append("\n"));
    }
    output.append("\n");

    // Events by month
    output.append("Events by Month:\n");
    Map<String, Integer> byMonth = analytics.getEventsByMonth();
    if (byMonth.isEmpty()) {
      output.append("  No events\n");
    } else {
      byMonth.forEach((month, count) ->
          output.append("  - ").append(month).append(": ").append(count).append("\n"));
    }
    output.append("\n");

    // Average events per day
    output.append(String.format("Average Events per Day: %.2f\n\n",
        analytics.getAverageEventsPerDay()));

    // Busiest day
    Map<String, String> busiestDay = analytics.getBusiestDay();
    if (busiestDay != null) {
      output.append("Busiest Day: ").append(busiestDay.get("date"))
          .append(" with ").append(busiestDay.get("count")).append(" event(s)\n");
    } else {
      output.append("Busiest Day: N/A (no events)\n");
    }

    // Least busy day
    Map<String, String> leastBusyDay = analytics.getLeastBusyDay();
    if (leastBusyDay != null) {
      output.append("Least Busy Day: ").append(leastBusyDay.get("date"))
          .append(" with ").append(leastBusyDay.get("count")).append(" event(s)\n\n");
    } else {
      output.append("Least Busy Day: N/A (no events)\n\n");
    }

    // Online events percentage
    Map<String, Double> onlinePercentage = analytics.getOnlineEventPercentage();
    output.append(String.format("Online Events: %.2f%%\n", onlinePercentage.get("online")));
    output.append(String.format("Not Online Events: %.2f%%\n", onlinePercentage.get("notOnline")));

    output.append("\n========================================\n");

    context.getView().displayMessage(output.toString());
  }

  @Override
  public String getDescription() {
    return "Show calendar dashboard from " + startDate + " to " + endDate;
  }
}
