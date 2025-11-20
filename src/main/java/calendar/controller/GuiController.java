package calendar.controller;

import calendar.model.Event;
import calendar.model.EventSeries;
import calendar.model.ExportFormat;
import calendar.model.Icalendar;
import calendar.model.IcalendarManager;
import calendar.model.Ievent;
import calendar.view.CalendarGuiView;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Controller for the GUI view of the calendar application.
 * Bridges between the GUI view and the model following MVC architecture.
 * Handles all user interactions from the GUI and updates the view accordingly.
 */
public class GuiController {
  private final IcalendarManager calendarManager;
  private final Map<String, EventSeries> seriesMap;
  private CalendarGuiView view;

  /**
   * Creates a new GUI controller.
   *
   * @param calendarManager the calendar manager for handling multiple calendars
   */
  public GuiController(IcalendarManager calendarManager) {
    this.calendarManager = calendarManager;
    this.seriesMap = new HashMap<>();
  }

  /**
   * Sets the view for this controller.
   *
   * @param view the GUI view
   */
  public void setView(CalendarGuiView view) {
    this.view = view;
  }

  /**
   * Starts the GUI controller.
   */
  public void start() {
    // Initialize with a default calendar if none exists
    if (!hasActiveCalendar()) {
      try {
        ZoneId systemTimezone = ZoneId.systemDefault();
        calendarManager.createCalendar("Default", systemTimezone);
        calendarManager.setActiveCalendar("Default");
        view.updateActiveCalendarDisplay("Default", systemTimezone.getId());
      } catch (Exception e) {
        view.showError("Failed to create default calendar: " + e.getMessage());
      }
    }
    view.display();
  }

  /**
   * Handles create calendar request from GUI.
   *
   * @param name the calendar name
   * @param timezone the timezone string
   */
  public void handleCreateCalendar(String name, String timezone) {
    try {
      if (name == null || name.trim().isEmpty()) {
        throw new IllegalArgumentException("Calendar name cannot be empty");
      }

      ZoneId zoneId = ZoneId.of(timezone);
      calendarManager.createCalendar(name, zoneId);
      calendarManager.setActiveCalendar(name);
      view.updateActiveCalendarDisplay(name, timezone);
      view.showMessage("Calendar '" + name + "' created successfully");
    } catch (Exception e) {
      view.showError("Failed to create calendar: " + e.getMessage());
    }
  }

  /**
   * Handles switch calendar request from GUI.
   *
   * @param name the calendar name to switch to
   */
  public void handleSwitchCalendar(String name) {
    try {
      calendarManager.setActiveCalendar(name);
      String timezone = calendarManager.getCalendarTimezone(name).getId();
      view.updateActiveCalendarDisplay(name, timezone);
      view.showMessage("Switched to calendar: " + name);
    } catch (Exception e) {
      view.showError("Failed to switch calendar: " + e.getMessage());
    }
  }

  /**
   * Handles edit calendar request from GUI.
   *
   * @param currentName the current calendar name
   * @param property the property to edit (name or timezone)
   * @param value the new value
   */
  public void handleEditCalendar(String currentName, String property, String value) {
    try {
      calendarManager.editCalendarProperty(currentName, property, value);

      String newName = property.equalsIgnoreCase("name") ? value : currentName;
      String timezone = calendarManager.getCalendarTimezone(newName).getId();
      view.updateActiveCalendarDisplay(newName, timezone);
      view.showMessage("Calendar updated successfully");
    } catch (Exception e) {
      view.showError("Failed to edit calendar: " + e.getMessage());
    }
  }

