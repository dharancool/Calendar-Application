package calendar.controller.commands.event;

import calendar.controller.CommandContext;
import calendar.controller.IcalendarCommand;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Command to show busy/available status at a specific time.
 */
public class ShowStatusCommand implements IcalendarCommand {
  private static final Pattern PATTERN = Pattern.compile(
      "show status on (\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2})");

  private final CommandContext context;
  private final ZonedDateTime dateTime;

  /**
   * Parses and creates a ShowStatusCommand.
   */
  public static ShowStatusCommand parse(String command, CommandContext context) {
    Matcher matcher = PATTERN.matcher(command);
    if (!matcher.matches()) {
      throw new IllegalArgumentException("Invalid show status syntax");
    }

    ZoneId timezone = context.getActiveTimezone();
    ZonedDateTime dateTime = ZonedDateTime.parse(matcher.group(1),
        CommandContext.DATETIME_FORMAT.withZone(timezone));

    return new ShowStatusCommand(context, dateTime);
  }

  private ShowStatusCommand(CommandContext context, ZonedDateTime dateTime) {
    this.context = context;
    this.dateTime = dateTime;
  }

  @Override
  public void execute() {
    boolean busy = context.getCalendarManager().getActiveCalendar().isBusy(dateTime);
    context.getView().displayMessage(busy ? "busy" : "available");
  }

  @Override
  public String getDescription() {
    return "Show status at: " + dateTime;
  }
}