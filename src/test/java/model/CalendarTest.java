//package model;
//
//import static org.junit.Assert.assertEquals;
//import static org.junit.Assert.assertFalse;
//import static org.junit.Assert.assertThrows;
//import static org.junit.Assert.assertTrue;
//
//import calendar.model.Calendar;
//import calendar.model.Event;
//import calendar.model.EventStatus;
//import calendar.model.ExportFormat;
//import calendar.model.Icalendar;
//import calendar.model.Ievent;
//import java.io.File;
//import java.io.IOException;
//import java.nio.file.Files;
//import java.nio.file.Paths;
//import java.time.LocalDate;
//import java.time.ZoneId;
//import java.time.ZonedDateTime;
//import java.util.List;
//import org.junit.Before;
//import org.junit.Test;
//
///**
// * Test class for testing the Calendar class.
// */
//public class CalendarTest {
//  private Icalendar calendar;
//
//  private static final ZoneId TIMEZONE = ZoneId.of("America/New_York");
//
//  /**
//   * Set up method for setting up the Calendar object for performing tests.
//   */
//  @Before
//  public void setUp() {
//    calendar = new Calendar();
//  }
//
//  @Test
//  public void testAddEvent() {
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
//    Event event = new Event("Meeting", start);
//    calendar.addEvent(event);
//    List<Ievent> events = calendar.getAllEvents();
//    assertEquals(1, events.size());
//    assertEquals("Meeting", events.get(0).getSubject());
//  }
//
//  @Test
//  public void testAddDuplicateEvent() {
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
//    ZonedDateTime end = ZonedDateTime.of(2025, 5, 5, 11, 0, 0, 0, TIMEZONE);
//    Event event1 = new Event("Meeting", start);
//    event1.setEndDateTime(end);
//    Event event2 = new Event("Meeting", start);
//    event2.setEndDateTime(end);
//    calendar.addEvent(event1);
//    assertThrows(IllegalArgumentException.class, () -> calendar.addEvent(event2));
//  }
//
//  @Test
//  public void testFindEvents() {
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
//    Event event = new Event("Meeting", start);
//    calendar.addEvent(event);
//    List<Ievent> found = calendar.findEvents("Meeting", start, null);
//    assertEquals(1, found.size());
//    assertEquals("Meeting", found.get(0).getSubject());
//  }
//
//  @Test
//  public void testGetEventsOnDate() {
//    ZonedDateTime start1 = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
//    ZonedDateTime start2 = ZonedDateTime.of(2025, 5, 6, 10, 0, 0, 0, TIMEZONE);
//    Event event1 = new Event("Meeting 1", start1);
//    Event event2 = new Event("Meeting 2", start2);
//    calendar.addEvent(event1);
//    calendar.addEvent(event2);
//    List<Ievent> events = calendar.getEventsOnDate(LocalDate.of(2025, 5, 5));
//    assertEquals(1, events.size());
//    assertEquals("Meeting 1", events.get(0).getSubject());
//  }
//
//  @Test
//  public void testGetEventsInRange() {
//    ZonedDateTime start1 = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
//    ZonedDateTime end1 = ZonedDateTime.of(2025, 5, 5, 11, 0, 0, 0, TIMEZONE);
//    ZonedDateTime start2 = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
//    ZonedDateTime end2 = ZonedDateTime.of(2025, 5, 5, 11, 0, 0, 0, TIMEZONE);
//    Event event1 = new Event("Meeting 1", start1);
//    event1.setEndDateTime(end1);
//    Event event2 = new Event("Meeting 2", start2);
//    event2.setEndDateTime(end2);
//    calendar.addEvent(event1);
//    calendar.addEvent(event2);
//    ZonedDateTime rangeStart = ZonedDateTime.of(2025, 5, 1, 0, 0, 0, 0, TIMEZONE);
//    ZonedDateTime rangeEnd = ZonedDateTime.of(2025, 5, 7, 23, 59, 0, 0, TIMEZONE);
//    List<Ievent> events = calendar.getEventsInRange(rangeStart, rangeEnd);
//    assertEquals(2, events.size());
//    assertEquals("Meeting 1", events.get(0).getSubject());
//  }
//
//  @Test
//  public void testIsBusy() {
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
//    ZonedDateTime end = ZonedDateTime.of(2025, 5, 5, 11, 0, 0, 0, TIMEZONE);
//    Event event = new Event("Meeting", start);
//    event.setEndDateTime(end);
//    calendar.addEvent(event);
//    assertTrue(calendar.isBusy(ZonedDateTime.of(2025, 5, 5, 10, 30, 0, 0, TIMEZONE)));
//    assertFalse(calendar.isBusy(ZonedDateTime.of(2025, 5, 5, 11, 30, 0, 0, TIMEZONE)));
//  }
//
//  @Test
//  public void testRemoveEvent() {
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
//    Event event = new Event("Meeting", start);
//    calendar.addEvent(event);
//    assertEquals(1, calendar.getAllEvents().size());
//    calendar.removeEvent(event);
//    assertEquals(0, calendar.getAllEvents().size());
//  }
//
//  @Test
//  public void testAddEventNull() {
//    assertThrows(IllegalArgumentException.class, () -> calendar.addEvent(null));
//  }
//
//  @Test
//  public void testAddEventsNullList() {
//    assertThrows(IllegalArgumentException.class, () -> calendar.addEvents(null));
//  }
//
//
//  @Test
//  public void testAddEventsWithConflict() {
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
//    Event e1 = new Event("Meeting", start);
//    calendar.addEvent(e1);
//    Event e2 = new Event("Meeting", start);
//    assertThrows(IllegalArgumentException.class, () -> calendar.addEvents(List.of(e2)));
//  }
//
//
//  @Test
//  public void testEventWithoutEndDate() {
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
//    Event e = new Event("AllDayEvent", start);
//    calendar.addEvent(e);
//
//
//    assertEquals(1, calendar.getEventsOnDate(LocalDate.of(2025, 5, 5)).size());
//    assertTrue(calendar.isBusy(start.plusHours(5)));
//  }
//
//  @Test
//  public void testGetEventsOnDateMultiDay() {
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
//    ZonedDateTime end = ZonedDateTime.of(2025, 5, 7, 11, 0, 0, 0, TIMEZONE);
//    Event e = new Event("MultiDay", start);
//    e.setEndDateTime(end);
//    calendar.addEvent(e);
//
//    assertEquals(1, calendar.getEventsOnDate(LocalDate.of(2025, 5, 6)).size());
//    assertEquals(1, calendar.getEventsOnDate(LocalDate.of(2025, 5, 7)).size());
//    assertEquals(0, calendar.getEventsOnDate(LocalDate.of(2025, 5, 8)).size());
//  }
//
//
//  @Test
//  public void testRemoveMultipleEvents() {
//    ZonedDateTime start1 = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
//    ZonedDateTime start2 = ZonedDateTime.of(2025, 5, 6, 10, 0, 0, 0, TIMEZONE);
//    Event e1 = new Event("E1", start1);
//    Event e2 = new Event("E2", start2);
//    calendar.addEvents(List.of(e1, e2));
//
//    calendar.removeEvents(List.of(e1, e2));
//    assertEquals(0, calendar.getAllEvents().size());
//  }
//
//  @Test
//  public void testExportToCsv() throws Exception {
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
//    Event e = new Event("CSV Event", start);
//    e.setDescription("Desc, with comma");
//    e.setLocation("Loc \"quoted\"");
//    calendar.addEvent(e);
//
//    java.nio.file.Path tempFile = java.nio.file.Files.createTempFile("calendar", ".csv");
//    tempFile.toFile().deleteOnExit();
//
//    String path = calendar.exportToCsv(tempFile.toString());
//    assertTrue(java.nio.file.Files.exists(java.nio.file.Paths.get(path)));
//    String content = java.nio.file.Files.readString(java.nio.file.Paths.get(path));
//    assertTrue(content.contains("\"Desc, with comma\""));
//    assertTrue(content.contains("\"Loc \"\"quoted\"\"\""));
//  }
//
//
//  @Test
//  public void testExportToCsvIoException() {
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
//    Event e = new Event("Event", start);
//
//    calendar.addEvent(e);
//    assertThrows(Exception.class, () -> calendar.exportToCsv("/invalid_path/calendar.csv"));
//  }
//
//
//  @Test
//  public void testFindEventsWithNullFilters() {
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
//    Event e = new Event("Meeting", start);
//    ZonedDateTime end = ZonedDateTime.of(2025, 5, 5, 12, 0, 0, 0, TIMEZONE);
//    e.setEndDateTime(end);
//    calendar.addEvent(e);
//
//    List<Ievent> events1 = calendar.findEvents(null, start, end);
//    assertEquals(1, events1.size());
//
//    List<Ievent> events2 = calendar.findEvents("Meeting", null, end);
//    assertEquals(1, events2.size());
//
//    List<Ievent> events3 = calendar.findEvents("Meeting", start, null);
//    assertEquals(1, events3.size());
//  }
//
//
//  @Test
//  public void testGetEventsInRangeWithNullEndDate() {
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 9, 0, 0, 0, TIMEZONE);
//    Event e = new Event("NoEndEvent", start);
//    calendar.addEvent(e);
//
//    ZonedDateTime rangeStart = start.minusHours(1);
//    ZonedDateTime rangeEnd = start.plusHours(10);
//    List<Ievent> events = calendar.getEventsInRange(rangeStart, rangeEnd);
//    assertEquals(1, events.size());
//  }
//
//
//  @Test
//  public void testIsBusyWithNullEndDate() {
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 9, 0, 0, 0, TIMEZONE);
//    Event e = new Event("BusyEvent", start);
//    calendar.addEvent(e);
//
//    assertTrue(calendar.isBusy(start.plusHours(5)));
//    assertFalse(calendar.isBusy(start.plusHours(10)));
//  }
//
//
//  @Test
//  public void testFormatEventAsCsvWithNullEndDate() throws Exception {
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
//    Event e = new Event("CsvNullEnd", start);
//    calendar.addEvent(e);
//
//    java.nio.file.Path tempFile = java.nio.file.Files.createTempFile("calendar", ".csv");
//    tempFile.toFile().deleteOnExit();
//    String path = calendar.exportToCsv(tempFile.toString());
//    String content = java.nio.file.Files.readString(java.nio.file.Paths.get(path));
//    assertTrue(content.contains(",,False"));
//  }
//
//
//  @Test
//  public void testEscapeCsvWithNullDescriptionAndLocation() throws Exception {
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
//    Event e = new Event("EventWithNulls", start);
//    e.setDescription(null);
//    e.setLocation(null);
//    calendar.addEvent(e);
//
//    java.nio.file.Path tempFile = java.nio.file.Files.createTempFile("calendar", ".csv");
//    tempFile.toFile().deleteOnExit();
//    String path = calendar.exportToCsv(tempFile.toString());
//    String content = java.nio.file.Files.readString(java.nio.file.Paths.get(path));
//    assertTrue(content.contains(",,False"));
//    assertTrue(content.contains("EventWithNulls"));
//  }
//
//  @Test
//  public void testAddEventDifferentEndDateTime() {
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
//    ZonedDateTime end1 = ZonedDateTime.of(2025, 5, 5, 11, 0, 0, 0, TIMEZONE);
//    ZonedDateTime end2 = ZonedDateTime.of(2025, 5, 5, 12, 0, 0, 0, TIMEZONE);
//
//    Event e1 = new Event("Meeting", start);
//    e1.setEndDateTime(end1);
//    Event e2 = new Event("Meeting", start);
//    e2.setEndDateTime(end2);
//
//    calendar.addEvent(e1);
//    calendar.addEvent(e2);
//    assertEquals(2, calendar.getAllEvents().size());
//  }
//
//
//  @Test
//  public void testFindEventsAllNullFilters() {
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
//    Event e1 = new Event("Event1", start);
//    Event e2 = new Event("Event2", start.plusHours(1));
//    calendar.addEvents(List.of(e1, e2));
//
//    List<Ievent> found = calendar.findEvents(null, null, null);
//    assertEquals(2, found.size());
//  }
//
//  @Test
//  public void testGetEventsInRangeWithDefaultEndTime() {
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
//    Event e = new Event("Event1", start);
//    calendar.addEvent(e);
//
//    ZonedDateTime rangeStart = start.plusHours(5);
//    ZonedDateTime rangeEnd = start.plusHours(15);
//    List<Ievent> events = calendar.getEventsInRange(rangeStart, rangeEnd);
//    assertEquals(1, events.size());
//  }
//
//
//  @Test
//  public void testIsBusyWithDefaultEndTime() {
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
//    Event e = new Event("Event1", start);
//    calendar.addEvent(e);
//
//    assertTrue(calendar.isBusy(start.plusHours(5)));
//    assertFalse(calendar.isBusy(start.plusHours(10)));
//  }
//
//
//  @Test
//  public void testAddEventSortsEventsCorrectly() {
//    ZonedDateTime end = ZonedDateTime.of(2025, 10, 10, 9, 0, 0, 0, TIMEZONE);
//    ZonedDateTime end2 = ZonedDateTime.of(2025, 10, 10, 11, 0, 0, 0, TIMEZONE);
//
//    Ievent earlyEvent = new Event("Early", ZonedDateTime.of(2025, 10, 10, 8, 0, 0, 0, TIMEZONE));
//    earlyEvent.setEndDateTime(end);
//    Ievent laterEvent = new Event("Later", ZonedDateTime.of(2025, 10, 10, 10, 0, 0, 0, TIMEZONE));
//    laterEvent.setEndDateTime(end2);
//
//    calendar.addEvent(laterEvent);
//    calendar.addEvent(earlyEvent);
//
//    List<Ievent> events = calendar.getAllEvents();
//    assertEquals("Early", events.get(0).getSubject());
//    assertEquals("Later", events.get(1).getSubject());
//  }
//
//  @Test
//  public void testAddEventsSortsEventsCorrectly() {
//    Ievent e1 = new Event("E1", ZonedDateTime.of(2025, 10, 10, 10, 0, 0, 0, TIMEZONE));
//    Ievent e2 = new Event("E2", ZonedDateTime.of(2025, 10, 10, 9, 0, 0, 0, TIMEZONE));
//
//    calendar.addEvents(List.of(e1, e2));
//
//    List<Ievent> events = calendar.getAllEvents();
//    assertEquals("E2", events.get(0).getSubject());
//    assertEquals("E1", events.get(1).getSubject());
//  }
//
//
//  @Test
//  public void testExportToCsvWritesFile() throws Exception {
//    Ievent e = new Event("CSV Event", ZonedDateTime.of(2025, 10, 10, 10, 0, 0, 0, TIMEZONE));
//    calendar.addEvent(e);
//
//    String path = "test_calendar.csv";
//    String exported = calendar.exportToCsv(path);
//
//    File file = new File(exported);
//    assertTrue(file.exists());
//    assertTrue(Files.readString(file.toPath()).contains("CSV Event"));
//
//
//    file.delete();
//  }
//
//
//  @Test
//  public void testFormatEventAsCsvWithNullsAndSpecialChars() throws Exception {
//    Ievent e = new Event("Event,With,Comma",
//    ZonedDateTime.of(2025, 10, 10, 10, 0, 0, 0, TIMEZONE));
//    e.setDescription(null);
//    e.setLocation("Office\nRoom");
//    calendar.addEvent(e);
//
//    String path = "test_format.csv";
//    calendar.exportToCsv(path);
//    String content = Files.readString(new File(path).toPath());
//
//    assertTrue(content.contains("\"Event,With,Comma\""));
//    assertTrue(content.contains("Office\nRoom"));
//    assertTrue(content.contains(",,False"));
//
//    new File(path).delete();
//  }
//
//
//  @Test
//  public void testEventWithoutEndDateIsHandled() {
//    Ievent e = new Event("NoEnd", ZonedDateTime.of(2025, 10, 10, 10, 0, 0, 0, TIMEZONE));
//    calendar.addEvent(e);
//
//    List<Ievent> events = calendar.getEventsOnDate(LocalDate.of(2025, 10, 10));
//    assertFalse(events.isEmpty());
//  }
//
//  @Test
//  public void testIsBusyWithDefaultEndTime1() {
//    Ievent e = new Event("DefaultEnd", ZonedDateTime.of(2025, 10, 10, 10, 0, 0, 0, TIMEZONE));
//    calendar.addEvent(e);
//
//    ZonedDateTime check = ZonedDateTime.of(2025, 10, 10, 15, 0, 0, 0, TIMEZONE);
//    assertTrue(calendar.isBusy(check));
//  }
//
//  @Test
//  public void testEscapeCsvWithNullDescriptionAndLocation1() throws Exception {
//    Ievent e = new Event("Test Event", ZonedDateTime.of(2025, 10, 10, 10, 0, 0, 0, TIMEZONE));
//
//    e.setDescription(null);
//    e.setLocation(null);
//    calendar.addEvent(e);
//
//    String path = "test_escape.csv";
//    String exported = calendar.exportToCsv(path);
//    String content = Files.readString(new File(exported).toPath());
//
//
//    assertTrue(content.contains(",,False"));
//
//    new File(exported).delete();
//  }
//
//
//  @Test
//  public void testFindEventsFilters() {
//
//    Ievent e1 = new Event("Meeting1", ZonedDateTime.now(TIMEZONE).plusHours(1));
//    calendar.addEvent(e1);
//
//
//    List<Ievent> result = calendar.findEvents("Meeting1", null, null);
//    assertEquals(1, result.size());
//    assertEquals("Meeting1", result.get(0).getSubject());
//
//
//    result = calendar.findEvents(null, e1.getStartDateTime(), null);
//    assertEquals(1, result.size());
//    assertEquals("Meeting1", result.get(0).getSubject());
//
//
//    result = calendar.findEvents(null, null, null);
//    assertTrue(result.size() >= 1);
//  }
//
//
//  @Test
//  public void testGetEventsInRange1() {
//    ZonedDateTime start = ZonedDateTime.now(TIMEZONE);
//    ZonedDateTime end = start.plusHours(3);
//    Ievent e1 = new Event("Morning", start.plusMinutes(30));
//    Ievent e2 = new Event("Afternoon", start.plusHours(4));
//    calendar.addEvent(e1);
//    calendar.addEvent(e2);
//
//    List<Ievent> eventsInRange = calendar.getEventsInRange(start, end);
//    assertEquals(1, eventsInRange.size());
//    assertEquals("Morning", eventsInRange.get(0).getSubject());
//  }
//
//  @Test
//  public void testIsBusy1() {
//    ZonedDateTime start = ZonedDateTime.now(TIMEZONE);
//    ZonedDateTime end = start.plusHours(1);
//    Ievent e = new Event("BusyEvent", start);
//    e.setEndDateTime(end);
//    calendar.addEvent(e);
//
//    assertTrue(calendar.isBusy(start.plusMinutes(10)));
//    assertFalse(calendar.isBusy(end.plusMinutes(1)));
//  }
//
//
//  @Test
//  public void testExportToCsv1() throws Exception {
//    Ievent e = new Event("CSVEvent", ZonedDateTime.of(2025, 10, 10, 10, 0, 0, 0, TIMEZONE));
//    calendar.addEvent(e);
//
//    String path = "test_export.csv";
//    String exported = calendar.exportToCsv(path);
//
//    String content = Files.readString(new File(exported).toPath());
//    assertTrue(content.contains("CSVEvent"));
//    assertTrue(content.contains("10/10/2025"));
//    assertTrue(content.contains("10:00 AM"));
//
//    new File(exported).delete();
//  }
//
//
//  @Test
//  public void testFormatEventAsCsvEdgeCases() throws Exception {
//    Ievent e = new Event("EdgeCase", ZonedDateTime.now(TIMEZONE));
//    e.setEndDateTime(null);
//    e.setDescription(null);
//    e.setLocation(null);
//    e.setStatus(EventStatus.PRIVATE);
//
//    calendar.addEvent(e);
//
//    String path = "test_edgecase.csv";
//    String exportedPath = calendar.exportToCsv(path);
//
//    String content = Files.readString(Paths.get(exportedPath));
//    assertTrue(content.contains(",,"));
//
//    assertTrue(content.contains("True"));
//    assertTrue(content.trim().endsWith("True"));
//    new File(exportedPath).delete();
//  }
//
//
//  @Test
//  public void testFindEventsWithAllFilters() {
//    ZonedDateTime start = ZonedDateTime.now(TIMEZONE);
//    ZonedDateTime end = start.plusHours(1);
//    Ievent e1 = new Event("Meeting1", start);
//    e1.setEndDateTime(end);
//    calendar.addEvent(e1);
//
//    List<Ievent> result1 = calendar.findEvents("Meeting1", null, null);
//    assertEquals(1, result1.size());
//
//    List<Ievent> result2 = calendar.findEvents(null, start, null);
//    assertEquals(1, result2.size());
//
//
//    List<Ievent> result3 = calendar.findEvents(null, null, end);
//    assertEquals(1, result3.size());
//
//    List<Ievent> result4 = calendar.findEvents(null, null, null);
//    assertTrue(result4.contains(e1));
//  }
//
//
//
//  @Test
//  public void testGetEventsInRangeWithNullEndDate1() {
//    ZonedDateTime start = ZonedDateTime.now(TIMEZONE);
//    Ievent e1 = new Event("EventWithoutEnd", start);
//    calendar.addEvent(e1);
//
//    List<Ievent> events = calendar.getEventsInRange(start.minusHours(1), start.plusHours(10));
//    assertTrue(events.contains(e1));
//  }
//
//
//  @Test
//  public void testIsBusyWithAllDayEvent() {
//    ZonedDateTime start = ZonedDateTime.now(TIMEZONE);
//    Ievent e1 = new Event("AllDayEvent", start);
//    calendar.addEvent(e1);
//
//    assertTrue(calendar.isBusy(start.plusHours(5)));
//    assertFalse(calendar.isBusy(start.plusDays(1)));
//  }
//
//
//  @Test
//  public void testExportToCsvWithSpecialCharacters() throws Exception {
//    ZonedDateTime start = ZonedDateTime.now(TIMEZONE);
//    ZonedDateTime end = start.plusHours(1);
//    Ievent e1 = new Event("Comma,Quote\"Test", start);
//    e1.setEndDateTime(end);
//    e1.setDescription("Desc, with, commas");
//    e1.setLocation("Loc\"Test");
//    e1.setStatus(EventStatus.PRIVATE);
//    calendar.addEvent(e1);
//
//    String path = "test_special.csv";
//    String exportedPath = calendar.exportToCsv(path);
//    String content = Files.readString(Paths.get(exportedPath));
//
//    assertTrue(content.contains("\"Comma,Quote\"\"Test\""));
//    assertTrue(content.contains("\"Desc, with, commas\""));
//    assertTrue(content.contains("\"Loc\"\"Test\""));
//    assertTrue(content.trim().endsWith("True"));
//
//    new File(exportedPath).delete();
//  }
//
//
//  @Test
//  public void testExportToCsvWithSpecialCharactersIndirectly() throws Exception {
//    ZonedDateTime start = ZonedDateTime.now(TIMEZONE);
//    ZonedDateTime end = start.plusHours(1);
//
//    Ievent e = new Event("Comma,Quote\"Test", start);
//    e.setEndDateTime(end);
//    e.setDescription("Desc, with, commas");
//    e.setLocation("Loc\"Test");
//    e.setStatus(EventStatus.PRIVATE);
//    calendar.addEvent(e);
//
//    String path = "test_special.csv";
//    String exportedPath = calendar.exportToCsv(path);
//    String content = Files.readString(Paths.get(exportedPath));
//
//    assertTrue(content.contains("\"Comma,Quote\"\"Test\""));
//    assertTrue(content.contains("\"Desc, with, commas\""));
//    assertTrue(content.contains("\"Loc\"\"Test\""));
//    assertTrue(content.trim().endsWith("True"));
//    new File(exportedPath).delete();
//  }
//
//  @Test
//  public void testEscapeCsvIndirectly() throws Exception {
//    Ievent e = new Event("text,with,comma", ZonedDateTime.now());
//    e.setDescription("desc\"quote\"");
//    e.setLocation("loc\nnewline");
//    e.setStatus(EventStatus.PRIVATE);
//
//    calendar.addEvent(e);
//
//    String path = "test.csv";
//    String exportedPath = calendar.exportToCsv(path);
//    String content = Files.readString(Paths.get(exportedPath));
//
//    assertTrue(content.contains("\"text,with,comma\""));
//    assertTrue(content.contains("\"desc\"\"quote\"\"\""));
//    assertTrue(content.contains("\"loc\nnewline\""));
//
//    new File(exportedPath).delete();
//  }
//
//
//  @Test
//  public void testAddDuplicateEventThrowsException() {
//    ZonedDateTime start = ZonedDateTime.now();
//    Ievent e1 = new Event("Duplicate", start);
//    Ievent e2 = new Event("Duplicate", start);
//
//    calendar.addEvent(e1);
//
//    Exception exception = assertThrows(IllegalArgumentException.class, () -> {
//      calendar.addEvent(e2);
//    });
//    assertTrue(exception.getMessage().contains("conflicts"));
//  }
//
//
//  @Test
//  public void testMultiDayEventCoverage() {
//    ZonedDateTime start = ZonedDateTime.now();
//    ZonedDateTime end = start.plusDays(3);
//
//    Ievent e = new Event("MultiDayEvent", start);
//    e.setEndDateTime(end);
//    calendar.addEvent(e);
//
//
//    for (int i = 0; i <= 3; i++) {
//      LocalDate date = start.plusDays(i).toLocalDate();
//      List<Ievent> events = calendar.getEventsOnDate(date);
//      assertEquals(1, events.size());
//      assertEquals("MultiDayEvent", events.get(0).getSubject());
//    }
//
//
//    List<Ievent> inRange = calendar.getEventsInRange(start.minusDays(1), end.plusDays(1));
//    assertEquals(1, inRange.size());
//  }
//
//  @Test
//  public void testFormatEventCsvWithNullFields() throws Exception {
//    ZonedDateTime start = ZonedDateTime.now();
//    Ievent e = new Event("TestEvent", start);
//    e.setEndDateTime(null);
//    e.setDescription(null);
//    e.setLocation(null);
//    e.setStatus(EventStatus.PUBLIC);
//
//    calendar.addEvent(e);
//
//    String path = "test_null_fields.csv";
//    String exportedPath = calendar.exportToCsv(path);
//    String content = Files.readString(Paths.get(exportedPath));
//
//
//    assertTrue(content.contains("TestEvent"));
//    assertTrue(content.contains(",,,"));
//    assertTrue(content.contains("False"));
//
//    new File(exportedPath).delete();
//  }
//
//
//  @Test
//  public void testEscapeCsvEdgeCasesIndirectly() throws Exception {
//    ZonedDateTime now = ZonedDateTime.now();
//
//
//    Ievent e1 = new Event("Event1", now);
//    e1.setDescription(null);
//    e1.setLocation(null);
//
//    Ievent e2 = new Event("Event2", now);
//    e2.setDescription("plainText");
//    e2.setLocation("plainLocation");
//
//    Ievent e3 = new Event("Event3", now);
//    e3.setDescription("text,with,comma");
//    e3.setLocation("location,with,comma");
//
//    Ievent e4 = new Event("Event4", now);
//    e4.setDescription("text\"with\"quotes");
//    e4.setLocation("location\"with\"quotes");
//
//    Ievent e5 = new Event("Event5", now);
//    e5.setDescription("text\nwith\nnewline");
//    e5.setLocation("location\nwith\nnewline");
//
//    calendar.addEvents(List.of(e1, e2, e3, e4, e5));
//
//    String path = "test_escape_all.csv";
//    String exportedPath = calendar.exportToCsv(path);
//    String content = Files.readString(Paths.get(exportedPath));
//
//
//    assertTrue(content.contains(",,,"));
//    assertTrue(content.contains("plainText"));
//    assertTrue(content.contains("plainLocation"));
//    assertTrue(content.contains("\"text,with,comma\""));
//    assertTrue(content.contains("\"location,with,comma\""));
//    assertTrue(content.contains("\"text\"\"with\"\"quotes\""));
//    assertTrue(content.contains("\"location\"\"with\"\"quotes\""));
//    assertTrue(content.contains("\"text\nwith\nnewline\""));
//    assertTrue(content.contains("\"location\nwith\nnewline\""));
//
//    new File(exportedPath).delete();
//  }
//
////  @Test
////  public void testGetTimezone() {
////    calendar = new Calendar("America/Los_Angeles");
////    assertEquals(ZoneId.of("America/Los_Angeles"), calendar.getTimezone());
////  }
////
////  @Test
////  public void testGetTimezoneDefault() {
////    assertEquals(ZoneId.of("America/New_York"), calendar.getTimezone());
////  }
////
////  @Test
////  public void testSetTimezone() {
////    calendar.setTimezone(ZoneId.of("Europe/London"));
////    assertEquals(ZoneId.of("Europe/London"), calendar.getTimezone());
////  }
//
//  @Test
//  public void testExportToIcal() throws Exception {
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
//    ZonedDateTime end = ZonedDateTime.of(2025, 5, 5, 11, 0, 0, 0, TIMEZONE);
//    Event event = new Event("Meeting", start);
//    event.setEndDateTime(end);
//    calendar.addEvent(event);
//
//    java.nio.file.Path tempFile = java.nio.file.Files.createTempFile("calendar", ".ics");
//    tempFile.toFile().deleteOnExit();
//
//
//    String path = calendar.export(
//        tempFile.toString(),
//        ExportFormat.ICAL,
//        TIMEZONE
//    );
//
//    assertTrue(java.nio.file.Files.exists(java.nio.file.Paths.get(path)));
//
//    String content = java.nio.file.Files.readString(java.nio.file.Paths.get(path));
//    assertTrue(content.contains("BEGIN:VCALENDAR"));
//    assertTrue(content.contains("BEGIN:VEVENT"));
//    assertTrue(content.contains("SUMMARY:Meeting"));
//    assertTrue(content.contains("END:VEVENT"));
//    assertTrue(content.contains("END:VCALENDAR"));
//  }
//
////
////  @Test
////  public void testGetName() {
////    calendar = new Calendar("TestCalendar", "America/New_York");
////    assertEquals("TestCalendar", calendar.getName());
////  }
////
////  @Test
////  public void testSetName() {
////    calendar = new Calendar("OldName", "America/New_York");
////    calendar.setName("NewName");
////    assertEquals("NewName", calendar.getName());
////  }
////
////  @Test
////  public void testSetNameNull() {
////    calendar = new Calendar("TestCal", "America/New_York");
////    assertThrows(IllegalArgumentException.class, () -> calendar.setName(null));
////  }
////
////  @Test
////  public void testSetNameEmpty() {
////    calendar = new Calendar("TestCal", "America/New_York");
////    assertThrows(IllegalArgumentException.class, () -> calendar.setName(""));
////  }
//
//
//
//
//
//
//
//}
