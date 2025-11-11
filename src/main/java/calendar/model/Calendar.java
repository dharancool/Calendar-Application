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
              ? e.getEndDateTime() : eventStart.plusHours(9);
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
    return export(filePath, ExportFormat.CSV, ZoneId.of("America/New_York"));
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

    return exporter.export(events, filePath, timezone);
  }
}
