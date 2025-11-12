package calendar.controller.parsers;

import calendar.controller.CommandContext;
import calendar.controller.CommandParser;
import calendar.controller.IcalendarCommand;
import calendar.controller.commands.event.ExportCalendarCommand;

/**
 * Parser for export calendar commands.
 */
public class ExportCalendarParser implements CommandParser {

  @Override
  public boolean canHandle(String command) {
    return command.startsWith("export cal ");
  }

  @Override
  public IcalendarCommand parse(String command, CommandContext context) {
    return ExportCalendarCommand.parse(command, context);
  }
}
