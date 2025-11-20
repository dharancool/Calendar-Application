package model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import calendar.model.Calendar;
import calendar.model.CalendarManager;
import calendar.model.Event;
import calendar.model.EventStatus;
import calendar.model.Icalendar;
import calendar.model.Ievent;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

/**
 * Comprehensive test suite for CalendarManager class.
 * Tests multiple calendar management, timezone support, and copy operations.
 */
public class CalendarManagerTest {
  private CalendarManager manager;
  private static final ZoneId NY_ZONE = ZoneId.of("America/New_York");
  private static final ZoneId TOKYO_ZONE = ZoneId.of("Asia/Tokyo");
  private static final ZoneId LA_ZONE = ZoneId.of("America/Los_Angeles");

  /**
   * Setup for each testcase that executes before each test case.
   */
  @Before
  public void setUp() {
    manager = new CalendarManager();
  }

  // Basic calendar management tests
  @Test
  public void testCreateCalendar() {
    manager.createCalendar("Work", NY_ZONE);
    assertTrue(manager.calendarExists("Work"));
    assertNull(manager.getActiveCalendarName());
  }

  @Test
  public void testCreateCalendarWithNullName() {
    assertThrows(IllegalArgumentException.class,
        () -> manager.createCalendar(null, NY_ZONE));
  }

  @Test
  public void testCreateCalendarWithEmptyName() {
    assertThrows(IllegalArgumentException.class,
        () -> manager.createCalendar("", NY_ZONE));
  }

  @Test
  public void testCreateCalendarWithWhitespaceName() {
    assertThrows(IllegalArgumentException.class,
        () -> manager.createCalendar("   ", NY_ZONE));
  }

  @Test
  public void testCreateCalendarWithNullTimezone() {
    assertThrows(IllegalArgumentException.class,
        () -> manager.createCalendar("Work", null));
  }

  @Test
  public void testCreateDuplicateCalendar() {
    manager.createCalendar("Work", NY_ZONE);
    assertThrows(IllegalArgumentException.class,
        () -> manager.createCalendar("Work", TOKYO_ZONE));
  }

  @Test
  public void testCreateMultipleCalendars() {
    manager.createCalendar("Work", NY_ZONE);
    manager.createCalendar("Personal", TOKYO_ZONE);
    manager.createCalendar("Family", LA_ZONE);

    assertTrue(manager.calendarExists("Work"));
    assertTrue(manager.calendarExists("Personal"));
    assertTrue(manager.calendarExists("Family"));
  }

  @Test
  public void testGetCalendar() {
    manager.createCalendar("Work", NY_ZONE);
    Icalendar calendar = manager.getCalendar("Work");
    assertNotNull(calendar);
  }

  @Test
  public void testGetNonexistentCalendar() {
    Icalendar result = manager.getCalendar("Nonexistent");
    assertNull(result);
  }

  // Active calendar management tests
  @Test
  public void testSetActiveCalendar() {
    manager.createCalendar("Work", NY_ZONE);
    manager.setActiveCalendar("Work");
    assertEquals("Work", manager.getActiveCalendarName());
  }

  @Test
  public void testSetActiveCalendarNonexistent() {
    assertThrows(IllegalArgumentException.class,
        () -> manager.setActiveCalendar("Nonexistent"));
  }

  @Test
  public void testGetActiveCalendarAfterSwitch() {
    manager.createCalendar("Work", NY_ZONE);
    manager.setActiveCalendar("Work");

    Icalendar activeCal = manager.getActiveCalendar();
    assertNotNull(activeCal);
    assertEquals("Work", manager.getActiveCalendarName());
  }

  @Test
  public void testGetActiveCalendarWhenNoneSet() {
    Icalendar result = manager.getActiveCalendar();
    assertNull(result);
  }

  // Timezone tests
  @Test
  public void testGetCalendarTimezone() {
    manager.createCalendar("Tokyo", TOKYO_ZONE);
    ZoneId timezone = manager.getCalendarTimezone("Tokyo");
    assertEquals(TOKYO_ZONE, timezone);
  }

  @Test
  public void testGetCalendarTimezoneNonexistent() {
    ZoneId result = manager.getCalendarTimezone("Nonexistent");
    assertNull(result);
  }

  // Edit calendar property tests
  @Test
  public void testEditCalendarName() {
    manager.createCalendar("OldName", NY_ZONE);
    manager.editCalendarProperty("OldName", "name", "NewName");

    assertTrue(manager.calendarExists("NewName"));
    assertFalse(manager.calendarExists("OldName"));
  }

