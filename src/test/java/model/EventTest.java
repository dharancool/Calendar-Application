package model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import calendar.model.Event;
import calendar.model.EventProperty;
import calendar.model.EventSeries;
import calendar.model.EventStatus;
import calendar.model.Ievent;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;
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

  @Test
  public void testSetSubjectWithString() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    Event event = new Event("Meeting1", start);
    event.setSubject("Meeting2");
    assertEquals("Meeting2", event.getSubject());
  }

  @Test
  public void testSetSubjectWithEmptyString() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    Event event = new Event("Meeting", start);
    assertThrows(IllegalArgumentException.class, () -> event.setSubject(""));
  }

  @Test
  public void testSetSubjectWithWhitespace() {
    ZonedDateTime start = ZonedDateTime.of(2026, 5, 6, 9, 45, 59, 0, TIMEZONE);
    Event event = new Event("Meeting", start);
    assertThrows(IllegalArgumentException.class, () -> event.setSubject("   "));

  }

  @Test
  public void testSetStartDateTime() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    Event event = new Event("Meeting", start);
    ZonedDateTime newstart = ZonedDateTime.of(2025, 4, 8, 6, 15, 15, 0, TIMEZONE);
    event.setStartDateTime(newstart);
    assertEquals(newstart, event.getStartDateTime());
  }

  @Test
  public void testSetStartDateTimeNull() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    Event event = new Event("Meeting", start);
    assertThrows(IllegalArgumentException.class, () -> event.setStartDateTime(null));
  }


  @Test
  public void testSetStartDateTimeAfterEndDateTime() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    ZonedDateTime end = ZonedDateTime.of(2025, 5, 5, 12, 0, 0, 0, TIMEZONE);
    Event event = new Event("Meeting", start);
    event.setEndDateTime(end);

    ZonedDateTime invalidStart = ZonedDateTime.of(2025, 5, 5, 13, 0, 0, 0, TIMEZONE);
    assertThrows(IllegalArgumentException.class, () -> event.setStartDateTime(invalidStart));
  }

  @Test
  public void testSetEndDateTimeNull() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    Event event = new Event("Meeting", start);
    event.setEndDateTime(null);
    assertNull(event.getEndDateTime());
  }


  @Test
  public void testSetEndDateTimeBeforeStartDateTime() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    Event event = new Event("Meeting", start);
    ZonedDateTime end = ZonedDateTime.of(2025, 5, 5, 9, 0, 0, 0, TIMEZONE);
    assertThrows(IllegalArgumentException.class, () -> event.setEndDateTime(end));
  }

  @Test
  public void testSetStatusNull() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    Event event = new Event("Meeting", start);
    event.setStatus(null);
    assertEquals(EventStatus.PUBLIC, event.getStatus());
  }


  @Test
  public void testSetAndGetSeriesId() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    Event event = new Event("Meeting", start);
    event.setSeriesId("series1");
    assertEquals("series1", event.getSeriesId());
  }

  @Test
  public void testIsAllDayEventFalseIfNoEndDate() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 8, 0, 0, 0, TIMEZONE);
    Event event = new Event("Meeting", start);
    assertFalse(event.isAllDayEvent());
  }


  @Test
  public void testIsAllDayEventFalseIfDifferentHours() {
    ZonedDateTime start = ZonedDateTime.of(2025, 6, 5, 7, 0, 0, 0, TIMEZONE);
    ZonedDateTime end = ZonedDateTime.of(2025, 6, 5, 16, 0, 0, 0, TIMEZONE);
    Event event = new Event("Meeting", start);
    event.setEndDateTime(end);
    assertFalse(event.isAllDayEvent());
  }

  @Test
  public void testIsAllDayEventFalseIfDifferentDates() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 8, 0, 0, 0, TIMEZONE);
    ZonedDateTime end = ZonedDateTime.of(2025, 5, 6, 17, 0, 0, 0, TIMEZONE);
    Event event = new Event("Meeting", start);
    event.setEndDateTime(end);
    assertFalse(event.isAllDayEvent());
  }


  @Test
  public void testEqualsWithDifferentType() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    Event event = new Event("Meeting", start);
    assertFalse(event.equals("NotEvent"));
  }


  @Test
  public void testEqualsWithNull() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    Event event = new Event("Meeting", start);
    assertFalse(event.equals(null));
  }

  @Test
  public void testHashCodeConsistency() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 4, 0, 0, 0, TIMEZONE);
    ZonedDateTime end = ZonedDateTime.of(2025, 5, 5, 8, 0, 0, 0, TIMEZONE);
    Event event = new Event("Meeting", start);
    event.setEndDateTime(end);
    int hash1 = event.hashCode();
    int hash2 = event.hashCode();
    assertEquals(hash1, hash2);
  }

  @Test
  public void testToStringContainsExpectedFields() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 6, 0, 0, 0, TIMEZONE);
    ZonedDateTime end = ZonedDateTime.of(2025, 5, 5, 7, 0, 0, 0, TIMEZONE);
    Event event = new Event("Meeting", start);
    EventProperty[] vals = EventProperty.values();
    event.setEndDateTime(end);
    event.setLocation("Room 101");
    String s = event.toString();
    assertTrue(s.contains("Meeting"));
    assertTrue(s.contains("Room 101"));
    assertTrue(s.contains("2025-05-05T06:00"));
    assertTrue(s.contains("2025-05-05T07:00"));
  }

  @Test
  public void testSetStartDateTimeBeforeEndDateTimeValid() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    ZonedDateTime end = ZonedDateTime.of(2025, 5, 5, 12, 0, 0, 0, TIMEZONE);
    Event event = new Event("Meeting", start);
    event.setEndDateTime(end);

    ZonedDateTime validStart = ZonedDateTime.of(2025, 5, 5, 9, 0, 0, 0, TIMEZONE);
    event.setStartDateTime(validStart);

    assertEquals(validStart, event.getStartDateTime());
  }

  @Test
  public void testSetSubjectNull() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    Event event = new Event("Meeting", start);
    assertThrows(IllegalArgumentException.class, () -> event.setSubject(null));
  }

  @Test
  public void testEqualsReturnsFalse() {
    ZonedDateTime start = ZonedDateTime.now();
    Event e1 = new Event("Meet", start);
    Event e2 = new Event("Different", start);
    assertNotEquals(e1, e2);
  }

  @Test
  public void testEqualsReturnsTrue() {
    ZonedDateTime start = ZonedDateTime.now();
    ZonedDateTime end = start.plusHours(1);
    Event e1 = new Event("Meet", start);
    Event e2 = new Event("Meet", start);
    assertEquals(e1, e2);
  }

  @Test
  public void testIsAllDayEventEndDateNullReturnsFalse() {
    ZonedDateTime start = ZonedDateTime.now();
    Event event = new Event("Meeting", start);
    assertFalse(event.isAllDayEvent());
  }

  @Test
  public void testConstructorNullSubjectThrowsException() {
    ZonedDateTime start = ZonedDateTime.now();
    assertThrows(IllegalArgumentException.class, () -> new Event(null, start));
  }

  @Test
  public void testConstructorEmptySubjectThrowsException() {
    ZonedDateTime start = ZonedDateTime.now();
    assertThrows(IllegalArgumentException.class, () -> new Event("   ", start));
  }

  @Test
  public void testIsAllDayEventReturnsTruee() {
    ZonedDateTime start = ZonedDateTime.of(
        2025, 5, 10, 8, 0, 0, 0,
        ZoneId.of("America/New_York")
    );
    Event event = new Event("Work Shift", start);

    ZonedDateTime end = ZonedDateTime.of(
        2025, 5, 10, 17, 0, 0, 0,
        ZoneId.of("America/New_York")
    );
    event.setEndDateTime(end);

    assertTrue(event.isAllDayEvent());
  }

  @Test
  public void testEqualsSameEvent() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 10, 8, 0, 0, 0, ZoneId.of("America/New_York"));
    ZonedDateTime end = ZonedDateTime.of(2025, 5, 10, 17, 0, 0, 0, ZoneId.of("America/New_York"));

    Event e1 = new Event("Work", start);
    e1.setEndDateTime(end);
    Event e2 = new Event("Work", start);
    e2.setEndDateTime(end);

    assertTrue(e1.equals(e2));
  }

  @Test
  public void testEqualsDifferentSubject() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 10, 8, 0, 0, 0, ZoneId.of("America/New_York"));
    ZonedDateTime end = ZonedDateTime.of(2025, 5, 10, 17, 0, 0, 0, ZoneId.of("America/New_York"));

    Event e1 = new Event("Work", start);
    e1.setEndDateTime(end);
    Event e2 = new Event("Meeting", start);
    e2.setEndDateTime(end);

    assertFalse(e1.equals(e2));
  }

  @Test
  public void testEqualsDifferentStart() {
    ZonedDateTime start1 = ZonedDateTime.of(2025, 5, 10, 8, 0, 0, 0, ZoneId.of("America/New_York"));
    ZonedDateTime start2 = ZonedDateTime.of(2025, 5, 11, 8, 0, 0, 0, ZoneId.of("America/New_York"));
    ZonedDateTime end1 = ZonedDateTime.of(2025, 5, 10, 17, 0, 0, 0, ZoneId.of("America/New_York"));
    ZonedDateTime end2 = ZonedDateTime.of(2025, 5, 11, 17, 0, 0, 0,
        ZoneId.of("America/New_York")); // must match start2

    Event e1 = new Event("Work", start1);
    e1.setEndDateTime(end1);

    Event e2 = new Event("Work", start2);
    e2.setEndDateTime(end2);

    assertFalse(e1.equals(e2));
  }


  @Test
  public void testEqualsDifferentEnd() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 10, 8, 0, 0, 0, ZoneId.of("America/New_York"));
    ZonedDateTime end1 = ZonedDateTime.of(2025, 5, 10, 17, 0, 0, 0, ZoneId.of("America/New_York"));
    ZonedDateTime end2 = ZonedDateTime.of(2025, 5, 10, 16, 0, 0, 0, ZoneId.of("America/New_York"));

    Event e1 = new Event("Work", start);
    e1.setEndDateTime(end1);
    Event e2 = new Event("Work", start);
    e2.setEndDateTime(end2);

    assertFalse(e1.equals(e2));
  }



  @Test
  public void testIsAllDayEventTrue() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 10, 8, 0, 0, 0, ZoneId.of("America/New_York"));
    ZonedDateTime end = ZonedDateTime.of(2025, 5, 10, 17, 0, 0, 0, ZoneId.of("America/New_York"));
    Event event = new Event("Work", start);
    event.setEndDateTime(end);

    assertTrue(event.isAllDayEvent());
  }

  @Test
  public void testIsAllDayEventFalseDifferentHour() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 10, 9, 0, 0, 0, ZoneId.of("America/New_York"));
    ZonedDateTime end = ZonedDateTime.of(2025, 5, 10, 17, 0, 0, 0, ZoneId.of("America/New_York"));
    Event event = new Event("Work", start);
    event.setEndDateTime(end);

    assertFalse(event.isAllDayEvent());
  }

  @Test
  public void testIsAllDayEventFalseDifferentMinute() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 10, 8, 15, 0, 0, ZoneId.of("America/New_York"));
    ZonedDateTime end = ZonedDateTime.of(2025, 5, 10, 17, 0, 0, 0, ZoneId.of("America/New_York"));
    Event event = new Event("Work", start);
    event.setEndDateTime(end);

    assertFalse(event.isAllDayEvent());
  }

  @Test
  public void testIsAllDayEventFalseDifferentEndTime() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 10, 8, 0, 0, 0, ZoneId.of("America/New_York"));
    ZonedDateTime end = ZonedDateTime.of(2025, 5, 10, 16, 0, 0, 0, ZoneId.of("America/New_York"));
    Event event = new Event("Work", start);
    event.setEndDateTime(end);

    assertFalse(event.isAllDayEvent());
  }

  @Test
  public void testIsAllDayEventFalseDifferentDate() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 10, 8, 0, 0, 0, ZoneId.of("America/New_York"));
    ZonedDateTime end = ZonedDateTime.of(2025, 5, 11, 17, 0, 0, 0, ZoneId.of("America/New_York"));
    Event event = new Event("Work", start);
    event.setEndDateTime(end);

    assertFalse(event.isAllDayEvent());
  }


  @Test(expected = IllegalArgumentException.class)
  public void testGenerateEventsDifferentStartEndDate() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 10, 9, 0, 0, 0, TIMEZONE);
    ZonedDateTime end = ZonedDateTime.of(2025, 5, 11, 10, 0, 0, 0, TIMEZONE);
    EventSeries series = new EventSeries("S1", Set.of(DayOfWeek.MONDAY));
    series.generateEvents("Meeting", start, end, 1, null);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testGenerateEventsNoOccurrencesOrEndDate() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 10, 9, 0, 0, 0, TIMEZONE);
    EventSeries series = new EventSeries("S2", Set.of(DayOfWeek.SUNDAY));
    series.generateEvents("Meeting", start, null, 0, null);
  }


  @Test
  public void testGenerateEventsByOccurrences() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 11, 9, 0, 0, 0, TIMEZONE);
    EventSeries series = new EventSeries("S3", Set.of(DayOfWeek.SUNDAY));
    List<Ievent> events = series.generateEvents("Meeting", start, null, 3, null);

    assertEquals(3, events.size());
    for (Ievent e : events) {
      assertEquals("Meeting", e.getSubject());
      assertEquals("S3", ((Event) e).getSeriesId());
    }
  }


  @Test
  public void testGenerateEventsByEndDate() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 11, 9, 0, 0, 0, TIMEZONE); // Sunday
    LocalDate endDate = LocalDate.of(2025, 5, 25);
    EventSeries series = new EventSeries("S4", Set.of(DayOfWeek.SUNDAY));
    List<Ievent> events = series.generateEvents("Meeting", start, null, -1, endDate);

    assertEquals(3, events.size()); // Sundays: 11, 18, 25 May
    for (Ievent e : events) {
      assertEquals("Meeting", e.getSubject());
      assertEquals("S4", ((Event) e).getSeriesId());
    }
  }

  
}
