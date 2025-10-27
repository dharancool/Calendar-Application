package model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import calendar.model.Event;
import calendar.model.EventStatus;
import calendar.model.Ievent;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import org.junit.Test;

/**
 * Class for testing Event class.
 */
public class EventTest {
  private static final ZoneId TIMEZONE = ZoneId.of("America/New_York");

  @Test
  public void testCreateEvent() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0,
        TIMEZONE);
    Event event = new Event("Meeting", start);
    assertEquals("Meeting", event.getSubject());
    assertEquals(start, event.getStartDateTime());
    assertNull(event.getEndDateTime());
    assertEquals(EventStatus.PUBLIC, event.getStatus());
  }

  @Test
  public void testCreateEventWithNullSubject() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0,
        TIMEZONE);
    assertThrows(IllegalArgumentException.class, () -> new Event(null, start));
  }

  @Test
  public void testCreateEventWithNullStartTime() {
    assertThrows(IllegalArgumentException.class, () -> new Event("Meeting", null));
  }

  @Test
  public void testSetEndDateTime() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0,
        TIMEZONE);
    ZonedDateTime end = ZonedDateTime.of(2025, 5, 5, 11, 0, 0, 0,
        TIMEZONE);
    Event event = new Event("Meeting", start);
    event.setEndDateTime(end);
    assertEquals(end, event.getEndDateTime());
  }

  @Test
  public void testSetEndDateTimeBeforeStart() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0,
        TIMEZONE);
    ZonedDateTime end = ZonedDateTime.of(2025, 5, 5, 9, 0, 0, 0,
        TIMEZONE);
    Event event = new Event("Meeting", start);
    assertThrows(IllegalArgumentException.class, () -> event.setEndDateTime(end));
  }

  @Test
  public void testCreateAllDayEvent() {
    ZonedDateTime date = ZonedDateTime.of(2025, 5, 5, 0, 0, 0, 0,
        ZoneId.of("America/New_York"));
    Event event = Event.createAllDayEvent("All Day Meeting", date);
    assertTrue(event.isAllDayEvent());
    assertEquals("All Day Meeting", event.getSubject());
    assertEquals(8, event.getStartDateTime().getHour());
    assertEquals(0, event.getStartDateTime().getMinute());
    assertEquals(17, event.getEndDateTime().getHour());
    assertEquals(0, event.getEndDateTime().getMinute());
    assertEquals(event.getStartDateTime().toLocalDate(),
        event.getEndDateTime().toLocalDate());
  }

  @Test
  public void testEventEquality() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0,
        TIMEZONE);
    ZonedDateTime end = ZonedDateTime.of(2025, 5, 5, 11, 0, 0, 0,
        TIMEZONE);
    Event event1 = new Event("Meeting", start);
    event1.setEndDateTime(end);
    Event event2 = new Event("Meeting", start);
    event2.setEndDateTime(end);
    assertEquals(event1, event2);
  }

  @Test
  public void testSetLocation() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0,
        TIMEZONE);
    Event event = new Event("Meeting", start);
    event.setLocation("Conference Room A");
    assertEquals("Conference Room A", event.getLocation());
  }

  @Test
  public void testSetDescription() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0,
        TIMEZONE);
    Event event = new Event("Meeting", start);
    event.setDescription("Quarterly review meeting");
    assertEquals("Quarterly review meeting", event.getDescription());
  }

  @Test
  public void testSetStatus() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0,
        TIMEZONE);
    Event event = new Event("Meeting", start);
    event.setStatus(EventStatus.PRIVATE);
    assertEquals(EventStatus.PRIVATE, event.getStatus());
  }
}