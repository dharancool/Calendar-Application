package calendar.controller;

import calendar.controller.commands.CopyEventCommand;
import calendar.controller.commands.CopyEventsBetweenCommand;
import calendar.controller.commands.CopyEventsOnDateCommand;
import calendar.controller.commands.CreateCalendarCommand;
import calendar.controller.commands.EditCalendarCommand;
import calendar.controller.commands.ShowCalendarDashboardCommand;
import calendar.controller.commands.UseCalendarCommand;
import calendar.controller.parsers.CreateEventParser;
import calendar.controller.parsers.EditEventParser;
import calendar.controller.parsers.ExportCalendarParser;
import calendar.controller.parsers.PrintEventsParser;
import calendar.controller.parsers.ShowStatusParser;
import java.util.ArrayList;
import java.util.List;

/**
 * Factory for creating command objects from command strings.
 * This class follows the Factory design pattern and Chain of Responsibility pattern.
 * Each parser in the chain attempts to handle the command.
 */
public class CommandFactory {
  private final List<CommandParser> parsers;
  private final CommandContext context;

  /**
   * Constructor that initializes all command parsers in priority order.
   *
   * @param context the command context
   */
  public CommandFactory(CommandContext context) {
    this.context = context;
    this.parsers = new ArrayList<>();

    parsers.add(createParser(
        cmd -> cmd.startsWith("create calendar "),
        (cmd, ctx) -> CreateCalendarCommand.parse(cmd, ctx)));

    parsers.add(createParser(
        cmd -> cmd.startsWith("edit calendar "),
        (cmd, ctx) -> EditCalendarCommand.parse(cmd, ctx)));

    parsers.add(createParser(
        cmd -> cmd.startsWith("use calendar "),
        (cmd, ctx) -> UseCalendarCommand.parse(cmd, ctx)));

    parsers.add(createParser(
        cmd -> cmd.startsWith("show calendar dashboard from "),
        (cmd, ctx) -> ShowCalendarDashboardCommand.parse(cmd, ctx)));

    parsers.add(createParser(
        cmd -> cmd.startsWith("copy event ") && cmd.contains(" on "),
        (cmd, ctx) -> CopyEventCommand.parse(cmd, ctx)));

    parsers.add(createParser(
        cmd -> cmd.startsWith("copy events on "),
        (cmd, ctx) -> CopyEventsOnDateCommand.parse(cmd, ctx)));

    parsers.add(createParser(
        cmd -> cmd.startsWith("copy events between "),
        (cmd, ctx) -> CopyEventsBetweenCommand.parse(cmd, ctx)));

    parsers.add(new CreateEventParser());
    parsers.add(new EditEventParser());
    parsers.add(new PrintEventsParser());
    parsers.add(new ExportCalendarParser());
    parsers.add(new ShowStatusParser());
  }

  /**
   * Creates a command from the given command string.
   *
   * @param commandStr the command string
   * @return a command object ready to execute
   * @throws IllegalArgumentException if no parser can handle the command
   */
  public IcalendarCommand createCommand(String commandStr) {
    for (CommandParser parser : parsers) {
      if (parser.canHandle(commandStr)) {
        return parser.parse(commandStr, context);
      }
    }

    throw new IllegalArgumentException("Invalid command: " + commandStr);
  }

  /**
   * Helper method to create a simple parser from lambda functions.
   */
  private CommandParser createParser(CommandMatcher matcher, CommandCreator creator) {
    return new CommandParser() {
      @Override
      public boolean canHandle(String command) {
        return matcher.matches(command);
      }

      @Override
      public IcalendarCommand parse(String command, CommandContext context) {
        return creator.create(command, context);
      }
    };
  }

  @FunctionalInterface
  private interface CommandMatcher {
    boolean matches(String command);
  }

  @FunctionalInterface
  private interface CommandCreator {
    IcalendarCommand create(String command, CommandContext context);
  }
}
