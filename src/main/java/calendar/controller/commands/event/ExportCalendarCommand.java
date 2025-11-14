package calendar.controller.commands.event;

import calendar.controller.CommandContext;
import calendar.controller.IcalendarCommand;
import calendar.model.ExportFormat;
import java.time.ZoneId;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Command to export the calendar to a file.
 */
public class ExportCalendarCommand implements IcalendarCommand {
  private static final Pattern PATTERN = Pattern.compile("export cal (.+)");

  private final CommandContext context;
  private final String filename;

  /**
   * Parses and creates an ExportCalendarCommand.
   */
  public static ExportCalendarCommand parse(String command, CommandContext context) {
    Matcher matcher = PATTERN.matcher(command);
    if (!matcher.matches()) {
      throw new IllegalArgumentException("Invalid export syntax");
    }

    String filename = matcher.group(1).trim();
    return new ExportCalendarCommand(context, filename);
  }

  private ExportCalendarCommand(CommandContext context, String filename) {
    this.context = context;
    this.filename = filename;
  }

  @Override
  public void execute() {
    ExportFormat format;
    try {
      if (filename.toLowerCase().endsWith(".ical") || filename.toLowerCase().endsWith(".ics")) {
        format = ExportFormat.ICAL;
      } else if (filename.toLowerCase().endsWith(".csv")) {
        format = ExportFormat.CSV;
      } else {
        throw new IllegalArgumentException(
            "Unknown file format. Use .csv or .ical extension");
      }
      ZoneId timezone = context.getActiveTimezone();
      String absolutePath = context.getCalendarManager()
          .getActiveCalendar().export(filename, format, timezone);
      context.getView().displayMessage("Calendar exported to: " + absolutePath);
    } catch (IllegalArgumentException e) {
      context.getView().displayError(e.getMessage());
    } catch (Exception e) {
      context.getView().displayError("Failed to export calendar: " + e.getMessage());
    }
  }

  @Override
  public String getDescription() {
    return "Export calendar to: " + filename;
  }
}
