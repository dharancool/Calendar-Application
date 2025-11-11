package calendar.controller;

import calendar.controller.commands.*;
import calendar.model.*;
import calendar.view.IcalendarView;
import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Implementation of IcalendarController using Command pattern.
 * Parses user commands and delegates execution to command objects.
 */
public class CalendarController implements IcalendarController {
  private final IcalendarManager manager;
  private final IcalendarView view;
  private Icalendar currentCalendar;

  private static final DateTimeFormatter DATE_FORMATTER =
      DateTimeFormatter.ofPattern("yyyy-MM-dd");
  private static final DateTimeFormatter TIME_FORMATTER =
      DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

  /**
   * Creates a new calendar controller.
   *
   * @param manager the calendar manager
   * @param view the view
   */
  public CalendarController(IcalendarManager manager, IcalendarView view) {
    if (manager == null || view == null) {
      throw new IllegalArgumentException("Manager and view cannot be null");
    }
    this.manager = manager;
    this.view = view;
    this.currentCalendar = null;
  }

  @Override
  public void run() throws IOException {
    view.display();
  }

  @Override
  public void processCommand(String commandLine) {
    if (commandLine == null || commandLine.trim().isEmpty()) {
      throw new IllegalArgumentException("Command cannot be empty");
    }

    String[] parts = commandLine.trim().split("\\s+");
    String command = parts[0].toLowerCase();

    try {
      IcalendarCommand cmd = parseCommand(parts);
      cmd.execute();
    } catch (Exception e) {
      view.displayError("Error: " + e.getMessage());
    }
  }

  private IcalendarCommand parseCommand(String[] parts) {
    String command = parts[0].toLowerCase();

    switch (command) {
      case "create":
        return parseCreateCommand(parts);
      case "edit":
        return parseEditCommand(parts);
      case "use":
        return parseUseCommand(parts);
      case "copy":
        return parseCopyCommand(parts);
      case "event":
        return parseEventCommand(parts);
      case "print":
        return parsePrintCommand(parts);
      case "export":
        return parseExportCommand(parts);
      case "help":
        return new HelpCommand(view);
      case "quit":
      case "exit":
        return new ExitCommand(view);
      default:
        throw new IllegalArgumentException("Unknown command: " + command);
    }
  }

  private IcalendarCommand parseCreateCommand(String[] parts) {
    if (parts.length < 2) {
      throw new IllegalArgumentException("Usage: create calendar|event ...");
    }

    String type = parts[1].toLowerCase();
    if ("calendar".equals(type)) {
      return parseCreateCalendarCommand(parts);
    } else if ("event".equals(type)) {
      return parseCreateEventCommand(parts);
    } else {
      throw new IllegalArgumentException("Unknown create type: " + type);
    }
  }

  private IcalendarCommand parseCreateCalendarCommand(String[] parts) {
    // create calendar --name <name> --timezone <tz>
    String name = null;
    String timezoneStr = null;

    for (int i = 2; i < parts.length; i++) {
      if ("--name".equals(parts[i]) && i + 1 < parts.length) {
        name = parts[++i];
      } else if ("--timezone".equals(parts[i]) && i + 1 < parts.length) {
        timezoneStr = parts[++i];
      }
    }

    if (name == null || timezoneStr == null) {
      throw new IllegalArgumentException(
          "Usage: create calendar --name <name> --timezone <area/location>");
    }

    try {
      ZoneId timezone = ZoneId.of(timezoneStr);
      return new CreateCalendarCommand(manager, view, name, timezone);
    } catch (Exception e) {
      throw new IllegalArgumentException("Invalid timezone: " + timezoneStr);
    }
  }

  private IcalendarCommand parseCreateEventCommand(String[] parts) {
    // event --name <name> --start <time> --end <time> [--location <loc>] [--status <status>]
    requireCurrentCalendar();

    String name = null;
    String startStr = null;
    String endStr = null;
    String location = null;
    EventStatus status = EventStatus.CONFIRMED;

    for (int i = 2; i < parts.length; i++) {
      if ("--name".equals(parts[i]) && i + 1 < parts.length) {
        name = parts[++i];
      } else if ("--start".equals(parts[i]) && i + 1 < parts.length) {
        startStr = parts[++i];
      } else if ("--end".equals(parts[i]) && i + 1 < parts.length) {
        endStr = parts[++i];
      } else if ("--location".equals(parts[i]) && i + 1 < parts.length) {
        location = parts[++i];
      } else if ("--status".equals(parts[i]) && i + 1 < parts.length) {
        try {
          status = EventStatus.valueOf(parts[++i].toUpperCase());
        } catch (IllegalArgumentException e) {
          throw new IllegalArgumentException("Invalid status");
        }
      }
    }

    if (name == null || startStr == null || endStr == null) {
      throw new IllegalArgumentException(
          "Usage: create event --name <name> --start <time> --end <time>");
    }

    try {
      ZonedDateTime start = ZonedDateTime.parse(startStr,
          TIME_FORMATTER.withZone(currentCalendar.getTimezone()));
      ZonedDateTime end = ZonedDateTime.parse(endStr,
          TIME_FORMATTER.withZone(currentCalendar.getTimezone()));

      return new CreateEventCommand(currentCalendar, view, name, start, end, location, status);
    } catch (DateTimeParseException e) {
      throw new IllegalArgumentException("Invalid date-time format");
    }
  }

  private IcalendarCommand parseEditCommand(String[] parts) {
    if (parts.length < 2) {
      throw new IllegalArgumentException("Usage: edit calendar|event ...");
    }

    String type = parts[1].toLowerCase();
    if ("calendar".equals(type)) {
      return parseEditCalendarCommand(parts);
    } else if ("event".equals(type)) {
      return parseEditEventCommand(parts);
    } else {
      throw new IllegalArgumentException("Unknown edit type: " + type);
    }
  }

