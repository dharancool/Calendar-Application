//package model;
//
//import calendar.model.EventSeries;
//import calendar.model.Ievent;
//import org.junit.jupiter.api.Test;
//import java.time.DayOfWeek;
//import java.time.LocalDate;
//import java.time.ZonedDateTime;
//import java.util.HashSet;
//import java.util.List;
//import java.util.Set;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//class EventSeriesTest {
//
//  @Test
//  void testGenerateSeriesWithOccurrences() {
//    Set<DayOfWeek> days = new HashSet<>();
//    days.add(DayOfWeek.MONDAY);
//    days.add(DayOfWeek.WEDNESDAY);
//
//    EventSeries series = new EventSeries("series-1", days);
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0);
//    ZonedDateTime end = ZonedDateTime.of(2025, 5, 5, 11, 0);
//
//    List<Ievent> events = series.generateEvents("Meeting", start, end, 6, null);
//
//    assertEquals(6, events.size());
//
//    // Verify all events have the series ID
//    for (Ievent event : events) {
//      assertEquals("series-1", event.getSeriesId());
//      assertEquals("Meeting", event.getSubject());
//    }
//  }
//
//  @Test
//  void testGenerateSeriesUntilDate() {
//    Set<DayOfWeek> days = new HashSet<>();
//    days.add(DayOfWeek.MONDAY);
//    days.add(DayOfWeek.WEDNESDAY);
//
//    EventSeries series = new EventSeries("series-2", days);
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0);
//    ZonedDateTime end = ZonedDateTime.of(2025, 5, 5, 11, 0);
//    LocalDate endDate = LocalDate.of(2025, 5, 21);
//
//    List<Ievent> events = series.generateEvents("Meeting", start, end, -1, endDate);
//
//    assertEquals(6, events.size());
//  }
//
//  @Test
//  void testSeriesEventsOnCorrectDays() {
//    Set<DayOfWeek> days = new HashSet<>();
//    days.add(DayOfWeek.MONDAY);
//    days.add(DayOfWeek.WEDNESDAY);
//
//    EventSeries series = new EventSeries("series-3", days);
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0); // Monday
//    ZonedDateTime end = ZonedDateTime.of(2025, 5, 5, 11, 0);
//
//    List<Ievent> events = series.generateEvents("Meeting", start, end, 4, null);
//
//    // Should be: May 5 (Mon), May 7 (Wed), May 12 (Mon), May 14 (Wed)
//    assertEquals(DayOfWeek.MONDAY, events.get(0).getStartDateTime().getDayOfWeek());
//    assertEquals(DayOfWeek.WEDNESDAY, events.get(1).getStartDateTime().getDayOfWeek());
//    assertEquals(DayOfWeek.MONDAY, events.get(2).getStartDateTime().getDayOfWeek());
//    assertEquals(DayOfWeek.WEDNESDAY, events.get(3).getStartDateTime().getDayOfWeek());
//  }
//}