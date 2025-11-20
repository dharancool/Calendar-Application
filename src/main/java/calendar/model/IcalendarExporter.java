package calendar.model;

import java.time.ZoneId;
import java.util.List;

/**
 * Interface for exporting calendars in different formats.
 * Follows the Strategy pattern to allow different export implementations.
 */
public interface IcalendarExporter {

  /**
   * Exports a list of events to a file.
   *
   * @param events    the events to export
   * @param filePath  the path where the file should be saved
   * @param timezone  the timezone of the calendar
   * @return the absolute path of the created file
   * @throws Exception if export fails
   */
  String export(List<Ievent> events, String filePath, ZoneId timezone) throws Exception;
}
