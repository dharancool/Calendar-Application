package calendar.model;

import java.time.ZonedDateTime;

/**
 * Interface representing a calendar event.
 * An event has a subject, start date/time, and optionally an end date/time,
 * description, location, and status.
 */
public interface Ievent {

  /**
   * Gets the subject of the event.
   *
   * @return the event subject
   */
  String getSubject();

  /**
   * Sets the subject of the event.
   *
   * @param subject the new subject
   */
  void setSubject(String subject);

  /**
   * Gets the start date and time of the event.
   *
   * @return the start date/time
   */
  ZonedDateTime getStartDateTime();

  /**
   * Sets the start date and time of the event.
   *
   * @param startDateTime the new start date/time
   */
  void setStartDateTime(ZonedDateTime startDateTime);

  /**
   * Gets the end date and time of the event.
   *
   * @return the end date/time, or null if not set
   */
  ZonedDateTime getEndDateTime();

  /**
   * Sets the end date and time of the event.
   *
   * @param endDateTime the new end date/time
   */
  void setEndDateTime(ZonedDateTime endDateTime);

  /**
   * Gets the description of the event.
   *
   * @return the description, or null if not set
   */
  String getDescription();

  /**
   * Sets the description of the event.
   *
   * @param description the new description
   */
  void setDescription(String description);

  /**
   * Gets the location of the event.
   *
   * @return the location, or null if not set
   */
  String getLocation();

  /**
   * Sets the location of the event.
   *
   * @param location the new location
   */
  void setLocation(String location);

  /**
   * Gets the status of the event.
   *
   * @return the event status
   */
  EventStatus getStatus();

  /**
   * Sets the status of the event.
   *
   * @param status the new status
   */
  void setStatus(EventStatus status);

  /**
   * Checks if this is an all-day event (8am to 5pm).
   *
   * @return true if all-day event, false otherwise
   */
  boolean isAllDayEvent();

  /**
   * Gets the series ID if this event is part of a series.
   *
   * @return the series ID, or null if not part of a series
   */
  String getSeriesId();

  /**
   * Sets the series ID for this event.
   *
   * @param seriesId the series ID
   */
  void setSeriesId(String seriesId);

}
