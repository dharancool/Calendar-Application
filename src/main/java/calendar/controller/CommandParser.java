package calendar.controller;

/**
 * Parser interface for extracting command parameters from command strings.
 * Each command parser is responsible for validating syntax and extracting parameters.
 */
public interface CommandParser {

  /**
   * Checks if this parser can handle the given command string.
   *
   * @param command the command string to check
   * @return true if this parser can handle the command
   */
  boolean canHandle(String command);

  /**
   * Parses the command string and creates a command object.
   *
   * @param command the command string to parse
   * @param context the command context
   * @return a command object ready to execute
   * @throws IllegalArgumentException if parsing fails
   */
  IcalendarCommand parse(String command, CommandContext context);
}