  private IcalendarCommand parseEditCalendarCommand(String[] parts) {
    // edit calendar --name <name> --property <prop> <value>
    String name = null;
    String propertyStr = null;
    String value = null;

    for (int i = 2; i < parts.length; i++) {
      if ("--name".equals(parts[i]) && i + 1 < parts.length) {
        name = parts[++i];
      } else if ("--property".equals(parts[i]) && i + 2 < parts.length) {
        propertyStr = parts[++i];
        value = parts[++i];
      }
    }

    if (name == null || propertyStr == null || value == null) {
      throw new IllegalArgumentException(
          "Usage: edit calendar --name <name> --property <property> <value>");
    }

    try {
      CalendarProperty property = CalendarProperty.valueOf(propertyStr.toUpperCase());
      return new EditCalendarCommand(manager, view, name, property, value);
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("Invalid property: " + propertyStr);
    }
  }

  private IcalendarCommand parseEditEventCommand(String[] parts) {
    requireCurrentCalendar();
    throw new IllegalArgumentException("Edit event not yet implemented");
  }

  private IcalendarCommand parseUseCommand(String[] parts) {
    // use calendar --name <name>
    String name = null;

    for (int i = 1; i < parts.length; i++) {
      if ("calendar".equals(parts[i].toLowerCase()) && i + 2 < parts.length
          && "--name".equals(parts[i + 1])) {
        name = parts[i + 2];
        break;
      }
    }

    if (name == null) {
      throw new IllegalArgumentException("Usage: use calendar --name <name>");
    }

    return new UseCalendarCommand(manager, view, name, this);
  }

  private IcalendarCommand parseCopyCommand(String[] parts) {
    requireCurrentCalendar();
    // Simplified: copy event <name> on <datetime> --target <cal> to <datetime>
    throw new IllegalArgumentException("Copy command not yet fully implemented");
  }

  private IcalendarCommand parseEventCommand(String[] parts) {
    // This handles: event --name ...
    return parseCreateEventCommand(parts);
  }

  private IcalendarCommand parsePrintCommand(String[] parts) {
    requireCurrentCalendar();
    return new PrintEventsCommand(currentCalendar, view);
  }

  private IcalendarCommand parseExportCommand(String[] parts) {
    requireCurrentCalendar();

    if (parts.length < 3) {
      throw new IllegalArgumentException("Usage: export <calendar> <filename>");
    }

    String filename = parts[parts.length - 1];
    return new ExportCommand(currentCalendar, view, filename);
  }

  private void requireCurrentCalendar() {
    if (currentCalendar == null) {
      throw new IllegalArgumentException("No calendar in use. Use 'use calendar --name <name>' first");
    }
  }

  /**
   * Sets the current calendar context.
   */
  public void setCurrentCalendar(Icalendar calendar) {
    this.currentCalendar = calendar;
  }

  /**
   * Command to use/set the current calendar context.
   */
  private static class UseCalendarCommand implements IcalendarCommand {
    private final IcalendarManager manager;
    private final IcalendarView view;
    private final String calendarName;
    private final CalendarController controller;

    UseCalendarCommand(IcalendarManager manager, IcalendarView view,
                       String calendarName, CalendarController controller) {
      this.manager = manager;
      this.view = view;
      this.calendarName = calendarName;
      this.controller = controller;
    }

    @Override
    public void execute() {
      Icalendar calendar = manager.getCalendar(calendarName);
      if (calendar == null) {
        throw new IllegalArgumentException("Calendar '" + calendarName + "' not found");
      }
      controller.setCurrentCalendar(calendar);
      view.displayMessage("Now using calendar: " + calendarName);
    }

    @Override
    public String getDescription() {
      return "Use calendar: " + calendarName;
    }
  }

  /**
   * Command to print events.
   */
  private static class PrintEventsCommand implements IcalendarCommand {
    private final Icalendar calendar;
    private final IcalendarView view;

    PrintEventsCommand(Icalendar calendar, IcalendarView view) {
      this.calendar = calendar;
      this.view = view;
    }

    @Override
    public void execute() {
      List<Ievent> events = calendar.getAllEvents();
      if (events.isEmpty()) {
        view.displayMessage("No events in calendar");
      } else {
        view.displayEvents(events);
      }
    }

    @Override
    public String getDescription() {
      return "Print events";
    }
  }

  /**
   * Command to export calendar.
   */
  private static class ExportCommand implements IcalendarCommand {
    private final Icalendar calendar;
    private final IcalendarView view;
    private final String filename;

    ExportCommand(Icalendar calendar, IcalendarView view, String filename) {
      this.calendar = calendar;
      this.view = view;
      this.filename = filename;
    }

    @Override
    public void execute() {
      view.displayMessage("Export to " + filename + " (not yet implemented)");
    }

    @Override
    public String getDescription() {
      return "Export calendar to " + filename;
    }
  }

  /**
   * Command to display help.
   */
  private static class HelpCommand implements IcalendarCommand {
    private final IcalendarView view;

    HelpCommand(IcalendarView view) {
      this.view = view;
    }

    @Override
    public void execute() {
      view.displayHelp();
    }

    @Override
    public String getDescription() {
      return "Display help";
    }
  }

  /**
   * Command to exit the application.
   */
  private static class ExitCommand implements IcalendarCommand {
    private final IcalendarView view;

    ExitCommand(IcalendarView view) {
      this.view = view;
    }

    @Override
    public void execute() {
      view.displayMessage("Goodbye!");
      System.exit(0);
    }

    @Override
    public String getDescription() {
      return "Exit application";
    }
  }
}