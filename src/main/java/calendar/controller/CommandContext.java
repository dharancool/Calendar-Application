package calendar.controller;

import calendar.model.EventSeries;
import calendar.model.IcalendarManager;
import calendar.view.IcalendarView;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * Context object that holds shared dependencies for all commands.
 * This follows the Dependency Injection principle and reduces coupling.
 */
public class CommandContext {
  private final IcalendarManager calendarManager;
  private final IcalendarView view;
  private final Map<String, EventSeries> seriesMap;
  private int seriesCounter;

  public static final DateTimeFormatter DATE_FORMAT =
      DateTimeFormatter.ofPattern("yyyy-MM-dd");
  public static final DateTimeFormatter DATETIME_FORMAT =
      DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

  /**
   * Constructor for CommandContext.
   *
   * @param calendarManager the calendar manager
   * @param view            the view for displaying messages
   * @param seriesMap       map of event series
   */
  public CommandContext(IcalendarManager calendarManager, IcalendarView view,
                        Map<String, EventSeries> seriesMap) {
    this.calendarManager = calendarManager;
    this.view = view;
    this.seriesMap = seriesMap;
    this.seriesCounter = 0;
  }

  public IcalendarManager getCalendarManager() {
    return calendarManager;
  }

  public IcalendarView getView() {
    return view;
  }

  public Map<String, EventSeries> getSeriesMap() {
    return seriesMap;
  }

  public int getSeriesCounter() {
    return seriesCounter;
  }

  /**
   * for incrementing series counter.
   */
  public void incrementSeriesCounter() {
    seriesCounter++;
  }

  /**
   * Gets the active timezone from the current calendar.
   *
   * @return the timezone of the active calendar
   */
  public ZoneId getActiveTimezone() {
    String activeCalendarName = calendarManager.getActiveCalendarName();
    if (activeCalendarName == null) {
      throw new IllegalArgumentException("No calendar is currently active.");
    }
    return calendarManager.getCalendarTimezone(activeCalendarName);
  }
}
