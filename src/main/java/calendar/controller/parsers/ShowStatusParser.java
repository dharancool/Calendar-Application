package calendar.controller.parsers;

import calendar.controller.CommandContext;
import calendar.controller.CommandParser;
import calendar.controller.IcalendarCommand;
import calendar.controller.commands.event.ShowStatusCommand;

/**
 * Parser for show status commands.
 */
public class ShowStatusParser implements CommandParser {

  @Override
  public boolean canHandle(String command) {
    return command.startsWith("show status on ");
  }

  @Override
  public IcalendarCommand parse(String command, CommandContext context) {
    return ShowStatusCommand.parse(command, context);
  }
}
