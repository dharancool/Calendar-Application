package calendar.view;

import calendar.controller.IcalendarController;
import calendar.model.Ievent;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

/**
 * Interactive text-based view for the calendar application.
 * Reads commands from user input and displays results.
 */
public class InteractiveView implements IcalendarView {
  private final IcalendarController controller;
  private final InputStream input;
  private final PrintStream output;

  /**
   * Creates an interactive view.
   *
   * @param controller the controller
   * @param input the input stream
   * @param output the output stream
   */
  public InteractiveView(IcalendarController controller, InputStream input, PrintStream output) {
    if (controller == null || input == null || output == null) {
      throw new IllegalArgumentException("Parameters cannot be null");
    }
    this.controller = controller;
    this.input = input;
    this.output = output;
  }

  @Override
  public void display() {
    output.println("=== Calendar Application ===");
    output.println("Type 'help' for available commands, 'quit' to exit");
    output.println();

    try (Scanner scanner = new Scanner(input)) {
      while (scanner.hasNextLine()) {
        output.print("> ");
        String command = scanner.nextLine();

        if (command.trim().isEmpty()) {
          continue;
        }

        if (command.trim().equalsIgnoreCase("quit") ||
            command.trim().equalsIgnoreCase("exit")) {
          output.println("Goodbye!");
          break;
        }

        controller.processCommand(command);
      }
    }
  }

  @Override
  public void displayMessage(String message) {
    output.println(message);
  }

  @Override
  public void displayError(String error) {
    output.println("ERROR: " + error);
  }

  @Override
  public void displayEvents(List<Ievent> events) {
    output.println("\nEvents:");
    output.println("--------");
    for (Ievent event : events) {
      output.println("Name: " + event.getName());
      output.println("Start: " + event.getStartTime());
      output.println("End: " + event.getEndTime());
      output.println("Location: " + (event.getLocation() != null ? event.getLocation() : "N/A"));
      output.println("Status: " + event.getStatus());
      output.println("--------");
    }
    output.println("Total events: " + events.size());
  }

  @Override
  public void displayHelp() {
    output.println("\nAvailable Commands:");
    output.println("------------------");
    output.println("create calendar --name <name> --timezone <area/location>");
    output.println("  Create a new calendar with timezone");
    output.println();
    output.println("edit calendar --name <name> --property <name|timezone> <value>");
    output.println("  Edit calendar properties");
    output.println();
    output.println("use calendar --name <name>");
    output.println("  Set the current calendar context");
    output.println();
    output.println("create event --name <name> --start <yyyy-MM-ddTHH:mm> --end <yyyy-MM-ddTHH:mm>");
    output.println("  Create an event in the current calendar");
    output.println();
    output.println("print");
    output.println("  Print all events in the current calendar");
    output.println();
    output.println("export <calendar> <filename.csv|filename.ical>");
    output.println("  Export calendar to file");
    output.println();
    output.println("help");
    output.println("  Show this help message");
    output.println();
    output.println("quit | exit");
    output.println("  Exit the application");
    output.println();
  }
}
