package calendar.model;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

/**
 * Exports calendar events to iCal format (RFC 5545).
 * Compatible with Google Calendar and other calendar applications.
 * Design rationale:
 * - Follows iCal RFC 5545 specification
 * - Generates unique UIDs for each event
 * - Handles timezone information correctly
 * - Supports recurring events through series ID
 */
public class IcalExporter implements IcalendarExporter {
  private static final DateTimeFormatter ICAL_DATETIME_FORMAT =
      DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");
  private static final DateTimeFormatter ICAL_DATE_FORMAT =
      DateTimeFormatter.ofPattern("yyyyMMdd");

  @Override
  public String export(List<Ievent> events, String filePath, ZoneId timezone) throws Exception {
    Path path = Paths.get(filePath);
    try (BufferedWriter writer = Files.newBufferedWriter(path)) {

      writer.write("BEGIN:VCALENDAR\r\n");
      writer.write("VERSION:2.0\r\n");
      writer.write("PRODID:-//Calendar Application//EN\r\n");
      writer.write("CALSCALE:GREGORIAN\r\n");
      writer.write("METHOD:PUBLISH\r\n");
      writer.write("X-WR-TIMEZONE:" + timezone.getId() + "\r\n");


      for (Ievent event : events) {
        writeEvent(writer, event, timezone);
      }


      writer.write("END:VCALENDAR\r\n");
    } catch (IOException e) {
      throw new Exception("Failed to export calendar: " + e.getMessage(), e);
    }
    return path.toAbsolutePath().toString();
  }

  private void writeEvent(BufferedWriter writer, Ievent event, ZoneId timezone)
      throws IOException {
    writer.write("BEGIN:VEVENT\r\n");


    String uid = UUID.randomUUID().toString() + "@calendar.app";
    writer.write("UID:" + uid + "\r\n");


    ZonedDateTime now = ZonedDateTime.now(timezone);
    writer.write("DTSTAMP:" + formatDateTime(now) + "\r\n");


    if (event.isAllDayEvent()) {
      writer.write("DTSTART;VALUE=DATE:"
          + formatDate(event.getStartDateTime()) + "\r\n");
    } else {
      writer.write("DTSTART;TZID=" + timezone.getId() + ":"
          + formatDateTime(event.getStartDateTime()) + "\r\n");
    }


    if (event.getEndDateTime() != null) {
      if (event.isAllDayEvent()) {

        writer.write("DTEND;VALUE=DATE:"
            + formatDate(event.getEndDateTime().plusDays(1)) + "\r\n");
      } else {
        writer.write("DTEND;TZID=" + timezone.getId() + ":"
            + formatDateTime(event.getEndDateTime()) + "\r\n");
      }
    }


    writer.write("SUMMARY:" + escapeIcalText(event.getSubject()) + "\r\n");


    if (event.getDescription() != null && !event.getDescription().isEmpty()) {
      writer.write("DESCRIPTION:" + escapeIcalText(event.getDescription()) + "\r\n");
    }


    if (event.getLocation() != null && !event.getLocation().isEmpty()) {
      writer.write("LOCATION:" + escapeIcalText(event.getLocation()) + "\r\n");
    }


    if (event.getStatus() == EventStatus.PRIVATE) {
      writer.write("CLASS:PRIVATE\r\n");
    } else {
      writer.write("CLASS:PUBLIC\r\n");
    }


    if (event.getSeriesId() != null) {
      writer.write("X-SERIES-ID:" + event.getSeriesId() + "\r\n");
    }

    writer.write("END:VEVENT\r\n");
  }

  private String formatDateTime(ZonedDateTime dateTime) {
    return dateTime.format(ICAL_DATETIME_FORMAT);
  }

  private String formatDate(ZonedDateTime dateTime) {
    return dateTime.format(ICAL_DATE_FORMAT);
  }

  private String escapeIcalText(String text) {
    if (text == null) {
      return "";
    }

    return text.replace("\\", "\\\\")
        .replace(",", "\\,")
        .replace(";", "\\;")
        .replace("\n", "\\n");
  }
}
