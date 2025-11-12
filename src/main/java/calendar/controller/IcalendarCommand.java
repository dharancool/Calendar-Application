package calendar.controller;

/**
 * Command interface following the Command design pattern.
 * Each command encapsulates a specific action to be performed on the calendar system.
 * This design supports the Open-Closed Principle: open for extension, closed for modification.
 */
public interface IcalendarCommand {

  /**
   * Executes the command.
   *
   * @throws IllegalArgumentException if the command execution fails
   */
  void execute();

  /**
   * Returns a description of the command for logging/debugging purposes.
   *
   * @return command description
   */
  String getDescription();
}
