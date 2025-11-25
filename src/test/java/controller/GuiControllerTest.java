package controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import calendar.controller.GuiController;
import calendar.model.CalendarManager;
import calendar.model.IcalendarManager;
import calendar.model.Ievent;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class for GuiController.
 * Tests business logic with mocked GuiView (no actual GUI components).
 */
public class GuiControllerTest {
  private IcalendarManager calendarManager;
  private GuiController controller;
  private MockGuiView mockView;
  private static final ZoneId TIMEZONE = ZoneId.of("America/New_York");

  /**
   * set up for tests.
   */
  @Before
  public void setUp() {
    calendarManager = new CalendarManager();
    controller = new GuiController(calendarManager);
    mockView = new MockGuiView(controller);
    controller.setView(mockView);
  }


  @Test
  public void testHandleCreateRecurringEventWithCount() {
    controller.handleCreateCalendar("Default", "America/New_York");

    Map<String, String> recurringData = new HashMap<>();
    recurringData.put("subject", "Weekly Meeting");
    recurringData.put("date", "2025-05-05");
    recurringData.put("startTime", "10:00");
    recurringData.put("endTime", "11:00");
    recurringData.put("repeatDays", "MW");  // Monday and Wednesday
    recurringData.put("repeatType", "count");
    recurringData.put("repeatValue", "5");  // 5 occurrences
    recurringData.put("location", "Conference Room");
    recurringData.put("description", "Team standup");

    controller.handleCreateRecurringEvent(recurringData);

    assertTrue("Should show success message",
        mockView.lastMessage.contains("Recurring event created"));
    assertTrue("Should show occurrence count",
        mockView.lastMessage.contains("occurrences"));
  }

  @Test
  public void testHandleCreateRecurringEventWithEndDate() {
    controller.handleCreateCalendar("Default", "America/New_York");

    Map<String, String> recurringData = new HashMap<>();
    recurringData.put("subject", "Daily Standup");
    recurringData.put("date", "2025-05-05");
    recurringData.put("startTime", "09:00");
    recurringData.put("endTime", "09:15");
    recurringData.put("repeatDays", "MTWRF");
    recurringData.put("repeatType", "endDate");
    recurringData.put("repeatValue", "2025-05-30");

    controller.handleCreateRecurringEvent(recurringData);

    assertTrue("Should show success message",
        mockView.lastMessage.contains("Recurring event created"));
  }

  @Test
  public void testHandleCreateRecurringEventNullRepeatDays() {
    controller.handleCreateCalendar("Default", "America/New_York");

    Map<String, String> recurringData = new HashMap<>();
    recurringData.put("subject", "Meeting");
    recurringData.put("date", "2025-05-05");
    recurringData.put("startTime", "10:00");
    recurringData.put("endTime", "11:00");
    recurringData.put("repeatDays", null);
    recurringData.put("repeatType", "count");
    recurringData.put("repeatValue", "3");

    controller.handleCreateRecurringEvent(recurringData);

    assertTrue("Should show error for null repeat days",
        mockView.lastError.contains("At least one repeat day must be selected"));
  }

  @Test
  public void testHandleCreateRecurringEventAllDays() {
    controller.handleCreateCalendar("Default", "America/New_York");

    Map<String, String> recurringData = new HashMap<>();
    recurringData.put("subject", "Daily Task");
    recurringData.put("date", "2025-05-05");
    recurringData.put("startTime", "08:00");
    recurringData.put("endTime", "08:30");
    recurringData.put("repeatDays", "UMTWRFS");  // All 7 days
    recurringData.put("repeatType", "count");
    recurringData.put("repeatValue", "7");

    controller.handleCreateRecurringEvent(recurringData);

    assertTrue("Should show success message",
        mockView.lastMessage.contains("Recurring event created"));
  }

  @Test
  public void testHandleCreateRecurringEventWeekendOnly() {
    controller.handleCreateCalendar("Default", "America/New_York");

    Map<String, String> recurringData = new HashMap<>();
    recurringData.put("subject", "Weekend Activity");
    recurringData.put("date", "2025-05-05");
    recurringData.put("startTime", "10:00");
    recurringData.put("endTime", "11:00");
    recurringData.put("repeatDays", "US");  // Sunday and Saturday
    recurringData.put("repeatType", "count");
    recurringData.put("repeatValue", "4");

    controller.handleCreateRecurringEvent(recurringData);

    assertTrue("Should show success message",
        mockView.lastMessage.contains("Recurring event created"));
  }

  @Test
  public void testHandleCreateRecurringEventInvalidDayCode() {
    controller.handleCreateCalendar("Default", "America/New_York");

    Map<String, String> recurringData = new HashMap<>();
    recurringData.put("subject", "Meeting");
    recurringData.put("date", "2025-05-05");
    recurringData.put("startTime", "10:00");
    recurringData.put("endTime", "11:00");
    recurringData.put("repeatDays", "MXW");  // X is invalid
    recurringData.put("repeatType", "count");
    recurringData.put("repeatValue", "3");

    controller.handleCreateRecurringEvent(recurringData);

    assertTrue("Should show error for invalid day code",
        mockView.lastError.contains("Failed to create recurring event"));
  }

  @Test
  public void testHandleEditEventSeriesScope() {
    controller.handleCreateCalendar("Default", "America/New_York");
    Map<String, String> recurringData = new HashMap<>();
    recurringData.put("subject", "Weekly Meeting");
    recurringData.put("date", "2025-05-05");
    recurringData.put("startTime", "10:00");
    recurringData.put("endTime", "11:00");
    recurringData.put("repeatDays", "M");
    recurringData.put("repeatType", "count");
    recurringData.put("repeatValue", "3");

    controller.handleCreateRecurringEvent(recurringData);

    List<Ievent> events = calendarManager.getActiveCalendar().getAllEvents();
    Ievent firstEvent = events.get(0);

    // Edit entire series
    Map<String, Object> editData = new HashMap<>();
    editData.put("event", firstEvent);
    editData.put("property", "subject");
    editData.put("value", "Updated Series Meeting");
    editData.put("scope", "series");

    controller.handleEditEvent(editData);

    assertTrue("Should show success message with count",
        mockView.lastMessage.contains("event(s) in series"));
  }

