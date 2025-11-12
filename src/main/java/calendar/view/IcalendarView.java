package calendar.view;

/**
 * Interface for the calendar view.
 * Handles input and output for the application.
 */
public interface IcalendarView {

  /**
   * Gets a command from the user.
   *
   * @return the command string
   */
  String getCommand();

  /**
   * Displays a message to the user.
   *
   * @param message the message to display
   */
  void displayMessage(String message);

  /**
   * Displays an error message to the user.
   *
   * @param error the error message to display
   */
  void displayError(String error);
}
