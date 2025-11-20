package calendar.controller.commands.event;

import calendar.controller.CommandContext;
import calendar.controller.IcalendarCommand;
import calendar.model.Ievent;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Command to print events in a date/time range.
 */
public class PrintEventsInRangeCommand implements IcalendarCommand {
  private static final Pattern PATTERN = Pattern.compile(
      "print events from (\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}) to "
          + "(\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2})");

  private final CommandContext context;
  private final ZonedDateTime start;
  private final ZonedDateTime end;

  /**
   * Parses and creates a PrintEventsInRangeCommand.
   */
  public static PrintEventsInRangeCommand parse(String command, CommandContext context) {
    Matcher matcher = PATTERN.matcher(command);
    if (!matcher.matches()) {
      throw new IllegalArgumentException("Invalid print events in range syntax");
    }

    ZoneId timezone = context.getActiveTimezone();
    ZonedDateTime start = ZonedDateTime.parse(matcher.group(1),
        CommandContext.DATETIME_FORMAT.withZone(timezone));
    ZonedDateTime end = ZonedDateTime.parse(matcher.group(2),
        CommandContext.DATETIME_FORMAT.withZone(timezone));

    return new PrintEventsInRangeCommand(context, start, end);
  }

  private PrintEventsInRangeCommand(CommandContext context, ZonedDateTime start,
                                    ZonedDateTime end) {
    this.context = context;
    this.start = start;
    this.end = end;
  }

  @Override
  public void execute() {
    List<Ievent> events = context.getCalendarManager()
        .getActiveCalendar().getEventsInRange(start, end);

    if (events.isEmpty()) {
      context.getView().displayMessage("No events in the specified range");
      return;
    }

    context.getView().displayMessage("Events from " + start + " to " + end + ":");
    for (Ievent event : events) {
      String location = event.getLocation() != null ? " at " + event.getLocation() : "";
      context.getView().displayMessage("  • " + event.getSubject()
          + " starting on " + event.getStartDateTime().toLocalDate()
          + " at " + event.getStartDateTime().toLocalTime()
          + ", ending on " + (event.getEndDateTime() != null
          ? event.getEndDateTime().toLocalDate() : "N/A")
          + " at " + (event.getEndDateTime() != null
          ? event.getEndDateTime().toLocalTime() : "N/A")
          + location);
    }
  }

  @Override
  public String getDescription() {
    return "Print events from " + start + " to " + end;
  }
}