  @Test
  public void testEditCalendarNameOfActiveCalendar() {
    manager.createCalendar("Work", NY_ZONE);
    manager.setActiveCalendar("Work");
    manager.editCalendarProperty("Work", "name", "Office");

    assertEquals("Office", manager.getActiveCalendarName());
  }

  @Test
  public void testEditCalendarNameToDuplicateName() {
    manager.createCalendar("Calendar1", NY_ZONE);
    manager.createCalendar("Calendar2", TOKYO_ZONE);

    assertThrows(IllegalArgumentException.class,
        () -> manager.editCalendarProperty("Calendar1", "name", "Calendar2"));
  }

  @Test
  public void testEditCalendarTimezone() {
    manager.createCalendar("Work", NY_ZONE);
    manager.editCalendarProperty("Work", "timezone", "Asia/Tokyo");

    assertEquals(TOKYO_ZONE, manager.getCalendarTimezone("Work"));
  }

  @Test
  public void testEditCalendarTimezoneInvalidZone() {
    manager.createCalendar("Work", NY_ZONE);

    assertThrows(Exception.class,
        () -> manager.editCalendarProperty("Work", "timezone", "Invalid/Zone"));
  }

  @Test
  public void testEditCalendarPropertyInvalidProperty() {
    manager.createCalendar("Work", NY_ZONE);

    assertThrows(IllegalArgumentException.class,
        () -> manager.editCalendarProperty("Work", "invalid", "value"));
  }

  @Test
  public void testEditNonexistentCalendar() {
    assertThrows(IllegalArgumentException.class,
        () -> manager.editCalendarProperty("Nonexistent", "name", "NewName"));
  }

  @Test
  public void testEditCalendarNameToNullValue() {
    manager.createCalendar("Work", NY_ZONE);
    assertThrows(IllegalArgumentException.class,
        () -> manager.editCalendarProperty("Work", "name", null));
  }

  @Test
  public void testEditCalendarNameToEmptyValue() {
    manager.createCalendar("Work", NY_ZONE);
    assertThrows(IllegalArgumentException.class,
        () -> manager.editCalendarProperty("Work", "name", ""));
  }

  // Copy single event tests
  @Test
  public void testCopyEventBetweenCalendars() {
    manager.createCalendar("Work", NY_ZONE);
    manager.createCalendar("Personal", NY_ZONE);

    // Add event to Work calendar
    manager.setActiveCalendar("Work");
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
    Event event = new Event("Meeting", start);
    manager.getActiveCalendar().addEvent(event);

    // Copy to Personal calendar
    ZonedDateTime targetStart = ZonedDateTime.of(2025, 5, 6, 14, 0, 0, 0, NY_ZONE);
    manager.copyEvent("Meeting", start, "Personal", targetStart);

    // Verify copy
    Icalendar personal = manager.getCalendar("Personal");
    List<Ievent> events = personal.getAllEvents();
    assertEquals(1, events.size());
    assertEquals("Meeting", events.get(0).getSubject());
    assertEquals(targetStart, events.get(0).getStartDateTime());
  }

  @Test
  public void testCopyEventWithTimezoneConversion() {
    manager.createCalendar("NY", NY_ZONE);
    manager.createCalendar("Tokyo", TOKYO_ZONE);

    // Add event to NY calendar (10 AM NY time)
    manager.setActiveCalendar("NY");
    ZonedDateTime nyStart = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
    ZonedDateTime nyEnd = ZonedDateTime.of(2025, 5, 5, 11, 0, 0, 0, NY_ZONE);
    Event event = new Event("Meeting", nyStart);
    event.setEndDateTime(nyEnd);
    manager.getActiveCalendar().addEvent(event);

    // Copy to Tokyo calendar (should be 11 PM Tokyo time same day)
    ZonedDateTime tokyoStart = ZonedDateTime.of(2025, 5, 5, 23, 0, 0, 0, TOKYO_ZONE);
    manager.copyEvent("Meeting", nyStart, "Tokyo", tokyoStart);

    // Verify timezone conversion
    Icalendar tokyo = manager.getCalendar("Tokyo");
    List<Ievent> events = tokyo.getAllEvents();
    assertEquals(1, events.size());
    assertEquals(23, events.get(0).getStartDateTime().getHour());
  }

