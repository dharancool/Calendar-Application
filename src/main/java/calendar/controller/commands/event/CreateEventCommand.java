package calendar.controller.commands.event;

import calendar.controller.CommandContext;
import calendar.controller.IcalendarCommand;
import calendar.model.Event;
import calendar.model.EventSeries;
import calendar.model.Ievent;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Command to create events (single, all-day, or series).
 * Delegates to appropriate handlers based on command structure.
 */
public class CreateEventCommand implements IcalendarCommand {
  private final CommandContext context;
  private final String commandStr;

  /**
   * Constructor to create event command.
   *
   * @param context    context
   * @param commandStr command string
   */
  public CreateEventCommand(CommandContext context, String commandStr) {
    this.context = context;
    this.commandStr = commandStr;
  }

  @Override
  public void execute() {
    try {
      if (commandStr.contains(" on ")) {
        handleCreateAllDayEvent(commandStr);
      } else if (commandStr.contains(" repeats ")) {
        handleCreateEventSeries(commandStr);
      } else {
        handleCreateSingleEvent(commandStr);
      }
    } catch (Exception e) {
      context.getView().displayError("Failed to create event: " + e.getMessage());
    }
  }

  private void handleCreateSingleEvent(String commandStr) {
    Pattern pattern = Pattern.compile(
        "create event (.+?) from (\\d{4}-\\d{2}-\\d{2}T\\d{2}:"
            + "\\d{2}) to (\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2})");
    Matcher matcher = pattern.matcher(commandStr);
    if (!matcher.matches()) {
      throw new IllegalArgumentException("Invalid create event syntax");
    }
    String subject = matcher.group(1).replace("\"", "").trim();
    ZoneId timezone = context.getActiveTimezone();
    ZonedDateTime start = ZonedDateTime.parse(matcher.group(2),
        CommandContext.DATETIME_FORMAT.withZone(timezone));
    ZonedDateTime end = ZonedDateTime.parse(matcher.group(3),
        CommandContext.DATETIME_FORMAT.withZone(timezone));
    Event event = new Event(subject, start);
    event.setEndDateTime(end);
    context.getCalendarManager().getActiveCalendar().addEvent(event);
    context.getView().displayMessage("Event created: " + subject);
  }

  private void handleCreateAllDayEvent(String commandStr) {
    if (commandStr.contains(" repeats ")) {
      handleCreateAllDayEventSeries(commandStr);
      return;
    }
    Pattern pattern = Pattern.compile("create event (.+?) on (\\d{4}-\\d{2}-\\d{2})");
    Matcher matcher = pattern.matcher(commandStr);
    if (!matcher.matches()) {
      throw new IllegalArgumentException("Invalid create all-day event syntax");
    }
    String subject = matcher.group(1).replace("\"", "").trim();
    LocalDate date = LocalDate.parse(matcher.group(2), CommandContext.DATE_FORMAT);
    ZoneId timezone = context.getActiveTimezone();
    ZonedDateTime dateTime = date.atStartOfDay(timezone);
    Event event = Event.createAllDayEvent(subject, dateTime);
    context.getCalendarManager().getActiveCalendar().addEvent(event);
    context.getView().displayMessage("All-day event created: " + subject);
  }

  private void handleCreateEventSeries(String commandStr) {
    Pattern forPattern = Pattern.compile(
        "create event (.+?) from (\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}) to"
            + " (\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}) repeats ([MTWRFSU]+) for (\\d+) times");
    Pattern untilPattern = Pattern.compile(
        "create event (.+?) from (\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}) to"
            +
            " (\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}) repeats"
            + " ([MTWRFSU]+) until (\\d{4}-\\d{2}-\\d{2})");
    Matcher forMatcher = forPattern.matcher(commandStr);
    Matcher untilMatcher = untilPattern.matcher(commandStr);
    ZoneId timezone = context.getActiveTimezone();

    if (forMatcher.matches()) {
      String subject = forMatcher.group(1).replace("\"", "").trim();
      ZonedDateTime start = ZonedDateTime.parse(forMatcher.group(2),
          CommandContext.DATETIME_FORMAT.withZone(timezone));
      ZonedDateTime end = ZonedDateTime.parse(forMatcher.group(3),
          CommandContext.DATETIME_FORMAT.withZone(timezone));
      String daysStr = forMatcher.group(4);
      int occurrences = Integer.parseInt(forMatcher.group(5));
      createEventSeries(subject, start, end, daysStr, occurrences, null);
    } else if (untilMatcher.matches()) {
      String subject = untilMatcher.group(1).replace("\"", "").trim();
      ZonedDateTime start = ZonedDateTime.parse(untilMatcher.group(2),
          CommandContext.DATETIME_FORMAT.withZone(timezone));
      ZonedDateTime end = ZonedDateTime.parse(untilMatcher.group(3),
          CommandContext.DATETIME_FORMAT.withZone(timezone));
      String daysStr = untilMatcher.group(4);
      LocalDate endDate = LocalDate.parse(untilMatcher.group(5), CommandContext.DATE_FORMAT);
      createEventSeries(subject, start, end, daysStr, -1, endDate);
    } else {
      throw new IllegalArgumentException("Invalid create event series syntax");
    }
  }

