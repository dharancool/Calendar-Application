package calendar.view;

import java.util.Scanner;

/**
 * Interactive view that reads commands from the console.
 */
public class InteractiveView implements IcalendarView {
  private final Scanner scanner;

  /**
   * constructor to start the scanner.
   */
  public InteractiveView() {
    this.scanner = new Scanner(System.in);
  }

  @Override
  public String getCommand() {
    System.out.print("> ");
    return scanner.hasNextLine() ? scanner.nextLine() : null;
  }

  @Override
  public void displayMessage(String message) {
    System.out.println(message);
  }

  @Override
  public void displayError(String error) {
    System.err.println("ERROR: " + error);
  }
}
