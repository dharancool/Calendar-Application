package calendar.controller.commands;

import calendar.controller.CommandContext;
import calendar.controller.IcalendarCommand;
import java.time.LocalDate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Command to copy events in a date range to another calendar.
 */
public class CopyEventsBetweenCommand implements IcalendarCommand {
  private static final Pattern PATTERN = Pattern.compile(
      "copy events between (\\d{4}-\\d{2}-\\d{2}) and (\\d{4}-\\d{2}-\\d{2}) "
          + "--target (.+?) to (\\d{4}-\\d{2}-\\d{2})");

  private final CommandContext context;
  private final LocalDate startDate;
  private final LocalDate endDate;
  private final String targetCalendar;
  private final LocalDate targetStartDate;

  /**
   * Parses and creates a CopyEventsBetweenCommand.
   *
   * @param command the command string
   * @param context the command context
   * @return a new CopyEventsBetweenCommand
   * @throws IllegalArgumentException if parsing fails
   */
  public static CopyEventsBetweenCommand parse(String command, CommandContext context) {
    Matcher matcher = PATTERN.matcher(command);
    if (!matcher.matches()) {
      throw new IllegalArgumentException(
          "Invalid copy events between syntax. "
              + "Use: copy events between <date> and <date> --target <calendar> to <date>");
    }

    LocalDate startDate = LocalDate.parse(matcher.group(1), CommandContext.DATE_FORMAT);
    LocalDate endDate = LocalDate.parse(matcher.group(2), CommandContext.DATE_FORMAT);
    String targetCalendar = matcher.group(3).trim();
    LocalDate targetStartDate = LocalDate.parse(matcher.group(4), CommandContext.DATE_FORMAT);

    return new CopyEventsBetweenCommand(context, startDate, endDate,
        targetCalendar, targetStartDate);
  }

  private CopyEventsBetweenCommand(CommandContext context, LocalDate startDate, LocalDate endDate,
                                   String targetCalendar, LocalDate targetStartDate) {
    this.context = context;
    this.startDate = startDate;
    this.endDate = endDate;
    this.targetCalendar = targetCalendar;
    this.targetStartDate = targetStartDate;
  }

  @Override
  public void execute() {
    context.getCalendarManager().copyEventsBetweenDates(startDate, endDate,
        targetCalendar, targetStartDate);
    context.getView().displayMessage("Events copied to calendar: " + targetCalendar);
  }

  @Override
  public String getDescription() {
    return "Copy events between " + startDate + " and " + endDate + " to " + targetCalendar;
  }
}