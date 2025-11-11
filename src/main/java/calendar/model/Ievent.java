package calendar.model;

import calendar.model.EventProperty;
import java.time.ZonedDateTime;

/**
 * Represents an event in a calendar with properties like name, time, location, and status.
 * Events can be standalone or part of a recurring series.
 */
public interface Ievent {

  /**
   * Gets the name of the event.
   *
   * @return the event name
   */
  String getName();

  /**
   * Gets the start date and time of the event in its timezone.
   *
   * @return the start date-time
   */
  ZonedDateTime getStartTime();

  /**
   * Gets the end date and time of the event in its timezone.
   *
   * @return the end date-time
   */
  ZonedDateTime getEndTime();

  /**
   * Gets the location of the event.
   *
   * @return the location, or null if not set
   */
  String getLocation();

  /**
   * Gets the status of the event.
   *
   * @return the event status
   */
  EventStatus getStatus();

  /**
   * Checks if this event is part of a recurring series.
   *
   * @return true if part of a series, false otherwise
   */
  boolean isRecurring();

  /**
   * Gets the series ID if this event is part of a recurring series.
   *
   * @return the series ID, or null if not part of a series
   */
  String getSeriesId();

  /**
   * Modifies a property of the event.
   *
   * @param property the property to modify
   * @param value    the new value
   * @throws IllegalArgumentException if the property or value is invalid
   */
  void modifyProperty(EventProperty property, String value);

  /**
   * Checks if this event conflicts with another event (overlapping time).
   *
   * @param other the other event
   * @return true if events conflict, false otherwise
   */
  boolean conflictsWith(Ievent other);

  /**
   * Creates a copy of this event with a new start time, preserving the duration.
   *
   * @param newStartTime the new start time
   * @return a new event instance
   */
  Ievent copyToTime(ZonedDateTime newStartTime);
}
