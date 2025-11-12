package calendar.controller.parsers;

import calendar.controller.CommandContext;
import calendar.controller.CommandParser;
import calendar.controller.IcalendarCommand;
import calendar.controller.commands.event.CreateAllDayEventCommand;
import calendar.controller.commands.event.CreateAllDayEventSeriesCommand;
import calendar.controller.commands.event.CreateEventSeriesCommand;
import calendar.controller.commands.event.CreateSingleEventCommand;

/**
 * Parser for create event commands.
 * Delegates to specific command classes based on the command structure.
 */
public class CreateEventParser implements CommandParser {

  @Override
  public boolean canHandle(String command) {
    return command.startsWith("create event");
  }

  @Override
  public IcalendarCommand parse(String command, CommandContext context) {
    if (command.contains(" on ")) {
      if (command.contains(" repeats ")) {
        return CreateAllDayEventSeriesCommand.parse(command, context);
      } else {
        return CreateAllDayEventCommand.parse(command, context);
      }
    } else if (command.contains(" repeats ")) {
      return CreateEventSeriesCommand.parse(command, context);
    } else {
      return CreateSingleEventCommand.parse(command, context);
    }
  }
}
