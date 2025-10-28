package model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import calendar.model.Calendar;
import calendar.model.Event;
import calendar.model.Icalendar;
import calendar.model.Ievent;
import java.io.IOException;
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

  @Test
  public void testAddEventNull() {
    assertThrows(IllegalArgumentException.class, () -> calendar.addEvent(null));
  }

  @Test
  public void testAddEventsNullList() {
    assertThrows(IllegalArgumentException.class, () -> calendar.addEvents(null));
  }


  @Test
  public void testAddEventsWithConflict() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    Event e1 = new Event("Meeting", start);
    calendar.addEvent(e1);
    Event e2 = new Event("Meeting", start);
    assertThrows(IllegalArgumentException.class, () -> calendar.addEvents(List.of(e2)));
  }


  @Test
  public void testEventWithoutEndDate() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    Event e = new Event("AllDayEvent", start);
    calendar.addEvent(e);


    assertEquals(1, calendar.getEventsOnDate(LocalDate.of(2025, 5, 5)).size());
    assertTrue(calendar.isBusy(start.plusHours(5)));
  }

  @Test
  public void testGetEventsOnDateMultiDay() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    ZonedDateTime end = ZonedDateTime.of(2025, 5, 7, 11, 0, 0, 0, TIMEZONE);
    Event e = new Event("MultiDay", start);
    e.setEndDateTime(end);
    calendar.addEvent(e);

    assertEquals(1, calendar.getEventsOnDate(LocalDate.of(2025, 5, 6)).size());
    assertEquals(1, calendar.getEventsOnDate(LocalDate.of(2025, 5, 7)).size());
    assertEquals(0, calendar.getEventsOnDate(LocalDate.of(2025, 5, 8)).size());
  }


  @Test
  public void testRemoveMultipleEvents() {
    ZonedDateTime start1 = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    ZonedDateTime start2 = ZonedDateTime.of(2025, 5, 6, 10, 0, 0, 0, TIMEZONE);
    Event e1 = new Event("E1", start1);
    Event e2 = new Event("E2", start2);
    calendar.addEvents(List.of(e1, e2));

    calendar.removeEvents(List.of(e1, e2));
    assertEquals(0, calendar.getAllEvents().size());
  }

  @Test
  public void testExportToCsv() throws Exception {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    Event e = new Event("CSV Event", start);
    e.setDescription("Desc, with comma");
    e.setLocation("Loc \"quoted\"");
    calendar.addEvent(e);

    java.nio.file.Path tempFile = java.nio.file.Files.createTempFile("calendar", ".csv");
    tempFile.toFile().deleteOnExit();

    String path = calendar.exportToCsv(tempFile.toString());
    assertTrue(java.nio.file.Files.exists(java.nio.file.Paths.get(path)));
    String content = java.nio.file.Files.readString(java.nio.file.Paths.get(path));
    assertTrue(content.contains("\"Desc, with comma\""));
    assertTrue(content.contains("\"Loc \"\"quoted\"\"\""));
  }


  @Test
  public void testExportToCsvIoException() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    Event e = new Event("Event", start);

    calendar.addEvent(e);
    assertThrows(Exception.class, () -> calendar.exportToCsv("/invalid_path/calendar.csv"));
  }


  @Test
  public void testFindEventsWithNullFilters() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    Event e = new Event("Meeting", start);
    ZonedDateTime end = ZonedDateTime.of(2025, 5, 5, 12, 0, 0, 0, TIMEZONE);
    e.setEndDateTime(end);
    calendar.addEvent(e);

    List<Ievent> events1 = calendar.findEvents(null, start, end);
    assertEquals(1, events1.size());

    List<Ievent> events2 = calendar.findEvents("Meeting", null, end);
    assertEquals(1, events2.size());

    List<Ievent> events3 = calendar.findEvents("Meeting", start, null);
    assertEquals(1, events3.size());
  }


  @Test
  public void testGetEventsInRangeWithNullEndDate() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 9, 0, 0, 0, TIMEZONE);
    Event e = new Event("NoEndEvent", start);
    calendar.addEvent(e);

    ZonedDateTime rangeStart = start.minusHours(1);
    ZonedDateTime rangeEnd = start.plusHours(10);
    List<Ievent> events = calendar.getEventsInRange(rangeStart, rangeEnd);
    assertEquals(1, events.size());
  }


  @Test
  public void testIsBusyWithNullEndDate() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 9, 0, 0, 0, TIMEZONE);
    Event e = new Event("BusyEvent", start);
    calendar.addEvent(e);

    assertTrue(calendar.isBusy(start.plusHours(5)));
    assertFalse(calendar.isBusy(start.plusHours(10)));
  }



  @Test
  public void testFormatEventAsCsvWithNullEndDate() throws Exception {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    Event e = new Event("CsvNullEnd", start);
    calendar.addEvent(e);

    java.nio.file.Path tempFile = java.nio.file.Files.createTempFile("calendar", ".csv");
    tempFile.toFile().deleteOnExit();
    String path = calendar.exportToCsv(tempFile.toString());
    String content = java.nio.file.Files.readString(java.nio.file.Paths.get(path));
    assertTrue(content.contains(",,False"));
  }


  @Test
  public void testEscapeCsvWithNullDescriptionAndLocation() throws Exception {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    Event e = new Event("EventWithNulls", start);
    e.setDescription(null);
    e.setLocation(null);
    calendar.addEvent(e);

    java.nio.file.Path tempFile = java.nio.file.Files.createTempFile("calendar", ".csv");
    tempFile.toFile().deleteOnExit();
    String path = calendar.exportToCsv(tempFile.toString());
    String content = java.nio.file.Files.readString(java.nio.file.Paths.get(path));
    assertTrue(content.contains(",,False"));
    assertTrue(content.contains("EventWithNulls"));
  }

  @Test
  public void testAddEventDifferentEndDateTime() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    ZonedDateTime end1 = ZonedDateTime.of(2025, 5, 5, 11, 0, 0, 0, TIMEZONE);
    ZonedDateTime end2 = ZonedDateTime.of(2025, 5, 5, 12, 0, 0, 0, TIMEZONE);

    Event e1 = new Event("Meeting", start);
    e1.setEndDateTime(end1);
    Event e2 = new Event("Meeting", start);
    e2.setEndDateTime(end2);

    calendar.addEvent(e1);
    calendar.addEvent(e2);
    assertEquals(2, calendar.getAllEvents().size());
  }


  @Test
  public void testFindEventsAllNullFilters() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    Event e1 = new Event("Event1", start);
    Event e2 = new Event("Event2", start.plusHours(1));
    calendar.addEvents(List.of(e1, e2));

    List<Ievent> found = calendar.findEvents(null, null, null);
    assertEquals(2, found.size());
  }

  @Test
  public void testGetEventsInRangeWithDefaultEndTime() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    Event e = new Event("Event1", start);
    calendar.addEvent(e);

    ZonedDateTime rangeStart = start.plusHours(5);
    ZonedDateTime rangeEnd = start.plusHours(15);
    List<Ievent> events = calendar.getEventsInRange(rangeStart, rangeEnd);
    assertEquals(1, events.size());
  }



  @Test
  public void testIsBusyWithDefaultEndTime() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    Event e = new Event("Event1", start);
    calendar.addEvent(e);

    assertTrue(calendar.isBusy(start.plusHours(5)));
    assertFalse(calendar.isBusy(start.plusHours(10)));
  }



}