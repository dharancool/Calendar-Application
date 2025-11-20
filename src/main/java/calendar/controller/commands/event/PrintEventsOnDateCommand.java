package calendar.controller.commands.event;

import calendar.controller.CommandContext;
import calendar.controller.IcalendarCommand;
import calendar.model.Ievent;
import java.time.LocalDate;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Command to print all events on a specific date.
 */
public class PrintEventsOnDateCommand implements IcalendarCommand {
  private static final Pattern PATTERN = Pattern.compile("print events on (\\d{4}-\\d{2}-\\d{2})");

  private final CommandContext context;
  private final LocalDate date;

  /**
   * Parses and creates a PrintEventsOnDateCommand.
   */
  public static PrintEventsOnDateCommand parse(String command, CommandContext context) {
    Matcher matcher = PATTERN.matcher(command);
    if (!matcher.matches()) {
      throw new IllegalArgumentException("Invalid print events on date syntax");
    }

    LocalDate date = LocalDate.parse(matcher.group(1), CommandContext.DATE_FORMAT);
    return new PrintEventsOnDateCommand(context, date);
  }

  private PrintEventsOnDateCommand(CommandContext context, LocalDate date) {
    this.context = context;
    this.date = date;
  }

  @Override
  public void execute() {
    List<Ievent> events = context.getCalendarManager().getActiveCalendar().getEventsOnDate(date);

    if (events.isEmpty()) {
      context.getView().displayMessage("No events on " + date);
      return;
    }

    context.getView().displayMessage("Events on " + date + ":");
    for (Ievent event : events) {
      String location = event.getLocation() != null ? " at " + event.getLocation() : "";
      context.getView().displayMessage("  • " + event.getSubject() + " from "
          + event.getStartDateTime().toLocalTime() + " to "
          + (event.getEndDateTime() != null ? event.getEndDateTime().toLocalTime() : "N/A")
          + location);
    }
  }

  @Override
  public String getDescription() {
    return "Print events on: " + date;
  }
}