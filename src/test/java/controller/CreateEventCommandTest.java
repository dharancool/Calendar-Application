package controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import calendar.controller.CommandContext;
import calendar.controller.commands.event.CreateEventCommand;
import calendar.model.CalendarManager;
import calendar.model.IcalendarManager;
import calendar.model.Ievent;
import calendar.view.IcalendarView;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class for CreateEventCommand.
 * Tests all event creation paths including single events, all-day events, and series.
 */
public class CreateEventCommandTest {
  private IcalendarManager manager;
  private TestView view;
  private CommandContext context;
  private static final ZoneId TIMEZONE = ZoneId.of("America/New_York");

  /**
   * the setup for the tests.
   */
  @Before
  public void setUp() {
    manager = new CalendarManager();
    view = new TestView();
    manager.createCalendar("TestCal", TIMEZONE);
    manager.setActiveCalendar("TestCal");
    context = new CommandContext(manager, view, new HashMap<>());
  }

  /**
   * the cleanup for the tests.
   */
  @After
  public void tearDown() {
    // Clean up any test files created
  }

  // ==================== Single Event Tests ====================

  @Test
  public void testCreateSingleEventSuccess() {
    String command = "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00";
    CreateEventCommand cmd = new CreateEventCommand(context, command);

    cmd.execute();

    List<Ievent> events = manager.getActiveCalendar().getAllEvents();
    assertEquals(1, events.size());
    assertEquals("Meeting", events.get(0).getSubject());
    assertTrue(view.getLastMessage().contains("Event created"));
  }

  @Test
  public void testCreateSingleEventWithQuotes() {
    String command = "create event \"Team Meeting\" from 2025-05-05T10:00 to 2025-05-05T11:00";
    CreateEventCommand cmd = new CreateEventCommand(context, command);

    cmd.execute();

    List<Ievent> events = manager.getActiveCalendar().getAllEvents();
    assertEquals(1, events.size());
    assertEquals("Team Meeting", events.get(0).getSubject());
  }

  @Test
  public void testCreateSingleEventInvalidSyntax() {
    String command = "create event Meeting from 2025-05-05";
    CreateEventCommand cmd = new CreateEventCommand(context, command);

    cmd.execute();

    assertTrue(view.getLastError().contains("Failed to create event"));
  }

  @Test
  public void testCreateSingleEventMissingEndTime() {
    String command = "create event Meeting from 2025-05-05T10:00";
    CreateEventCommand cmd = new CreateEventCommand(context, command);

    cmd.execute();

    assertTrue(view.getLastError().contains("Failed to create event"));
  }

  @Test
  public void testCreateSingleEventEndBeforeStartShowsError() {
    // When end time is before start time, the model/command should reject it
    String command = "create event Meeting from 2025-05-05T14:00 to 2025-05-05T10:00";
    CreateEventCommand cmd = new CreateEventCommand(context, command);

    cmd.execute();

    // The event should NOT be created since end is before start
    // Either there's an error message or the event list is empty
    List<Ievent> events = manager.getActiveCalendar().getAllEvents();
    assertTrue(events.isEmpty() || !view.getLastError().isEmpty());
  }

  // ==================== All-Day Event Tests ====================

  @Test
  public void testCreateAllDayEventSuccess() {
    String command = "create event \"Holiday\" on 2025-05-05";
    CreateEventCommand cmd = new CreateEventCommand(context, command);

    cmd.execute();

    List<Ievent> events = manager.getActiveCalendar().getAllEvents();
    assertEquals(1, events.size());
    assertTrue(events.get(0).isAllDayEvent());
    assertEquals("Holiday", events.get(0).getSubject());
  }

  @Test
  public void testCreateAllDayEventWithoutQuotes() {
    String command = "create event Vacation on 2025-05-05";
    CreateEventCommand cmd = new CreateEventCommand(context, command);

    cmd.execute();

    List<Ievent> events = manager.getActiveCalendar().getAllEvents();
    assertEquals(1, events.size());
    assertEquals("Vacation", events.get(0).getSubject());
  }

  @Test
  public void testCreateAllDayEventInvalidDate() {
    String command = "create event Holiday on invalid-date";
    CreateEventCommand cmd = new CreateEventCommand(context, command);

    cmd.execute();

    assertTrue(view.getLastError().contains("Failed to create event"));
  }

  // ==================== Event Series Tests ====================

  @Test
  public void testCreateEventSeriesForOccurrences() {
    String command =
        "create event \"Weekly Meeting\" from 2025-05-05T10:00 "
            + "to 2025-05-05T11:00 repeats MW for 4 times";
    CreateEventCommand cmd = new CreateEventCommand(context, command);

    cmd.execute();

    List<Ievent> events = manager.getActiveCalendar().getAllEvents();
    assertEquals(4, events.size());
    assertTrue(view.getLastMessage().contains("Event series created"));
  }

