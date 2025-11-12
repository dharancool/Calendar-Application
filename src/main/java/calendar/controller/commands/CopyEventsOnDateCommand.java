package calendar.controller.commands;

import calendar.controller.CommandContext;
import calendar.controller.IcalendarCommand;
import java.time.LocalDate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Command to copy all events on a specific date to another calendar.
 */
public class CopyEventsOnDateCommand implements IcalendarCommand {
  private static final Pattern PATTERN = Pattern.compile(
      "copy events on (\\d{4}-\\d{2}-\\d{2}) --target (.+?) to (\\d{4}-\\d{2}-\\d{2})");

  private final CommandContext context;
  private final LocalDate sourceDate;
  private final String targetCalendar;
  private final LocalDate targetDate;

  /**
   * Parses and creates a CopyEventsOnDateCommand.
   *
   * @param command the command string
   * @param context the command context
   * @return a new CopyEventsOnDateCommand
   * @throws IllegalArgumentException if parsing fails
   */
  public static CopyEventsOnDateCommand parse(String command, CommandContext context) {
    Matcher matcher = PATTERN.matcher(command);
    if (!matcher.matches()) {
      throw new IllegalArgumentException(
          "Invalid copy events on date syntax. "
              + "Use: copy events on <date> --target <calendar> to <date>");
    }

    LocalDate sourceDate = LocalDate.parse(matcher.group(1), CommandContext.DATE_FORMAT);
    String targetCalendar = matcher.group(2).trim();
    LocalDate targetDate = LocalDate.parse(matcher.group(3), CommandContext.DATE_FORMAT);

    return new CopyEventsOnDateCommand(context, sourceDate, targetCalendar, targetDate);
  }

  private CopyEventsOnDateCommand(CommandContext context, LocalDate sourceDate,
                                  String targetCalendar, LocalDate targetDate) {
    this.context = context;
    this.sourceDate = sourceDate;
    this.targetCalendar = targetCalendar;
    this.targetDate = targetDate;
  }

  @Override
  public void execute() {
    context.getCalendarManager().copyEventsOnDate(sourceDate, targetCalendar, targetDate);
    context.getView().displayMessage("Events copied to calendar: " + targetCalendar);
  }

  @Override
  public String getDescription() {
    return "Copy events on " + sourceDate + " to " + targetCalendar;
  }
}
