package calendar.controller.commands.event;

import calendar.controller.CommandContext;
import calendar.controller.IcalendarCommand;
import calendar.model.Event;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Command to create an all-day event.
 */
public class CreateAllDayEventCommand implements IcalendarCommand {
  private static final Pattern PATTERN = Pattern.compile(
      "create event (.+?) on (\\d{4}-\\d{2}-\\d{2})");

  private final CommandContext context;
  private final String subject;
  private final LocalDate date;

  /**
   * Parses and creates a CreateAllDayEventCommand.
   */
  public static CreateAllDayEventCommand parse(String command, CommandContext context) {
    Matcher matcher = PATTERN.matcher(command);
    if (!matcher.matches()) {
      throw new IllegalArgumentException("Invalid create all-day event syntax");
    }

    String subject = matcher.group(1).replace("\"", "").trim();
    LocalDate date = LocalDate.parse(matcher.group(2), CommandContext.DATE_FORMAT);

    return new CreateAllDayEventCommand(context, subject, date);
  }

  private CreateAllDayEventCommand(CommandContext context, String subject, LocalDate date) {
    this.context = context;
    this.subject = subject;
    this.date = date;
  }

  @Override
  public void execute() {
    ZoneId timezone = context.getActiveTimezone();
    ZonedDateTime dateTime = date.atStartOfDay(timezone);
    Event event = Event.createAllDayEvent(subject, dateTime);
    context.getCalendarManager().getActiveCalendar().addEvent(event);
    context.getView().displayMessage("All-day event created: " + subject);
  }

  @Override
  public String getDescription() {
    return "Create all-day event: " + subject;
  }
}
