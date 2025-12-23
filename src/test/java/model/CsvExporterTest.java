package model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import calendar.model.CsvExporter;
import calendar.model.Event;
import calendar.model.EventStatus;
import calendar.model.Ievent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Comprehensive test suite for CsvExporter class.
 * Tests Google Calendar-compatible CSV format export functionality.
 */
public class CsvExporterTest {
  private CsvExporter exporter;
  private List<String> testFiles;
  private static final ZoneId NY_ZONE = ZoneId.of("America/New_York");
  private static final ZoneId TOKYO_ZONE = ZoneId.of("Asia/Tokyo");

  /**
   * Sets up the test environment before each test case.
   */
  @Before
  public void setUp() {
    exporter = new CsvExporter();
    testFiles = new ArrayList<>();
  }

  /**
   * Cleans up test files after each test case.
   */
  @After
  public void tearDown() {
    for (String file : testFiles) {
      try {
        Files.deleteIfExists(Paths.get(file));
      } catch (IOException e) {
        // Ignore cleanup errors
      }
    }
  }

  @Test
  public void testExportSingleEvent() throws Exception {
    List<Ievent> events = new ArrayList<>();
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
    ZonedDateTime end = ZonedDateTime.of(2025, 5, 5, 11, 0, 0, 0, NY_ZONE);
    Event event = new Event("Meeting", start);
    event.setEndDateTime(end);
    events.add(event);

    String filePath = "test_single_event.csv";
    testFiles.add(filePath);

    String result = exporter.export(events, filePath, NY_ZONE);
    assertTrue(Files.exists(Paths.get(result)));

    String content = Files.readString(Paths.get(result));
    assertTrue(content.contains("Subject,Start Date,Start Time,End Date,End Time,All Day Event"));
    assertTrue(content.contains("Meeting"));
    assertTrue(content.contains("05/05/2025"));
    assertTrue(content.toLowerCase().contains("10:00 am"));
    assertTrue(content.toLowerCase().contains("11:00 am"));
    assertTrue(content.contains("False"));
  }

  @Test
  public void testExportMultipleEvents() throws Exception {
    List<Ievent> events = new ArrayList<>();

    ZonedDateTime start1 = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
    ZonedDateTime end1 = ZonedDateTime.of(2025, 5, 5, 11, 0, 0, 0, NY_ZONE);
    Event event1 = new Event("Meeting 1", start1);
    event1.setEndDateTime(end1);
    events.add(event1);

    ZonedDateTime start2 = ZonedDateTime.of(2025, 5, 6, 14, 0, 0, 0, NY_ZONE);
    ZonedDateTime end2 = ZonedDateTime.of(2025, 5, 6, 15, 30, 0, 0, NY_ZONE);
    Event event2 = new Event("Meeting 2", start2);
    event2.setEndDateTime(end2);
    events.add(event2);

    String filePath = "test_multiple_events.csv";
    testFiles.add(filePath);

    String result = exporter.export(events, filePath, NY_ZONE);
    String content = Files.readString(Paths.get(result));

    assertTrue(content.contains("Meeting 1"));
    assertTrue(content.contains("Meeting 2"));
    assertTrue(content.contains("05/05/2025"));
    assertTrue(content.contains("05/06/2025"));
    assertTrue(content.toLowerCase().contains("02:00 pm"));
    assertTrue(content.toLowerCase().contains("03:30 pm"));
  }

  @Test
  public void testExportEmptyEventList() throws Exception {
    List<Ievent> events = new ArrayList<>();

    String filePath = "test_empty.csv";
    testFiles.add(filePath);

    String result = exporter.export(events, filePath, NY_ZONE);
    String content = Files.readString(Paths.get(result));

    assertTrue(content.contains("Subject,Start Date,Start Time,End Date,End Time,All Day Event"));
    assertEquals(1, content.split("\n").length);
  }

  @Test
  public void testExportWithDescription() throws Exception {
    List<Ievent> events = new ArrayList<>();
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
    Event event = new Event("Meeting", start);
    event.setDescription("Important quarterly review");
    events.add(event);

    String filePath = "test_description.csv";
    testFiles.add(filePath);

    String result = exporter.export(events, filePath, NY_ZONE);
    String content = Files.readString(Paths.get(result));

    assertTrue(content.contains("Important quarterly review"));
  }

  @Test
  public void testExportWithLocation() throws Exception {
    List<Ievent> events = new ArrayList<>();
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
    Event event = new Event("Meeting", start);
    event.setLocation("Conference Room A");
    events.add(event);

    String filePath = "test_location.csv";
    testFiles.add(filePath);

    String result = exporter.export(events, filePath, NY_ZONE);
    String content = Files.readString(Paths.get(result));

    assertTrue(content.contains("Conference Room A"));
  }

  @Test
  public void testExportWithPrivateStatus() throws Exception {
    List<Ievent> events = new ArrayList<>();
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
    Event event = new Event("Private Meeting", start);
    event.setStatus(EventStatus.PRIVATE);
    events.add(event);

    String filePath = "test_private.csv";
    testFiles.add(filePath);

    String result = exporter.export(events, filePath, NY_ZONE);
    String content = Files.readString(Paths.get(result));

    assertTrue(content.trim().endsWith("True"));
  }