  /**
   * Handles create event request from GUI.
   *
   * @param data the event data from the dialog
   */
  public void handleCreateEvent(Map<String, String> data) {
    try {

      ZoneId timezone = calendarManager.getCalendarTimezone(
          calendarManager.getActiveCalendarName());

      String subject = data.get("subject");
      if (subject == null || subject.trim().isEmpty()) {
        throw new IllegalArgumentException("Subject cannot be empty");
      }

      LocalDate date = LocalDate.parse(data.get("date"));
      boolean allDay = Boolean.parseBoolean(data.get("allDay"));

      Event event;
      if (allDay) {
        ZonedDateTime dateTime = date.atStartOfDay(timezone);
        event = Event.createAllDayEvent(subject, dateTime);
      } else {
        LocalTime startTime = LocalTime.parse(data.get("startTime"));
        LocalTime endTime = LocalTime.parse(data.get("endTime"));

        ZonedDateTime start = ZonedDateTime.of(date, startTime, timezone);
        ZonedDateTime end = ZonedDateTime.of(date, endTime, timezone);

        event = new Event(subject, start);
        event.setEndDateTime(end);
      }

      String location = data.get("location");
      if (location != null && !location.trim().isEmpty()) {
        event.setLocation(location);
      }

      String description = data.get("description");
      if (description != null && !description.trim().isEmpty()) {
        event.setDescription(description);
      }
      Icalendar calendar = calendarManager.getActiveCalendar();

      calendar.addEvent(event);
      view.updateMonthView();
      view.updateEventList();
      view.showMessage("Event created successfully");
    } catch (Exception e) {
      view.showError("Failed to create event: " + e.getMessage());
    }
  }

  /**
   * Handles create recurring event request from GUI.
   *
   * @param data the event data from the dialog
   */
  public void handleCreateRecurringEvent(Map<String, String> data) {
    try {

      ZoneId timezone = calendarManager.getCalendarTimezone(
          calendarManager.getActiveCalendarName());

      String subject = data.get("subject");
      if (subject == null || subject.trim().isEmpty()) {
        throw new IllegalArgumentException("Subject cannot be empty");
      }

      LocalDate date = LocalDate.parse(data.get("date"));
      LocalTime startTime = LocalTime.parse(data.get("startTime"));
      LocalTime endTime = LocalTime.parse(data.get("endTime"));

      ZonedDateTime start = ZonedDateTime.of(date, startTime, timezone);
      ZonedDateTime end = ZonedDateTime.of(date, endTime, timezone);

      // Parse repeat days
      String repeatDaysStr = data.get("repeatDays");
      if (repeatDaysStr == null || repeatDaysStr.isEmpty()) {
        throw new IllegalArgumentException("At least one repeat day must be selected");
      }

      Set<DayOfWeek> repeatDays = parseRepeatDays(repeatDaysStr);

      // Create event series
      String seriesId = UUID.randomUUID().toString();
      EventSeries series = new EventSeries(seriesId, repeatDays);

      List<Ievent> events;
      String repeatType = data.get("repeatType");
      if ("count".equals(repeatType)) {
        int count = Integer.parseInt(data.get("repeatValue"));
        events = series.generateEvents(subject, start, end, count, null);
      } else {
        LocalDate endDate = LocalDate.parse(data.get("repeatValue"));
        events = series.generateEvents(subject, start, end, -1, endDate);
      }

      // Set location and description for all events
      String location = data.get("location");
      String description = data.get("description");
      for (Ievent event : events) {
        if (location != null && !location.trim().isEmpty()) {
          event.setLocation(location);
        }
        if (description != null && !description.trim().isEmpty()) {
          event.setDescription(description);
        }
      }
      Icalendar calendar = calendarManager.getActiveCalendar();

      calendar.addEvents(events);
      seriesMap.put(seriesId, series);

      view.updateMonthView();
      view.updateEventList();
      view.showMessage("Recurring event created: " + events.size() + " occurrences");
    } catch (Exception e) {
      view.showError("Failed to create recurring event: " + e.getMessage());
    }
  }

  /**
   * Parses repeat days string from GUI (e.g., "MTWR" for Mon, Tue, Wed, Thu).
   */
  private Set<DayOfWeek> parseRepeatDays(String daysStr) {
    Set<DayOfWeek> days = new HashSet<>();
    for (char c : daysStr.toCharArray()) {
      switch (c) {
        case 'U':
          days.add(DayOfWeek.SUNDAY);
          break;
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
        default:
          throw new IllegalArgumentException("Invalid day code: " + c);
      }
    }
    return days;
  }

