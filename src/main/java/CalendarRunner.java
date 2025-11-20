import calendar.controller.CalendarController;
import calendar.controller.IcalendarController;
import calendar.model.CalendarManager;
import calendar.model.IcalendarManager;
import calendar.view.HeadlessView;
import calendar.view.IcalendarView;
import calendar.view.InteractiveView;
import java.io.File;

/**
 * Main entry point for the Calendar application.
 * Supports both interactive and headless modes.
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
    System.exit(exitCode);
  }

  /**
   * Core logic for running the Calendar app.
   * Returns exit code instead of calling System.exit().
   *
   * @param args command line arguments
   * @return 0 if success, 1 if error
   */
  public static int run(String[] args) {
    if (args.length < 2) {
      printUsage();
      return 1;
    }
    String modeFlag = args[0];
    String mode = args[1];
    if (!modeFlag.equalsIgnoreCase("--mode")) {
      System.err.println("First argument must be '--mode'");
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
            return 1;
          }
          String commandFile = args[2];
          File file = new File(commandFile);
          if (!file.exists() || !file.isFile()) {
            throw new RuntimeException("Command file does not exist: " + commandFile);
          }
          view = new HeadlessView(commandFile);
          break;
        default:
          System.err.println("Invalid mode: " + mode);
          System.err.println("Mode must be 'interactive' or 'headless'");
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


  private static void printUsage() {
    System.err.println("Usage: java -jar calendar.jar --mode <interactive|headless> [file]");
    System.err.println("  Interactive mode: --mode interactive");
    System.err.println("  Headless mode: --mode headless <commands-file>");
  }

}