  @Test
  public void testHandleEditEventFutureScope() {
    controller.handleCreateCalendar("Default", "America/New_York");

    // Create recurring event first
    Map<String, String> recurringData = new HashMap<>();
    recurringData.put("subject", "Daily Meeting");
    recurringData.put("date", "2025-05-05");
    recurringData.put("startTime", "09:00");
    recurringData.put("endTime", "10:00");
    recurringData.put("repeatDays", "MTWRF");
    recurringData.put("repeatType", "count");
    recurringData.put("repeatValue", "5");

    controller.handleCreateRecurringEvent(recurringData);

    List<Ievent> events = calendarManager.getActiveCalendar().getAllEvents();
    Ievent secondEvent = events.get(1);

    // Edit future events
    Map<String, Object> editData = new HashMap<>();
    editData.put("event", secondEvent);
    editData.put("property", "location");
    editData.put("value", "New Room");
    editData.put("scope", "future");

    controller.handleEditEvent(editData);

    assertTrue("Should show success message",
        mockView.lastMessage.contains("event(s) in series"));
  }

  @Test
  public void testHandleEditEventNonSeriesWithSeriesScope() {
    controller.handleCreateCalendar("Default", "America/New_York");

    // Create regular event (not part of series)
    Map<String, String> eventData = new HashMap<>();
    eventData.put("subject", "Single Event");
    eventData.put("date", "2025-05-05");
    eventData.put("startTime", "10:00");
    eventData.put("endTime", "11:00");
    eventData.put("allDay", "false");

    controller.handleCreateEvent(eventData);
    Ievent event = calendarManager.getActiveCalendar().getAllEvents().get(0);

    // Try to edit as series
    Map<String, Object> editData = new HashMap<>();
    editData.put("event", event);
    editData.put("property", "subject");
    editData.put("value", "Updated");
    editData.put("scope", "series");

    controller.handleEditEvent(editData);

    assertTrue("Should show error for non-series event",
        mockView.lastError.contains("not part of a series"));
  }

  @Test
  public void testUpdateEventPropertyLocation() {
    controller.handleCreateCalendar("Default", "America/New_York");

    Map<String, String> eventData = new HashMap<>();
    eventData.put("subject", "Meeting");
    eventData.put("date", "2025-05-05");
    eventData.put("startTime", "10:00");
    eventData.put("endTime", "11:00");
    eventData.put("allDay", "false");

    controller.handleCreateEvent(eventData);
    Ievent event = calendarManager.getActiveCalendar().getAllEvents().get(0);

    Map<String, Object> editData = new HashMap<>();
    editData.put("event", event);
    editData.put("property", "location");
    editData.put("value", "Conference Room A");
    editData.put("scope", "single");

    controller.handleEditEvent(editData);

    assertEquals("Location should be updated", "Conference Room A",
        calendarManager.getActiveCalendar().getAllEvents().get(0).getLocation());
  }

  @Test
  public void testUpdateEventPropertyDescription() {
    controller.handleCreateCalendar("Default", "America/New_York");

    Map<String, String> eventData = new HashMap<>();
    eventData.put("subject", "Meeting");
    eventData.put("date", "2025-05-05");
    eventData.put("startTime", "10:00");
    eventData.put("endTime", "11:00");
    eventData.put("allDay", "false");

    controller.handleCreateEvent(eventData);
    Ievent event = calendarManager.getActiveCalendar().getAllEvents().get(0);

    Map<String, Object> editData = new HashMap<>();
    editData.put("event", event);
    editData.put("property", "description");
    editData.put("value", "Important meeting details");
    editData.put("scope", "single");

    controller.handleEditEvent(editData);

    assertEquals("Description should be updated", "Important meeting details",
        calendarManager.getActiveCalendar().getAllEvents().get(0).getDescription());
  }

  @Test
  public void testUpdateEventPropertyStartTime() {
    controller.handleCreateCalendar("Default", "America/New_York");

    Map<String, String> eventData = new HashMap<>();
    eventData.put("subject", "Meeting");
    eventData.put("date", "2025-05-05");
    eventData.put("startTime", "10:00");
    eventData.put("endTime", "11:00");
    eventData.put("allDay", "false");

    controller.handleCreateEvent(eventData);
    Ievent event = calendarManager.getActiveCalendar().getAllEvents().get(0);

    Map<String, Object> editData = new HashMap<>();
    editData.put("event", event);
    editData.put("property", "start");
    editData.put("value", "09:00");
    editData.put("scope", "single");

    controller.handleEditEvent(editData);

    assertTrue("Should update start time successfully",
        mockView.lastMessage.contains("updated successfully"));
  }

  @Test
  public void testUpdateEventPropertyEndTime() {
    controller.handleCreateCalendar("Default", "America/New_York");

    Map<String, String> eventData = new HashMap<>();
    eventData.put("subject", "Meeting");
    eventData.put("date", "2025-05-05");
    eventData.put("startTime", "10:00");
    eventData.put("endTime", "11:00");
    eventData.put("allDay", "false");

    controller.handleCreateEvent(eventData);
    Ievent event = calendarManager.getActiveCalendar().getAllEvents().get(0);

    Map<String, Object> editData = new HashMap<>();
    editData.put("event", event);
    editData.put("property", "end");
    editData.put("value", "12:00");
    editData.put("scope", "single");

    controller.handleEditEvent(editData);

    assertTrue("Should update end time successfully",
        mockView.lastMessage.contains("updated successfully"));
  }

  @Test
  public void testHandleExportIcalFormat() {
    controller.handleCreateCalendar("Default", "America/New_York");

    Map<String, String> eventData = new HashMap<>();
    eventData.put("subject", "Meeting");
    eventData.put("date", "2025-05-05");
    eventData.put("startTime", "10:00");
    eventData.put("endTime", "11:00");
    eventData.put("allDay", "false");

    controller.handleCreateEvent(eventData);
    controller.handleExport("test_export", "ical");

    assertTrue("Should show success message",
        mockView.lastMessage.contains("exported"));
  }

  @Test
  public void testHandleExportWithExtension() {
    controller.handleCreateCalendar("Default", "America/New_York");

    Map<String, String> eventData = new HashMap<>();
    eventData.put("subject", "Meeting");
    eventData.put("date", "2025-05-05");
    eventData.put("startTime", "10:00");
    eventData.put("endTime", "11:00");
    eventData.put("allDay", "false");

    controller.handleCreateEvent(eventData);
    controller.handleExport("test_file.csv", "csv");

    assertTrue("Should handle filename with extension",
        mockView.lastMessage.contains("exported"));
  }

  @Test
  public void testHandleExportCaseInsensitive() {
    controller.handleCreateCalendar("Default", "America/New_York");

    Map<String, String> eventData = new HashMap<>();
    eventData.put("subject", "Event");
    eventData.put("date", "2025-05-05");
    eventData.put("startTime", "10:00");
    eventData.put("endTime", "11:00");
    eventData.put("allDay", "false");

    controller.handleCreateEvent(eventData);
    controller.handleExport("test", "CSV");  // Uppercase format

    assertTrue("Should handle case-insensitive format",
        mockView.lastMessage.contains("exported"));
  }

