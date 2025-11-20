package calendar.model;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Implementation of a calendar that stores and manages events.
 * Uses a HashMap-based representation for efficient event management.
 * Invariants:
 * - No two events can have the same subject, start date/time, and end date/time
 * - Events are stored with a composite key for efficient lookups
 */
public class Calendar implements Icalendar {
  private final Map<String, Ievent> events;
  private String name;
  private ZoneId timezone;

  /**
   * Creates a new empty calendar with default name and timezone.
   */
  public Calendar() {
    this.events = new HashMap<>();
    this.name = "Default Calendar";
    this.timezone = ZoneId.of("America/New_York");
  }

  /**
   * Creates a new empty calendar with the specified timezone.
   *
   * @param timezone the IANA timezone string (e.g., "America/Los_Angeles")
   */
  public Calendar(String timezone) {
    this.events = new HashMap<>();
    this.name = "Default Calendar";
    this.timezone = ZoneId.of(timezone);
  }

  /**
   * Creates a new empty calendar with the specified name and timezone.
   *
   * @param name the name of the calendar
   * @param timezone the IANA timezone string (e.g., "America/New_York")
   */
  public Calendar(String name, String timezone) {
    this.events = new HashMap<>();
    if (name == null || name.trim().isEmpty()) {
      throw new IllegalArgumentException("Calendar name cannot be null or empty");
    }
    this.name = name;
    this.timezone = ZoneId.of(timezone);
  }

  /**
   * Gets the name of this calendar.
   *
   * @return the calendar name
   */
  public String getName() {
    return this.name;
  }

  /**
   * Sets the name of this calendar.
   *
   * @param name the new name for the calendar
   * @throws IllegalArgumentException if name is null or empty
   */
  public void setName(String name) {
    if (name == null || name.trim().isEmpty()) {
      throw new IllegalArgumentException("Calendar name cannot be null or empty");
    }
    this.name = name;
  }

  /**
   * Gets the timezone of this calendar.
   *
   * @return the calendar's timezone
   */
  public ZoneId getTimezone() {
    return this.timezone;
  }

  /**
   * Sets the timezone of this calendar.
   *
   * @param timezone the new timezone for the calendar
   * @throws IllegalArgumentException if timezone is null
   */
  public void setTimezone(ZoneId timezone) {
    if (timezone == null) {
      throw new IllegalArgumentException("Timezone cannot be null");
    }
    this.timezone = timezone;
  }

  @Override
  public void addEvent(Ievent event) {
    if (event == null) {
      throw new IllegalArgumentException("Event cannot be null");
    }
    String key = createEventKey(event);
    if (events.containsKey(key)) {
      throw new IllegalArgumentException(
          "Event conflicts with existing event: same subject, start, and end time");
    }
    events.put(key, event);
  }

  @Override
  public void addEvents(List<Ievent> eventsToAdd) {
    if (eventsToAdd == null) {
      throw new IllegalArgumentException("Events list cannot be null");
    }
    for (Ievent event : eventsToAdd) {
      String key = createEventKey(event);
      if (events.containsKey(key)) {
        throw new IllegalArgumentException(
            "Event conflicts with existing event: " + event.getSubject());
      }
    }
    for (Ievent event : eventsToAdd) {
      String key = createEventKey(event);
      events.put(key, event);
    }
  }

  /**
   * Creates a unique key for an event based on subject, start, and end time.
   * This ensures no duplicate events with same properties can exist.
   *
   * @param event the event to create a key for
   * @return a unique string key
   */
  private String createEventKey(Ievent event) {
    String endTimeStr = event.getEndDateTime() != null
        ? event.getEndDateTime().toString()
        : "null";
    return event.getSubject() + "|"
        + event.getStartDateTime().toString() + "|"
        + endTimeStr;
  }

