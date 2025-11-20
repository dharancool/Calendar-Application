package calendar.controller.commands;

import calendar.controller.CommandContext;
import calendar.controller.IcalendarCommand;
import java.time.ZonedDateTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Command to copy a single event to another calendar.
 */
public class CopyEventCommand implements IcalendarCommand {
  private static final Pattern PATTERN = Pattern.compile(
      "copy event (.+?) on (\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}) "
          + "--target (.+?) to (\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2})");

  private final CommandContext context;
  private final String eventName;
  private final ZonedDateTime sourceStart;
  private final String targetCalendar;
  private final ZonedDateTime targetStart;

  /**
   * Parses and creates a CopyEventCommand.
   *
   * @param command the command string
   * @param context the command context
   * @return a new CopyEventCommand
   * @throws IllegalArgumentException if parsing fails
   */
  public static CopyEventCommand parse(String command, CommandContext context) {
    Matcher matcher = PATTERN.matcher(command);
    if (!matcher.matches()) {
      throw new IllegalArgumentException(
          "Invalid copy event syntax. Use: copy event <name> on <datetime> "
              + "--target <calendar> to <datetime>");
    }

    String eventName = matcher.group(1).replace("\"", "").trim();
    ZonedDateTime sourceStart = ZonedDateTime.parse(matcher.group(2),
        CommandContext.DATETIME_FORMAT.withZone(context.getActiveTimezone()));
    String targetCalendar = matcher.group(3).trim();
    ZonedDateTime targetStart = ZonedDateTime.parse(matcher.group(4),
        CommandContext.DATETIME_FORMAT.withZone(
            context.getCalendarManager().getCalendarTimezone(targetCalendar)));

    return new CopyEventCommand(context, eventName, sourceStart, targetCalendar, targetStart);
  }

  private CopyEventCommand(CommandContext context, String eventName, ZonedDateTime sourceStart,
                           String targetCalendar, ZonedDateTime targetStart) {
    this.context = context;
    this.eventName = eventName;
    this.sourceStart = sourceStart;
    this.targetCalendar = targetCalendar;
    this.targetStart = targetStart;
  }

  @Override
  public void execute() {
    context.getCalendarManager().copyEvent(eventName, sourceStart, targetCalendar, targetStart);
    context.getView().displayMessage("Event '" + eventName + "' copied to calendar: "
        + targetCalendar);
  }

  @Override
  public String getDescription() {
    return "Copy event: " + eventName;
  }
}
