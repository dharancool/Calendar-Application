//package model;
//
//import calendar.model.Calendar;
//import calendar.model.Event;
//import calendar.model.Icalendar;
//import calendar.model.Ievent;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import java.time.LocalDate;
//import java.time.ZonedDateTime;
//import java.util.List;
//import static org.junit.jupiter.api.Assertions.*;
//
//class CalendarTest {
//  private Icalendar calendar;
//
//  @BeforeEach
//  void setUp() {
//    calendar = new Calendar();
//  }
//
//  @Test
//  void testAddEvent() {
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0);
//    Event event = new Event("Meeting", start);
//
//    calendar.addEvent(event);
//
//    List<Ievent> events = calendar.getAllEvents();
//    assertEquals(1, events.size());
//    assertEquals("Meeting", events.get(0).getSubject());
//  }
//
//  @Test
//  void testAddDuplicateEvent() {
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0);
//    ZonedDateTime end = ZonedDateTime.of(2025, 5, 5, 11, 0);
//
//    Event event1 = new Event("Meeting", start);
//    event1.setEndDateTime(end);
//
//    Event event2 = new Event("Meeting", start);
//    event2.setEndDateTime(end);
//
//    calendar.addEvent(event1);
//
//    assertThrows(IllegalArgumentException.class, () -> calendar.addEvent(event2));
//  }
//
//  @Test
//  void testFindEvents() {
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0);
//    Event event = new Event("Meeting", start);
//    calendar.addEvent(event);
//
//    List<Ievent> found = calendar.findEvents("Meeting", start, null);
//
//    assertEquals(1, found.size());
//    assertEquals("Meeting", found.get(0).getSubject());
//  }
//
//  @Test
//  void testGetEventsOnDate() {
//    ZonedDateTime start1 = ZonedDateTime.of(2025, 5, 5, 10, 0);
//    ZonedDateTime start2 = ZonedDateTime.of(2025, 5, 6, 10, 0);
//
//    Event event1 = new Event("Meeting 1", start1);
//    Event event2 = new Event("Meeting 2", start2);
//
//    calendar.addEvent(event1);
//    calendar.addEvent(event2);
//
//    List<Ievent> events = calendar.getEventsOnDate(LocalDate.of(2025, 5, 5));
//
//    assertEquals(1, events.size());
//    assertEquals("Meeting 1", events.get(0).getSubject());
//  }
//
//  @Test
//  void testGetEventsInRange() {
//    ZonedDateTime start1 = ZonedDateTime.of(2025, 5, 5, 10, 0);
//    ZonedDateTime end1 = ZonedDateTime.of(2025, 5, 5, 11, 0);
//
//    ZonedDateTime start2 = ZonedDateTime.of(2025, 5, 10, 10, 0);
//    ZonedDateTime end2 = ZonedDateTime.of(2025, 5, 10, 11, 0);
//
//    Event event1 = new Event("Meeting 1", start1);
//    event1.setEndDateTime(end1);
//    Event event2 = new Event("Meeting 2", start2);
//    event2.setEndDateTime(end2);
//
//    calendar.addEvent(event1);
//    calendar.addEvent(event2);
//
//    ZonedDateTime rangeStart = ZonedDateTime.of(2025, 5, 1, 0, 0);
//    ZonedDateTime rangeEnd = ZonedDateTime.of(2025, 5, 7, 23, 59);
//
//    List<Ievent> events = calendar.getEventsInRange(rangeStart, rangeEnd);
//
//    assertEquals(1, events.size());
//    assertEquals("Meeting 1", events.get(0).getSubject());
//  }
//
//  @Test
//  void testIsBusy() {
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0);
//    ZonedDateTime end = ZonedDateTime.of(2025, 5, 5, 11, 0);
//
//    Event event = new Event("Meeting", start);
//    event.setEndDateTime(end);
//    calendar.addEvent(event);
//
//    assertTrue(calendar.isBusy(ZonedDateTime.of(2025, 5, 5, 10, 30)));
//    assertFalse(calendar.isBusy(ZonedDateTime.of(2025, 5, 5, 11, 30)));
//  }
//
//  @Test
//  void testRemoveEvent() {
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0);
//    Event event = new Event("Meeting", start);
//
//    calendar.addEvent(event);
//    assertEquals(1, calendar.getAllEvents().size());
//
//    calendar.removeEvent(event);
//    assertEquals(0, calendar.getAllEvents().size());
//  }
//}