  @Test
  public void testExportWithPublicStatus() throws Exception {
    List<Ievent> events = new ArrayList<>();
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
    Event event = new Event("Public Meeting", start);
    event.setStatus(EventStatus.PUBLIC);
    events.add(event);

    String filePath = "test_public.csv";
    testFiles.add(filePath);

    String result = exporter.export(events, filePath, NY_ZONE);
    String content = Files.readString(Paths.get(result));

    String[] lines = content.split("\n");
    assertTrue(lines[lines.length - 1].trim().endsWith("False"));
  }

  @Test
  public void testExportAllDayEvent() throws Exception {
    List<Ievent> events = new ArrayList<>();
    ZonedDateTime date = ZonedDateTime.of(2025, 5, 5, 0, 0, 0, 0, NY_ZONE);
    Event event = Event.createAllDayEvent("Holiday", date);
    events.add(event);

    String filePath = "test_allday.csv";
    testFiles.add(filePath);

    String result = exporter.export(events, filePath, NY_ZONE);
    String content = Files.readString(Paths.get(result));

    assertTrue(content.contains("Holiday"));
    assertTrue(content.contains("True,"));
    assertTrue(content.toLowerCase().contains("08:00 am"));
    assertTrue(content.toLowerCase().contains("05:00 pm"));
  }

  @Test
  public void testExportWithCommasInFields() throws Exception {
    List<Ievent> events = new ArrayList<>();
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
    Event event = new Event("Meeting, with, commas", start);
    event.setDescription("Description, with, commas");
    event.setLocation("Room 1, Building A");
    events.add(event);

    String filePath = "test_commas.csv";
    testFiles.add(filePath);

    String result = exporter.export(events, filePath, NY_ZONE);
    String content = Files.readString(Paths.get(result));

    assertTrue(content.contains("\"Meeting, with, commas\""));
    assertTrue(content.contains("\"Description, with, commas\""));
    assertTrue(content.contains("\"Room 1, Building A\""));
  }

  @Test
  public void testExportWithQuotesInFields() throws Exception {
    List<Ievent> events = new ArrayList<>();
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
    Event event = new Event("Test \"Event\"", start);
    event.setDescription("Description with \"quotes\"");
    events.add(event);

    String filePath = "test_quotes.csv";
    testFiles.add(filePath);

    String result = exporter.export(events, filePath, NY_ZONE);
    String content = Files.readString(Paths.get(result));

    assertTrue(content.contains("\"Test \"\"Event\"\"\""));
    assertTrue(content.contains("\"Description with \"\"quotes\"\"\""));
  }

  @Test
  public void testExportWithNewlinesInFields() throws Exception {
    List<Ievent> events = new ArrayList<>();
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
    Event event = new Event("Multiline Event", start);
    event.setDescription("Line1\nLine2\nLine3");
    event.setLocation("Room\n101");
    events.add(event);

    String filePath = "test_newlines.csv";
    testFiles.add(filePath);

    String result = exporter.export(events, filePath, NY_ZONE);
    String content = Files.readString(Paths.get(result));

    assertTrue(content.contains("\"Line1\nLine2\nLine3\""));
    assertTrue(content.contains("\"Room\n101\""));
  }

  @Test
  public void testExportEventWithoutEndTime() throws Exception {
    List<Ievent> events = new ArrayList<>();
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
    Event event = new Event("No End Time", start);
    events.add(event);

    String filePath = "test_no_end.csv";
    testFiles.add(filePath);

    String result = exporter.export(events, filePath, NY_ZONE);
    String content = Files.readString(Paths.get(result));

    assertTrue(content.contains("No End Time"));
    assertTrue(content.contains(",,False"));
  }

  @Test
  public void testExportEventWithNullDescription() throws Exception {
    List<Ievent> events = new ArrayList<>();
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
    Event event = new Event("Meeting", start);
    event.setDescription(null);
    event.setLocation("Office");
    events.add(event);

    String filePath = "test_null_desc.csv";
    testFiles.add(filePath);

    String result = exporter.export(events, filePath, NY_ZONE);
    String content = Files.readString(Paths.get(result));

    assertTrue(content.contains("Meeting"));
    assertTrue(content.contains(",Office,"));
  }

  @Test
  public void testExportEventWithEmptyDescription() throws Exception {
    List<Ievent> events = new ArrayList<>();
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
    Event event = new Event("Meeting", start);
    event.setDescription("");
    event.setLocation("");
    events.add(event);

    String filePath = "test_empty_desc.csv";
    testFiles.add(filePath);

    String result = exporter.export(events, filePath, NY_ZONE);
    assertTrue(Files.exists(Paths.get(result)));
  }

