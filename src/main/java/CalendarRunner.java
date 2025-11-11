import calendar.controller.CalendarController;
import calendar.controller.IcalendarController;
import calendar.model.CalendarManager;
import calendar.model.IcalendarManager;
import calendar.view.HeadlessView;
import calendar.view.IcalendarView;
import calendar.view.InteractiveView;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;

/**
 * Main entry point for the calendar application.
 * Supports both interactive and headless modes.
 * <p>
 * Usage:
 * java -jar calendar.jar                    (interactive mode)
 * java -jar calendar.jar --mode interactive (interactive mode)
 * java -jar calendar.jar --mode headless [file] (headless mode with optional file)
 */
public class CalendarRunner {

  /**
   * Main method to start the application.
   *
   * @param args command line arguments
   */
  public static void main(String[] args) {
    try {
      int exitCode = run(args, System.in, System.out);
      if (exitCode != 0) {
        System.exit(exitCode);
      }
    } catch (Exception e) {
      System.err.println("Fatal error: " + e.getMessage());
      System.exit(1);
    }
  }

  /**
   * Runs the application with given arguments and streams.
   *
   * @param args command line arguments
   * @param in   input stream
   * @param out  output stream
   * @return exit code (0 for success)
   */
  public static int run(String[] args, java.io.InputStream in, java.io.PrintStream out) {
    try {
      // Parse mode
      String mode = "interactive";
      String filename = null;

      for (int i = 0; i < args.length; i++) {
        if ("--mode".equals(args[i]) && i + 1 < args.length) {
          mode = args[++i];
        } else if (i == args.length - 1 && args[i].endsWith(".txt")) {
          filename = args[i];
          mode = "headless";
        }
      }

      // Create model and controller
      IcalendarManager manager = new CalendarManager();
      IcalendarController controller = new CalendarController(manager, null);

      // Create appropriate view
      IcalendarView view;
      if ("headless".equalsIgnoreCase(mode)) {
        java.io.InputStream input = in;
        if (filename != null) {
          try {
            input = new FileInputStream(filename);
          } catch (FileNotFoundException e) {
            out.println("Error: File not found: " + filename);
            return 1;
          }
        }
        view = new HeadlessView(controller, input, out);
      } else if ("interactive".equalsIgnoreCase(mode)) {
        view = new InteractiveView(controller, in, out);
      } else {
        out.println("Error: Invalid mode. Use 'interactive' or 'headless'");
        out.println("Usage: java -jar calendar.jar --mode <interactive|headless> [file]");
        return 1;
      }

      // Update controller with view
      controller = new CalendarController(manager, view);

      // Update view with new controller
      if (view instanceof InteractiveView) {
        view = new InteractiveView(controller, in, out);
      } else if (view instanceof HeadlessView) {
        java.io.InputStream input = in;
        if (filename != null) {
          input = new FileInputStream(filename);
        }
        view = new HeadlessView(controller, input, out);
      }

      // Run
      controller.run();

      return 0;
    } catch (IOException e) {
      out.println("I/O Error: " + e.getMessage());
      return 1;
    }
  }
}
