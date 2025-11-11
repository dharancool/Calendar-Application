package calendar.view;

import calendar.model.Ievent;
import java.util.List;

/**
 * View interface for the calendar application.
 * Handles all user interaction and display.
 */
public interface IcalendarView {

  /**
   * Displays the view (starts interaction loop for interactive view).
   */
  void display();

  /**
   * Displays a message to the user.
   *
   * @param message the message to display
   */
  void displayMessage(String message);

  /**
   * Displays an error message.
   *
   * @param error the error message
   */
  void displayError(String error);

  /**
   * Displays a list of events.
   *
   * @param events the events to display
   */
  void displayEvents(List<Ievent> events);

  /**
   * Displays help information.
   */
  void displayHelp();
}
