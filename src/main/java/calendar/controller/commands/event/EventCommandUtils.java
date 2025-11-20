package calendar.controller.commands.event;

import calendar.controller.CommandContext;
import calendar.model.EventProperty;
import calendar.model.EventStatus;
import calendar.model.Ievent;
import java.time.DayOfWeek;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeParseException;
import java.util.HashSet;
import java.util.Set;

/**
 * Utility class for shared event command functionality.
 */
public final class EventCommandUtils {

  private EventCommandUtils() {
    // Utility class
  }

  /**
   * Parses day-of-week codes (MTWRFSU) into a set of DayOfWeek.
   */
  public static Set<DayOfWeek> parseDaysOfWeek(String daysStr) {
    Set<DayOfWeek> days = new HashSet<>();
    for (char c : daysStr.toCharArray()) {
      switch (c) {
        case 'M':
          days.add(DayOfWeek.MONDAY);
          break;
        case 'T':
          days.add(DayOfWeek.TUESDAY);
          break;
        case 'W':
          days.add(DayOfWeek.WEDNESDAY);
          break;
        case 'R':
          days.add(DayOfWeek.THURSDAY);
          break;
        case 'F':
          days.add(DayOfWeek.FRIDAY);
          break;
        case 'S':
          days.add(DayOfWeek.SATURDAY);
          break;
        case 'U':
          days.add(DayOfWeek.SUNDAY);
          break;
        default:
          throw new IllegalArgumentException("Invalid day code: " + c);
      }
    }
    return days;
  }

  /**
   * Applies a property change to an event.
   */
  public static void applyPropertyChange(Ievent event, String propertyStr,
                                         String newValue, CommandContext context) {
    try {
      EventProperty property = EventProperty.valueOf(propertyStr.toUpperCase());
      ZoneId timezone = context.getActiveTimezone();

      switch (property) {
        case SUBJECT:
          event.setSubject(newValue);
          break;
        case START:
          ZonedDateTime newStart = ZonedDateTime.parse(newValue,
              CommandContext.DATETIME_FORMAT.withZone(timezone));
          event.setStartDateTime(newStart);
          break;
        case END:
          ZonedDateTime newEnd = ZonedDateTime.parse(newValue,
              CommandContext.DATETIME_FORMAT.withZone(timezone));
          event.setEndDateTime(newEnd);
          break;
        case DESCRIPTION:
          event.setDescription(newValue);
          break;
        case LOCATION:
          event.setLocation(newValue);
          break;
        case STATUS:
          EventStatus status = newValue.equalsIgnoreCase("private")
              ? EventStatus.PRIVATE : EventStatus.PUBLIC;
          event.setStatus(status);
          break;
        default:
          throw new IllegalArgumentException("Invalid property " + propertyStr);
      }
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("Invalid property: " + propertyStr);
    } catch (DateTimeParseException e) {
      throw new IllegalArgumentException("Invalid date/time format: " + newValue);
    }
  }

  /**
   * Generates a new series ID.
   */
  public static String generateSeriesId(CommandContext context) {
    context.incrementSeriesCounter();
    return "series-" + context.getSeriesCounter();
  }
}
