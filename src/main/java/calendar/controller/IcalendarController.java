package calendar.controller;

/**
 * Interface for the calendar controller.
 * Handles user commands and coordinates between model and view.
 */
public interface IcalendarController {

  /**
   * Starts the controller and begins processing commands.
   */
  void start();

  /**
   * Processes a single command.
   *
   * @param command the command string to process
   */
  void processCommand(String command);
}