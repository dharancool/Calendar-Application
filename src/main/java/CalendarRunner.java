import calendar.controller.CalendarController;
import calendar.controller.IcalendarController;
import calendar.model.Calendar;
import calendar.model.Icalendar;
import calendar.view.HeadlessView;
import calendar.view.IcalendarView;
import calendar.view.InteractiveView;

/**
 * Main entry point for the calendar application.
 * Supports both interactive and headless modes.
 */
public class CalendarRunner {

  /**
   * Main method.
   *
   * @param args arguments
   */
  public static void main(String[] args) {
    if (args.length < 2) {
      System.err.println("Usage: java -jar calendar.jar --mode <interactive|headless> [file]");
      System.err.println("  Interactive mode: --mode interactive");
      System.err.println("  Headless mode: --mode headless <commands-file>");
      System.exit(1);
    }

    String modeFlag = args[0];
    String mode = args[1];

    if (!modeFlag.equalsIgnoreCase("--mode")) {
      System.err.println("First argument must be '--mode'");
      System.exit(1);
    }

    try {
      Icalendar model = new Calendar();
      IcalendarView view;

      if (mode.equalsIgnoreCase("interactive")) {
        view = new InteractiveView();
      } else if (mode.equalsIgnoreCase("headless")) {
        if (args.length < 3) {
          System.err.println("Headless mode requires a command file");
          System.exit(1);
        }
        String commandFile = args[2];
        view = new HeadlessView(commandFile);
      } else {
        System.err.println("Invalid mode: " + mode);
        System.err.println("Mode must be 'interactive' or 'headless'");
        System.exit(1);
        return;
      }

      IcalendarController controller = new CalendarController(model, view);
      controller.start();

    } catch (Exception e) {
      System.err.println("Error starting application: " + e.getMessage());
      e.printStackTrace();
      System.exit(1);
    }
  }
}