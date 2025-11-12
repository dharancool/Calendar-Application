package calendar.controller.commands;

import calendar.controller.CommandContext;
import calendar.controller.IcalendarCommand;
import java.time.ZoneId;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Command to create a new calendar with a specified name and timezone.
 */
public class CreateCalendarCommand implements IcalendarCommand {
  private static final Pattern PATTERN = Pattern.compile(
      "create calendar --name (.+?) --timezone (.+)");

  private final CommandContext context;
  private final String calendarName;
  private final ZoneId timezone;

  /**
   * Parses and creates a CreateCalendarCommand.
   *
   * @param command the command string
   * @param context the command context
   * @return a new CreateCalendarCommand
   * @throws IllegalArgumentException if parsing fails
   */
  public static CreateCalendarCommand parse(String command, CommandContext context) {
    Matcher matcher = PATTERN.matcher(command);
    if (!matcher.matches()) {
      throw new IllegalArgumentException(
          "Invalid create calendar syntax. "
              + "Use: create calendar --name <name> --timezone <area/location>");
    }

    String name = matcher.group(1).trim();
    String timezoneStr = matcher.group(2).trim();

    try {
      ZoneId timezone = ZoneId.of(timezoneStr);
      return new CreateCalendarCommand(context, name, timezone);
    } catch (Exception e) {
      throw new IllegalArgumentException("Invalid timezone: " + timezoneStr);
    }
  }

  private CreateCalendarCommand(CommandContext context, String calendarName, ZoneId timezone) {
    this.context = context;
    this.calendarName = calendarName;
    this.timezone = timezone;
  }

  @Override
  public void execute() {
    context.getCalendarManager().createCalendar(calendarName, timezone);
    context.getView().displayMessage(
        "Calendar created: " + calendarName + " (Timezone: " + timezone.getId() + ")");
  }

  @Override
  public String getDescription() {
    return "Create calendar: " + calendarName;
  }
}
