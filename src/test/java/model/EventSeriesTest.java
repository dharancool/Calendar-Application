package model;

import static org.junit.Assert.assertEquals;

import calendar.model.EventSeries;
import calendar.model.Ievent;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.Test;

/**
 * Class for conducting tests on EventSeries.
 */
public class EventSeriesTest {

  private static final ZoneId TIMEZONE = ZoneId.of("America/New_York");

  @Test
  public void testGenerateSeriesWithOccurrences() {
    Set<DayOfWeek> days = new HashSet<>();
    days.add(DayOfWeek.MONDAY);
    days.add(DayOfWeek.WEDNESDAY);
    EventSeries series = new EventSeries("series-1", days);
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0,
        TIMEZONE);
    ZonedDateTime end = ZonedDateTime.of(2025, 5, 5, 11, 0, 0, 0,
        TIMEZONE);
    List<Ievent> events = series.generateEvents("Meeting", start, end, 6, null);
    assertEquals(6, events.size());
    for (Ievent event : events) {
      assertEquals("series-1", event.getSeriesId());
      assertEquals("Meeting", event.getSubject());
    }
  }

  @Test
  public void testGenerateSeriesUntilDate() {
    Set<DayOfWeek> days = new HashSet<>();
    days.add(DayOfWeek.MONDAY);
    days.add(DayOfWeek.WEDNESDAY);
    EventSeries series = new EventSeries("series-2", days);
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0,
        TIMEZONE);
    ZonedDateTime end = ZonedDateTime.of(2025, 5, 5, 11, 0, 0, 0,
        TIMEZONE);
    LocalDate endDate = LocalDate.of(2025, 5, 21);
    List<Ievent> events = series.generateEvents("Meeting", start, end, -1, endDate);
    assertEquals(6, events.size());
  }

  @Test
  public void testSeriesEventsOnCorrectDays() {
    Set<DayOfWeek> days = new HashSet<>();
    days.add(DayOfWeek.MONDAY);
    days.add(DayOfWeek.WEDNESDAY);
    EventSeries series = new EventSeries("series-3", days);

    ZoneId timezone = ZoneId.of("America/New_York");
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, timezone);
    ZonedDateTime end = ZonedDateTime.of(2025, 5, 5, 11, 0, 0, 0, timezone);

    List<Ievent> events = series.generateEvents("Meeting", start, end, 4, null);
    assertEquals(4, events.size());
    assertEquals(DayOfWeek.MONDAY, events.get(0).getStartDateTime().getDayOfWeek());
    assertEquals(DayOfWeek.WEDNESDAY, events.get(1).getStartDateTime().getDayOfWeek());
    assertEquals(DayOfWeek.MONDAY, events.get(2).getStartDateTime().getDayOfWeek());
    assertEquals(DayOfWeek.WEDNESDAY, events.get(3).getStartDateTime().getDayOfWeek());
  }
}