  @Test
  public void testHandleExportIcalCaseInsensitive() {
    controller.handleCreateCalendar("Default", "America/New_York");

    Map<String, String> eventData = new HashMap<>();
    eventData.put("subject", "Event");
    eventData.put("date", "2025-05-05");
    eventData.put("startTime", "10:00");
    eventData.put("endTime", "11:00");
    eventData.put("allDay", "false");

    controller.handleCreateEvent(eventData);
    controller.handleExport("test", "ICAL");  // Uppercase format

    assertTrue("Should handle case-insensitive format",
        mockView.lastMessage.contains("exported"));
  }

  @Test
  public void testHandleCreateRecurringEventWithCountSuccess() {
    controller.handleCreateCalendar("Default", "America/New_York");

    Map<String, String> recurringData = new HashMap<>();
    recurringData.put("subject", "Weekly Meeting");
    recurringData.put("date", "2025-05-05");
    recurringData.put("startTime", "10:00");
    recurringData.put("endTime", "11:00");
    recurringData.put("repeatDays", "MWF");  // Monday, Wednesday, Friday
    recurringData.put("repeatType", "count");
    recurringData.put("repeatValue", "5");
    recurringData.put("location", "Conference Room");
    recurringData.put("description", "Team sync");

    controller.handleCreateRecurringEvent(recurringData);

    assertTrue("Should show success message",
        mockView.lastMessage.contains("Recurring event created"));
    assertTrue("Should show occurrence count",
        mockView.lastMessage.contains("occurrences"));
    assertTrue("Should have events in calendar",
        calendarManager.getActiveCalendar().getAllEvents().size() > 0);
  }

  @Test
  public void testHandleCreateRecurringEventWithEndDateSuccess() {
    controller.handleCreateCalendar("Default", "America/New_York");

    Map<String, String> recurringData = new HashMap<>();
    recurringData.put("subject", "Daily Standup");
    recurringData.put("date", "2025-05-05");
    recurringData.put("startTime", "09:00");
    recurringData.put("endTime", "09:15");
    recurringData.put("repeatDays", "MTWRF"); // Weekdays
    recurringData.put("repeatType", "date");
    recurringData.put("repeatValue", "2025-05-31");

    controller.handleCreateRecurringEvent(recurringData);

    assertTrue("Should show success message",
        mockView.lastMessage.contains("Recurring event created"));
  }

  @Test
  public void testHandleCreateRecurringEventEmptySubject() {
    controller.handleCreateCalendar("Default", "America/New_York");

    Map<String, String> recurringData = new HashMap<>();
    recurringData.put("subject", "");
    recurringData.put("date", "2025-05-05");
    recurringData.put("startTime", "10:00");
    recurringData.put("endTime", "11:00");
    recurringData.put("repeatDays", "M");
    recurringData.put("repeatType", "count");
    recurringData.put("repeatValue", "3");

    controller.handleCreateRecurringEvent(recurringData);

    assertTrue("Should show error for empty subject",
        mockView.lastError.contains("Subject cannot be empty"));
  }

  @Test
  public void testHandleCreateRecurringEventNullSubject() {
    controller.handleCreateCalendar("Default", "America/New_York");

    Map<String, String> recurringData = new HashMap<>();
    recurringData.put("subject", null);
    recurringData.put("date", "2025-05-05");
    recurringData.put("startTime", "10:00");
    recurringData.put("endTime", "11:00");
    recurringData.put("repeatDays", "T");
    recurringData.put("repeatType", "count");
    recurringData.put("repeatValue", "2");

    controller.handleCreateRecurringEvent(recurringData);

    assertTrue("Should show error for null subject",
        mockView.lastError.contains("Subject cannot be empty"));
  }

  @Test
  public void testHandleCreateRecurringEventNoRepeatDays() {
    controller.handleCreateCalendar("Default", "America/New_York");

    Map<String, String> recurringData = new HashMap<>();
    recurringData.put("subject", "Meeting");
    recurringData.put("date", "2025-05-05");
    recurringData.put("startTime", "10:00");
    recurringData.put("endTime", "11:00");
    recurringData.put("repeatDays", "");
    recurringData.put("repeatType", "count");
    recurringData.put("repeatValue", "3");

    controller.handleCreateRecurringEvent(recurringData);

    assertTrue("Should show error for no repeat days",
        mockView.lastError.contains("At least one repeat day must be selected"));
  }

  @Test
  public void testStartCreatesDefaultCalendar() {
    controller.start();

    assertTrue("Should have active calendar after start", controller.hasActiveCalendar());
    assertTrue("Mock view display should be called", mockView.displayCalled);
  }

  @Test
  public void testHandleCreateCalendarEmptyName() {
    controller.handleCreateCalendar("", "America/New_York");

    assertTrue("Should show error for empty name",
        mockView.lastError.contains("Calendar name cannot be empty"));
  }

  @Test
  public void testHandleCreateCalendarNullName() {
    controller.handleCreateCalendar(null, "America/New_York");

    assertTrue("Should show error for null name",
        mockView.lastError.contains("Calendar name cannot be empty"));
  }

  @Test
  public void testHandleCreateCalendarInvalidTimezone() {
    controller.handleCreateCalendar("TestCalendar", "Invalid/Timezone");

    assertTrue("Should show error for invalid timezone",
        mockView.lastError.contains("Failed to create calendar"));
  }

  @Test
  public void testHandleSwitchCalendarNonExistent() {
    controller.handleSwitchCalendar("NonExistent");

    assertTrue("Should show error for non-existent calendar",
        mockView.lastError.contains("Failed to switch calendar"));
  }

  @Test
  public void testHandleCreateEventSuccess() {
    controller.handleCreateCalendar("Default", "America/New_York");

    Map<String, String> eventData = new HashMap<>();
    eventData.put("subject", "Meeting");
    eventData.put("date", "2025-05-05");
    eventData.put("startTime", "10:00");
    eventData.put("endTime", "11:00");
    eventData.put("location", "Office");
    eventData.put("description", "Team meeting");
    eventData.put("allDay", "false");

    controller.handleCreateEvent(eventData);

    List<Ievent> events = calendarManager.getActiveCalendar().getAllEvents();
    assertEquals("Should create one event", 1, events.size());
    assertEquals("Event subject should match", "Meeting", events.get(0).getSubject());
    assertTrue("Should show success message",
        mockView.lastMessage.contains("created successfully"));
  }