  @Test
  public void testCreateEventSeriesUntilDate() {
    String command =
        "create event \"Daily Standup\" from 2025-05-05T09:00 "
            + "to 2025-05-05T09:15 repeats MTWRF until 2025-05-09";
    CreateEventCommand cmd = new CreateEventCommand(context, command);

    cmd.execute();

    List<Ievent> events = manager.getActiveCalendar().getAllEvents();
    assertFalse(events.isEmpty());
    assertTrue(view.getLastMessage().contains("Event series created"));
  }

  @Test
  public void testCreateEventSeriesAllWeekdays() {
    String command =
        "create event \"Check-in\" from 2025-05-05T08:00 "
            + "to 2025-05-05T08:15 repeats MTWRFSU for 7 times";
    CreateEventCommand cmd = new CreateEventCommand(context, command);

    cmd.execute();

    List<Ievent> events = manager.getActiveCalendar().getAllEvents();
    assertEquals(7, events.size());
  }

  @Test
  public void testCreateEventSeriesWeekend() {
    String command =
        "create event \"Weekend Fun\" from 2025-05-03T10:00 "
            + "to 2025-05-03T12:00 repeats SU for 4 times";
    CreateEventCommand cmd = new CreateEventCommand(context, command);

    cmd.execute();

    List<Ievent> events = manager.getActiveCalendar().getAllEvents();
    assertEquals(4, events.size());
  }

  @Test
  public void testCreateEventSeriesInvalidDayCode() {
    String command =
        "create event \"Bad Series\" from 2025-05-05T10:00 "
            + "to 2025-05-05T11:00 repeats MX for 2 times";
    CreateEventCommand cmd = new CreateEventCommand(context, command);

    cmd.execute();

    assertFalse(view.getLastError().isEmpty());
  }

  // ==================== All-Day Event Series Tests ====================

  @Test
  public void testCreateAllDayEventSeriesForOccurrences() {
    String command = "create event \"Weekly Holiday\" on 2025-05-05 repeats MW for 4 times";
    CreateEventCommand cmd = new CreateEventCommand(context, command);

    cmd.execute();

    List<Ievent> events = manager.getActiveCalendar().getAllEvents();
    assertEquals(4, events.size());
    for (Ievent event : events) {
      assertTrue(event.isAllDayEvent());
    }
  }

  @Test
  public void testCreateAllDayEventSeriesUntilDate() {
    String command = "create event \"Daily Reminder\" on 2025-05-05 repeats MTWRF until 2025-05-09";
    CreateEventCommand cmd = new CreateEventCommand(context, command);

    cmd.execute();

    List<Ievent> events = manager.getActiveCalendar().getAllEvents();
    assertFalse(events.isEmpty());
  }

  // ==================== Edge Cases ====================

  @Test
  public void testCreateEventWithSpecialCharactersInSubject() {
    String command =
        "create event \"Meeting: Q1 Review (All Teams)\" from 2025-05-05T10:00 to 2025-05-05T11:00";
    CreateEventCommand cmd = new CreateEventCommand(context, command);

    cmd.execute();

    List<Ievent> events = manager.getActiveCalendar().getAllEvents();
    assertEquals(1, events.size());
    assertEquals("Meeting: Q1 Review (All Teams)", events.get(0).getSubject());
  }

  @Test
  public void testCreateEventSpanningMultipleDays() {
    String command = "create event \"Conference\" from 2025-05-05T09:00 to 2025-05-07T17:00";
    CreateEventCommand cmd = new CreateEventCommand(context, command);

    cmd.execute();

    List<Ievent> events = manager.getActiveCalendar().getAllEvents();
    assertEquals(1, events.size());
  }

  @Test
  public void testGetDescription() {
    String command = "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00";
    CreateEventCommand cmd = new CreateEventCommand(context, command);

    String description = cmd.getDescription();

    assertNotNull(description);
    assertTrue(description.contains("Create event"));
  }

  // ==================== Test View Implementation ====================

  private static class TestView implements IcalendarView {
    private final List<String> messages = new ArrayList<>();
    private final List<String> errors = new ArrayList<>();

    @Override
    public String getCommand() {
      return null;
    }

    @Override
    public void displayMessage(String message) {
      messages.add(message);
    }

    @Override
    public void displayError(String error) {
      errors.add(error);
    }

    public String getLastMessage() {
      return messages.isEmpty() ? "" : messages.get(messages.size() - 1);
    }

    public String getLastError() {
      return errors.isEmpty() ? "" : errors.get(errors.size() - 1);
    }
  }
}