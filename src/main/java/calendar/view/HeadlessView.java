package calendar.view;

import calendar.view.IcalendarView;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Headless view that reads commands from a file.
 */
public class HeadlessView implements IcalendarView {
  private final List<String> commands;
  private int currentIndex;

  /**
   * Constructor to generate the headless view.
   *
   * @param filePath filePath
   * @throws IOException IOException
   */
  public HeadlessView(String filePath) throws IOException {
    Path path = Paths.get(filePath);
    this.commands = new ArrayList<>();
    this.currentIndex = 0;

    try (BufferedReader reader = Files.newBufferedReader(path)) {
      String line;
      while ((line = reader.readLine()) != null) {
        if (!line.trim().isEmpty()) {
          commands.add(line.trim());
        }
      }
    }

    // Verify last command is exit
    if (commands.isEmpty() || !commands.get(commands.size() - 1).equalsIgnoreCase("exit")) {
      throw new IllegalArgumentException(
          "Command file must end with 'exit' command");
    }
  }

  @Override
  public String getCommand() {
    if (currentIndex < commands.size()) {
      String command = commands.get(currentIndex++);
      System.out.println("> " + command);
      return command;
    }
    return null;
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