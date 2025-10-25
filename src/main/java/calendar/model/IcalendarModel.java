package calendar.model;



import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

/**
 *Represents a calendar model interface which manages events.
 */
public interface IcalendarModel {

  /**
   * Adds a new event to the calendar.
   *
   * @param event the event to be added
   */
  void addEvent(Ievent event);

  /**
   * Returns a list of events occurring on the specified date.
   *
   * @param date the date to query (time part is ignored)
   * @return a list of events on that date; empty list if none
   */
  List<Ievent> getEventsOn(ZonedDateTime date);

  /**
   * Returns a list of events occurring within the specified date-time range.
   *
   * @param start the start of the range (inclusive)
   * @param end the end of the range
   * @return a list of events within the range; empty list if none
   */
  List<Ievent> getEventsInRange(ZonedDateTime start, ZonedDateTime end);

  /**
   * Check if Status Busy at a specified date and time.
   *
   * @param dateTime date and time as a parameter
   * @return true if busy else false.
   */
  boolean isBusyAt(ZonedDateTime dateTime);

  /**
   * Returns Event based on subject , start date and time and end date and time .
   *
   * @param subject subject of the event.
   * @param start start date and time of the event.
   * @param end end date and time of the event.
   * @return returns the event if exists, else empty if not found.
   */
  Optional<Ievent> findEvent(String subject, ZonedDateTime start, ZonedDateTime end);

}