  /**
   * Handles edit event request from GUI.
   *
   * @param editData the edit data from the dialog
   */
  public void handleEditEvent(Map<String, Object> editData) {
    try {
      Icalendar calendar = calendarManager.getActiveCalendar();
      ZoneId timezone = calendarManager.getCalendarTimezone(
          calendarManager.getActiveCalendarName());

      Ievent event = (Ievent) editData.get("event");
      String property = (String) editData.get("property");
      String value = (String) editData.get("value");
      String scope = (String) editData.get("scope");

      if ("single".equals(scope)) {
        // Edit single event
        updateEventProperty(event, property, value, timezone);
        view.updateMonthView();
        view.updateEventList();
        view.showMessage("Event updated successfully");
      } else if ("future".equals(scope) || "series".equals(scope)) {
        // Edit series - find all events with same seriesId
        String seriesId = event.getSeriesId();
        if (seriesId == null) {
          throw new IllegalArgumentException("Event is not part of a series");
        }

        List<Ievent> allEvents = calendar.getAllEvents();
        List<Ievent> seriesEvents = new ArrayList<>();

        for (Ievent e : allEvents) {
          if (seriesId.equals(e.getSeriesId())) {
            if ("series".equals(scope)) {
              seriesEvents.add(e);
            } else if (!"single".equals(scope)
                && !e.getStartDateTime().isBefore(event.getStartDateTime())) {
              seriesEvents.add(e);
            }
          }
        }

        for (Ievent e : seriesEvents) {
          updateEventProperty(e, property, value, timezone);
        }

        view.updateMonthView();
        view.updateEventList();
        view.showMessage("Updated " + seriesEvents.size() + " event(s) in series");
      }
    } catch (Exception e) {
      view.showError("Failed to edit event: " + e.getMessage());
    }
  }

  /**
   * Updates a single property of an event.
   */
  private void updateEventProperty(Ievent event, String property,
                                   String value, ZoneId timezone) {
    switch (property.toLowerCase()) {
      case "subject":
        event.setSubject(value);
        break;
      case "location":
        event.setLocation(value);
        break;
      case "description":
        event.setDescription(value);
        break;
      case "start":
        LocalTime newStartTime = LocalTime.parse(value);
        ZonedDateTime newStart = event.getStartDateTime().with(newStartTime);
        event.setStartDateTime(newStart);
        break;
      case "end":
        LocalTime newEndTime = LocalTime.parse(value);
        ZonedDateTime newEnd = event.getStartDateTime().with(newEndTime);
        event.setEndDateTime(newEnd);
        break;
      default:
        throw new IllegalArgumentException("Invalid property: " + property);
    }
  }

  /**
   * Handles export calendar request from GUI.
   *
   * @param filename the filename to export to
   * @param format the format (csv or ical)
   */
  public void handleExport(String filename, String format) {
    try {
      Icalendar calendar = calendarManager.getActiveCalendar();
      ZoneId tz = calendarManager.getCalendarTimezone(
          calendarManager.getActiveCalendarName());

      ExportFormat exportFormat;

      // Convert string → enum safely
      if ("csv".equalsIgnoreCase(format)) {
        exportFormat = ExportFormat.CSV;
        filename = filename.endsWith(".csv") ? filename : filename + ".csv";
      } else {
        exportFormat = ExportFormat.ICAL;
        filename = filename.endsWith(".ical") ? filename : filename + ".ical";
      }

      // Core export call
      String fullPath = calendar.export(filename, exportFormat, tz);

      view.showMessage("Calendar exported to: " + fullPath);

    } catch (Exception e) {
      view.showError("Failed to export calendar: " + e.getMessage());
    }
  }


  /**
   * Gets events for a specific date.
   *
   * @param date the date to query
   * @return list of events on that date
   */
  public List<Ievent> getEventsForDate(LocalDate date) {
    Icalendar calendar = calendarManager.getActiveCalendar();
    if (calendar == null) {
      return new ArrayList<>();
    }
    return calendar.getEventsOnDate(date);
  }

  /**
   * Gets event count for a specific date.
   *
   * @param date the date to query
   * @return number of events on that date
   */
  public int getEventCountForDate(LocalDate date) {
    return getEventsForDate(date).size();
  }

  /**
   * Gets list of available calendar names.
   *
   * @return list of calendar names
   */
  public List<String> getAvailableCalendars() {
    return calendarManager.getAvailableCalendars();
  }

  /**
   * Gets the active calendar name.
   *
   * @return the active calendar name or null if none
   */
  public String getActiveCalendarName() {
    return calendarManager.getActiveCalendarName();
  }

  /**
   * Checks if there is an active calendar.
   *
   * @return true if active calendar exists
   */
  public boolean hasActiveCalendar() {
    return calendarManager.getActiveCalendar() != null;
  }
}
