package calendar.controller.parsers;

import calendar.controller.CommandContext;
import calendar.controller.CommandParser;
import calendar.controller.IcalendarCommand;
import calendar.controller.commands.event.EditEventsFromCommand;
import calendar.controller.commands.event.EditSeriesCommand;
import calendar.controller.commands.event.EditSingleEventCommand;

/**
 * Parser for edit event commands.
 */
public class EditEventParser implements CommandParser {

  @Override
  public boolean canHandle(String command) {
    return command.startsWith("edit event ")
        || command.startsWith("edit events ")
        || command.startsWith("edit series ");
  }

  @Override
  public IcalendarCommand parse(String command, CommandContext context) {
    if (command.startsWith("edit event ")) {
      return EditSingleEventCommand.parse(command, context);
    } else if (command.startsWith("edit events ")) {
      return EditEventsFromCommand.parse(command, context);
    } else if (command.startsWith("edit series ")) {
      return EditSeriesCommand.parse(command, context);
    }
    throw new IllegalArgumentException("Invalid edit command");
  }
}
