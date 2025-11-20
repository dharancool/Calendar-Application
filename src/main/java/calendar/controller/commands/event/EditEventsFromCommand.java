package calendar.controller.commands.event;

import calendar.controller.CommandContext;
import calendar.controller.IcalendarCommand;
import calendar.model.Ievent;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Command to edit events in a series starting from a specific date.
 */
public class EditEventsFromCommand implements IcalendarCommand {
  private static final Pattern PATTERN = Pattern.compile(
      "edit events (\\w+) (.+?) from (\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}) with (.+)");

  private final CommandContext context;
  private final String property;
  private final String subject;
  private final ZonedDateTime start;
  private final String newValue;

  /**
   * Parses and creates an EditEventsFromCommand.
   */
  public static EditEventsFromCommand parse(String command, CommandContext context) {
    Matcher matcher = PATTERN.matcher(command);
    if (!matcher.matches()) {
      throw new IllegalArgumentException("Invalid edit events syntax");
    }

    String property = matcher.group(1);
    String subject = matcher.group(2).replace("\"", "").trim();
    ZoneId timezone = context.getActiveTimezone();
    ZonedDateTime start = ZonedDateTime.parse(matcher.group(3),
        CommandContext.DATETIME_FORMAT.withZone(timezone));
    String newValue = matcher.group(4).replace("\"", "").trim();

    return new EditEventsFromCommand(context, property, subject, start, newValue);
  }

  private EditEventsFromCommand(CommandContext context, String property, String subject,
                                ZonedDateTime start, String newValue) {
    this.context = context;
    this.property = property;
    this.subject = subject;
    this.start = start;
    this.newValue = newValue;
  }

  @Override
  public void execute() {
    List<Ievent> matches = context.getCalendarManager()
        .getActiveCalendar().findEvents(subject, start, null);

    if (matches.isEmpty()) {
      context.getView().displayError("No event found matching the criteria");
      return;
    }

    Ievent targetEvent = matches.get(0);
    String seriesId = targetEvent.getSeriesId();

    if (seriesId == null) {
      EventCommandUtils.applyPropertyChange(targetEvent, property, newValue, context);
      context.getView().displayMessage("Event updated successfully");
      return;
    }

    List<Ievent> allEvents = context.getCalendarManager().getActiveCalendar().getAllEvents();
    List<Ievent> toEdit = new ArrayList<>();
    for (Ievent event : allEvents) {
      if (seriesId.equals(event.getSeriesId())
          && !event.getStartDateTime().isBefore(start)) {
        toEdit.add(event);
      }
    }

    if (property.equalsIgnoreCase("start")) {
      String newSeriesId = EventCommandUtils.generateSeriesId(context);
      for (Ievent event : toEdit) {
        EventCommandUtils.applyPropertyChange(event, property, newValue, context);
        event.setSeriesId(newSeriesId);
      }
    } else {
      for (Ievent event : toEdit) {
        EventCommandUtils.applyPropertyChange(event, property, newValue, context);
      }
    }

    context.getView().displayMessage("Updated " + toEdit.size() + " event(s)");
  }

  @Override
  public String getDescription() {
    return "Edit events from: " + start;
  }
}