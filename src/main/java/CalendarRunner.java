import calendar.controller.CalendarController;
import calendar.controller.GuiController;
import calendar.controller.IcalendarController;
import calendar.model.CalendarManager;
import calendar.model.IcalendarManager;
import calendar.view.CalendarGuiView;
import calendar.view.HeadlessView;
import calendar.view.IcalendarView;
import calendar.view.InteractiveView;
import java.io.File;
import javax.swing.SwingUtilities;

/**
 * Main entry point for the Calendar application.
 * Supports interactive, headless, and GUI modes.
 * Updated to use CalendarManager for multi-calendar support.
 */
public class CalendarRunner {

  /**
   * main method.
   *
   * @param args arguments
   */
  public static void main(String[] args) {
    int exitCode = run(args);

    // For GUI mode (no args or --mode gui), don't call System.exit
    // This keeps the JVM running and allows the Swing EDT to keep the window open
    if (args.length > 0 && !isGuiMode(args)) {
      System.exit(exitCode);
    }
    // For GUI mode, the main thread will continue running until user closes the window
  }

  /**
   * Helper to check if arguments indicate GUI mode.
   */
  private static boolean isGuiMode(String[] args) {
    if (args.length == 0) {
      return true;
    }
    if (args.length >= 2 && args[0].equalsIgnoreCase("--mode")
        && args[1].equalsIgnoreCase("gui")) {
      return true;
    }
    return false;
  }

  /**
   * Core logic for running the Calendar app.
   * Returns exit code instead of calling System.exit().
   *
   * @param args command line arguments
   * @return 0 if success, 1 if error
   */
  public static int run(String[] args) {
    // No arguments = GUI mode
    if (args.length == 0) {
      return runGuiMode();
    }

    // Original modes: interactive and headless
    if (args.length < 2) {
      printUsage();
      return 1;
    }

    String modeFlag = args[0];
    String mode = args[1];

    if (!modeFlag.equalsIgnoreCase("--mode")) {
      System.err.println("First argument must be '--mode'");
      printUsage();
      return 1;
    }

    try {
      IcalendarManager calendarManager = new CalendarManager();
      IcalendarView view;

      switch (mode.toLowerCase()) {
        case "interactive":
          view = new InteractiveView();
          break;

        case "headless":
          if (args.length < 3) {
            System.err.println("Headless mode requires a command file");
            printUsage();
            return 1;
          }
          String commandFile = args[2];
          File file = new File(commandFile);
          if (!file.exists() || !file.isFile()) {
            throw new RuntimeException("Command file does not exist: " + commandFile);
          }
          view = new HeadlessView(commandFile);
          break;

        case "gui":
          // Support explicit --mode gui
          return runGuiMode();

        default:
          System.err.println("Invalid mode: " + mode);
          System.err.println("Mode must be 'interactive', 'headless', or 'gui'");
          printUsage();
          return 1;
      }

      IcalendarController controller = new CalendarController(calendarManager, view);
      controller.start();
      return 0;

    } catch (Exception e) {
      System.err.println("Error starting application: " + e.getMessage());
      e.printStackTrace();
      return 1;
    }
  }

  /**
   * Runs the application in GUI mode (proper Swing EDT setup).
   *
   * @return 0 if success, 1 if error
   */
  private static int runGuiMode() {
    try {
      // This allows the main thread to return without killing the application
      SwingUtilities.invokeLater(() -> {
        try {
          IcalendarManager calendarManager = new CalendarManager();

          GuiController controller = new GuiController(calendarManager);
          CalendarGuiView view = new CalendarGuiView(controller);

          controller.setView(view);
          controller.start();  // Calls view.display() → setVisible(true)

          System.out.println("GUI window launched successfully");
        } catch (Exception e) {
          System.err.println("Failed to start GUI: " + e.getMessage());
          e.printStackTrace();
          System.exit(1);
        }
      });

      // Return immediately - EDT will keep running the GUI
      // Main thread returns but doesn't call System.exit(0) for GUI mode
      return 0;

    } catch (Exception e) {
      System.err.println("Error launching GUI mode: " + e.getMessage());
      e.printStackTrace();
      return 1;
    }
  }

  /**
   * Prints usage information.
   */
  private static void printUsage() {
    System.err.println("Usage:");
    System.err.println("  java -jar calendar.jar");
    System.err.println("    Starts the GUI mode (default)");
    System.err.println();
    System.err.println("  java -jar calendar.jar --mode interactive");
    System.err.println("    Starts interactive text mode");
    System.err.println();
    System.err.println("  java -jar calendar.jar --mode headless <commands-file>");
    System.err.println("    Executes commands from file in headless mode");
  }
}