  @Test
  public void testExportWithAllProperties() throws Exception {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
    ZonedDateTime end = ZonedDateTime.of(2025, 5, 5, 11, 0, 0, 0, NY_ZONE);
    Event event = new Event("Complete Event", start);
    event.setEndDateTime(end);
    event.setDescription("Full description");
    event.setLocation("Office");
    event.setStatus(EventStatus.PRIVATE);

    List<Ievent> events = new ArrayList<>();
    events.add(event);

    String filePath = "test_complete.csv";
    testFiles.add(filePath);

    String result = exporter.export(events, filePath, NY_ZONE);
    String content = Files.readString(Paths.get(result));

    assertTrue(content.contains("Complete Event"));
    assertTrue(content.contains("Full description"));
    assertTrue(content.contains("Office"));
    assertTrue(content.trim().endsWith("True"));
  }


  @Test(expected = Exception.class)
  public void testExportToInvalidPath() throws Exception {
    List<Ievent> events = new ArrayList<>();
    exporter.export(events, "/invalid/path/file.csv", NY_ZONE);
  }

  @Test
  public void testExportAbsolutePath() throws Exception {
    List<Ievent> events = new ArrayList<>();
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
    events.add(new Event("Test", start));

    String filePath = "test_absolute_path.csv";
    testFiles.add(filePath);

    String result = exporter.export(events, filePath, NY_ZONE);
    assertTrue(Paths.get(result).isAbsolute());
    assertTrue(Files.exists(Paths.get(result)));
  }

  @Test
  public void testExportWithSpecialCharactersCombination() throws Exception {
    List<Ievent> events = new ArrayList<>();
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
    Event event = new Event("Event, with \"quotes\" and\nnewlines", start);
    event.setDescription("Complex, \"description\"\nwith everything");
    events.add(event);

    String filePath = "test_special_combo.csv";
    testFiles.add(filePath);

    String result = exporter.export(events, filePath, NY_ZONE);
    String content = Files.readString(Paths.get(result));

    assertTrue(content.contains("\"Event, with \"\"quotes\"\" and\nnewlines\""));
    assertTrue(content.contains("\"Complex, \"\"description\"\"\nwith everything\""));
  }

  @Test
  public void testExportWithDifferentTimezone() throws Exception {
    List<Ievent> events = new ArrayList<>();
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TOKYO_ZONE);
    Event event = new Event("Tokyo Meeting", start);
    events.add(event);

    String filePath = "test_tokyo.csv";
    testFiles.add(filePath);

    String result = exporter.export(events, filePath, TOKYO_ZONE);
    String content = Files.readString(Paths.get(result));

    assertTrue(content.contains("Tokyo Meeting"));
    assertTrue(content.toLowerCase().contains("10:00 am"));
  }

  @Test
  public void testExportHeaderFormat() throws Exception {
    List<Ievent> events = new ArrayList<>();

    String filePath = "test_header.csv";
    testFiles.add(filePath);

    String result = exporter.export(events, filePath, NY_ZONE);
    String content = Files.readString(Paths.get(result));

    String[] lines = content.split("\n");
    assertEquals(
        "Subject,Start Date,Start Time,End Date,"
            +
            "End Time,All Day Event,Description,Location,Private",
        lines[0]);
  }

  @Test
  public void testExportDateTimeFormatting() throws Exception {
    List<Ievent> events = new ArrayList<>();
    ZonedDateTime start = ZonedDateTime.of(2025, 12, 25, 9, 30, 0, 0, NY_ZONE);
    ZonedDateTime end = ZonedDateTime.of(2025, 12, 25, 22, 45, 0, 0, NY_ZONE);
    Event event = new Event("Christmas Meeting", start);
    event.setEndDateTime(end);
    events.add(event);

    String filePath = "test_datetime_format.csv";
    testFiles.add(filePath);

    String result = exporter.export(events, filePath, NY_ZONE);
    String content = Files.readString(Paths.get(result));

    assertTrue(content.contains("12/25/2025"));
    assertTrue(content.toLowerCase().contains("09:30 am"));
    assertTrue(content.toLowerCase().contains("10:45 pm"));
  }

  @Test
  public void testExportEventsPreserveOrder() throws Exception {
    List<Ievent> events = new ArrayList<>();
    for (int i = 1; i <= 5; i++) {
      ZonedDateTime start = ZonedDateTime.of(2025, 5, i, 10, 0, 0, 0, NY_ZONE);
      events.add(new Event("Event " + i, start));
    }

    String filePath = "test_order.csv";
    testFiles.add(filePath);

    String result = exporter.export(events, filePath, NY_ZONE);
    String content = Files.readString(Paths.get(result));

    String[] lines = content.split("\n");
    for (int i = 1; i <= 5; i++) {
      assertTrue(lines[i].contains("Event " + i));
    }
  }

  @Test
  public void testEscapeCsvWithNullValue() throws Exception {
    List<Ievent> events = new ArrayList<>();
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
    Event event = new Event("Test", start);
    event.setDescription(null);
    event.setLocation(null);
    events.add(event);

    String filePath = "test_null_escape.csv";
    testFiles.add(filePath);

    String result = exporter.export(events, filePath, NY_ZONE);
    String content = Files.readString(Paths.get(result));


    assertTrue(content.contains(",,False"));
  }
}
