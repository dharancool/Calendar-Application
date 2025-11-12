package calendar.controller;

import calendar.model.EventSeries;
import calendar.model.IcalendarManager;
import calendar.view.IcalendarView;
import java.util.HashMap;
import java.util.Map;

/**
 * Controller for the calendar application.
 * Parses commands and delegates to the model and view.
 * Extended to support multiple calendars with timezones and copy operations
 */
public class CalendarController implements IcalendarController, Runnable {
  private final CommandContext context;
  private final CommandFactory commandFactory;
  private final IcalendarView view;

  /**
   * Constructor for calendarController with calendar manager.
   *
   * @param calendarManager calendar manager for handling multiple calendars
   * @param view            view as input
   */
  public CalendarController(IcalendarManager calendarManager, IcalendarView view) {
    Map<String, EventSeries> seriesMap = new HashMap<>();
    this.context = new CommandContext(calendarManager, view, seriesMap);
    this.commandFactory = new CommandFactory(context);
    this.view = view;
  }

  @Override
  public void start() {
    view.displayMessage("Calendar application started. Type 'exit' to quit.");

    while (true) {
      String command = view.getCommand();
      if (command == null || command.trim().isEmpty()) {
        continue;
      }

      if (command.trim().equalsIgnoreCase("exit")) {
        view.displayMessage("Exiting calendar application.");
        break;
      }

      processCommand(command);
    }
  }

  @Override
  public void processCommand(String commandStr) {
    try {
      IcalendarCommand command = commandFactory.createCommand(commandStr.trim());
      command.execute();
    } catch (IllegalArgumentException e) {
      view.displayError("Error: " + e.getMessage());
    } catch (Exception e) {
      view.displayError("Unexpected error: " + e.getMessage());
    }
  }

  /**
   * Run method for Runnable interface compatibility.
   * Delegates to start() method.
   */
  @Override
  public void run() {
    start();
  }
}