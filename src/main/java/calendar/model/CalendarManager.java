package calendar.model;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Manages multiple calendars with different timezones.
 * Implements the Facade pattern to provide a unified interface for calendar operations.
 * Design rationale:
 * - Uses HashMap for O(1) calendar lookup by name
 * - Each calendar is independent with its own timezone
 * - Timezone conversions handled automatically when copying events
 * - Active calendar pattern allows commands to work on a specific calendar context
 */
public class CalendarManager implements IcalendarManager {
  private final Map<String, Icalendar> calendars;
  private final Map<String, ZoneId> calendarTimezones;
  private String activeCalendarName;

  /**
   * Creates a new calendar manager.
   */
  public CalendarManager() {
    this.calendars = new HashMap<>();
    this.calendarTimezones = new HashMap<>();
    this.activeCalendarName = null;
  }

  @Override
  public void createCalendar(String name, ZoneId timezone) {
    if (name == null || name.trim().isEmpty()) {
      throw new IllegalArgumentException("Calendar name cannot be null or empty");
    }
    if (timezone == null) {
      throw new IllegalArgumentException("Timezone cannot be null");
    }
    if (calendars.containsKey(name)) {
      throw new IllegalArgumentException("Calendar with name '" + name + "' already exists");
    }

    Icalendar calendar = new Calendar(name, timezone.getId());
    calendars.put(name, calendar);
    calendarTimezones.put(name, timezone);
  }

  @Override
  public Icalendar getCalendar(String name) {
    return calendars.get(name);
  }

  @Override
  public void setActiveCalendar(String name) {
    if (!calendars.containsKey(name)) {
      throw new IllegalArgumentException("Calendar '" + name + "' does not exist");
    }
    this.activeCalendarName = name;
  }

  @Override
  public Icalendar getActiveCalendar() {
    if (activeCalendarName == null) {
      return null;
    }
    return calendars.get(activeCalendarName);
  }

  @Override
  public String getActiveCalendarName() {
    return activeCalendarName;
  }

  @Override
  public ZoneId getCalendarTimezone(String name) {
    return calendarTimezones.get(name);
  }

  @Override
  public void editCalendarProperty(String currentName, String property, String newValue) {
    if (!calendars.containsKey(currentName)) {
      throw new IllegalArgumentException("Calendar '" + currentName + "' does not exist");
    }

    switch (property.toLowerCase()) {
      case "name":
        if (newValue == null || newValue.trim().isEmpty()) {
          throw new IllegalArgumentException("New name cannot be null or empty");
        }
        if (calendars.containsKey(newValue)) {
          throw new IllegalArgumentException("Calendar with name '" + newValue
              + "' already exists");
        }
        // Rename calendar
        Icalendar calendar = calendars.remove(currentName);
        ZoneId timezone = calendarTimezones.remove(currentName);
        calendars.put(newValue, calendar);
        calendarTimezones.put(newValue, timezone);
        if (currentName.equals(activeCalendarName)) {
          activeCalendarName = newValue;
        }
        break;

      case "timezone":
        try {
          ZoneId newTimezone = ZoneId.of(newValue);
          calendarTimezones.put(currentName, newTimezone);
        } catch (Exception e) {
          throw new IllegalArgumentException("Invalid timezone: " + newValue);
        }
        break;

      default:
        throw new IllegalArgumentException("Invalid property: " + property
            + ". Must be 'name' or 'timezone'");
    }
  }

  @Override
  public boolean calendarExists(String name) {
    return calendars.containsKey(name);
  }

  @Override
  public void copyEvent(String eventName, ZonedDateTime sourceStart,
                        String targetCalendar, ZonedDateTime targetStart) {
    if (activeCalendarName == null) {
      throw new IllegalArgumentException("No active calendar set");
    }
    if (!calendars.containsKey(targetCalendar)) {
      throw new IllegalArgumentException("Target calendar '" + targetCalendar
          + "' does not exist");
    }

    Icalendar source = getActiveCalendar();
    Icalendar target = calendars.get(targetCalendar);
    ZoneId targetTimezone = calendarTimezones.get(targetCalendar);

    // Find the event in source calendar
    List<Ievent> matches = source.findEvents(eventName, sourceStart, null);
    if (matches.isEmpty()) {
      throw new IllegalArgumentException("Event not found: " + eventName
          + " at " + sourceStart);
    }

    Ievent sourceEvent = matches.get(0);

    // Create a copy with new start time in target timezone
    Event copiedEvent = createCopiedEvent(sourceEvent, targetStart, targetTimezone);

    try {
      target.addEvent(copiedEvent);
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("Failed to copy event: " + e.getMessage());
    }
  }

