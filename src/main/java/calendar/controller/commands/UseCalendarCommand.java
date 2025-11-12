package calendar.controller.commands;

import calendar.controller.CommandContext;
import calendar.controller.IcalendarCommand;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Command to switch the active calendar.
 */
public class UseCalendarCommand implements IcalendarCommand {
  private static final Pattern PATTERN = Pattern.compile("use calendar --name (.+)");

  private final CommandContext context;
  private final String calendarName;

  /**
   * Parses and creates a UseCalendarCommand.
   *
   * @param command the command string
   * @param context the command context
   * @return a new UseCalendarCommand
   * @throws IllegalArgumentException if parsing fails
   */
  public static UseCalendarCommand parse(String command, CommandContext context) {
    Matcher matcher = PATTERN.matcher(command);
    if (!matcher.matches()) {
      throw new IllegalArgumentException(
          "Invalid use calendar syntax. Use: use calendar --name <name>");
    }

    String calendarName = matcher.group(1).trim();
    return new UseCalendarCommand(context, calendarName);
  }

  private UseCalendarCommand(CommandContext context, String calendarName) {
    this.context = context;
    this.calendarName = calendarName;
  }

  @Override
  public void execute() {
    context.getCalendarManager().setActiveCalendar(calendarName);
    context.getView().displayMessage("Now using calendar: " + calendarName);
  }

  @Override
  public String getDescription() {
    return "Use calendar: " + calendarName;
  }
}