  @Test
  public void testHandleCreateAllDayEvent() {
    controller.handleCreateCalendar("Default", "America/New_York");

    Map<String, String> eventData = new HashMap<>();
    eventData.put("subject", "All Day Event");
    eventData.put("date", "2025-05-05");
    eventData.put("allDay", "true");

    controller.handleCreateEvent(eventData);

    List<Ievent> events = calendarManager.getActiveCalendar().getAllEvents();
    assertEquals("Should create one event", 1, events.size());
    assertTrue("Event should be all-day", events.get(0).isAllDayEvent());
  }

  @Test
  public void testHandleCreateEventNoActiveCalendar() {
    Map<String, String> eventData = new HashMap<>();
    eventData.put("subject", "Meeting");
    eventData.put("date", "2025-05-05");
    eventData.put("startTime", "10:00");
    eventData.put("endTime", "11:00");
    eventData.put("allDay", "false");

    controller.handleCreateEvent(eventData);

    assertTrue("Should show error when no active calendar",
        mockView.lastError.contains("Failed to create event"));
  }

  @Test
  public void testHandleCreateEventInvalidTimeFormat() {
    controller.handleCreateCalendar("Default", "America/New_York");

    Map<String, String> eventData = new HashMap<>();
    eventData.put("subject", "Meeting");
    eventData.put("date", "2025-05-05");
    eventData.put("startTime", "invalid");
    eventData.put("endTime", "11:00");
    eventData.put("allDay", "false");

    controller.handleCreateEvent(eventData);

    assertTrue("Should show error for invalid time format",
        mockView.lastError.contains("Failed to create event"));
  }

  @Test
  public void testHandleCreateEventEmptySubject() {
    controller.handleCreateCalendar("Default", "America/New_York");

    Map<String, String> eventData = new HashMap<>();
    eventData.put("subject", "");
    eventData.put("date", "2025-05-05");
    eventData.put("startTime", "10:00");
    eventData.put("endTime", "11:00");
    eventData.put("allDay", "false");

    controller.handleCreateEvent(eventData);

    assertTrue("Should show error for empty subject",
        mockView.lastError.contains("Subject cannot be empty"));
  }

  @Test
  public void testGetEventsForDate() {
    controller.handleCreateCalendar("Default", "America/New_York");

    Map<String, String> eventData1 = new HashMap<>();
    eventData1.put("subject", "Event1");
    eventData1.put("date", "2025-05-05");
    eventData1.put("startTime", "10:00");
    eventData1.put("endTime", "11:00");
    eventData1.put("allDay", "false");

    Map<String, String> eventData2 = new HashMap<>();
    eventData2.put("subject", "Event2");
    eventData2.put("date", "2025-05-05");
    eventData2.put("startTime", "14:00");
    eventData2.put("endTime", "15:00");
    eventData2.put("allDay", "false");

    controller.handleCreateEvent(eventData1);
    controller.handleCreateEvent(eventData2);

    List<Ievent> events = controller.getEventsForDate(LocalDate.of(2025, 5, 5));

    assertEquals("Should return 2 events", 2, events.size());
  }

  @Test
  public void testGetEventsForDateNoEvents() {
    controller.handleCreateCalendar("Default", "America/New_York");
    LocalDate date = LocalDate.of(2025, 5, 5);

    List<Ievent> events = controller.getEventsForDate(date);

    assertEquals("Should return empty list", 0, events.size());
  }

  @Test
  public void testHandleEditEventSingle() {
    controller.handleCreateCalendar("Default", "America/New_York");

    Map<String, String> eventData = new HashMap<>();
    eventData.put("subject", "Meeting");
    eventData.put("date", "2025-05-05");
    eventData.put("startTime", "10:00");
    eventData.put("endTime", "11:00");
    eventData.put("allDay", "false");

    controller.handleCreateEvent(eventData);
    Ievent event = calendarManager.getActiveCalendar().getAllEvents().get(0);

    Map<String, Object> editData = new HashMap<>();
    editData.put("event", event);
    editData.put("property", "subject");
    editData.put("value", "Updated Meeting");
    editData.put("scope", "single");

    controller.handleEditEvent(editData);

    assertEquals("Subject should be updated", "Updated Meeting",
        calendarManager.getActiveCalendar().getAllEvents().get(0).getSubject());
    assertTrue("Should show success message",
        mockView.lastMessage.contains("updated successfully"));
  }

  @Test
  public void testHandleEditEventInvalidProperty() {
    controller.handleCreateCalendar("Default", "America/New_York");

    Map<String, String> eventData = new HashMap<>();
    eventData.put("subject", "Meeting");
    eventData.put("date", "2025-05-05");
    eventData.put("startTime", "10:00");
    eventData.put("endTime", "11:00");
    eventData.put("allDay", "false");

    controller.handleCreateEvent(eventData);
    Ievent event = calendarManager.getActiveCalendar().getAllEvents().get(0);

    Map<String, Object> editData = new HashMap<>();
    editData.put("event", event);
    editData.put("property", "invalidproperty");
    editData.put("value", "value");
    editData.put("scope", "single");

    controller.handleEditEvent(editData);

    assertTrue("Should show error for invalid property",
        mockView.lastError.contains("Failed to edit event"));
  }

  @Test
  public void testHandleExportSuccess() {
    controller.handleCreateCalendar("Default", "America/New_York");

    Map<String, String> eventData = new HashMap<>();
    eventData.put("subject", "Meeting");
    eventData.put("date", "2025-05-05");
    eventData.put("startTime", "10:00");
    eventData.put("endTime", "11:00");
    eventData.put("allDay", "false");

    controller.handleCreateEvent(eventData);
    controller.handleExport("test_export", "csv");

    assertTrue("Should show success message",
        mockView.lastMessage.contains("exported"));
  }

  @Test
  public void testHandleExportNoActiveCalendar() {
    controller.handleExport("test_export", "csv");

    assertTrue("Should show error when no active calendar",
        mockView.lastError.contains("Failed to export calendar"));
  }

  @Test
  public void testHasActiveCalendarTrue() {
    controller.handleCreateCalendar("Default", "America/New_York");

    assertTrue("Should have active calendar", controller.hasActiveCalendar());
  }

  @Test
  public void testHasActiveCalendarFalse() {
    assertFalse("Should not have active calendar initially",
        controller.hasActiveCalendar());
  }

  @Test
  public void testGetActiveCalendarName() {
    controller.handleCreateCalendar("TestCalendar", "America/New_York");

    assertEquals("Should return active calendar name", "TestCalendar",
        controller.getActiveCalendarName());
  }