  @Override
  public void copyEventsOnDate(LocalDate sourceDate, String targetCalendar,
                               LocalDate targetDate) {
    if (activeCalendarName == null) {
      throw new IllegalArgumentException("No active calendar set");
    }
    if (!calendars.containsKey(targetCalendar)) {
      throw new IllegalArgumentException("Target calendar '" + targetCalendar
          + "' does not exist");
    }

    Icalendar source = getActiveCalendar();
    Icalendar target = calendars.get(targetCalendar);
    ZoneId sourceTimezone = calendarTimezones.get(activeCalendarName);
    ZoneId targetTimezone = calendarTimezones.get(targetCalendar);

    List<Ievent> eventsOnDate = source.getEventsOnDate(sourceDate);

    for (Ievent event : eventsOnDate) {
      // Calculate time offset for the date shift
      long daysDiff = ChronoUnit.DAYS.between(sourceDate, targetDate);
      ZonedDateTime newStart = event.getStartDateTime()
          .plusDays(daysDiff)
          .withZoneSameInstant(targetTimezone);

      Event copiedEvent = createCopiedEvent(event, newStart, targetTimezone);

      try {
        target.addEvent(copiedEvent);
      } catch (IllegalArgumentException e) {
        // Skip events that conflict
        System.err.println("Skipping event due to conflict: " + event.getSubject());
      }
    }
  }

  @Override
  public void copyEventsBetweenDates(LocalDate startDate, LocalDate endDate,
                                     String targetCalendar, LocalDate targetStartDate) {
    if (activeCalendarName == null) {
      throw new IllegalArgumentException("No active calendar set");
    }
    if (!calendars.containsKey(targetCalendar)) {
      throw new IllegalArgumentException("Target calendar '" + targetCalendar
          + "' does not exist");
    }

    Icalendar source = getActiveCalendar();
    Icalendar target = calendars.get(targetCalendar);
    ZoneId sourceTimezone = calendarTimezones.get(activeCalendarName);
    ZoneId targetTimezone = calendarTimezones.get(targetCalendar);

    // Get all events in the range
    ZonedDateTime rangeStart = startDate.atStartOfDay(sourceTimezone);
    ZonedDateTime rangeEnd = endDate.plusDays(1).atStartOfDay(sourceTimezone);
    List<Ievent> eventsInRange = source.getEventsInRange(rangeStart, rangeEnd);

    long daysDiff = ChronoUnit.DAYS.between(startDate, targetStartDate);

    for (Ievent event : eventsInRange) {
      ZonedDateTime newStart = event.getStartDateTime()
          .plusDays(daysDiff)
          .withZoneSameInstant(targetTimezone);

      Event copiedEvent = createCopiedEvent(event, newStart, targetTimezone);

      try {
        target.addEvent(copiedEvent);
      } catch (IllegalArgumentException e) {
        // Skip events that conflict
        System.err.println("Skipping event due to conflict: " + event.getSubject());
      }
    }
  }

  /**
   * Helper method to create a copied event with new start time.
   */
  private Event createCopiedEvent(Ievent original, ZonedDateTime newStart,
                                  ZoneId targetTimezone) {
    Event copied = new Event(original.getSubject(), newStart);

    if (original.getEndDateTime() != null) {
      long duration = ChronoUnit.MINUTES.between(
          original.getStartDateTime(), original.getEndDateTime());
      ZonedDateTime newEnd = newStart.plusMinutes(duration);
      copied.setEndDateTime(newEnd);
    }

    copied.setDescription(original.getDescription());
    copied.setLocation(original.getLocation());
    copied.setStatus(original.getStatus());
    copied.setSeriesId(original.getSeriesId());

    return copied;
  }
}
