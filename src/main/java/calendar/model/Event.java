package calendar.model;

import java.time.ZonedDateTime;
import java.util.Objects;

/**
 * Implementation of a calendar event.
 * Invariants:
 * - subject cannot be null or empty
 * - startDateTime cannot be null
 * - if endDateTime is set, it must be after startDateTime
 * - for all-day events, start time is 8:00 and end time is 17:00
 */
public class Event implements Ievent {
  private String subject;
  private ZonedDateTime startDateTime;
  private ZonedDateTime endDateTime;
  private String description;
  private String location;
  private EventStatus status;
  private String seriesId;

  /**
   * Creates a new event with required fields.
   *
   * @param subject       the event subject (cannot be null or empty)
   * @param startDateTime the start date/time (cannot be null)
   * @throws IllegalArgumentException if subject is null/empty or startDateTime is null
   */
  public Event(String subject, ZonedDateTime startDateTime) {
    if (subject == null || subject.trim().isEmpty()) {
      throw new IllegalArgumentException("Subject cannot be null or empty");
    }
    if (startDateTime == null) {
      throw new IllegalArgumentException("Start date/time cannot be null");
    }

    this.subject = subject;
    this.startDateTime = startDateTime;
    this.status = EventStatus.PUBLIC;
  }

  /**
   * Creates a new all-day event.
   *
   * @param subject the event subject
   * @param date    the date of the event
   * @return a new all-day event (8am to 5pm)
   */
  public static Event createAllDayEvent(String subject, ZonedDateTime date) {
    ZonedDateTime start = date.withHour(8).withMinute(0).withSecond(0).withNano(0);
    ZonedDateTime end = date.withHour(17).withMinute(0).withSecond(0).withNano(0);
    Event event = new Event(subject, start);
    event.setEndDateTime(end);
    return event;
  }

  @Override
  public String getSubject() {
    return subject;
  }

  @Override
  public void setSubject(String subject) {
    if (subject == null || subject.trim().isEmpty()) {
      throw new IllegalArgumentException("Subject cannot be null or empty");
    }
    this.subject = subject;
  }

  @Override
  public ZonedDateTime getStartDateTime() {
    return startDateTime;
  }

  @Override
  public void setStartDateTime(ZonedDateTime startDateTime) {
    if (startDateTime == null) {
      throw new IllegalArgumentException("Start date/time cannot be null");
    }
    if (endDateTime != null && startDateTime.isAfter(endDateTime)) {
      throw new IllegalArgumentException("Start date/time must be before end date/time");
    }
    this.startDateTime = startDateTime;
  }

  @Override
  public ZonedDateTime getEndDateTime() {
    return endDateTime;
  }

  @Override
  public void setEndDateTime(ZonedDateTime endDateTime) {
    if (endDateTime != null && endDateTime.isBefore(startDateTime)) {
      throw new IllegalArgumentException("End date/time must be after start date/time");
    }
    this.endDateTime = endDateTime;
  }

  @Override
  public String getDescription() {
    return description;
  }

  @Override
  public void setDescription(String description) {
    this.description = description;
  }

  @Override
  public String getLocation() {
    return location;
  }

  @Override
  public void setLocation(String location) {
    this.location = location;
  }

  @Override
  public EventStatus getStatus() {
    return status;
  }

  @Override
  public void setStatus(EventStatus status) {
    this.status = status != null ? status : EventStatus.PUBLIC;
  }

  @Override
  public boolean isAllDayEvent() {
    if (endDateTime == null) {
      return false;
    }
    return startDateTime.getHour() == 8 && startDateTime.getMinute() == 0
        && endDateTime.getHour() == 17 && endDateTime.getMinute() == 0
        && startDateTime.toLocalDate().equals(endDateTime.toLocalDate());
  }

  @Override
  public String getSeriesId() {
    return seriesId;
  }

  @Override
  public void setSeriesId(String seriesId) {
    this.seriesId = seriesId;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof Event)) {
      return false;
    }

    Event event = (Event) o;
    return Objects.equals(subject, event.subject)
        && Objects.equals(startDateTime, event.startDateTime)
        && Objects.equals(endDateTime, event.endDateTime);
  }

  @Override
  public int hashCode() {
    return Objects.hash(subject, startDateTime, endDateTime);
  }

  @Override
  public String toString() {
    return String.format("Event{subject='%s', start=%s, end=%s, location='%s'}",
        subject, startDateTime, endDateTime, location);
  }



}
