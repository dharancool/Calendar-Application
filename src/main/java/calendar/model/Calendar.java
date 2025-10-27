package calendar.model;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Implementation of a calendar that stores and manages events.
 * Uses a list-based representation for flexibility.
 * Invariants:
 * - No two events can have the same subject, start date/time, and end date/time
 * - All events are stored in chronological order
 */
public class Calendar implements Icalendar {
  private final List<Ievent> events;
  private static final DateTimeFormatter CSV_DATE_FORMAT =
      DateTimeFormatter.ofPattern("MM/dd/yyyy");
  private static final DateTimeFormatter CSV_TIME_FORMAT =
      DateTimeFormatter.ofPattern("hh:mm a");

  /**
   * Creates a new empty calendar.
   */
  public Calendar() {
    this.events = new ArrayList<>();
  }

  @Override
  public void addEvent(Ievent event) {
    if (event == null) {
      throw new IllegalArgumentException("Event cannot be null");
    }

    // Check for conflicts
    if (hasConflict(event)) {
      throw new IllegalArgumentException(
          "Event conflicts with existing event: same subject, start, and end time");
    }

    events.add(event);
    sortEvents();
  }

  @Override
  public void addEvents(List<Ievent> eventsToAdd) {
    if (eventsToAdd == null) {
      throw new IllegalArgumentException("Events list cannot be null");
    }

    // Check all events for conflicts before adding any
    for (Ievent event : eventsToAdd) {
      if (hasConflict(event)) {
        throw new IllegalArgumentException(
            "Event conflicts with existing event: " + event.getSubject());
      }
    }

    events.addAll(eventsToAdd);
    sortEvents();
  }

  /**
   * Checks if an event conflicts with existing events.
   * Two events conflict if they have the same subject, start, and end date/time.
   */
  private boolean hasConflict(Ievent newEvent) {
    for (Ievent existing : events) {
      if (existing.getSubject().equals(newEvent.getSubject())
          && existing.getStartDateTime().equals(newEvent.getStartDateTime())
          && Objects.equals(existing.getEndDateTime(), newEvent.getEndDateTime())) {
        return true;
      }
    }
    return false;
  }

  /**
   * Sorts events by start date/time.
   */
  private void sortEvents() {
    events.sort(Comparator.comparing(Ievent::getStartDateTime));
  }

  @Override
  public List<Ievent> findEvents(String subject, ZonedDateTime startDateTime,
                                 ZonedDateTime endDateTime) {
    return events.stream()
        .filter(e -> subject == null || e.getSubject().equals(subject))
        .filter(e -> startDateTime == null || e.getStartDateTime().equals(startDateTime))
        .filter(e -> endDateTime == null
            || Objects.equals(e.getEndDateTime(), endDateTime))
        .collect(Collectors.toList());
  }

  @Override
  public List<Ievent> getEventsOnDate(LocalDate date) {
    return events.stream()
        .filter(e -> {
          LocalDate eventStart = e.getStartDateTime().toLocalDate();
          LocalDate eventEnd = e.getEndDateTime() != null
              ? e.getEndDateTime().toLocalDate() : eventStart;
          return !date.isBefore(eventStart) && !date.isAfter(eventEnd);
        })
        .collect(Collectors.toList());
  }

  @Override
  public List<Ievent> getEventsInRange(ZonedDateTime start, ZonedDateTime end) {
    return events.stream()
        .filter(e -> {
          ZonedDateTime eventStart = e.getStartDateTime();
          ZonedDateTime eventEnd = e.getEndDateTime() != null
              ? e.getEndDateTime() : eventStart.plusHours(9); // All-day default

          // Events overlap if they start before range ends and end after range starts
          return eventStart.isBefore(end) && eventEnd.isAfter(start);
        })
        .collect(Collectors.toList());
  }

  @Override
  public boolean isBusy(ZonedDateTime dateTime) {
    return events.stream()
        .anyMatch(e -> {
          ZonedDateTime eventStart = e.getStartDateTime();
          ZonedDateTime eventEnd = e.getEndDateTime() != null
              ? e.getEndDateTime() : eventStart.plusHours(9);
          return !dateTime.isBefore(eventStart) && dateTime.isBefore(eventEnd);
        });
  }

  @Override
  public void removeEvent(Ievent event) {
    events.remove(event);
  }

  @Override
  public void removeEvents(List<Ievent> eventsToRemove) {
    events.removeAll(eventsToRemove);
  }

  @Override
  public List<Ievent> getAllEvents() {
    return new ArrayList<>(events);
  }

  @Override
  public String exportToCsv(String filePath) throws Exception {
    Path path = Paths.get(filePath);
    try (BufferedWriter writer = Files.newBufferedWriter(path)) {
      writer.write("Subject,Start Date,Start Time,End Date,End Time,All Day Event,"
          + "Description,Location,Private\n");
      for (Ievent event : events) {
        writer.write(formatEventAsCsv(event));
        writer.newLine();
      }
    } catch (IOException e) {
      throw new Exception("Failed to export calendar: " + e.getMessage(), e);
    }
    return path.toAbsolutePath().toString();
  }

  /**
   * Formats an event as a CSV row compatible with Google Calendar.
   */
  private String formatEventAsCsv(Ievent event) {
    StringBuilder sb = new StringBuilder();

    // Subject
    sb.append(escapeCsv(event.getSubject())).append(",");

    // Start Date
    sb.append(event.getStartDateTime().format(CSV_DATE_FORMAT)).append(",");

    // Start Time
    sb.append(event.getStartDateTime().format(CSV_TIME_FORMAT)).append(",");

    // End Date
    if (event.getEndDateTime() != null) {
      sb.append(event.getEndDateTime().format(CSV_DATE_FORMAT)).append(",");
      sb.append(event.getEndDateTime().format(CSV_TIME_FORMAT)).append(",");
    } else {
      sb.append(",,");
    }

    // All Day Event
    sb.append(event.isAllDayEvent() ? "True" : "False").append(",");

    // Description
    sb.append(escapeCsv(event.getDescription())).append(",");

    // Location
    sb.append(escapeCsv(event.getLocation())).append(",");

    // Private
    sb.append(event.getStatus() == EventStatus.PRIVATE ? "True" : "False");

    return sb.toString();
  }

  /**
   * Escapes a string for CSV format.
   */
  private String escapeCsv(String value) {
    if (value == null) {
      return "";
    }
    if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
      return "\"" + value.replace("\"", "\"\"") + "\"";
    }
    return value;
  }
}