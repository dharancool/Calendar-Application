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
 * Command to create a recurring all-day event series.
 */
public class CreateAllDayEventSeriesCommand implements IcalendarCommand {
  private static final Pattern FOR_PATTERN = Pattern.compile(
      "create event (.+?) on (\\d{4}-\\d{2}-\\d{2}) repeats ([MTWRFSU]+) for (\\d+) times");
  private static final Pattern UNTIL_PATTERN = Pattern.compile(
      "create event (.+?) on (\\d{4}-\\d{2}-\\d{2}) repeats "
          + "([MTWRFSU]+) until (\\d{4}-\\d{2}-\\d{2})");

  private final CommandContext context;
  private final String subject;
  private final LocalDate startDate;
  private final Set<DayOfWeek> repeatDays;
  private final int occurrences;
  private final LocalDate endDate;

  /**
   * Parses and creates a CreateAllDayEventSeriesCommand.
   */
  public static CreateAllDayEventSeriesCommand parse(String command, CommandContext context) {
    Matcher forMatcher = FOR_PATTERN.matcher(command);
    Matcher untilMatcher = UNTIL_PATTERN.matcher(command);

    if (forMatcher.matches()) {
      String subject = forMatcher.group(1).replace("\"", "").trim();
      LocalDate date = LocalDate.parse(forMatcher.group(2), CommandContext.DATE_FORMAT);
      String daysStr = forMatcher.group(3);
      int occurrences = Integer.parseInt(forMatcher.group(4));
      Set<DayOfWeek> repeatDays = EventCommandUtils.parseDaysOfWeek(daysStr);

      return new CreateAllDayEventSeriesCommand(context, subject, date,
          repeatDays, occurrences, null);
    } else if (untilMatcher.matches()) {
      String subject = untilMatcher.group(1).replace("\"", "").trim();
      LocalDate date = LocalDate.parse(untilMatcher.group(2), CommandContext.DATE_FORMAT);
      String daysStr = untilMatcher.group(3);
      LocalDate endDate = LocalDate.parse(untilMatcher.group(4), CommandContext.DATE_FORMAT);
      Set<DayOfWeek> repeatDays = EventCommandUtils.parseDaysOfWeek(daysStr);

      return new CreateAllDayEventSeriesCommand(context, subject, date,
          repeatDays, -1, endDate);
    } else {
      throw new IllegalArgumentException("Invalid create all-day event series syntax");
    }
  }

  private CreateAllDayEventSeriesCommand(CommandContext context, String subject,
                                         LocalDate startDate, Set<DayOfWeek> repeatDays,
                                         int occurrences, LocalDate endDate) {
    this.context = context;
    this.subject = subject;
    this.startDate = startDate;
    this.repeatDays = repeatDays;
    this.occurrences = occurrences;
    this.endDate = endDate;
  }

  @Override
  public void execute() {
    ZoneId timezone = context.getActiveTimezone();
    ZonedDateTime start = startDate.atStartOfDay(timezone).withHour(8);
    ZonedDateTime end = startDate.atStartOfDay(timezone).withHour(17);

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
    return "Create all-day event series: " + subject;
  }
}