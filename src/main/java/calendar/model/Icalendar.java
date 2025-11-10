package calendar.model;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

/**
 * Interface for a calendar that manages events.
 * Supports creating, editing, querying, and exporting events.
 */
public interface Icalendar {

  /**
   * Adds a single event to the calendar.
   *
   * @param event the event to add
   * @throws IllegalArgumentException if event conflicts with existing event
   */
  void addEvent(Ievent event);

  /**
   * Adds multiple events to the calendar (e.g., from a series).
   *
   * @param events the events to add
   * @throws IllegalArgumentException if any event conflicts
   */
  void addEvents(List<Ievent> events);

  /**
   * Finds events matching the given criteria.
   *
   * @param subject       the event subject (can be null to match any)
   * @param startDateTime the start date/time (can be null to match any)
   * @param endDateTime   the end date/time (can be null to match any)
   * @return list of matching events
   */
  List<Ievent> findEvents(String subject, ZonedDateTime startDateTime,
                          ZonedDateTime endDateTime);

  /**
   * Gets all events on a specific date.
   *
   * @param date the date to query
   * @return list of events on that date
   */
  List<Ievent> getEventsOnDate(LocalDate date);

  /**
   * Gets all events in a date/time range.
   *
   * @param start the start of the range
   * @param end   the end of the range
   * @return list of events in the range
   */
  List<Ievent> getEventsInRange(ZonedDateTime start, ZonedDateTime end);

  /**
   * Checks if the user is busy at a specific date/time.
   *
   * @param dateTime the date/time to check
   * @return true if busy, false if available
   */
  boolean isBusy(ZonedDateTime dateTime);

  /**
   * Removes an event from the calendar.
   *
   * @param event the event to remove
   */
  void removeEvent(Ievent event);

  /**
   * Removes multiple events from the calendar.
   *
   * @param events the events to remove
   */
  void removeEvents(List<Ievent> events);

  /**
   * Gets all events in the calendar.
   *
   * @return list of all events
   */
  List<Ievent> getAllEvents();

  /**
   * Exports the calendar to a CSV file compatible with Google Calendar.
   *
   * @param filePath the path where the CSV file should be saved
   * @return the absolute path of the created file
   * @throws Exception if export fails
   */
  String exportToCsv(String filePath) throws Exception;

  /**
   * Exports the calendar to a file in the specified format.
   *
   * @param filePath the path where the file should be saved
   * @param format   the export format (CSV or ICAL)
   * @param timezone the timezone of the calendar
   * @return the absolute path of the created file
   * @throws Exception if export fails
   */
  String export(String filePath, ExportFormat format, ZoneId timezone) throws Exception;
}