  @Test
  public void testCopyEventPreservesProperties() {
    manager.createCalendar("Source", NY_ZONE);
    manager.createCalendar("Target", NY_ZONE);

    manager.setActiveCalendar("Source");
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
    Event event = new Event("Meeting", start);
    event.setDescription("Important meeting");
    event.setLocation("Conference Room A");
    event.setStatus(EventStatus.PRIVATE);
    manager.getActiveCalendar().addEvent(event);

    ZonedDateTime targetStart = ZonedDateTime.of(2025, 5, 6, 10, 0, 0, 0, NY_ZONE);
    manager.copyEvent("Meeting", start, "Target", targetStart);

    Icalendar target = manager.getCalendar("Target");
    List<Ievent> events = target.getAllEvents();
    Ievent copied = events.get(0);
    assertEquals("Important meeting", copied.getDescription());
    assertEquals("Conference Room A", copied.getLocation());
    assertEquals(EventStatus.PRIVATE, copied.getStatus());
  }

  @Test
  public void testCopyEventNonexistentEvent() {
    manager.createCalendar("Source", NY_ZONE);
    manager.createCalendar("Target", NY_ZONE);
    manager.setActiveCalendar("Source");

    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
    ZonedDateTime targetStart = ZonedDateTime.of(2025, 5, 6, 10, 0, 0, 0, NY_ZONE);

    assertThrows(IllegalArgumentException.class,
        () -> manager.copyEvent("Nonexistent", start, "Target", targetStart));
  }

  @Test
  public void testCopyEventToNonexistentCalendar() {
    manager.createCalendar("Source", NY_ZONE);
    manager.setActiveCalendar("Source");

    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
    Event event = new Event("Meeting", start);
    manager.getActiveCalendar().addEvent(event);

    ZonedDateTime targetStart = ZonedDateTime.of(2025, 5, 6, 10, 0, 0, 0, NY_ZONE);

    assertThrows(IllegalArgumentException.class,
        () -> manager.copyEvent("Meeting", start, "Nonexistent", targetStart));
  }

  @Test
  public void testCopyEventWithNoActiveCalendar() {
    manager.createCalendar("Target", NY_ZONE);
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
    ZonedDateTime targetStart = ZonedDateTime.of(2025, 5, 6, 10, 0, 0, 0, NY_ZONE);

    assertThrows(IllegalArgumentException.class,
        () -> manager.copyEvent("Meeting", start, "Target", targetStart));
  }

  // Copy events on date tests
  @Test
  public void testCopyEventsOnDate() {
    manager.createCalendar("Work", NY_ZONE);
    manager.createCalendar("Personal", NY_ZONE);

    manager.setActiveCalendar("Work");
    LocalDate sourceDate = LocalDate.of(2025, 5, 5);
    ZonedDateTime start1 = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
    ZonedDateTime start2 = ZonedDateTime.of(2025, 5, 5, 14, 0, 0, 0, NY_ZONE);

    manager.getActiveCalendar().addEvent(new Event("Morning Meeting", start1));
    manager.getActiveCalendar().addEvent(new Event("Afternoon Meeting", start2));

    LocalDate targetDate = LocalDate.of(2025, 5, 10);
    manager.copyEventsOnDate(sourceDate, "Personal", targetDate);

    Icalendar personal = manager.getCalendar("Personal");
    List<Ievent> events = personal.getEventsOnDate(targetDate);
    assertEquals(2, events.size());
  }

  @Test
  public void testCopyEventsOnDateNoEvents() {
    manager.createCalendar("Source", NY_ZONE);
    manager.createCalendar("Target", NY_ZONE);
    manager.setActiveCalendar("Source");

    LocalDate sourceDate = LocalDate.of(2025, 5, 5);
    LocalDate targetDate = LocalDate.of(2025, 5, 10);

    manager.copyEventsOnDate(sourceDate, "Target", targetDate);

    Icalendar target = manager.getCalendar("Target");
    List<Ievent> events = target.getEventsOnDate(targetDate);
    assertEquals(0, events.size());
  }

  @Test
  public void testCopyEventsOnDateToNonexistentCalendar() {
    manager.createCalendar("Source", NY_ZONE);
    manager.setActiveCalendar("Source");

    LocalDate sourceDate = LocalDate.of(2025, 5, 5);
    LocalDate targetDate = LocalDate.of(2025, 5, 10);

    assertThrows(IllegalArgumentException.class,
        () -> manager.copyEventsOnDate(sourceDate, "Nonexistent", targetDate));
  }

