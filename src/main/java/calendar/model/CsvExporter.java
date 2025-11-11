package calendar.model;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Exports calendar events to CSV format compatible with Google Calendar.
 */
public class CsvExporter implements IcalendarExporter {
  private static final DateTimeFormatter CSV_DATE_FORMAT =
      DateTimeFormatter.ofPattern("MM/dd/yyyy");
  private static final DateTimeFormatter CSV_TIME_FORMAT =
      DateTimeFormatter.ofPattern("hh:mm a");

  @Override
  public String export(List<Ievent> events, String filePath, ZoneId timezone) throws Exception {
    Path path = Paths.get(filePath);
    try (BufferedWriter writer = Files.newBufferedWriter(path)) {
      writer.write("Subject,Start Date,Start Time,End Date,End Time,All Day Event,"
          + "Description,Location,Private\n");
      for (Ievent event : events) {
        writer.write(formatEventAsCsv(event));
        writer.newLine();
      }
    } catch (IOException e) {
      throw new Exception("Failed to export calendar: " + e.getMessage(), e);
    }
    return path.toAbsolutePath().toString();
  }

  private String formatEventAsCsv(Ievent event) {
    StringBuilder sb = new StringBuilder();
    sb.append(escapeCsv(event.getSubject())).append(",");
    sb.append(event.getStartDateTime().format(CSV_DATE_FORMAT)).append(",");
    sb.append(event.getStartDateTime().format(CSV_TIME_FORMAT)).append(",");
    if (event.getEndDateTime() != null) {
      sb.append(event.getEndDateTime().format(CSV_DATE_FORMAT)).append(",");
      sb.append(event.getEndDateTime().format(CSV_TIME_FORMAT)).append(",");
    } else {
      sb.append(",,");
    }
    sb.append(event.isAllDayEvent() ? "True" : "False").append(",");
    sb.append(escapeCsv(event.getDescription())).append(",");
    sb.append(escapeCsv(event.getLocation())).append(",");
    sb.append(event.getStatus() == EventStatus.PRIVATE ? "True" : "False");
    return sb.toString();
  }

  private String escapeCsv(String value) {
    if (value == null) {
      return "";
    }
    if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
      return "\"" + value.replace("\"", "\"\"") + "\"";
    }
    return value;
  }
}
