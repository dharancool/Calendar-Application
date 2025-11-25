package model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import calendar.model.Calendar;
import calendar.model.Event;
import calendar.model.EventStatus;
import calendar.model.ExportFormat;
import calendar.model.Ievent;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Additional tests for Calendar export functionality.
 * Covers the export(String), exportToIcal(String), and related methods.
 */
public class CalendarExportTest {
  private Calendar calendar;
  private static final ZoneId TIMEZONE = ZoneId.of("America/New_York");
  private static final ZoneId TOKYO_ZONE = ZoneId.of("Asia/Tokyo");

  /**
   * the setup for the tests.
   */
  @Before
  public void setUp() {
    // Calendar constructor takes (String name, String timezone)
    calendar = new Calendar("TestCalendar", "America/New_York");
  }

  /**
   * the cleanup for the tests.
   */
  @After
  public void tearDown() {
    // Clean up test files
    String[] filesToDelete = {
        "test_export.csv", "test_export.ical", "test_export.ics",
        "test_auto_csv.csv", "test_auto_ical.ical", "test_auto_ics.ics",
        "test_empty.csv", "test_empty.ical", "test_special.csv",
        "test_allday.csv", "test_allday.ical", "test_timezone.ical",
        "test_private.csv", "test_tokyo.ical"
    };
    for (String file : filesToDelete) {
      new File(file).delete();
    }
  }

  // ==================== exportToIcal Tests ====================

  @Test
  public void testExportToIcalSuccess() throws Exception {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    Event event = new Event("Test Event", start);
    event.setEndDateTime(start.plusHours(1));
    calendar.addEvent(event);

    String path = calendar.exportToIcal("test_export.ical");

    assertTrue(new File(path).exists());
    String content = Files.readString(Paths.get(path));
    assertTrue(content.contains("BEGIN:VCALENDAR"));
    assertTrue(content.contains("SUMMARY:Test Event"));
    assertTrue(content.contains("END:VCALENDAR"));
  }

  @Test
  public void testExportToIcalWithIcsExtension() throws Exception {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    Event event = new Event("ICS Test", start);
    calendar.addEvent(event);

    String path = calendar.exportToIcal("test_export.ics");

    assertTrue(new File(path).exists());
    String content = Files.readString(Paths.get(path));
    assertTrue(content.contains("SUMMARY:ICS Test"));
  }

  @Test
  public void testExportToIcalEmptyCalendar() throws Exception {
    String path = calendar.exportToIcal("test_empty.ical");

    assertTrue(new File(path).exists());
    String content = Files.readString(Paths.get(path));
    assertTrue(content.contains("BEGIN:VCALENDAR"));
    assertTrue(content.contains("END:VCALENDAR"));
    assertFalse(content.contains("BEGIN:VEVENT"));
  }

  @Test
  public void testExportToIcalMultipleEvents() throws Exception {
    ZonedDateTime start1 = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    ZonedDateTime start2 = ZonedDateTime.of(2025, 5, 6, 14, 0, 0, 0, TIMEZONE);

    calendar.addEvent(new Event("Event 1", start1));
    calendar.addEvent(new Event("Event 2", start2));

    String path = calendar.exportToIcal("test_export.ical");

    String content = Files.readString(Paths.get(path));
    assertTrue(content.contains("SUMMARY:Event 1"));
    assertTrue(content.contains("SUMMARY:Event 2"));
  }

  @Test
  public void testExportToIcalWithAllDayEvent() throws Exception {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 0, 0, 0, 0, TIMEZONE);
    Event event = Event.createAllDayEvent("All Day", start);
    calendar.addEvent(event);

    String path = calendar.exportToIcal("test_allday.ical");