  @Test
  public void testCopyEventsOnDateWithTimezoneConversion() {
    manager.createCalendar("NY", NY_ZONE);
    manager.createCalendar("Tokyo", TOKYO_ZONE);

    manager.setActiveCalendar("NY");
    LocalDate sourceDate = LocalDate.of(2025, 5, 5);
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
    manager.getActiveCalendar().addEvent(new Event("Meeting", start));

    LocalDate targetDate = LocalDate.of(2025, 5, 6);
    manager.copyEventsOnDate(sourceDate, "Tokyo", targetDate);

    Icalendar tokyo = manager.getCalendar("Tokyo");
    List<Ievent> events = tokyo.getEventsOnDate(targetDate);
    assertTrue(events.size() > 0);
  }

  // Copy events between dates tests
  @Test
  public void testCopyEventsBetweenDates() {
    manager.createCalendar("Work", NY_ZONE);
    manager.createCalendar("Archive", NY_ZONE);

    manager.setActiveCalendar("Work");
    for (int day = 1; day <= 5; day++) {
      ZonedDateTime start = ZonedDateTime.of(2025, 5, day, 10, 0, 0, 0, NY_ZONE);
      manager.getActiveCalendar().addEvent(new Event("Meeting " + day, start));
    }

    LocalDate startDate = LocalDate.of(2025, 5, 2);
    LocalDate endDate = LocalDate.of(2025, 5, 4);
    LocalDate targetDate = LocalDate.of(2025, 6, 10);

    manager.copyEventsBetweenDates(startDate, endDate, "Archive", targetDate);

    Icalendar archive = manager.getCalendar("Archive");
    List<Ievent> allEvents = archive.getAllEvents();
    assertEquals(3, allEvents.size());
  }

  @Test
  public void testCopyEventsBetweenDatesNoEvents() {
    manager.createCalendar("Source", NY_ZONE);
    manager.createCalendar("Target", NY_ZONE);
    manager.setActiveCalendar("Source");

    LocalDate startDate = LocalDate.of(2025, 5, 1);
    LocalDate endDate = LocalDate.of(2025, 5, 31);
    LocalDate targetDate = LocalDate.of(2025, 6, 1);

    manager.copyEventsBetweenDates(startDate, endDate, "Target", targetDate);

    Icalendar target = manager.getCalendar("Target");
    assertEquals(0, target.getAllEvents().size());
  }

  @Test
  public void testCopyEventsBetweenDatesToNonexistentCalendar() {
    manager.createCalendar("Source", NY_ZONE);
    manager.setActiveCalendar("Source");

    LocalDate startDate = LocalDate.of(2025, 5, 1);
    LocalDate endDate = LocalDate.of(2025, 5, 31);
    LocalDate targetDate = LocalDate.of(2025, 6, 1);

    assertThrows(IllegalArgumentException.class,
        () -> manager.copyEventsBetweenDates(startDate, endDate, "Nonexistent", targetDate));
  }

  @Test
  public void testCopyEventsBetweenDatesWithTimezoneConversion() {
    manager.createCalendar("NY", NY_ZONE);
    manager.createCalendar("LA", LA_ZONE);

    manager.setActiveCalendar("NY");
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
    manager.getActiveCalendar().addEvent(new Event("Meeting", start));

    LocalDate startDate = LocalDate.of(2025, 5, 5);
    LocalDate endDate = LocalDate.of(2025, 5, 5);
    LocalDate targetDate = LocalDate.of(2025, 5, 10);

    manager.copyEventsBetweenDates(startDate, endDate, "LA", targetDate);

    Icalendar la = manager.getCalendar("LA");
    List<Ievent> events = la.getAllEvents();
    assertEquals(1, events.size());
  }

  // Calendar existence tests
  @Test
  public void testCalendarExistsAfterCreation() {
    manager.createCalendar("NewCalendar", NY_ZONE);
    assertTrue(manager.calendarExists("NewCalendar"));
  }

  @Test
  public void testCalendarNotExists() {
    assertFalse(manager.calendarExists("DoesNotExist"));
  }

  // Edge case tests
  @Test
  public void testCopyEventToSameCalendar() {
    manager.createCalendar("Test", NY_ZONE);
    manager.setActiveCalendar("Test");
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
    Event event = new Event("Meeting", start);
    manager.getActiveCalendar().addEvent(event);

    ZonedDateTime targetStart = ZonedDateTime.of(2025, 5, 6, 10, 0, 0, 0, NY_ZONE);
    manager.copyEvent("Meeting", start, "Test", targetStart);

    assertEquals(2, manager.getActiveCalendar().getAllEvents().size());
  }