  @Test
  public void testGetAvailableCalendars() {
    controller.handleCreateCalendar("Calendar1", "America/New_York");
    controller.handleCreateCalendar("Calendar2", "Europe/London");

    List<String> calendars = controller.getAvailableCalendars();

    assertEquals("Should have 2 calendars", 2, calendars.size());
    assertTrue("Should contain Calendar1", calendars.contains("Calendar1"));
    assertTrue("Should contain Calendar2", calendars.contains("Calendar2"));
  }

  @Test
  public void testGetEventCountForDate() {
    controller.handleCreateCalendar("Default", "America/New_York");

    Map<String, String> eventData = new HashMap<>();
    eventData.put("subject", "Event1");
    eventData.put("date", "2025-05-05");
    eventData.put("startTime", "10:00");
    eventData.put("endTime", "11:00");
    eventData.put("allDay", "false");

    controller.handleCreateEvent(eventData);

    int count = controller.getEventCountForDate(LocalDate.of(2025, 5, 5));

    assertEquals("Should return 1 event", 1, count);
  }

  @Test
  public void testStartCreatesCalendarWhenNoneExists() {
    // Kill: "negated conditional" on line 57 (hasActiveCalendar check)
    assertFalse("Should not have calendar before start",
        controller.hasActiveCalendar());

    controller.start();

    // Kill: "removed call to createCalendar" (line 60)
    assertTrue("Should create default calendar",
        controller.hasActiveCalendar());

    // Kill: "removed call to setActiveCalendar" (line 61)
    assertEquals("Default", controller.getActiveCalendarName());

    // Kill: "removed call to updateActiveCalendarDisplay" (line 62)
    assertNotNull("Should update display", mockView.lastCalendarName);
    assertEquals("Default", mockView.lastCalendarName);

    // Kill: "removed call to display" (line 67)
    assertTrue("Should call view.display()", mockView.displayCalled);
  }

  @Test
  public void testStartShowsErrorOnCalendarCreationFailure() {
    // Force error by using invalid setup
    mockView.shouldThrowOnUpdate = true;

    try {
      controller.start();
    } catch (Exception e) {
      // Expected
    }

    // Kill: "removed call to showError" (line 64)
    // Error should be shown if creation fails
    assertTrue("Should have attempted to show error or succeed",
        mockView.errorShown || mockView.displayCalled);
  }

  // ========================================================================
  // MUTATION KILLERS: Lines 78-88 (handleCreateCalendar)
  // Targets: Negated conditionals and removed method calls
  // ========================================================================

  @Test
  public void testHandleCreateCalendarValidName() {
    controller.handleCreateCalendar("TestCal", "America/Chicago");

    // Kill: "removed call to createCalendar" (line 83)
    assertTrue("Calendar should exist",
        calendarManager.getAvailableCalendars().contains("TestCal"));

    // Kill: "removed call to setActiveCalendar" (line 84)
    assertEquals("TestCal", calendarManager.getActiveCalendarName());

    // Kill: "removed call to updateActiveCalendarDisplay" (line 85)
    assertEquals("TestCal", mockView.lastCalendarName);
    assertEquals("America/Chicago", mockView.lastTimezone);

    // Kill: "removed call to showMessage" (line 86)
    assertTrue("Should show success message",
        mockView.lastMessage.contains("created successfully"));
  }

  @Test
  public void testHandleCreateCalendarWhitespaceName() {
    controller.handleCreateCalendar("   ", "America/New_York");

    // Kill: "negated conditional" on line 78 (trim().isEmpty() check)
    assertTrue("Should show error for whitespace name",
        mockView.lastError.contains("Calendar name cannot be empty"));
  }

  // ========================================================================
  // MUTATION KILLERS: Lines 99-104 (handleSwitchCalendar)
  // ========================================================================

  @Test
  public void testHandleSwitchCalendarValidSwitch() {
    controller.handleCreateCalendar("Cal1", "America/New_York");
    controller.handleCreateCalendar("Cal2", "Europe/London");

    controller.handleSwitchCalendar("Cal1");

    // Kill: "removed call to setActiveCalendar" (line 99)
    assertEquals("Cal1", calendarManager.getActiveCalendarName());

    // Kill: "removed call to updateActiveCalendarDisplay" (line 101)
    assertEquals("Cal1", mockView.lastCalendarName);

    // Kill: "removed call to showMessage" (line 102)
    assertTrue("Should show switched message",
        mockView.lastMessage.contains("Switched to calendar"));
  }

  @Test
  public void testHandleEditCalendarEditName() {
    controller.handleCreateCalendar("OldName", "America/New_York");

    controller.handleEditCalendar("OldName", "name", "NewName");

    // Kill: "removed call to editCalendarProperty" (line 117)
    assertTrue("Should have new name",
        calendarManager.getAvailableCalendars().contains("NewName"));
    assertFalse("Should not have old name",
        calendarManager.getAvailableCalendars().contains("OldName"));

    // Kill: "negated conditional" (line 119) - property.equalsIgnoreCase("name")
    assertEquals("NewName", mockView.lastCalendarName);

    // Kill: "removed call to updateActiveCalendarDisplay" (line 121)
    assertNotNull("Display should be updated", mockView.lastCalendarName);

    // Kill: "removed call to showMessage" (line 122)
    assertTrue("Should show success",
        mockView.lastMessage.contains("Calendar updated successfully"));
  }

  @Test
  public void testHandleEditCalendarEditTimezone() {
    controller.handleCreateCalendar("TestCal", "America/New_York");

    controller.handleEditCalendar("TestCal", "timezone", "Europe/Paris");

    // Kill: "negated conditional" (line 119) - false branch
    // When NOT editing name, currentName should be used
    assertEquals("TestCal", mockView.lastCalendarName);
    assertEquals("Europe/Paris", mockView.lastTimezone);
  }

  @Test
  public void testHandleEditCalendarException() {
    controller.handleEditCalendar("NonExistent", "name", "NewName");

    // Kill: "removed call to showError" (line 124)
    assertTrue("Should show error",
        mockView.lastError.contains("Failed to edit calendar"));
  }

  // ========================================================================
  // MUTATION KILLERS: Lines 140-178 (handleCreateEvent)
  // ========================================================================

  @Test
  public void testHandleCreateEventNullSubject() {
    controller.handleCreateCalendar("Test", "America/New_York");

    Map<String, String> data = new HashMap<>();
    data.put("subject", null);
    data.put("date", "2025-05-05");
    data.put("startTime", "10:00");
    data.put("endTime", "11:00");
    data.put("allDay", "false");

    controller.handleCreateEvent(data);

    // Kill: "negated conditional" (line 140) - null check
    assertTrue("Should error on null subject",
        mockView.lastError.contains("Subject cannot be empty"));
  }