  @Override
  public List<Ievent> findEvents(String subject, ZonedDateTime startDateTime,
                                 ZonedDateTime endDateTime) {
    return events.values().stream()
        .filter(e -> subject == null || e.getSubject().equals(subject))
        .filter(e -> startDateTime == null || e.getStartDateTime().equals(startDateTime))
        .filter(e -> endDateTime == null
            || Objects.equals(e.getEndDateTime(), endDateTime))
        .collect(Collectors.toList());
  }

  @Override
  public List<Ievent> getEventsOnDate(LocalDate date) {
    return events.values().stream()
        .filter(e -> {
          LocalDate eventStart = e.getStartDateTime().toLocalDate();
          LocalDate eventEnd = e.getEndDateTime() != null
              ? e.getEndDateTime().toLocalDate() : eventStart;
          return !date.isBefore(eventStart) && !date.isAfter(eventEnd);
        })
        .sorted(Comparator.comparing(Ievent::getStartDateTime))
        .collect(Collectors.toList());
  }

  @Override
  public List<Ievent> getEventsInRange(ZonedDateTime start, ZonedDateTime end) {
    return events.values().stream()
        .filter(e -> {
          ZonedDateTime eventStart = e.getStartDateTime();
          ZonedDateTime eventEnd = e.getEndDateTime() != null
              ? e.getEndDateTime() : eventStart.plusHours(9);
          return eventStart.isBefore(end) && eventEnd.isAfter(start);
        })
        .sorted(Comparator.comparing(Ievent::getStartDateTime))
        .collect(Collectors.toList());
  }

  @Override
  public boolean isBusy(ZonedDateTime dateTime) {
    return events.values().stream()
        .anyMatch(e -> {
          ZonedDateTime eventStart = e.getStartDateTime();
          ZonedDateTime eventEnd = e.getEndDateTime() != null
              ? e.getEndDateTime() : eventStart.plusHours(9);
          return !dateTime.isBefore(eventStart) && dateTime.isBefore(eventEnd);
        });
  }

  @Override
  public void removeEvent(Ievent event) {
    String key = createEventKey(event);
    events.remove(key);
  }

  @Override
  public void removeEvents(List<Ievent> eventsToRemove) {
    for (Ievent event : eventsToRemove) {
      String key = createEventKey(event);
      events.remove(key);
    }
  }

  @Override
  public List<Ievent> getAllEvents() {
    return events.values().stream()
        .sorted(Comparator.comparing(Ievent::getStartDateTime))
        .collect(Collectors.toList());
  }

  @Override
  public String exportToCsv(String filePath) throws Exception {
    return export(filePath, ExportFormat.CSV, this.timezone);
  }

  /**
   * Exports all events in this calendar to an iCal file.
   *
   * @param filePath the path where the iCal file should be saved
   * @return the absolute path of the exported file
   * @throws Exception if export fails
   */
  public String exportToIcal(String filePath) throws Exception {
    return export(filePath, ExportFormat.ICAL, this.timezone);
  }

  /**
   * Exports all events in this calendar to a file.
   * The format is automatically detected from the file extension.
   *
   * @param filePath the path where the file should be saved
   * @return the absolute path of the exported file
   * @throws Exception if export fails
   */
  public String export(String filePath) throws Exception {
    ExportFormat format;
    if (filePath.endsWith(".ics") || filePath.endsWith(".ical")) {
      format = ExportFormat.ICAL;
    } else {
      format = ExportFormat.CSV;
    }
    return export(filePath, format, this.timezone);
  }

  @Override
  public String export(String filePath, ExportFormat format, ZoneId timezone) throws Exception {
    IcalendarExporter exporter;

    switch (format) {
      case CSV:
        exporter = new CsvExporter();
        break;
      case ICAL:
        exporter = new IcalExporter();
        break;
      default:
        throw new IllegalArgumentException("Unsupported export format: " + format);
    }

    List<Ievent> sortedEvents = getAllEvents();
    return exporter.export(sortedEvents, filePath, timezone);
  }
}
