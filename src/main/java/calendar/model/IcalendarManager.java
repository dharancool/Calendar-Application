package calendar.model;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

/**
 * Interface for managing multiple calendars.
 * Supports creating, editing, and switching between calendars.
 */
public interface IcalendarManager {

  /**
   * Creates a new calendar with a unique name and timezone.
   *
   * @param name     the unique name for the calendar
   * @param timezone the timezone for the calendar
   * @throws IllegalArgumentException if name is not unique or timezone is invalid
   */
  void createCalendar(String name, ZoneId timezone);

  /**
   * Gets a calendar by name.
   *
   * @param name the calendar name
   * @return the calendar, or null if not found
   */
  Icalendar getCalendar(String name);

  /**
   * Sets the currently active calendar.
   *
   * @param name the name of the calendar to activate
   * @throws IllegalArgumentException if calendar does not exist
   */
  void setActiveCalendar(String name);

  /**
   * Gets the currently active calendar.
   *
   * @return the active calendar, or null if none is set
   */
  Icalendar getActiveCalendar();

  /**
   * Gets the name of the currently active calendar.
   *
   * @return the active calendar name, or null if none is set
   */
  String getActiveCalendarName();

  /**
   * Gets the timezone of a calendar.
   *
   * @param name the calendar name
   * @return the timezone, or null if calendar not found
   */
  ZoneId getCalendarTimezone(String name);

  /**
   * Edits a calendar property (name or timezone).
   *
   * @param currentName the current name of the calendar
   * @param property    the property to edit ("name" or "timezone")
   * @param newValue    the new value for the property
   * @throws IllegalArgumentException if property is invalid or new value is invalid
   */
  void editCalendarProperty(String currentName, String property, String newValue);

  /**
   * Checks if a calendar exists.
   *
   * @param name the calendar name
   * @return true if exists, false otherwise
   */
  boolean calendarExists(String name);

  /**
   * Gets a list of all available calendar names.
   *
   * @return list of calendar names
   */
  List<String> getAvailableCalendars();

  /**
   * Copies a single event from source calendar to target calendar.
   *
   * @param eventName      the name of the event to copy
   * @param sourceStart    the start date/time of the event in source calendar
   * @param targetCalendar the name of the target calendar
   * @param targetStart    the start date/time in target calendar
   * @throws IllegalArgumentException if calendars don't exist or event not found
   */
  void copyEvent(String eventName, ZonedDateTime sourceStart,
                 String targetCalendar, ZonedDateTime targetStart);

  /**
   * Copies all events on a specific date from source calendar to target calendar.
   *
   * @param sourceDate     the date in source calendar
   * @param targetCalendar the name of the target calendar
   * @param targetDate     the date in target calendar
   * @throws IllegalArgumentException if calendars don't exist
   */
  void copyEventsOnDate(LocalDate sourceDate, String targetCalendar, LocalDate targetDate);

  /**
   * Copies all events within a date range from source calendar to target calendar.
   *
   * @param startDate      the start date of the range (inclusive)
   * @param endDate        the end date of the range (inclusive)
   * @param targetCalendar the name of the target calendar
   * @param targetStartDate the start date in target calendar
   * @throws IllegalArgumentException if calendars don't exist
   */
  void copyEventsBetweenDates(LocalDate startDate, LocalDate endDate,
                              String targetCalendar, LocalDate targetStartDate);
}