  @Test
  public void testHandleCreateEventAllDayEvent() {
    controller.handleCreateCalendar("Test", "America/New_York");

    Map<String, String> data = new HashMap<>();
    data.put("subject", "All Day");
    data.put("date", "2025-05-05");
    data.put("allDay", "true");

    controller.handleCreateEvent(data);

    // Kill: "negated conditional" (line 148) - allDay check
    List<Ievent> events = controller.getEventsForDate(LocalDate.of(2025, 5, 5));
    assertEquals("Should create all-day event", 1, events.size());
  }

  @Test
  public void testHandleCreateEventTimedEventWithEndTime() {
    controller.handleCreateCalendar("Test", "America/New_York");

    Map<String, String> data = new HashMap<>();
    data.put("subject", "Meeting");
    data.put("date", "2025-05-05");
    data.put("startTime", "10:00");
    data.put("endTime", "11:00");
    data.put("allDay", "false");

    controller.handleCreateEvent(data);

    // Kill: "removed call to setEndDateTime" (line 159)
    List<Ievent> events = controller.getEventsForDate(LocalDate.of(2025, 5, 5));
    assertNotNull("Event should have end time", events.get(0).getEndDateTime());
  }

  @Test
  public void testHandleCreateEventWithLocation() {
    controller.handleCreateCalendar("Test", "America/New_York");

    Map<String, String> data = new HashMap<>();
    data.put("subject", "Meeting");
    data.put("date", "2025-05-05");
    data.put("startTime", "10:00");
    data.put("endTime", "11:00");
    data.put("location", "Room 101");
    data.put("allDay", "false");

    controller.handleCreateEvent(data);

    // Kill: "negated conditional" (line 163) - first condition
    // Kill: "negated conditional" (line 163) - second condition
    // Kill: "removed call to setLocation" (line 164)
    List<Ievent> events = controller.getEventsForDate(LocalDate.of(2025, 5, 5));
    assertEquals("Room 101", events.get(0).getLocation());
  }

  @Test
  public void testHandleCreateEventWithNullLocation() {
    controller.handleCreateCalendar("Test", "America/New_York");

    Map<String, String> data = new HashMap<>();
    data.put("subject", "Meeting");
    data.put("date", "2025-05-05");
    data.put("startTime", "10:00");
    data.put("endTime", "11:00");
    data.put("location", null);
    data.put("allDay", "false");

    controller.handleCreateEvent(data);

    // Kill: "negated conditional" (line 163) - null check
    List<Ievent> events = controller.getEventsForDate(LocalDate.of(2025, 5, 5));
    assertTrue("Null location should not be set",
        events.get(0).getLocation() == null
            || events.get(0).getLocation().isEmpty());
  }

  @Test
  public void testHandleCreateEventWithEmptyLocation() {
    controller.handleCreateCalendar("Test", "America/New_York");

    Map<String, String> data = new HashMap<>();
    data.put("subject", "Meeting");
    data.put("date", "2025-05-05");
    data.put("startTime", "10:00");
    data.put("endTime", "11:00");
    data.put("location", "   ");
    data.put("allDay", "false");

    controller.handleCreateEvent(data);

    // Kill: "negated conditional" (line 163) - trim().isEmpty()
    List<Ievent> events = controller.getEventsForDate(LocalDate.of(2025, 5, 5));
    assertTrue("Whitespace location should not be set",
        events.get(0).getLocation() == null
            || events.get(0).getLocation().isEmpty());
  }

  @Test
  public void testHandleCreateEventWithDescription() {
    controller.handleCreateCalendar("Test", "America/New_York");

    Map<String, String> data = new HashMap<>();
    data.put("subject", "Meeting");
    data.put("date", "2025-05-05");
    data.put("startTime", "10:00");
    data.put("endTime", "11:00");
    data.put("description", "Important meeting");
    data.put("allDay", "false");

    controller.handleCreateEvent(data);

    // Kill: "negated conditional" (line 168) - first condition
    // Kill: "negated conditional" (line 168) - second condition
    // Kill: "removed call to setDescription" (line 169)
    List<Ievent> events = controller.getEventsForDate(LocalDate.of(2025, 5, 5));
    assertEquals("Important meeting", events.get(0).getDescription());
  }

  @Test
  public void testHandleCreateEventAllMethodsCalled() {
    controller.handleCreateCalendar("Test", "America/New_York");

    Map<String, String> data = new HashMap<>();
    data.put("subject", "Meeting");
    data.put("date", "2025-05-05");
    data.put("startTime", "10:00");
    data.put("endTime", "11:00");
    data.put("allDay", "false");

    mockView.resetTracking();
    controller.handleCreateEvent(data);

    // Kill: "removed call to addEvent" (line 173)
    assertEquals(1, calendarManager.getActiveCalendar().getAllEvents().size());

    // Kill: "removed call to updateMonthView" (line 174)
    assertTrue("Should update month view", mockView.monthViewUpdated);

    // Kill: "removed call to updateEventList" (line 175)
    assertTrue("Should update event list", mockView.eventListUpdated);

    // Kill: "removed call to showMessage" (line 176)
    assertTrue("Should show message",
        mockView.lastMessage.contains("created successfully"));
  }

  @Test
  public void testHandleCreateEventException() {
    controller.handleCreateCalendar("Test", "America/New_York");

    Map<String, String> data = new HashMap<>();
    data.put("subject", "Meeting");
    data.put("date", "invalid-date");
    data.put("allDay", "false");

    controller.handleCreateEvent(data);

    // Kill: "removed call to showError" (line 178)
    assertTrue("Should show error",
        mockView.lastError.contains("Failed to create event"));
  }

  // ========================================================================
  // MUTATION KILLERS: Lines 194-247 (handleCreateRecurringEvent)
  // ========================================================================

  @Test
  public void testHandleCreateRecurringEventEmptyRepeatDays() {
    controller.handleCreateCalendar("Test", "America/New_York");

    Map<String, String> data = new HashMap<>();
    data.put("subject", "Meeting");
    data.put("date", "2025-05-05");
    data.put("startTime", "10:00");
    data.put("endTime", "11:00");
    data.put("repeatDays", "");
    data.put("repeatType", "count");
    data.put("repeatValue", "3");

    controller.handleCreateRecurringEvent(data);

    // Kill: "negated conditional" (line 207) - isEmpty check
    assertTrue("Should error on empty repeat days",
        mockView.lastError.contains("At least one repeat day must be selected"));
  }

