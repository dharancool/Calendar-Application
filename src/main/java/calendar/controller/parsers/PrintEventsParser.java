package calendar.controller.parsers;

import calendar.controller.CommandContext;
import calendar.controller.CommandParser;
import calendar.controller.IcalendarCommand;
import calendar.controller.commands.event.PrintEventsInRangeCommand;
import calendar.controller.commands.event.PrintEventsOnDateCommand;

/**
 * Parser for print events commands.
 */
public class PrintEventsParser implements CommandParser {

  @Override
  public boolean canHandle(String command) {
    return command.startsWith("print events on ")
        || command.startsWith("print events from ");
  }

  @Override
  public IcalendarCommand parse(String command, CommandContext context) {
    if (command.startsWith("print events on ")) {
      return PrintEventsOnDateCommand.parse(command, context);
    } else if (command.startsWith("print events from ")) {
      return PrintEventsInRangeCommand.parse(command, context);
    }
    throw new IllegalArgumentException("Invalid print command");
  }
}
