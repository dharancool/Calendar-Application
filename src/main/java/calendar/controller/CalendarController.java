package calendar.controller;

import calendar.model.Event;
import calendar.model.EventProperty;
import calendar.model.EventSeries;
import calendar.model.EventStatus;
import calendar.model.Icalendar;
import calendar.model.Ievent;
import calendar.view.IcalendarView;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Controller for the calendar application.
 * Parses commands and delegates to the model and view.
 */
public class CalendarController implements IcalendarController {
  private final Icalendar model;
  private final IcalendarView view;
  private final Map<String, EventSeries> seriesMap;
  private int seriesCounter;

  private static final DateTimeFormatter DATE_FORMAT =
      DateTimeFormatter.ofPattern("yyyy-MM-dd");
  private static final DateTimeFormatter DATETIME_FORMAT =
      DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

  /**
   * Constructor for calendarController.
   *
   * @param model model as input
   * @param view  as input
   */
  public CalendarController(Icalendar model, IcalendarView view) {
    this.model = model;
    this.view = view;
    this.seriesMap = new HashMap<>();
    this.seriesCounter = 0;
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
  public void processCommand(String command) {
    try {
      String trimmed = command.trim();

      if (trimmed.startsWith("create event")) {
        handleCreateEvent(trimmed);
      } else if (trimmed.startsWith("edit event ")) {
        handleEditSingleEvent(trimmed);
      } else if (trimmed.startsWith("edit events ")) {
        handleEditEventsFrom(trimmed);
      } else if (trimmed.startsWith("edit series ")) {
        handleEditSeries(trimmed);
      } else if (trimmed.startsWith("print events on ")) {
        handlePrintEventsOnDate(trimmed);
      } else if (trimmed.startsWith("print events from ")) {
        handlePrintEventsInRange(trimmed);
      } else if (trimmed.startsWith("export cal ")) {
        handleExportCalendar(trimmed);
      } else if (trimmed.startsWith("show status on ")) {
        handleShowStatus(trimmed);
      } else if (trimmed.equalsIgnoreCase("exit")) {
        // Already handled in start()
      } else {
        view.displayError("Invalid command: " + command);
      }
    } catch (Exception e) {
      view.displayError("Error processing command: " + e.getMessage());
    }
  }

  private void handleCreateEvent(String command) {
    try {
      if (command.contains(" repeats ")) {
        handleCreateEventSeries(command);
      } else if (command.contains(" on ")) {
        handleCreateAllDayEvent(command);
      } else {
        handleCreateSingleEvent(command);
      }
    } catch (Exception e) {
      view.displayError("Failed to create event: " + e.getMessage());
    }
  }

  private void handleCreateSingleEvent(String command) {
    // Pattern: create event <subject> from <datetime> to <datetime>
    Pattern pattern = Pattern.compile(
        "create event (.+?) from (\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}) to "
            + "(\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2})");
    Matcher matcher = pattern.matcher(command);

    if (!matcher.matches()) {
      throw new IllegalArgumentException("Invalid create event syntax");
    }

    String subject = matcher.group(1).replace("\"", "").trim();
    ZonedDateTime start = ZonedDateTime.parse(matcher.group(2), DATETIME_FORMAT);
    ZonedDateTime end = ZonedDateTime.parse(matcher.group(3), DATETIME_FORMAT);

    Event event = new Event(subject, start);
    event.setEndDateTime(end);
    model.addEvent(event);

    view.displayMessage("Event created: " + subject);
  }

  private void handleCreateAllDayEvent(String command) {
    if (command.contains(" repeats ")) {
      handleCreateAllDayEventSeries(command);
      return;
    }

    // Pattern: create event <subject> on <date>
    Pattern pattern = Pattern.compile(
        "create event (.+?) on (\\d{4}-\\d{2}-\\d{2})");
    Matcher matcher = pattern.matcher(command);

    if (!matcher.matches()) {
      throw new IllegalArgumentException("Invalid create all-day event syntax");
    }

    String subject = matcher.group(1).replace("\"", "").trim();
    LocalDate date = LocalDate.parse(matcher.group(2), DATE_FORMAT);

    Event event = Event.createAllDayEvent(subject, ZonedDateTime.from(date.atStartOfDay()));
    model.addEvent(event);

    view.displayMessage("All-day event created: " + subject);
  }

  private void handleCreateEventSeries(String command) {
    // Pattern: create event <subject> from <datetime> to <datetime> repeats <days> for <N> times
    // or: create event <subject> from <datetime> to <datetime> repeats <days> until <date>

    Pattern forPattern = Pattern.compile(
        "create event (.+?) from (\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}) to "
            + "(\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}) repeats ([MTWRFSU]+) for (\\d+) times");
    Pattern untilPattern = Pattern.compile(
        "create event (.+?) from (\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}) to (\\d{4}-\\d{2}-\\d{2}"
            + "T\\d{2}:\\d{2}) repeats ([MTWRFSU]+) until (\\d{4}-\\d{2}-\\d{2})");

    Matcher forMatcher = forPattern.matcher(command);
    Matcher untilMatcher = untilPattern.matcher(command);

    if (forMatcher.matches()) {
      String subject = forMatcher.group(1).replace("\"", "").trim();
      ZonedDateTime start = ZonedDateTime.parse(forMatcher.group(2), DATETIME_FORMAT);
      ZonedDateTime end = ZonedDateTime.parse(forMatcher.group(3), DATETIME_FORMAT);
      String daysStr = forMatcher.group(4);
      int occurrences = Integer.parseInt(forMatcher.group(5));

      createEventSeries(subject, start, end, daysStr, occurrences, null);
    } else if (untilMatcher.matches()) {
      String subject = untilMatcher.group(1).replace("\"", "").trim();
      ZonedDateTime start = ZonedDateTime.parse(untilMatcher.group(2), DATETIME_FORMAT);
      ZonedDateTime end = ZonedDateTime.parse(untilMatcher.group(3), DATETIME_FORMAT);
      String daysStr = untilMatcher.group(4);
      LocalDate endDate = LocalDate.parse(untilMatcher.group(5), DATE_FORMAT);

      createEventSeries(subject, start, end, daysStr, -1, endDate);
    } else {
      throw new IllegalArgumentException("Invalid create event series syntax");
    }
  }

  private void handleCreateAllDayEventSeries(String command) {
    // Pattern: create event <subject> on <date> repeats <days> for <N> times
    // or: create event <subject> on <date> repeats <days> until <date>

    Pattern forPattern = Pattern.compile(
        "create event (.+?) on (\\d{4}-\\d{2}-\\d{2}) repeats ([MTWRFSU]+) for (\\d+) times");
    Pattern untilPattern = Pattern.compile(
        "create event (.+?) on (\\d{4}-\\d{2}-\\d{2}) repeats "
            + "([MTWRFSU]+) until (\\d{4}-\\d{2}-\\d{2})");

    Matcher forMatcher = forPattern.matcher(command);
    Matcher untilMatcher = untilPattern.matcher(command);

    if (forMatcher.matches()) {
      String subject = forMatcher.group(1).replace("\"", "").trim();
      LocalDate date = LocalDate.parse(forMatcher.group(2), DATE_FORMAT);
      String daysStr = forMatcher.group(3);
      int occurrences = Integer.parseInt(forMatcher.group(4));

      ZonedDateTime start = ZonedDateTime.from(date.atTime(8, 0));
      ZonedDateTime end = ZonedDateTime.from(date.atTime(17, 0));
      createEventSeries(subject, start, end, daysStr, occurrences, null);
    } else if (untilMatcher.matches()) {
      String subject = untilMatcher.group(1).replace("\"", "").trim();
      LocalDate date = LocalDate.parse(untilMatcher.group(2), DATE_FORMAT);
      String daysStr = untilMatcher.group(3);
      LocalDate endDate = LocalDate.parse(untilMatcher.group(4), DATE_FORMAT);

      ZonedDateTime start = ZonedDateTime.from(date.atTime(8, 0));
      ZonedDateTime end = ZonedDateTime.from(date.atTime(17, 0));
      createEventSeries(subject, start, end, daysStr, -1, endDate);
    } else {
      throw new IllegalArgumentException("Invalid create all-day event series syntax");
    }
  }

  private void createEventSeries(String subject, ZonedDateTime start, ZonedDateTime end,
                                 String daysStr, int occurrences, LocalDate endDate) {
    Set<DayOfWeek> repeatDays = parseDaysOfWeek(daysStr);
    String seriesId = "series-" + (++seriesCounter);

    EventSeries series = new EventSeries(seriesId, repeatDays);
    List<Ievent> events = series.generateEvents(subject, start, end, occurrences, endDate);

    model.addEvents(events);
    seriesMap.put(seriesId, series);

    view.displayMessage("Event series created: " + subject + " (" + events.size() + " events)");
  }

  private Set<DayOfWeek> parseDaysOfWeek(String daysStr) {
    Set<DayOfWeek> days = new HashSet<>();
    for (char c : daysStr.toCharArray()) {
      switch (c) {
        case 'M':
          days.add(DayOfWeek.MONDAY);
          break;
        case 'T':
          days.add(DayOfWeek.TUESDAY);
          break;
        case 'W':
          days.add(DayOfWeek.WEDNESDAY);
          break;
        case 'R':
          days.add(DayOfWeek.THURSDAY);
          break;
        case 'F':
          days.add(DayOfWeek.FRIDAY);
          break;
        case 'S':
          days.add(DayOfWeek.SATURDAY);
          break;
        case 'U':
          days.add(DayOfWeek.SUNDAY);
          break;
        default:
          throw new IllegalArgumentException("Invalid day code: " + c);
      }
    }
    return days;
  }

  private void handleEditSingleEvent(String command) {
    // Pattern: edit event <property> <subject> from <datetime> to <datetime> with <value>
    Pattern pattern = Pattern.compile(
        "edit event (\\w+) (.+?) from (\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2})(?: "
            + "to (\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}))? with (.+)");
    Matcher matcher = pattern.matcher(command);

    if (!matcher.matches()) {
      throw new IllegalArgumentException("Invalid edit event syntax");
    }

    String propertyStr = matcher.group(1);
    String subject = matcher.group(2).replace("\"", "").trim();
    ZonedDateTime start = ZonedDateTime.parse(matcher.group(3), DATETIME_FORMAT);
    String endStr = matcher.group(4);
    ZonedDateTime end = endStr != null ? ZonedDateTime.parse(endStr, DATETIME_FORMAT) : null;
    String newValue = matcher.group(5).replace("\"", "").trim();

    List<Ievent> matches = model.findEvents(subject, start, end);

    if (matches.isEmpty()) {
      view.displayError("No event found matching the criteria");
      return;
    }

    if (matches.size() > 1) {
      view.displayError("Multiple events found. Please be more specific.");
      return;
    }

    Ievent event = matches.get(0);
    applyPropertyChange(event, propertyStr, newValue);

    view.displayMessage("Event updated successfully");
  }

  private void handleEditEventsFrom(String command) {
    // Pattern: edit events <property> <subject> from <datetime> with <value>
    Pattern pattern = Pattern.compile(
        "edit events (\\w+) (.+?) from (\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}) with (.+)");
    Matcher matcher = pattern.matcher(command);

    if (!matcher.matches()) {
      throw new IllegalArgumentException("Invalid edit events syntax");
    }

    String propertyStr = matcher.group(1);
    String subject = matcher.group(2).replace("\"", "").trim();
    ZonedDateTime start = ZonedDateTime.parse(matcher.group(3), DATETIME_FORMAT);
    String newValue = matcher.group(4).replace("\"", "").trim();

    List<Ievent> matches = model.findEvents(subject, start, null);

    if (matches.isEmpty()) {
      view.displayError("No event found matching the criteria");
      return;
    }

    Ievent targetEvent = matches.get(0);
    String seriesId = targetEvent.getSeriesId();

    if (seriesId == null) {
      // Single event, just edit it
      applyPropertyChange(targetEvent, propertyStr, newValue);
      view.displayMessage("Event updated successfully");
      return;
    }

    // Edit all events in series from this point forward
    List<Ievent> allEvents = model.getAllEvents();
    List<Ievent> toEdit = new ArrayList<>();

    for (Ievent event : allEvents) {
      if (seriesId.equals(event.getSeriesId())
          && !event.getStartDateTime().isBefore(start)) {
        toEdit.add(event);
      }
    }

    // If changing start time, need to handle series split
    if (propertyStr.equalsIgnoreCase("start")) {
      handleSeriesSplit(toEdit, propertyStr, newValue);
    } else {
      for (Ievent event : toEdit) {
        applyPropertyChange(event, propertyStr, newValue);
      }
    }

    view.displayMessage("Updated " + toEdit.size() + " event(s)");
  }

  private void handleEditSeries(String command) {
    // Pattern: edit series <property> <subject> from <datetime> with <value>
    Pattern pattern = Pattern.compile(
        "edit series (\\w+) (.+?) from (\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}) with (.+)");
    Matcher matcher = pattern.matcher(command);

    if (!matcher.matches()) {
      throw new IllegalArgumentException("Invalid edit series syntax");
    }

    String propertyStr = matcher.group(1);
    String subject = matcher.group(2).replace("\"", "").trim();
    ZonedDateTime start = ZonedDateTime.parse(matcher.group(3), DATETIME_FORMAT);
    String newValue = matcher.group(4).replace("\"", "").trim();

    List<Ievent> matches = model.findEvents(subject, start, null);

    if (matches.isEmpty()) {
      view.displayError("No event found matching the criteria");
      return;
    }

    Ievent targetEvent = matches.get(0);
    String seriesId = targetEvent.getSeriesId();

    if (seriesId == null) {
      // Single event
      applyPropertyChange(targetEvent, propertyStr, newValue);
      view.displayMessage("Event updated successfully");
      return;
    }

    // Edit all events in the series
    List<Ievent> allEvents = model.getAllEvents();
    List<Ievent> toEdit = new ArrayList<>();

    for (Ievent event : allEvents) {
      if (seriesId.equals(event.getSeriesId())) {
        toEdit.add(event);
      }
    }

    // If changing start time, need to handle series split
    if (propertyStr.equalsIgnoreCase("start")) {
      handleSeriesSplit(toEdit, propertyStr, newValue);
    } else {
      for (Ievent event : toEdit) {
        applyPropertyChange(event, propertyStr, newValue);
      }
    }

    view.displayMessage("Updated " + toEdit.size() + " event(s) in series");
  }

  private void handleSeriesSplit(List<Ievent> events, String property, String newValue) {
    // When changing start time, events with different start times are no longer in same series
    String newSeriesId = "series-" + (++seriesCounter);

    for (Ievent event : events) {
      applyPropertyChange(event, property, newValue);
      event.setSeriesId(newSeriesId);
    }
  }

  private void applyPropertyChange(Ievent event, String propertyStr, String newValue) {
    try {
      EventProperty property = EventProperty.valueOf(propertyStr.toUpperCase());

      switch (property) {
        case SUBJECT:
          event.setSubject(newValue);
          break;
        case START:
          ZonedDateTime newStart = ZonedDateTime.parse(newValue, DATETIME_FORMAT);
          event.setStartDateTime(newStart);
          break;
        case END:
          ZonedDateTime newEnd = ZonedDateTime.parse(newValue, DATETIME_FORMAT);
          event.setEndDateTime(newEnd);
          break;
        case DESCRIPTION:
          event.setDescription(newValue);
          break;
        case LOCATION:
          event.setLocation(newValue);
          break;
        case STATUS:
          EventStatus status = newValue.equalsIgnoreCase("private")
              ? EventStatus.PRIVATE : EventStatus.PUBLIC;
          event.setStatus(status);
          break;
        default:
          throw new IllegalArgumentException("Invalid property " + propertyStr);
      }
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("Invalid property: " + propertyStr);
    } catch (DateTimeParseException e) {
      throw new IllegalArgumentException("Invalid date/time format: " + newValue);
    }
  }

  private void handlePrintEventsOnDate(String command) {
    // Pattern: print events on <date>
    Pattern pattern = Pattern.compile("print events on (\\d{4}-\\d{2}-\\d{2})");
    Matcher matcher = pattern.matcher(command);

    if (!matcher.matches()) {
      throw new IllegalArgumentException("Invalid print events on date syntax");
    }

    LocalDate date = LocalDate.parse(matcher.group(1), DATE_FORMAT);
    List<Ievent> events = model.getEventsOnDate(date);

    if (events.isEmpty()) {
      view.displayMessage("No events on " + date);
      return;
    }

    view.displayMessage("Events on " + date + ":");
    for (Ievent event : events) {
      String location = event.getLocation() != null ? " at " + event.getLocation() : "";
      view.displayMessage("  • " + event.getSubject() + " from "
          + event.getStartDateTime().toLocalTime() + " to "
          + (event.getEndDateTime() != null ? event.getEndDateTime().toLocalTime() : "N/A")
          + location);
    }
  }

  private void handlePrintEventsInRange(String command) {
    // Pattern: print events from <datetime> to <datetime>
    Pattern pattern = Pattern.compile(
        "print events from (\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}) to "
            + "(\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2})");
    Matcher matcher = pattern.matcher(command);

    if (!matcher.matches()) {
      throw new IllegalArgumentException("Invalid print events in range syntax");
    }

    ZonedDateTime start = ZonedDateTime.parse(matcher.group(1), DATETIME_FORMAT);
    ZonedDateTime end = ZonedDateTime.parse(matcher.group(2), DATETIME_FORMAT);
    List<Ievent> events = model.getEventsInRange(start, end);

    if (events.isEmpty()) {
      view.displayMessage("No events in the specified range");
      return;
    }

    view.displayMessage("Events from " + start + " to " + end + ":");
    for (Ievent event : events) {
      String location = event.getLocation() != null ? " at " + event.getLocation() : "";
      view.displayMessage("  • " + event.getSubject()
          + " starting on " + event.getStartDateTime().toLocalDate()
          + " at " + event.getStartDateTime().toLocalTime()
          + ", ending on " + (event.getEndDateTime() != null
          ? event.getEndDateTime().toLocalDate() : "N/A")
          + " at " + (event.getEndDateTime() != null
          ? event.getEndDateTime().toLocalTime() : "N/A")
          + location);
    }
  }

  private void handleExportCalendar(String command) {
    // Pattern: export cal <filename>
    Pattern pattern = Pattern.compile("export cal (.+)");
    Matcher matcher = pattern.matcher(command);

    if (!matcher.matches()) {
      throw new IllegalArgumentException("Invalid export syntax");
    }

    String filename = matcher.group(1).trim();

    try {
      String absolutePath = model.exportToCsv(filename);
      view.displayMessage("Calendar exported to: " + absolutePath);
    } catch (Exception e) {
      view.displayError("Failed to export calendar: " + e.getMessage());
    }
  }

  private void handleShowStatus(String command) {
    // Pattern: show status on <datetime>
    Pattern pattern = Pattern.compile("show status on (\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2})");
    Matcher matcher = pattern.matcher(command);

    if (!matcher.matches()) {
      throw new IllegalArgumentException("Invalid show status syntax");
    }

    ZonedDateTime dateTime = ZonedDateTime.parse(matcher.group(1), DATETIME_FORMAT);
    boolean busy = model.isBusy(dateTime);

    view.displayMessage(busy ? "busy" : "available");
  }
}