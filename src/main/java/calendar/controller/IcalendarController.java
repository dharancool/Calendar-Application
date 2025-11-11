package calendar.controller;

import java.io.IOException;

/**
 * Controller interface for the calendar application.
 * Handles user commands and coordinates between model and view.
 */
public interface IcalendarController {

  /**
   * Starts the controller and begins processing commands.
   *
   * @throws IOException if there's an I/O error
   */
  void run() throws IOException;

  /**
   * Processes a single command.
   *
   * @param command the command string
   * @throws IllegalArgumentException if the command is invalid
   */
  void processCommand(String command);
}
