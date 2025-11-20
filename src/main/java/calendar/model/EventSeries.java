package calendar.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Represents a series of recurring events.
 * Manages the creation and tracking of events that repeat on specific days.
 * Invariants:
 * - All events in a series share the same series ID
 * - Events in a series repeat on specified weekdays
 * - Each event in a series spans only one day
 */
public class EventSeries {
  private final String seriesId;
  private final Set<DayOfWeek> repeatDays;
  private final List<Ievent> events;

  private static final ZoneId TIMEZONE = ZoneId.of("America/New_York");

  /**
   * Creates a new event series.
   *
   * @param seriesId   unique identifier for this series
   * @param repeatDays the days of the week on which events repeat
   */
  public EventSeries(String seriesId, Set<DayOfWeek> repeatDays) {
    this.seriesId = seriesId;
    this.repeatDays = new HashSet<>(repeatDays);
    this.events = new ArrayList<>();
  }

  /**
   * Generates events for this series.
   *
   * @param subject       the event subject
   * @param startDateTime the start date/time of the first event
   * @param endDateTime   the end date/time of the first event (can be null for all-day)
   * @param occurrences   number of occurrences (use -1 for date-based end)
   * @param endDate       the end date for the series (can be null if using occurrences)
   * @return list of generated events
   */
  public List<Ievent> generateEvents(String subject, ZonedDateTime startDateTime,
                                     ZonedDateTime endDateTime, int occurrences,
                                     LocalDate endDate) {
    if (endDateTime != null && !startDateTime.toLocalDate().equals(endDateTime.toLocalDate())) {
      throw new IllegalArgumentException("Event in a series must start and end on the same day.");
    }

    if (occurrences <= 0 && endDate == null) {
      throw new IllegalArgumentException("Either occurrences or endDate must be provided.");
    }

    events.clear();
    LocalTime startTime = startDateTime.toLocalTime();
    LocalTime endTime = endDateTime != null ? endDateTime.toLocalTime() : null;
    LocalDate currentDate = startDateTime.toLocalDate();
    int count = 0;
    while (true) {
      if (repeatDays.contains(currentDate.getDayOfWeek())) {
        if (occurrences > 0 && count >= occurrences) {
          break;
        }
        if (endDate != null && currentDate.isAfter(endDate)) {
          break;
        }
        ZonedDateTime eventStart = ZonedDateTime.of(currentDate, startTime, TIMEZONE);
        ZonedDateTime eventEnd = endTime != null
            ? ZonedDateTime.of(currentDate, endTime, TIMEZONE)
            : null;
        Event event = new Event(subject, eventStart);
        event.setEndDateTime(eventEnd);
        event.setSeriesId(seriesId);
        events.add(event);
        count++;
      }
      currentDate = currentDate.plusDays(1);
      if (count > 1000) {
        break;
      }
    }
    return new ArrayList<>(events);
  }


  public String getSeriesId() {
    return seriesId;
  }


  public Set<DayOfWeek> getRepeatDays() {
    return new HashSet<>(repeatDays);
  }


  public List<Ievent> getEvents() {
    return new ArrayList<>(events);
  }
}
