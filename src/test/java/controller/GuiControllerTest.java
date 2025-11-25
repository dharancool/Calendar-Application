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
    recurringData.put("repeatDays", "MTWRF");  // Weekdays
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
  public void testHandleCreateCalendarSuccess() {
    controller.handleCreateCalendar("TestCalendar", "America/Los_Angeles");

    assertEquals("Should update calendar display", "TestCalendar",
        mockView.lastActiveCalendarName);
    assertEquals("Should update timezone display", "America/Los_Angeles",
        mockView.lastActiveCalendarTimezone);
    assertTrue("Should show success message",
        mockView.lastMessage.contains("created successfully"));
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
  public void testHandleSwitchCalendarSuccess() {
    controller.handleCreateCalendar("Calendar1", "America/New_York");
    controller.handleCreateCalendar("Calendar2", "Europe/London");

    controller.handleSwitchCalendar("Calendar1");

    assertEquals("Should switch to Calendar1", "Calendar1",
        mockView.lastActiveCalendarName);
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
  public void testHandleEditCalendar() {
    controller.handleCreateCalendar("OldName", "America/New_York");

    controller.handleEditCalendar("OldName", "name", "NewName");

    assertEquals("Should update calendar name", "NewName",
        mockView.lastActiveCalendarName);
    assertTrue("Should show success message",
        mockView.lastMessage.contains("updated successfully"));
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

    public MockGuiView(GuiController controller) {
      super(controller);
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
    }

    @Override
    public void updateActiveCalendarDisplay(String name, String timezone) {
      lastActiveCalendarName = name;
      lastActiveCalendarTimezone = timezone;
    }

    @Override
    public void updateEventList() {
      // No GUI update
    }

    @Override
    public void updateMonthView() {
      // No GUI update
    }
  }
}