    String content = Files.readString(Paths.get(path));
    assertTrue(content.contains("DTSTART;VALUE=DATE:"));
    assertTrue(content.contains("SUMMARY:All Day"));
  }

  // ==================== export(String) Auto-Detection Tests ====================

  @Test
  public void testExportAutoDetectCsv() throws Exception {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    calendar.addEvent(new Event("Auto CSV", start));

    String path = calendar.export("test_auto_csv.csv");

    assertTrue(new File(path).exists());
    String content = Files.readString(Paths.get(path));
    assertTrue(content.contains("Subject,Start Date"));
    assertTrue(content.contains("Auto CSV"));
  }

  @Test
  public void testExportAutoDetectIcal() throws Exception {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    calendar.addEvent(new Event("Auto ICAL", start));

    String path = calendar.export("test_auto_ical.ical");

    assertTrue(new File(path).exists());
    String content = Files.readString(Paths.get(path));
    assertTrue(content.contains("BEGIN:VCALENDAR"));
    assertTrue(content.contains("SUMMARY:Auto ICAL"));
  }

  @Test
  public void testExportAutoDetectIcs() throws Exception {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    calendar.addEvent(new Event("Auto ICS", start));

    String path = calendar.export("test_auto_ics.ics");

    assertTrue(new File(path).exists());
    String content = Files.readString(Paths.get(path));
    assertTrue(content.contains("BEGIN:VCALENDAR"));
    assertTrue(content.contains("SUMMARY:Auto ICS"));
  }

  // ==================== export with ExportFormat Tests ====================

  @Test
  public void testExportWithExportFormatCsv() throws Exception {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    calendar.addEvent(new Event("Format CSV", start));

    String path = calendar.export("test_export.csv", ExportFormat.CSV, TIMEZONE);

    assertTrue(new File(path).exists());
    String content = Files.readString(Paths.get(path));
    assertTrue(content.contains("Format CSV"));
  }

  @Test
  public void testExportWithExportFormatIcal() throws Exception {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    calendar.addEvent(new Event("Format ICAL", start));

    String path = calendar.export("test_export.ical", ExportFormat.ICAL, TIMEZONE);

    assertTrue(new File(path).exists());
    String content = Files.readString(Paths.get(path));
    assertTrue(content.contains("SUMMARY:Format ICAL"));
  }

  @Test
  public void testExportWithDifferentTimezone() throws Exception {
    // Create a calendar with Tokyo timezone - constructor takes (String name, String timezone)
    Calendar tokyoCalendar = new Calendar("TokyoCal", "Asia/Tokyo");
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TOKYO_ZONE);
    tokyoCalendar.addEvent(new Event("Tokyo Event", start));

    String path = tokyoCalendar.exportToIcal("test_tokyo.ical");

    assertTrue(new File(path).exists());
    String content = Files.readString(Paths.get(path));
    assertTrue(content.contains("X-WR-TIMEZONE:Asia/Tokyo"));
  }

  // ==================== exportToCsv Additional Tests ====================

  @Test
  public void testExportToCsvWithSpecialCharacters() throws Exception {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    Event event = new Event("Meeting: Q1, \"Review\"", start);
    event.setDescription("Description with\nnewline");
    event.setLocation("Room \"A\"");
    calendar.addEvent(event);

    String path = calendar.exportToCsv("test_special.csv");

    assertTrue(new File(path).exists());
    String content = Files.readString(Paths.get(path));
    // CSV should properly escape quotes and commas
    assertTrue(content.contains("\""));
  }

  @Test
  public void testExportToCsvWithAllDayEvent() throws Exception {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 0, 0, 0, 0, TIMEZONE);
    Event event = Event.createAllDayEvent("All Day Event", start);
    calendar.addEvent(event);

    String path = calendar.exportToCsv("test_allday.csv");

    String content = Files.readString(Paths.get(path));
    assertTrue(content.contains("All Day Event"));
    assertTrue(content.contains("True")); // All Day Event column
  }

  @Test
  public void testExportToCsvWithPrivateEvent() throws Exception {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    Event event = new Event("Private Meeting", start);
    event.setEndDateTime(start.plusHours(1));
    event.setStatus(EventStatus.PRIVATE);
    calendar.addEvent(event);

    String path = calendar.exportToCsv("test_private.csv");

    assertTrue(new File(path).exists());
    String content = Files.readString(Paths.get(path));
    assertTrue(content.contains("Private Meeting"));
    // The last column should be True for private
    assertTrue(content.contains("True"));
  }

  @Test
  public void testExportToCsvWithNullFields() throws Exception {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    Event event = new Event("Simple Event", start);
    // Leave description, location, endDateTime as null
    calendar.addEvent(event);

    String path = calendar.exportToCsv("test_export.csv");

    assertTrue(new File(path).exists());
    String content = Files.readString(Paths.get(path));
    assertTrue(content.contains("Simple Event"));
    assertTrue(content.contains(",,")); // Empty fields
  }

  // ==================== Error Cases ====================

  @Test
  public void testExportToInvalidPath() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    calendar.addEvent(new Event("Test", start));

    try {
      calendar.exportToCsv("/nonexistent/path/that/does/not/exist/file.csv");
      fail("Should throw exception for invalid path");
    } catch (Exception e) {
      // Expected - either IOException or wrapped exception
      assertTrue(e.getMessage() != null);
    }
  }

  @Test
  public void testExportEmptyCalendarToCsv() throws Exception {
    String path = calendar.exportToCsv("test_empty.csv");

    assertTrue(new File(path).exists());
    String content = Files.readString(Paths.get(path));
    // Should have header but no data rows
    assertTrue(content.contains("Subject,Start Date"));
  }
}