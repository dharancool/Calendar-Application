package calendar.model;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of Icalendar that manages events with timezone support.
 * Invariant: All events are stored in the calendar's timezone.
 * Invariant: No two non-cancelled events can have overlapping times.
 */
public class Calendar implements Icalendar {
  private String name;
  private ZoneId timezone;
  private final List<Ievent> events;

  /**
   * Creates a new calendar with a name and timezone.
   *
   * @param name the calendar name
   * @param timezone the timezone
   * @throws IllegalArgumentException if parameters are invalid
   */
  public Calendar(String name, ZoneId timezone) {
    if (name == null || name.trim().isEmpty()) {
      throw new IllegalArgumentException("Calendar name cannot be null or empty");
    }
    if (timezone == null) {
      throw new IllegalArgumentException("Timezone cannot be null");
    }

    this.name = name.trim();
    this.timezone = timezone;
    this.events = new ArrayList<>();
  }

  @Override
  public String getName() {
    return name;
  }

  @Override
  public ZoneId getTimezone() {
    return timezone;
  }

  @Override
  public void modifyProperty(CalendarProperty property, String value) {
    if (property == null || value == null) {
      throw new IllegalArgumentException("Property and value cannot be null");
    }

    switch (property) {
      case NAME:
        if (value.trim().isEmpty()) {
          throw new IllegalArgumentException("Calendar name cannot be empty");
        }
        this.name = value.trim();
        break;

      case TIMEZONE:
        try {
          ZoneId newZone = ZoneId.of(value);
          this.timezone = newZone;
        } catch (Exception e) {
          throw new IllegalArgumentException("Invalid timezone: " + value);
        }
        break;

      default:
        throw new IllegalArgumentException("Unknown property: " + property);
    }
  }

  @Override
  public void addEvent(Ievent event) {
    if (event == null) {
      throw new IllegalArgumentException("Event cannot be null");
    }

    if (hasConflict(event)) {
      throw new IllegalArgumentException("Event conflicts with existing event");
    }

    events.add(event);
  }

  @Override
  public boolean removeEvent(String name, ZonedDateTime startTime) {
    if (name == null || startTime == null) {
      return false;
    }

    return events.removeIf(e ->
        e.getName().equals(name) && e.getStartTime().equals(startTime));
  }

  @Override
  public Ievent findEvent(String name, ZonedDateTime startTime) {
    if (name == null || startTime == null) {
      return null;
    }

    return events.stream()
        .filter(e -> e.getName().equals(name) && e.getStartTime().equals(startTime))
        .findFirst()
        .orElse(null);
  }

  @Override
  public List<Ievent> getAllEvents() {
    return new ArrayList<>(events);
  }

  @Override
  public List<Ievent> getEventsOnDate(LocalDate date) {
    if (date == null) {
      return new ArrayList<>();
    }

    return events.stream()
        .filter(e -> e.getStartTime().toLocalDate().equals(date))
        .collect(Collectors.toList());
  }

  @Override
  public List<Ievent> getEventsInRange(LocalDate startDate, LocalDate endDate) {
    if (startDate == null || endDate == null) {
      return new ArrayList<>();
    }

    if (startDate.isAfter(endDate)) {
      throw new IllegalArgumentException("Start date must be before or equal to end date");
    }

    return events.stream()
        .filter(e -> {
          LocalDate eventStart = e.getStartTime().toLocalDate();
          LocalDate eventEnd = e.getEndTime().toLocalDate();
          return !eventEnd.isBefore(startDate) && !eventStart.isAfter(endDate);
        })
        .collect(Collectors.toList());
  }

  @Override
  public boolean hasConflict(Ievent event) {
    if (event == null) {
      return false;
    }

    return events.stream().anyMatch(e -> e.conflictsWith(event));
  }

  @Override
  public String toString() {
    return String.format("Calendar{name='%s', timezone=%s, events=%d}",
        name, timezone, events.size());
  }
}