  private void handleCreateAllDayEventSeries(String commandStr) {
    Pattern forPattern = Pattern.compile(
        "create event (.+?) on (\\d{4}-\\d{2}-\\d{2}) "
            + "repeats ([MTWRFSU]+) for (\\d+) times");
    Pattern untilPattern = Pattern.compile(
        "create event (.+?) on (\\d{4}-\\d{2}-\\d{2}) repeats"
            + " ([MTWRFSU]+) until (\\d{4}-\\d{2}-\\d{2})");
    Matcher forMatcher = forPattern.matcher(commandStr);
    Matcher untilMatcher = untilPattern.matcher(commandStr);
    ZoneId timezone = context.getActiveTimezone();

    if (forMatcher.matches()) {
      String subject = forMatcher.group(1).replace("\"", "").trim();
      LocalDate date = LocalDate.parse(forMatcher.group(2), CommandContext.DATE_FORMAT);
      String daysStr = forMatcher.group(3);
      int occurrences = Integer.parseInt(forMatcher.group(4));
      ZonedDateTime start = date.atStartOfDay(timezone).withHour(8);
      ZonedDateTime end = date.atStartOfDay(timezone).withHour(17);
      createEventSeries(subject, start, end, daysStr, occurrences, null);
    } else if (untilMatcher.matches()) {
      String subject = untilMatcher.group(1).replace("\"", "").trim();
      LocalDate date = LocalDate.parse(untilMatcher.group(2), CommandContext.DATE_FORMAT);
      String daysStr = untilMatcher.group(3);
      LocalDate endDate = LocalDate.parse(untilMatcher.group(4), CommandContext.DATE_FORMAT);
      ZonedDateTime start = date.atStartOfDay(timezone).withHour(8);
      ZonedDateTime end = date.atStartOfDay(timezone).withHour(17);
      createEventSeries(subject, start, end, daysStr, -1, endDate);
    } else {
      throw new IllegalArgumentException("Invalid create all-day event series syntax");
    }
  }

  private void createEventSeries(String subject, ZonedDateTime start, ZonedDateTime end,
                                 String daysStr, int occurrences, LocalDate endDate) {
    Set<DayOfWeek> repeatDays = parseDaysOfWeek(daysStr);
    String seriesId = "series-" + (context.getSeriesMap().size() + 1);
    EventSeries series = new EventSeries(seriesId, repeatDays);
    List<Ievent> events = series.generateEvents(subject, start, end, occurrences, endDate);
    context.getCalendarManager().getActiveCalendar().addEvents(events);
    context.getSeriesMap().put(seriesId, series);
    context.getView()
        .displayMessage("Event series created: " + subject + " (" + events.size() + " events)");
  }

  private Set<DayOfWeek> parseDaysOfWeek(String daysStr) {
    Set<DayOfWeek> days = new HashSet<>();
    for (char c : daysStr.toCharArray()) {
      switch (c) {
        case 'M':
          days.add(DayOfWeek.MONDAY);
          break;
        case 'T':
          days.add(DayOfWeek.TUESDAY);
          break;
        case 'W':
          days.add(DayOfWeek.WEDNESDAY);
          break;
        case 'R':
          days.add(DayOfWeek.THURSDAY);
          break;
        case 'F':
          days.add(DayOfWeek.FRIDAY);
          break;
        case 'S':
          days.add(DayOfWeek.SATURDAY);
          break;
        case 'U':
          days.add(DayOfWeek.SUNDAY);
          break;
        default:
          throw new IllegalArgumentException("Invalid day code: " + c);
      }
    }
    return days;
  }

  @Override
  public String getDescription() {
    return "Create event";
  }
}