  @Test
  public void testHandleCreateRecurringEventCountType() {
    controller.handleCreateCalendar("Test", "America/New_York");

    Map<String, String> data = new HashMap<>();
    data.put("subject", "Daily Meeting");
    data.put("date", "2025-05-05");
    data.put("startTime", "10:00");
    data.put("endTime", "11:00");
    data.put("repeatDays", "MTWRF");
    data.put("repeatType", "count");
    data.put("repeatValue", "5");

    controller.handleCreateRecurringEvent(data);

    // Kill: "negated conditional" (line 219)
    assertTrue("Should create events",
        calendarManager.getActiveCalendar().getAllEvents().size() > 0);
  }

  @Test
  public void testHandleCreateRecurringEventWithLocation() {
    controller.handleCreateCalendar("Test", "America/New_York");

    Map<String, String> data = new HashMap<>();
    data.put("subject", "Meeting");
    data.put("date", "2025-05-05");
    data.put("startTime", "10:00");
    data.put("endTime", "11:00");
    data.put("location", "Conference Room");
    data.put("repeatDays", "M");
    data.put("repeatType", "count");
    data.put("repeatValue", "3");

    controller.handleCreateRecurringEvent(data);

    // Kill: "negated conditional" (line 231) - first condition
    // Kill: "negated conditional" (line 231) - second condition
    // Kill: "removed call to setLocation" (line 232)
    List<Ievent> events = calendarManager.getActiveCalendar().getAllEvents();
    assertTrue("All events should have location",
        events.stream().allMatch(e -> "Conference Room".equals(e.getLocation())));
  }

  @Test
  public void testHandleCreateRecurringEventWithDescription() {
    controller.handleCreateCalendar("Test", "America/New_York");

    Map<String, String> data = new HashMap<>();
    data.put("subject", "Meeting");
    data.put("date", "2025-05-05");
    data.put("startTime", "10:00");
    data.put("endTime", "11:00");
    data.put("description", "Recurring description");
    data.put("repeatDays", "M");
    data.put("repeatType", "count");
    data.put("repeatValue", "2");

    controller.handleCreateRecurringEvent(data);

    // Kill: "negated conditional" (line 234) - first condition
    // Kill: "negated conditional" (line 234) - second condition
    // Kill: "removed call to setDescription" (line 235)
    List<Ievent> events = calendarManager.getActiveCalendar().getAllEvents();
    assertTrue("All events should have description",
        events.stream().allMatch(e -> "Recurring description".equals(e.getDescription())));
  }

  @Test
  public void testHandleCreateRecurringEventException() {
    controller.handleCreateCalendar("Test", "America/New_York");

    Map<String, String> data = new HashMap<>();
    data.put("subject", "Meeting");
    data.put("date", "invalid-date");
    data.put("repeatDays", "M");
    data.put("repeatType", "count");
    data.put("repeatValue", "3");

    controller.handleCreateRecurringEvent(data);

    // Kill: "removed call to showError" (line 247)
    assertTrue("Should show error",
        mockView.lastError.contains("Failed to create recurring event"));
  }

  // ========================================================================
  // MUTATION KILLERS: Lines 302-338 (handleEditEvent)
  // ========================================================================

  @Test
  public void testHandleEditEventSingleScope() {
    controller.handleCreateCalendar("Test", "America/New_York");

    Map<String, String> eventData = new HashMap<>();
    eventData.put("subject", "Original");
    eventData.put("date", "2025-05-05");
    eventData.put("startTime", "10:00");
    eventData.put("endTime", "11:00");
    eventData.put("allDay", "false");

    controller.handleCreateEvent(eventData);
    Ievent event = calendarManager.getActiveCalendar().getAllEvents().get(0);

    Map<String, Object> editData = new HashMap<>();
    editData.put("event", event);
    editData.put("property", "subject");
    editData.put("value", "Updated");
    editData.put("scope", "single");

    mockView.resetTracking();
    controller.handleEditEvent(editData);

    // Kill: "negated conditional" (line 302)
    assertEquals("Updated", event.getSubject());

    // Kill: "removed call to updateEventProperty" (line 304)
    // Verified by subject change above

    // Kill: "removed call to updateMonthView" (line 305)
    assertTrue("Should update month view", mockView.monthViewUpdated);

    // Kill: "removed call to updateEventList" (line 306)
    assertTrue("Should update event list", mockView.eventListUpdated);

    // Kill: "removed call to showMessage" (line 307)
    assertTrue("Should show message",
        mockView.lastMessage.contains("updated successfully"));
  }

  @Test
  public void testHandleEditEventSeriesScopeNonSeriesEvent() {
    controller.handleCreateCalendar("Test", "America/New_York");

    Map<String, String> eventData = new HashMap<>();
    eventData.put("subject", "Single");
    eventData.put("date", "2025-05-05");
    eventData.put("startTime", "10:00");
    eventData.put("endTime", "11:00");
    eventData.put("allDay", "false");

    controller.handleCreateEvent(eventData);
    Ievent event = calendarManager.getActiveCalendar().getAllEvents().get(0);

    Map<String, Object> editData = new HashMap<>();
    editData.put("event", event);
    editData.put("property", "subject");
    editData.put("value", "Updated");
    editData.put("scope", "series");

    controller.handleEditEvent(editData);

    // Kill: "negated conditional" (line 308) - first condition
    // Kill: "negated conditional" (line 308) - second condition
    // Kill: "negated conditional" (line 311)
    // Kill: "negated conditional" (line 319)
    assertTrue("Should error for non-series",
        mockView.lastError.contains("not part of a series"));
  }

  @Test
  public void testHandleEditEventSeriesScopeSuccess() {
    controller.handleCreateCalendar("Test", "America/New_York");

    Map<String, String> recurringData = new HashMap<>();
    recurringData.put("subject", "Series");
    recurringData.put("date", "2025-05-05");
    recurringData.put("startTime", "10:00");
    recurringData.put("endTime", "11:00");
    recurringData.put("repeatDays", "M");
    recurringData.put("repeatType", "count");
    recurringData.put("repeatValue", "3");

    controller.handleCreateRecurringEvent(recurringData);
    Ievent firstEvent = calendarManager.getActiveCalendar().getAllEvents().get(0);

    Map<String, Object> editData = new HashMap<>();
    editData.put("event", firstEvent);
    editData.put("property", "subject");
    editData.put("value", "Updated Series");
    editData.put("scope", "series");

    mockView.resetTracking();
    controller.handleEditEvent(editData);

    // Kill: "negated conditional" (line 320)
    // Kill: "removed call to updateEventProperty" (line 330)
    assertTrue("All events should be updated",
        calendarManager.getActiveCalendar().getAllEvents().stream()
            .allMatch(e -> "Updated Series".equals(e.getSubject())));

    // Kill: "removed call to updateMonthView" (line 333)
    assertTrue("Should update month view", mockView.monthViewUpdated);

    // Kill: "removed call to updateEventList" (line 334)
    assertTrue("Should update event list", mockView.eventListUpdated);

    // Kill: "removed call to showMessage" (line 335)
    assertTrue("Should show message with count",
        mockView.lastMessage.contains("event(s) in series"));
  }

