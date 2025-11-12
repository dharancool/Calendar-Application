//package model;
//
//import static org.junit.Assert.assertEquals;
//import static org.junit.Assert.assertTrue;
//
//import calendar.model.Event;
//import calendar.model.EventStatus;
//import calendar.model.IcalExporter;
//import calendar.model.Ievent;
//import java.io.IOException;
//import java.nio.file.Files;
//import java.nio.file.Paths;
//import java.time.ZoneId;
//import java.time.ZonedDateTime;
//import java.util.ArrayList;
//import java.util.List;
//import org.junit.After;
//import org.junit.Before;
//import org.junit.Test;
//
///**
// * Comprehensive test suite for IcalExporter class.
// * Tests RFC 5545 iCal format export functionality.
// */
//public class IcalExporterTest {
//  private IcalExporter exporter;
//  private List<String> testFiles;
//  private static final ZoneId NY_ZONE = ZoneId.of("America/New_York");
//  private static final ZoneId TOKYO_ZONE = ZoneId.of("Asia/Tokyo");
//
//  @Before
//  public void setUp() {
//    exporter = new IcalExporter();
//    testFiles = new ArrayList<>();
//  }
//
//  @After
//  public void tearDown() {
//    for (String file : testFiles) {
//      try {
//        Files.deleteIfExists(Paths.get(file));
//      } catch (IOException e) {
//        // Ignore cleanup errors
//      }
//    }
//  }
//
//  @Test
//  public void testExportSingleEvent() throws Exception {
//    List<Ievent> events = new ArrayList<>();
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
//    ZonedDateTime end = ZonedDateTime.of(2025, 5, 5, 11, 0, 0, 0, NY_ZONE);
//    Event event = new Event("Meeting", start);
//    event.setEndDateTime(end);
//    events.add(event);
//
//    String filePath = "test_single_event.ical";
//    testFiles.add(filePath);
//
//    String result = exporter.export(events, filePath, NY_ZONE);
//    assertTrue(Files.exists(Paths.get(result)));
//
//    String content = Files.readString(Paths.get(result));
//    assertTrue(content.contains("BEGIN:VCALENDAR"));
//    assertTrue(content.contains("END:VCALENDAR"));
//    assertTrue(content.contains("BEGIN:VEVENT"));
//    assertTrue(content.contains("END:VEVENT"));
//    assertTrue(content.contains("SUMMARY:Meeting"));
//  }
//
//  @Test
//  public void testExportMultipleEvents() throws Exception {
//    List<Ievent> events = new ArrayList<>();
//
//    ZonedDateTime start1 = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
//    Event event1 = new Event("Meeting 1", start1);
//    events.add(event1);
//
//    ZonedDateTime start2 = ZonedDateTime.of(2025, 5, 6, 14, 0, 0, 0, NY_ZONE);
//    Event event2 = new Event("Meeting 2", start2);
//    events.add(event2);
//
//    String filePath = "test_multiple_events.ical";
//    testFiles.add(filePath);
//
//    String result = exporter.export(events, filePath, NY_ZONE);
//    String content = Files.readString(Paths.get(result));
//
//    assertTrue(content.contains("SUMMARY:Meeting 1"));
//    assertTrue(content.contains("SUMMARY:Meeting 2"));
//
//    int beginEventCount = content.split("BEGIN:VEVENT").length - 1;
//    assertEquals(2, beginEventCount);
//  }
//
//  @Test
//  public void testExportEmptyEventList() throws Exception {
//    List<Ievent> events = new ArrayList<>();
//
//    String filePath = "test_empty.ical";
//    testFiles.add(filePath);
//
//    String result = exporter.export(events, filePath, NY_ZONE);
//    String content = Files.readString(Paths.get(result));
//
//    assertTrue(content.contains("BEGIN:VCALENDAR"));
//    assertTrue(content.contains("END:VCALENDAR"));
//    assertTrue(content.contains("VERSION:2.0"));
//  }
//
//  @Test
//  public void testExportWithDescription() throws Exception {
//    List<Ievent> events = new ArrayList<>();
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
//    Event event = new Event("Meeting", start);
//    event.setDescription("Important quarterly review");
//    events.add(event);
//
//    String filePath = "test_description.ical";
//    testFiles.add(filePath);
//
//    String result = exporter.export(events, filePath, NY_ZONE);
//    String content = Files.readString(Paths.get(result));
//
//    assertTrue(content.contains("DESCRIPTION:Important quarterly review"));
//  }
//
//  @Test
//  public void testExportWithLocation() throws Exception {
//    List<Ievent> events = new ArrayList<>();
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
//    Event event = new Event("Meeting", start);
//    event.setLocation("Conference Room A");
//    events.add(event);
//
//    String filePath = "test_location.ical";
//    testFiles.add(filePath);
//
//    String result = exporter.export(events, filePath, NY_ZONE);
//    String content = Files.readString(Paths.get(result));
//
//    assertTrue(content.contains("LOCATION:Conference Room A"));
//  }
//
//  @Test
//  public void testExportWithPrivateStatus() throws Exception {
//    List<Ievent> events = new ArrayList<>();
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
//    Event event = new Event("Private Meeting", start);
//    event.setStatus(EventStatus.PRIVATE);
//    events.add(event);
//
//    String filePath = "test_private.ical";
//    testFiles.add(filePath);
//
//    String result = exporter.export(events, filePath, NY_ZONE);
//    String content = Files.readString(Paths.get(result));
//
//    assertTrue(content.contains("CLASS:PRIVATE"));
//  }
//
//  @Test
//  public void testExportWithPublicStatus() throws Exception {
//    List<Ievent> events = new ArrayList<>();
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
//    Event event = new Event("Public Meeting", start);
//    event.setStatus(EventStatus.PUBLIC);
//    events.add(event);
//
//    String filePath = "test_public.ical";
//    testFiles.add(filePath);
//
//    String result = exporter.export(events, filePath, NY_ZONE);
//    String content = Files.readString(Paths.get(result));
//
//    assertTrue(content.contains("CLASS:PUBLIC"));
//  }
//
//  @Test
//  public void testExportAllDayEvent() throws Exception {
//    List<Ievent> events = new ArrayList<>();
//    ZonedDateTime date = ZonedDateTime.of(2025, 5, 5, 0, 0, 0, 0, NY_ZONE);
//    Event event = Event.createAllDayEvent("Holiday", date);
//    events.add(event);
//
//    String filePath = "test_allday.ical";
//    testFiles.add(filePath);
//
//    String result = exporter.export(events, filePath, NY_ZONE);
//    String content = Files.readString(Paths.get(result));
//
//    assertTrue(content.contains("DTSTART;VALUE=DATE:20250505"));
//    assertTrue(content.contains("DTEND;VALUE=DATE:20250506"));
//  }
//
//  @Test
//  public void testExportWithSeriesId() throws Exception {
//    List<Ievent> events = new ArrayList<>();
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
//    Event event = new Event("Recurring Meeting", start);
//    event.setSeriesId("series-abc-123");
//    events.add(event);
//
//    String filePath = "test_series.ical";
//    testFiles.add(filePath);
//
//    String result = exporter.export(events, filePath, NY_ZONE);
//    String content = Files.readString(Paths.get(result));
//
//    assertTrue(content.contains("X-SERIES-ID:series-abc-123"));
//  }
//
//  @Test
//  public void testExportWithSpecialCharacters() throws Exception {
//    List<Ievent> events = new ArrayList<>();
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
//    Event event = new Event("Meeting, with; special\\chars", start);
//    event.setDescription("Description\nwith\nnewlines");
//    events.add(event);
//
//    String filePath = "test_special_chars.ical";
//    testFiles.add(filePath);
//
//    String result = exporter.export(events, filePath, NY_ZONE);
//    String content = Files.readString(Paths.get(result));
//
//    assertTrue(content.contains("SUMMARY:Meeting\\, with\\; special\\\\chars"));
//    assertTrue(content.contains("DESCRIPTION:Description\\nwith\\nnewlines"));
//  }
//
//  @Test
//  public void testExportWithTimezone() throws Exception {
//    List<Ievent> events = new ArrayList<>();
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TOKYO_ZONE);
//    Event event = new Event("Tokyo Meeting", start);
//    events.add(event);
//
//    String filePath = "test_timezone.ical";
//    testFiles.add(filePath);
//
//    String result = exporter.export(events, filePath, TOKYO_ZONE);
//    String content = Files.readString(Paths.get(result));
//
//    assertTrue(content.contains("X-WR-TIMEZONE:Asia/Tokyo"));
//    assertTrue(content.contains("DTSTART;TZID=Asia/Tokyo:"));
//  }
//
//  @Test
//  public void testExportContainsRequiredHeaders() throws Exception {
//    List<Ievent> events = new ArrayList<>();
//
//    String filePath = "test_headers.ical";
//    testFiles.add(filePath);
//
//    String result = exporter.export(events, filePath, NY_ZONE);
//    String content = Files.readString(Paths.get(result));
//
//    assertTrue(content.contains("VERSION:2.0"));
//    assertTrue(content.contains("PRODID:-//Calendar Application//EN"));
//    assertTrue(content.contains("CALSCALE:GREGORIAN"));
//    assertTrue(content.contains("METHOD:PUBLISH"));
//  }
//
//  @Test
//  public void testExportEventWithoutEndTime() throws Exception {
//    List<Ievent> events = new ArrayList<>();
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
//    Event event = new Event("No End Time", start);
//    events.add(event);
//
//    String filePath = "test_no_end.ical";
//    testFiles.add(filePath);
//
//    String result = exporter.export(events, filePath, NY_ZONE);
//    String content = Files.readString(Paths.get(result));
//
//    assertTrue(content.contains("DTSTART;TZID=America/New_York:20250505T100000"));
//    assertTrue(content.contains("SUMMARY:No End Time"));
//  }
//
//  @Test
//  public void testExportEventWithNullDescription() throws Exception {
//    List<Ievent> events = new ArrayList<>();
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
//    Event event = new Event("Meeting", start);
//    event.setDescription(null);
//    events.add(event);
//
//    String filePath = "test_null_desc.ical";
//    testFiles.add(filePath);
//
//    String result = exporter.export(events, filePath, NY_ZONE);
//    String content = Files.readString(Paths.get(result));
//
//    assertTrue(content.contains("SUMMARY:Meeting"));
//  }
//
//  @Test
//  public void testExportEventWithEmptyDescription() throws Exception {
//    List<Ievent> events = new ArrayList<>();
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
//    Event event = new Event("Meeting", start);
//    event.setDescription("");
//    events.add(event);
//
//    String filePath = "test_empty_desc.ical";
//    testFiles.add(filePath);
//
//    String result = exporter.export(events, filePath, NY_ZONE);
//    String content = Files.readString(Paths.get(result));
//
//    assertTrue(content.contains("SUMMARY:Meeting"));
//  }
//
//  @Test
//  public void testExportWithAllProperties() throws Exception {
//    List<Ievent> events = new ArrayList<>();
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
//    ZonedDateTime end = ZonedDateTime.of(2025, 5, 5, 11, 0, 0, 0, NY_ZONE);
//    Event event = new Event("Complete Event", start);
//    event.setEndDateTime(end);
//    event.setDescription("Full description");
//    event.setLocation("Office");
//    event.setStatus(EventStatus.PRIVATE);
//    event.setSeriesId("series-123");
//    events.add(event);
//
//    String filePath = "test_complete.ical";
//    testFiles.add(filePath);
//
//    String result = exporter.export(events, filePath, NY_ZONE);
//    String content = Files.readString(Paths.get(result));
//
//    assertTrue(content.contains("SUMMARY:Complete Event"));
//    assertTrue(content.contains("DESCRIPTION:Full description"));
//    assertTrue(content.contains("LOCATION:Office"));
//    assertTrue(content.contains("CLASS:PRIVATE"));
//    assertTrue(content.contains("X-SERIES-ID:series-123"));
//  }
//
//  @Test(expected = Exception.class)
//  public void testExportToInvalidPath() throws Exception {
//    List<Ievent> events = new ArrayList<>();
//    exporter.export(events, "/invalid/path/file.ical", NY_ZONE);
//  }
//
//  @Test
//  public void testExportAbsolutePath() throws Exception {
//    List<Ievent> events = new ArrayList<>();
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
//    events.add(new Event("Test", start));
//
//    String filePath = "test_absolute_path.ical";
//    testFiles.add(filePath);
//
//    String result = exporter.export(events, filePath, NY_ZONE);
//    assertTrue(Paths.get(result).isAbsolute());
//    assertTrue(Files.exists(Paths.get(result)));
//  }
//
//  @Test
//  public void testExportUniqueUIDs() throws Exception {
//    List<Ievent> events = new ArrayList<>();
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
//    events.add(new Event("Event 1", start));
//    events.add(new Event("Event 2", start.plusHours(1)));
//    events.add(new Event("Event 3", start.plusHours(2)));
//
//    String filePath = "test_unique_uids.ical";
//    testFiles.add(filePath);
//
//    String result = exporter.export(events, filePath, NY_ZONE);
//    String content = Files.readString(Paths.get(result));
//
//    int uidCount = content.split("UID:").length - 1;
//    assertEquals(3, uidCount);
//  }
//
//  @Test
//  public void testExportWithNullLocation() throws Exception {
//    List<Ievent> events = new ArrayList<>();
//    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
//    Event event = new Event("Meeting", start);
//    event.setLocation(null);
//    events.add(event);
//
//    String filePath = "test_null_location.ical";
//    testFiles.add(filePath);
//
//    String result = exporter.export(events, filePath, NY_ZONE);
//    assertTrue(Files.exists(Paths.get(result)));
//  }
//
//  @Test
//  public void testExportDateTimeFormatting() throws Exception {
//    List<Ievent> events = new ArrayList<>();
//    ZonedDateTime start = ZonedDateTime.of(2025, 12, 25, 9, 30, 0, 0, NY_ZONE);
//    ZonedDateTime end = ZonedDateTime.of(2025, 12, 25, 10, 45, 0, 0, NY_ZONE);
//    Event event = new Event("Christmas Meeting", start);
//    event.setEndDateTime(end);
//    events.add(event);
//
//    String filePath = "test_datetime_format.ical";
//    testFiles.add(filePath);
//
//    String result = exporter.export(events, filePath, NY_ZONE);
//    String content = Files.readString(Paths.get(result));
//
//    assertTrue(content.contains("20251225T093000"));
//    assertTrue(content.contains("20251225T104500"));
//  }
//}
