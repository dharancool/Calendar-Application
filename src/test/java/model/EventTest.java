//package model;
//
//import calendar.model.EventStatus;
//import org.junit.jupiter.api.Test;
//import java.time.ZonedDateTime;
//import static org.junit.jupiter.api.Assertions.*;
//
//class EventTest {
//
//  @Test
//  void testCreateEvent() {
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0);
//    Event event = new Event("Meeting", start);
//
//    assertEquals("Meeting", event.getSubject());
//    assertEquals(start, event.getStartDateTime());
//    assertNull(event.getEndDateTime());
//    assertEquals(EventStatus.PUBLIC, event.getStatus());
//  }
//
//  @Test
//  void testCreateEventWithNullSubject() {
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0);
//    assertThrows(IllegalArgumentException.class, () -> new Event(null, start));
//  }
//
//  @Test
//  void testCreateEventWithNullStartTime() {
//    assertThrows(IllegalArgumentException.class, () -> new Event("Meeting", null));
//  }
//
//  @Test
//  void testSetEndDateTime() {
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0);
//    ZonedDateTime end = ZonedDateTime.of(2025, 5, 5, 11, 0);
//    Event event = new Event("Meeting", start);
//    event.setEndDateTime(end);
//
//    assertEquals(end, event.getEndDateTime());
//  }
//
//  @Test
//  void testSetEndDateTimeBeforeStart() {
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0);
//    ZonedDateTime end = ZonedDateTime.of(2025, 5, 5, 9, 0);
//    Event event = new Event("Meeting", start);
//
//    assertThrows(IllegalArgumentException.class, () -> event.setEndDateTime(end));
//  }
//
//  @Test
//  void testCreateAllDayEvent() {
//    ZonedDateTime date = ZonedDateTime.of(2025, 5, 5, 0, 0);
//    Event event = Event.createAllDayEvent("All Day", date);
//
//    assertTrue(event.isAllDayEvent());
//    assertEquals(8, event.getStartDateTime().getHour());
//    assertEquals(17, event.getEndDateTime().getHour());
//  }
//
//  @Test
//  void testEventEquality() {
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0);
//    ZonedDateTime end = ZonedDateTime.of(2025, 5, 5, 11, 0);
//
//    Event event1 = new Event("Meeting", start);
//    event1.setEndDateTime(end);
//
//    Event event2 = new Event("Meeting", start);
//    event2.setEndDateTime(end);
//
//    assertEquals(event1, event2);
//  }
//
//  @Test
//  void testSetLocation() {
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0);
//    Event event = new Event("Meeting", start);
//    event.setLocation("Conference Room A");
//
//    assertEquals("Conference Room A", event.getLocation());
//  }
//
//  @Test
//  void testSetDescription() {
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0);
//    Event event = new Event("Meeting", start);
//    event.setDescription("Quarterly review meeting");
//
//    assertEquals("Quarterly review meeting", event.getDescription());
//  }
//
//  @Test
//  void testSetStatus() {
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0);
//    Event event = new Event("Meeting", start);
//    event.setStatus(EventStatus.PRIVATE);
//
//    assertEquals(EventStatus.PRIVATE, event.getStatus());
//  }
//}