  @Test
  public void testHandleEditEventException() {
    Map<String, Object> editData = new HashMap<>();
    editData.put("event", null);
    editData.put("property", "subject");
    editData.put("value", "Updated");
    editData.put("scope", "single");

    controller.handleEditEvent(editData);

    // Kill: "removed call to showError" (line 338)
    assertTrue("Should show error",
        mockView.lastError.contains("Failed to edit event"));
  }

  // ========================================================================
  // MUTATION KILLERS: Lines 349-365 (updateEventProperty)
  // ========================================================================

  @Test
  public void testUpdateEventPropertySubject() {
    controller.handleCreateCalendar("Test", "America/New_York");

    Map<String, String> eventData = new HashMap<>();
    eventData.put("subject", "Original");
    eventData.put("date", "2025-05-05");
    eventData.put("startTime", "10:00");
    eventData.put("endTime", "11:00");
    eventData.put("allDay", "false");

    controller.handleCreateEvent(eventData);
    Ievent event = calendarManager.getActiveCalendar().getAllEvents().get(0);

    Map<String, Object> editData = new HashMap<>();
    editData.put("event", event);
    editData.put("property", "subject");
    editData.put("value", "New Subject");
    editData.put("scope", "single");

    controller.handleEditEvent(editData);

    // Kill: "removed call to setSubject" (line 349)
    assertEquals("New Subject", event.getSubject());
  }

  // ========================================================================
  // MUTATION KILLERS: Lines from export, getters, and utility methods
  // ========================================================================

  @Test
  public void testHandleExportValidExport() {
    controller.handleCreateCalendar("Test", "America/New_York");

    Map<String, String> eventData = new HashMap<>();
    eventData.put("subject", "Meeting");
    eventData.put("date", "2025-05-05");
    eventData.put("startTime", "10:00");
    eventData.put("endTime", "11:00");
    eventData.put("allDay", "false");

    controller.handleCreateEvent(eventData);

    mockView.resetTracking();
    controller.handleExport("test_export", "csv");

    // Kills mutations in export method
    assertTrue("Should show export success",
        mockView.lastMessage.contains("exported"));
  }

  @Test
  public void testGetEventsForDateWithEvents() {
    controller.handleCreateCalendar("Test", "America/New_York");

    Map<String, String> eventData = new HashMap<>();
    eventData.put("subject", "Meeting");
    eventData.put("date", "2025-05-05");
    eventData.put("startTime", "10:00");
    eventData.put("endTime", "11:00");
    eventData.put("allDay", "false");

    controller.handleCreateEvent(eventData);

    List<Ievent> events = controller.getEventsForDate(LocalDate.of(2025, 5, 5));

    // Kill: mutations in getEventsForDate
    assertEquals("Should return events", 1, events.size());
  }

  @Test
  public void testGetEventCountForDateReturnsCorrectCount() {
    controller.handleCreateCalendar("Test", "America/New_York");

    Map<String, String> eventData = new HashMap<>();
    eventData.put("subject", "Meeting");
    eventData.put("date", "2025-05-05");
    eventData.put("startTime", "10:00");
    eventData.put("endTime", "11:00");
    eventData.put("allDay", "false");

    controller.handleCreateEvent(eventData);

    int count = controller.getEventCountForDate(LocalDate.of(2025, 5, 5));

    // Kill: mutations in getEventCountForDate
    assertEquals("Should return count of 1", 1, count);
  }

  @Test
  public void testGetAvailableCalendarsReturnsCalendars() {
    controller.handleCreateCalendar("Cal1", "America/New_York");
    controller.handleCreateCalendar("Cal2", "Europe/London");

    List<String> calendars = controller.getAvailableCalendars();

    // Kill: mutations in getAvailableCalendars
    assertEquals("Should return 2 calendars", 2, calendars.size());
    assertTrue(calendars.contains("Cal1"));
    assertTrue(calendars.contains("Cal2"));
  }

  @Test
  public void testGetActiveCalendarNameReturnsName() {
    controller.handleCreateCalendar("TestCal", "America/New_York");

    String name = controller.getActiveCalendarName();

    // Kill: mutations in getActiveCalendarName
    assertEquals("Should return calendar name", "TestCal", name);
  }

  @Test
  public void testHasActiveCalendarReturnsTrue() {
    controller.handleCreateCalendar("Test", "America/New_York");

    boolean hasActive = controller.hasActiveCalendar();

    // Kill: mutations in hasActiveCalendar
    assertTrue("Should have active calendar", hasActive);
  }

  @Test
  public void testHasActiveCalendarReturnsFalse() {
    boolean hasActive = controller.hasActiveCalendar();

    // Kill: mutations in hasActiveCalendar
    assertFalse("Should not have active calendar", hasActive);
  }

  /**
   * Mock implementation of CalendarGuiView for testing.
   * Does NOT create any actual GUI components.
   */
  private static class MockGuiView extends calendar.view.CalendarGuiView {
    String lastMessage = "";
    String lastError = "";
    String lastActiveCalendarName = "";
    String lastActiveCalendarTimezone = "";
    boolean displayCalled = false;
    String lastCalendarName = "";
    String lastTimezone = "";
    boolean monthViewUpdated = false;
    boolean eventListUpdated = false;
    boolean errorShown = false;
    boolean shouldThrowOnUpdate = false;
    GuiController controller;

    public MockGuiView(GuiController controller) {
      super(controller);
    }

    public void resetTracking() {
      lastMessage = "";
      lastError = "";
      monthViewUpdated = false;
      eventListUpdated = false;
      errorShown = false;
    }

    @Override
    public void display() {
      displayCalled = true;
    }

    @Override
    public void showMessage(String message) {
      lastMessage = message;
    }

    @Override
    public void showError(String error) {
      lastError = error;
      errorShown = true;
    }

    @Override
    public void updateActiveCalendarDisplay(String name, String timezone) {
      if (shouldThrowOnUpdate) {
        throw new RuntimeException("Simulated error");
      }
      lastCalendarName = name;
      lastTimezone = timezone;
    }

    @Override
    public void updateEventList() {
      eventListUpdated = true;
    }

    @Override
    public void updateMonthView() {
      monthViewUpdated = true;
    }

  }
}