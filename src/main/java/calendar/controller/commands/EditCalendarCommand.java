package calendar.controller.commands;

import calendar.controller.CommandContext;
import calendar.controller.IcalendarCommand;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Command to edit a calendar's properties.
 */
public class EditCalendarCommand implements IcalendarCommand {
  private static final Pattern PATTERN = Pattern.compile(
      "edit calendar --name (.+?) --property (\\w+) (.+)");

  private final CommandContext context;
  private final String calendarName;
  private final String property;
  private final String newValue;

  /**
   * Parses and creates an EditCalendarCommand.
   *
   * @param command the command string
   * @param context the command context
   * @return a new EditCalendarCommand
   * @throws IllegalArgumentException if parsing fails
   */
  public static EditCalendarCommand parse(String command, CommandContext context) {
    Matcher matcher = PATTERN.matcher(command);
    if (!matcher.matches()) {
      throw new IllegalArgumentException(
          "Invalid edit calendar syntax. "
              + "Use: edit calendar --name <name> --property <property> <new-value>");
    }

    String calendarName = matcher.group(1).trim();
    String property = matcher.group(2).trim();
    String newValue = matcher.group(3).trim();

    return new EditCalendarCommand(context, calendarName, property, newValue);
  }

  private EditCalendarCommand(CommandContext context, String calendarName,
                              String property, String newValue) {
    this.context = context;
    this.calendarName = calendarName;
    this.property = property;
    this.newValue = newValue;
  }

  @Override
  public void execute() {
    context.getCalendarManager().editCalendarProperty(calendarName, property, newValue);
    context.getView().displayMessage(
        "Calendar '" + calendarName + "' updated: " + property + " = " + newValue);
  }

  @Override
  public String getDescription() {
    return "Edit calendar: " + calendarName;
  }
}
