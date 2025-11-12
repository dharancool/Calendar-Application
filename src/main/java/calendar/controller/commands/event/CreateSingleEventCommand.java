package calendar.controller.commands.event;

import calendar.controller.CommandContext;
import calendar.controller.IcalendarCommand;
import calendar.model.Event;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Command to create a single event.
 */
public class CreateSingleEventCommand implements IcalendarCommand {
  private static final Pattern PATTERN = Pattern.compile(
      "create event (.+?) from (\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}) to "
          + "(\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2})");

  private final CommandContext context;
  private final String subject;
  private final ZonedDateTime start;
  private final ZonedDateTime end;

  /**
   * Parses and creates a CreateSingleEventCommand.
   */
  public static CreateSingleEventCommand parse(String command, CommandContext context) {
    Matcher matcher = PATTERN.matcher(command);
    if (!matcher.matches()) {
      throw new IllegalArgumentException("Invalid create event syntax");
    }

    String subject = matcher.group(1).replace("\"", "").trim();
    ZoneId timezone = context.getActiveTimezone();
    ZonedDateTime start = ZonedDateTime.parse(matcher.group(2),
        CommandContext.DATETIME_FORMAT.withZone(timezone));
    ZonedDateTime end = ZonedDateTime.parse(matcher.group(3),
        CommandContext.DATETIME_FORMAT.withZone(timezone));

    return new CreateSingleEventCommand(context, subject, start, end);
  }

  private CreateSingleEventCommand(CommandContext context, String subject,
                                   ZonedDateTime start, ZonedDateTime end) {
    this.context = context;
    this.subject = subject;
    this.start = start;
    this.end = end;
  }

  @Override
  public void execute() {
    Event event = new Event(subject, start);
    event.setEndDateTime(end);
    context.getCalendarManager().getActiveCalendar().addEvent(event);
    context.getView().displayMessage("Event created: " + subject);
  }

  @Override
  public String getDescription() {
    return "Create event: " + subject;
  }
}
