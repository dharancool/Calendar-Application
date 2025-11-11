package calendar.view;

import calendar.controller.IcalendarController;
import calendar.model.Ievent;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.util.List;

/**
 * Headless view that reads commands from a file or stream.
 * Does not prompt for input, just processes commands sequentially.
 */
public class HeadlessView implements IcalendarView {
  private final IcalendarController controller;
  private final InputStream input;
  private final PrintStream output;

  /**
   * Creates a headless view.
   *
   * @param controller the controller
   * @param input the input stream
   * @param output the output stream
   */
  public HeadlessView(IcalendarController controller, InputStream input, PrintStream output) {
    if (controller == null || input == null || output == null) {
      throw new IllegalArgumentException("Parameters cannot be null");
    }
    this.controller = controller;
    this.input = input;
    this.output = output;
  }

  @Override
  public void display() {
    try (BufferedReader reader = new BufferedReader(new InputStreamReader(input))) {
      String line;
      while ((line = reader.readLine()) != null) {
        line = line.trim();
        if (line.isEmpty() || line.startsWith("#")) {
          continue; // Skip empty lines and comments
        }

        output.println("Processing: " + line);
        controller.processCommand(line);
      }
    } catch (IOException e) {
      output.println("Error reading input: " + e.getMessage());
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
    output.println("\nEvents (" + events.size() + " total):");
    for (Ievent event : events) {
      output.println(event.getName() + " | " + event.getStartTime() +
          " to " + event.getEndTime() + " | " + event.getStatus());
    }
  }

  @Override
  public void displayHelp() {
    output.println("Help command not available in headless mode");
  }
}