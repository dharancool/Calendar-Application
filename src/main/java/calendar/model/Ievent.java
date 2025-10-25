package calendar.model;

import java.time.ZonedDateTime;

/**
 * Represents a calendar event interface with subject, time, location, and other details.
 */
public interface Ievent {


  /**
   * Returns the subject of the event.
   *
   * @return returns the event name.
   */
  String getSubject();

  /**
   * Returns the start time and start date of the event.
   *
   * @return returns the event start time.
   */
  ZonedDateTime getStartTime();

  /**
   *To get the end date and end time of the event.
   *
   * @return returns the end date and time.
   */
  ZonedDateTime getEndTime();

  /**
   * Returns the description of the event, if any.
   *
   * @return string containing the event description, or empty string/null if none
   */
  String getDescription();

  /**
   * Returns if the status of the event is online or physical.
   *
   * @return string representing the event location, or null if not set
   */
  String getLocation();

  /**
   * Returns the visibility status of the event.
   *
   * @return the event's status, either PUBLIC or PRIVATE
   */
  EventStatus getStatus();

  /**
   * Returns the ID of the recurring series this event belongs to.
   *
   * @return the series ID as a string, or null if the event is not part of a series
   */
  String getSeriesId();

  /**
   *Checks if two events overlaps with each other.
   *
   * @param other other  event to compare with
   * @return true if the two events have overlapping times, false otherwise
   */
  boolean overlapsWith(Ievent other);
}