  @Test
  public void testMultipleCalendarsSwitching() {
    manager.createCalendar("Cal1", NY_ZONE);
    manager.createCalendar("Cal2", TOKYO_ZONE);
    manager.createCalendar("Cal3", LA_ZONE);

    manager.setActiveCalendar("Cal1");
    assertEquals("Cal1", manager.getActiveCalendarName());

    manager.setActiveCalendar("Cal2");
    assertEquals("Cal2", manager.getActiveCalendarName());

    manager.setActiveCalendar("Cal3");
    assertEquals("Cal3", manager.getActiveCalendarName());
  }

  @Test
  public void testEditCalendarNameCaseSensitive() {
    manager.createCalendar("work", NY_ZONE);
    manager.createCalendar("WORK", TOKYO_ZONE);

    assertTrue(manager.calendarExists("work"));
    assertTrue(manager.calendarExists("WORK"));
  }

  @Test
  public void testCopyAllDayEvent() {
    manager.createCalendar("Source", NY_ZONE);
    manager.createCalendar("Target", NY_ZONE);

    manager.setActiveCalendar("Source");
    ZonedDateTime date = ZonedDateTime.of(2025, 5, 5, 0, 0, 0, 0, NY_ZONE);
    Event allDayEvent = Event.createAllDayEvent("Holiday", date);
    manager.getActiveCalendar().addEvent(allDayEvent);

    ZonedDateTime targetDate = ZonedDateTime.of(2025, 5, 10, 8, 0, 0, 0, NY_ZONE);
    manager.copyEvent("Holiday", allDayEvent.getStartDateTime(), "Target", targetDate);

    Icalendar target = manager.getCalendar("Target");
    List<Ievent> events = target.getAllEvents();
    assertEquals(1, events.size());
    assertTrue(events.get(0).isAllDayEvent());
  }

  @Test
  public void testCopyEventWithSeriesId() {
    manager.createCalendar("Source", NY_ZONE);
    manager.createCalendar("Target", NY_ZONE);

    manager.setActiveCalendar("Source");
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
    Event event = new Event("Recurring", start);
    event.setSeriesId("series-123");
    manager.getActiveCalendar().addEvent(event);

    ZonedDateTime targetStart = ZonedDateTime.of(2025, 5, 6, 10, 0, 0, 0, NY_ZONE);
    manager.copyEvent("Recurring", start, "Target", targetStart);

    Icalendar target = manager.getCalendar("Target");
    List<Ievent> events = target.getAllEvents();
    assertEquals("series-123", events.get(0).getSeriesId());
  }

  @Test
  public void testCopyEventWithEventEndTime() {
    manager.createCalendar("Source", NY_ZONE);
    manager.createCalendar("Target", NY_ZONE);

    manager.setActiveCalendar("Source");
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, NY_ZONE);
    ZonedDateTime end = ZonedDateTime.of(2025, 5, 5, 12, 0, 0, 0, NY_ZONE);
    Event event = new Event("Long Meeting", start);
    event.setEndDateTime(end);
    manager.getActiveCalendar().addEvent(event);

    ZonedDateTime targetStart = ZonedDateTime.of(2025, 5, 10, 14, 0, 0, 0, NY_ZONE);
    manager.copyEvent("Long Meeting", start, "Target", targetStart);

    Icalendar target = manager.getCalendar("Target");
    List<Ievent> events = target.getAllEvents();
    assertEquals(1, events.size());
    assertNotNull(events.get(0).getEndDateTime());

    // Duration should be preserved (2 hours)
    long durationMinutes = java.time.Duration.between(
        events.get(0).getStartDateTime(),
        events.get(0).getEndDateTime()
    ).toMinutes();
    assertEquals(120, durationMinutes);
  }

  @Test
  public void testCopyEventsOnDateWithNoActiveCalendar() {
    manager.createCalendar("Target", NY_ZONE);
    LocalDate sourceDate = LocalDate.of(2025, 5, 5);
    LocalDate targetDate = LocalDate.of(2025, 5, 10);

    assertThrows(IllegalArgumentException.class,
        () -> manager.copyEventsOnDate(sourceDate, "Target", targetDate));
  }

  @Test
  public void testCopyEventsBetweenDatesWithNoActiveCalendar() {
    manager.createCalendar("Target", NY_ZONE);
    LocalDate startDate = LocalDate.of(2025, 5, 1);
    LocalDate endDate = LocalDate.of(2025, 5, 31);
    LocalDate targetDate = LocalDate.of(2025, 6, 1);

    assertThrows(IllegalArgumentException.class,
        () -> manager.copyEventsBetweenDates(startDate, endDate, "Target", targetDate));
  }

}
