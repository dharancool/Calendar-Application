package model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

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
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    ZonedDateTime end = ZonedDateTime.of(2025, 5, 5, 11, 0, 0, 0, TIMEZONE);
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
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    ZonedDateTime end = ZonedDateTime.of(2025, 5, 5, 11, 0, 0, 0, TIMEZONE);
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

  @Test
  public void testEndDateBeforeStartNoEventsGenerated() {
    EventSeries series = new EventSeries("s2", Set.of(DayOfWeek.MONDAY));
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    LocalDate endDate = LocalDate.of(2025, 5, 1);
    List<Ievent> events = series.generateEvents("M", start, null, -1, endDate);
    assertEquals(0, events.size());
  }


  @Test
  public void testAllDayEventsWhenEndTimeNull() {
    EventSeries series = new EventSeries("s4", Set.of(DayOfWeek.MONDAY));
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    List<Ievent> events = series.generateEvents("All Day", start, null, 1, null);
    assertEquals(1, events.size());
    assertNull(events.get(0).getEndDateTime());
  }


  @Test
  public void testGettersReturnDefensiveCopies() {
    Set<DayOfWeek> days = new HashSet<>();
    days.add(DayOfWeek.MONDAY);
    EventSeries series = new EventSeries("s6", days);

    assertEquals("s6", series.getSeriesId());
    Set<DayOfWeek> fetchedDays = series.getRepeatDays();
    fetchedDays.clear();
    assertEquals(1, series.getRepeatDays().size());
  }

  @Test
  public void testGetSeriesId() {
    Set<DayOfWeek> days = Set.of(DayOfWeek.MONDAY);
    EventSeries series = new EventSeries("series1", days);

    assertEquals("series1", series.getSeriesId());
  }


  @Test
  public void testGetRepeatDaysReturnsDefensiveCopy() {
    Set<DayOfWeek> days = new HashSet<>();
    days.add(DayOfWeek.MONDAY);
    EventSeries series = new EventSeries("series-abc", days);

    Set<DayOfWeek> returnedDays = series.getRepeatDays();
    assertEquals(1, returnedDays.size());
    assertTrue(returnedDays.contains(DayOfWeek.MONDAY));


    returnedDays.add(DayOfWeek.TUESDAY);
    assertEquals(1, series.getRepeatDays().size());
  }


  @Test
  public void testGetEventsReturnsEmptyListInitiallyAndDefensiveCopy() {
    Set<DayOfWeek> days = Set.of(DayOfWeek.MONDAY);
    EventSeries series = new EventSeries("series-xyz", days);

    List<Ievent> events = series.getEvents();
    assertTrue(events.isEmpty());
    events.add(null);
    assertTrue(series.getEvents().isEmpty());
  }


  @Test
  public void testGenerateEventsClearsPreviousEvents() {
    EventSeries series = new EventSeries("s-clear", Set.of(DayOfWeek.MONDAY));
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);


    series.generateEvents("First", start, start.plusHours(1), 2, null);
    assertEquals(2, series.getEvents().size());


    series.generateEvents("Second", start, start.plusHours(1), 1, null);
    List<Ievent> events = series.getEvents();
    assertEquals(1, events.size());
    assertEquals("Second", events.get(0).getSubject());
  }


  @Test
  public void testGenerateEventsStopsAt1000Occurrences() {
    Set<DayOfWeek> days = Set.of(DayOfWeek.MONDAY);
    EventSeries series = new EventSeries("s-limit", days);
    ZonedDateTime start = ZonedDateTime.of(2025, 1, 6, 10, 0, 0, 0, TIMEZONE);

    List<Ievent> events =
        series.generateEvents("LongSeries", start, start.plusHours(1), 2000, null);
    assertEquals(1001, events.size());
  }


  @Test(expected = IllegalArgumentException.class)
  public void testGenerateEventsNoOccurrencesOrEndDateThrows() {
    EventSeries series = new EventSeries("s-error", Set.of(DayOfWeek.MONDAY));
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);


    series.generateEvents("Fail", start, start.plusHours(1), 0, null);
  }


  @Test
  public void testGenerateAllDayEventsInSeries() {
    EventSeries series = new EventSeries("s-allday", Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY));
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 0, 0, 0, 0, TIMEZONE);

    List<Ievent> events = series.generateEvents("AllDay", start, null, 3, null);
    for (Ievent event : events) {
      assertNull(event.getEndDateTime());
    }
  }


  @Test
  public void testSeriesCrossWeek() {
    Set<DayOfWeek> days = Set.of(DayOfWeek.FRIDAY);
    EventSeries series = new EventSeries("s-week", days);
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 2, 10, 0, 0, 0, TIMEZONE);

    List<Ievent> events = series.generateEvents("Weekly", start, start.plusHours(1), 3, null);
    assertEquals(3, events.size());
    assertEquals(DayOfWeek.FRIDAY, events.get(0).getStartDateTime().getDayOfWeek());
    assertEquals(DayOfWeek.FRIDAY, events.get(1).getStartDateTime().getDayOfWeek());
  }


  @Test
  public void testDefensiveCopyMutation() {
    EventSeries series = new EventSeries("s-defensive", Set.of(DayOfWeek.MONDAY));
    List<Ievent> evs = series.getEvents();
    evs.add(null);
    assertTrue(series.getEvents().isEmpty());
    Set<DayOfWeek> rd = series.getRepeatDays();
    rd.add(DayOfWeek.TUESDAY);
    assertEquals(1, series.getRepeatDays().size());
  }


  @Test
  public void testGenerateEventsStopsAtOccurrencesLimit() {
    Set<DayOfWeek> days = Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY);
    EventSeries series = new EventSeries("s-occurrence", days);

    ZonedDateTime start = ZonedDateTime.of(2025, 1, 6, 10, 0, 0, 0, TIMEZONE);
    ZonedDateTime end = start.plusHours(1);

    int occurrences = 5;
    List<Ievent> events = series.generateEvents("LimitedEvent", start, end, occurrences, null);
    assertEquals(occurrences, events.size());

    for (Ievent e : events) {
      assertEquals("s-occurrence", e.getSeriesId());
      assertEquals("LimitedEvent", e.getSubject());
    }
  }





}