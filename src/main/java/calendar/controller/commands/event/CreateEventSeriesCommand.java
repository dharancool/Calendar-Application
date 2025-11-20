package calendar.controller.commands.event;

import calendar.controller.CommandContext;
import calendar.controller.IcalendarCommand;
import calendar.model.EventSeries;
import calendar.model.Ievent;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Command to create a recurring event series.
 */
public class CreateEventSeriesCommand implements IcalendarCommand {
  private static final Pattern FOR_PATTERN = Pattern.compile(
      "create event (.+?) from (\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}) to "
          + "(\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}) repeats ([MTWRFSU]+) for (\\d+) times");
  private static final Pattern UNTIL_PATTERN = Pattern.compile(
      "create event (.+?) from (\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}) to (\\d{4}-\\d{2}-\\d{2}"
          + "T\\d{2}:\\d{2}) repeats ([MTWRFSU]+) until (\\d{4}-\\d{2}-\\d{2})");

  private final CommandContext context;
  private final String subject;
  private final ZonedDateTime start;
  private final ZonedDateTime end;
  private final Set<DayOfWeek> repeatDays;
  private final int occurrences;
  private final LocalDate endDate;

  /**
   * Parses and creates a CreateEventSeriesCommand.
   */
  public static CreateEventSeriesCommand parse(String command, CommandContext context) {
    Matcher forMatcher = FOR_PATTERN.matcher(command);
    Matcher untilMatcher = UNTIL_PATTERN.matcher(command);
    ZoneId timezone = context.getActiveTimezone();

    if (forMatcher.matches()) {
      String subject = forMatcher.group(1).replace("\"", "").trim();
      ZonedDateTime start = ZonedDateTime.parse(forMatcher.group(2),
          CommandContext.DATETIME_FORMAT.withZone(timezone));
      ZonedDateTime end = ZonedDateTime.parse(forMatcher.group(3),
          CommandContext.DATETIME_FORMAT.withZone(timezone));
      String daysStr = forMatcher.group(4);
      int occurrences = Integer.parseInt(forMatcher.group(5));
      Set<DayOfWeek> repeatDays = EventCommandUtils.parseDaysOfWeek(daysStr);

      return new CreateEventSeriesCommand(context, subject, start, end,
          repeatDays, occurrences, null);
    } else if (untilMatcher.matches()) {
      String subject = untilMatcher.group(1).replace("\"", "").trim();
      ZonedDateTime start = ZonedDateTime.parse(untilMatcher.group(2),
          CommandContext.DATETIME_FORMAT.withZone(timezone));
      ZonedDateTime end = ZonedDateTime.parse(untilMatcher.group(3),
          CommandContext.DATETIME_FORMAT.withZone(timezone));
      String daysStr = untilMatcher.group(4);
      LocalDate endDate = LocalDate.parse(untilMatcher.group(5), CommandContext.DATE_FORMAT);
      Set<DayOfWeek> repeatDays = EventCommandUtils.parseDaysOfWeek(daysStr);

      return new CreateEventSeriesCommand(context, subject, start, end,
          repeatDays, -1, endDate);
    } else {
      throw new IllegalArgumentException("Invalid create event series syntax");
    }
  }

  private CreateEventSeriesCommand(CommandContext context, String subject,
                                   ZonedDateTime start, ZonedDateTime end,
                                   Set<DayOfWeek> repeatDays, int occurrences, LocalDate endDate) {
    this.context = context;
    this.subject = subject;
    this.start = start;
    this.end = end;
    this.repeatDays = repeatDays;
    this.occurrences = occurrences;
    this.endDate = endDate;
  }

  @Override
  public void execute() {
    String seriesId = EventCommandUtils.generateSeriesId(context);
    EventSeries series = new EventSeries(seriesId, repeatDays);
    List<Ievent> events = series.generateEvents(subject, start, end, occurrences, endDate);
    context.getCalendarManager().getActiveCalendar().addEvents(events);
    context.getSeriesMap().put(seriesId, series);
    context.getView().displayMessage("Event series created: " + subject
        + " (" + events.size() + " events)");
  }

  @Override
  public String getDescription() {
    return "Create event series: " + subject;
  }
}