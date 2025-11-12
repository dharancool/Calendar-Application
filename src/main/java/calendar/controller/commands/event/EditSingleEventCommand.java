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
 * Command to edit a single event.
 */
public class EditSingleEventCommand implements IcalendarCommand {
  private static final Pattern PATTERN = Pattern.compile(
      "edit event (\\w+) (.+?) from (\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2})(?: "
          + "to (\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}))? with (.+)");

  private final CommandContext context;
  private final String property;
  private final String subject;
  private final ZonedDateTime start;
  private final ZonedDateTime end;
  private final String newValue;

  /**
   * Parses and creates an EditSingleEventCommand.
   */
  public static EditSingleEventCommand parse(String command, CommandContext context) {
    Matcher matcher = PATTERN.matcher(command);
    if (!matcher.matches()) {
      throw new IllegalArgumentException("Invalid edit event syntax");
    }

    String property = matcher.group(1);
    String subject = matcher.group(2).replace("\"", "").trim();
    ZoneId timezone = context.getActiveTimezone();
    ZonedDateTime start = ZonedDateTime.parse(matcher.group(3),
        CommandContext.DATETIME_FORMAT.withZone(timezone));
    String endStr = matcher.group(4);
    ZonedDateTime end = endStr != null ? ZonedDateTime.parse(endStr,
        CommandContext.DATETIME_FORMAT.withZone(timezone)) : null;
    String newValue = matcher.group(5).replace("\"", "").trim();

    return new EditSingleEventCommand(context, property, subject, start, end, newValue);
  }

  private EditSingleEventCommand(CommandContext context, String property, String subject,
                                 ZonedDateTime start, ZonedDateTime end, String newValue) {
    this.context = context;
    this.property = property;
    this.subject = subject;
    this.start = start;
    this.end = end;
    this.newValue = newValue;
  }

  @Override
  public void execute() {
    List<Ievent> matches = context.getCalendarManager()
        .getActiveCalendar().findEvents(subject, start, end);

    if (matches.isEmpty()) {
      context.getView().displayError("No event found matching the criteria");
      return;
    }
    if (matches.size() > 1) {
      context.getView().displayError("Multiple events found. Please be more specific.");
      return;
    }

    Ievent event = matches.get(0);
    EventCommandUtils.applyPropertyChange(event, property, newValue, context);
    context.getView().displayMessage("Event updated successfully");
  }

  @Override
  public String getDescription() {
    return "Edit event: " + subject;
  }
}
