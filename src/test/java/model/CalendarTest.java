package model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import calendar.model.Calendar;
import calendar.model.Event;
import calendar.model.Icalendar;
import calendar.model.Ievent;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class for testing the Calendar class.
 */
public class CalendarTest {
  private Icalendar calendar;

  private static final ZoneId TIMEZONE = ZoneId.of("America/New_York");

  /**
   * Set up method for setting up the Calendar object for performing tests.
   */
  @Before
  public void setUp() {
    calendar = new Calendar();
  }

  @Test
  public void testAddEvent() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0,
        TIMEZONE);
    Event event = new Event("Meeting", start);
    calendar.addEvent(event);
    List<Ievent> events = calendar.getAllEvents();
    assertEquals(1, events.size());
    assertEquals("Meeting", events.get(0).getSubject());
  }

  @Test
  public void testAddDuplicateEvent() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0,
        TIMEZONE);
    ZonedDateTime end = ZonedDateTime.of(2025, 5, 5, 11, 0, 0, 0,
        TIMEZONE);
    Event event1 = new Event("Meeting", start);
    event1.setEndDateTime(end);
    Event event2 = new Event("Meeting", start);
    event2.setEndDateTime(end);
    calendar.addEvent(event1);
    assertThrows(IllegalArgumentException.class, () -> calendar.addEvent(event2));
  }

  @Test
  public void testFindEvents() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0,
        TIMEZONE);
    Event event = new Event("Meeting", start);
    calendar.addEvent(event);
    List<Ievent> found = calendar.findEvents("Meeting", start, null);
    assertEquals(1, found.size());
    assertEquals("Meeting", found.get(0).getSubject());
  }

  @Test
  public void testGetEventsOnDate() {
    ZonedDateTime start1 = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0,
        TIMEZONE);
    ZonedDateTime start2 = ZonedDateTime.of(2025, 5, 6, 10, 0, 0, 0,
        TIMEZONE);
    Event event1 = new Event("Meeting 1", start1);
    Event event2 = new Event("Meeting 2", start2);
    calendar.addEvent(event1);
    calendar.addEvent(event2);
    List<Ievent> events = calendar.getEventsOnDate(LocalDate.of(2025, 5, 5));
    assertEquals(1, events.size());
    assertEquals("Meeting 1", events.get(0).getSubject());
  }

  @Test
  public void testGetEventsInRange() {
    ZonedDateTime start1 = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0,
        TIMEZONE);
    ZonedDateTime end1 = ZonedDateTime.of(2025, 5, 5, 11, 0, 0, 0,
        TIMEZONE);
    ZonedDateTime start2 = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0,
        TIMEZONE);
    ZonedDateTime end2 = ZonedDateTime.of(2025, 5, 5, 11, 0, 0, 0,
        TIMEZONE);
    Event event1 = new Event("Meeting 1", start1);
    event1.setEndDateTime(end1);
    Event event2 = new Event("Meeting 2", start2);
    event2.setEndDateTime(end2);
    calendar.addEvent(event1);
    calendar.addEvent(event2);
    ZonedDateTime rangeStart = ZonedDateTime.of(2025, 5, 1, 0, 0, 0, 0,
        TIMEZONE);
    ZonedDateTime rangeEnd = ZonedDateTime.of(2025, 5, 7, 23, 59, 0, 0,
        TIMEZONE);
    List<Ievent> events = calendar.getEventsInRange(rangeStart, rangeEnd);
    assertEquals(2, events.size());
    assertEquals("Meeting 1", events.get(0).getSubject());
  }

  @Test
  public void testIsBusy() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0,
        TIMEZONE);
    ZonedDateTime end = ZonedDateTime.of(2025, 5, 5, 11, 0, 0, 0,
        TIMEZONE);
    Event event = new Event("Meeting", start);
    event.setEndDateTime(end);
    calendar.addEvent(event);
    assertTrue(calendar.isBusy(ZonedDateTime.of(2025, 5, 5, 10, 30, 0, 0,
        TIMEZONE)));
    assertFalse(calendar.isBusy(ZonedDateTime.of(2025, 5, 5, 11, 30, 0, 0,
        TIMEZONE)));
  }

  @Test
  public void testRemoveEvent() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0,
        TIMEZONE);
    Event event = new Event("Meeting", start);
    calendar.addEvent(event);
    assertEquals(1, calendar.getAllEvents().size());
    calendar.removeEvent(event);
    assertEquals(0, calendar.getAllEvents().size());
  }
}