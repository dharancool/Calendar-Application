package calendar.controller;

/**
 * Represents a command that can be executed on the calendar system.
 * This follows the Command design pattern for better extensibility.
 */
public interface ICalendarCommand {

  /**
   * Executes the command.
   *
   * @throws IllegalArgumentException if the command cannot be executed
   */
  void execute();

  /**
   * Gets a description of what this command does.
   *
   * @return the command description
   */
  String getDescription();
}