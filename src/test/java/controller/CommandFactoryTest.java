package controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import calendar.controller.CommandContext;
import calendar.controller.CommandFactory;
import calendar.controller.IcalendarCommand;
import calendar.model.CalendarManager;
import calendar.model.EventSeries;
import calendar.model.IcalendarManager;
import calendar.view.IcalendarView;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class for CommandFactory - tests command parsing and creation.
 * Focuses on improving JaCoCo coverage for CreateEventCommand and related classes.
 */
public class CommandFactoryTest {
  private CommandFactory factory;
  private CommandContext context;
  private IcalendarManager manager;
  private TestView view;
  private static final ZoneId TIMEZONE = ZoneId.of("America/New_York");

  /**
   * Setting up all the required objects and variables.
   */
  @Before
  public void setUp() {
    manager = new CalendarManager();
    view = new TestView();
    Map<String, EventSeries> seriesMap = new HashMap<>();

    // Create a default calendar and set it as active
    manager.createCalendar("Default", TIMEZONE);
    manager.setActiveCalendar("Default");

    context = new CommandContext(manager, view, seriesMap);
    factory = new CommandFactory(context);
  }

  // ========== CreateSingleEventCommand Tests ==========

  @Test
  public void testCreateSingleEvent() {
    IcalendarCommand command = factory.createCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    assertNotNull(command);
    assertEquals("Create event: Meeting", command.getDescription());
    command.execute();
    assertEquals(1, manager.getActiveCalendar().getAllEvents().size());
    assertEquals("Meeting", manager.getActiveCalendar().getAllEvents().get(0).getSubject());
  }

  @Test
  public void testCreateSingleEventWithQuotedSubject() {
    IcalendarCommand command = factory.createCommand(
        "create event \"Team: Daily Standup\" from 2025-05-05T09:00 to 2025-05-05T09:30");
    assertNotNull(command);
    command.execute();
    assertEquals(1, manager.getActiveCalendar().getAllEvents().size());
    assertEquals("Team: Daily Standup",
        manager.getActiveCalendar().getAllEvents().get(0).getSubject());
  }

  @Test
  public void testCreateSingleEventWithSpecialCharacters() {
    IcalendarCommand command = factory.createCommand(
        "create event \"Meeting@#$%&*\" from 2025-05-05T10:00 to 2025-05-05T11:00");
    assertNotNull(command);
    command.execute();
    assertEquals(1, manager.getActiveCalendar().getAllEvents().size());
  }

  @Test
  public void testCreateSingleEventInvalidSyntax() {
    try {
      factory.createCommand("create event BadEvent without proper times");
      fail("Should throw IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Invalid"));
    }
  }

  // ========== CreateAllDayEventCommand Tests ==========

  @Test
  public void testCreateAllDayEvent() {
    IcalendarCommand command = factory.createCommand(
        "create event \"Holiday\" on 2025-05-05");
    assertNotNull(command);
    assertEquals("Create all-day event: Holiday", command.getDescription());
    command.execute();
    assertEquals(1, manager.getActiveCalendar().getAllEvents().size());
    assertTrue(view.getLastMessage().contains("All-day event created"));
  }

  @Test
  public void testCreateAllDayEventWithQuotes() {
    IcalendarCommand command = factory.createCommand(
        "create event \"Independence Day\" on 2025-07-04");
    assertNotNull(command);
    command.execute();
    assertEquals(1, manager.getActiveCalendar().getAllEvents().size());
    assertEquals("Independence Day",
        manager.getActiveCalendar().getAllEvents().get(0).getSubject());
  }

  @Test
  public void testCreateAllDayEventInvalidSyntax() {
    try {
      factory.createCommand("create event Holiday on bad-date-format");
      fail("Should throw exception for invalid date");
    } catch (Exception e) {
      // Expected
    }
  }

  // ========== CreateEventSeriesCommand Tests - FOR pattern ==========

  @Test
  public void testCreateEventSeriesForPattern() {
    IcalendarCommand command = factory.createCommand(
        "create event \"Weekly Meeting\" from 2025-05-05T10:00 to "
            + "2025-05-05T11:00 repeats MW for 5 times");
    assertNotNull(command);
    assertEquals("Create event series: Weekly Meeting", command.getDescription());
    command.execute();
    assertEquals(5, manager.getActiveCalendar().getAllEvents().size());
    assertTrue(view.getLastMessage().contains("Event series created"));
  }

  @Test
  public void testCreateEventSeriesForPatternWeekdays() {
    IcalendarCommand command = factory.createCommand(
        "create event \"Daily Standup\" from 2025-05-05T09:00 to "
            + "2025-05-05T09:30 repeats MTWRF for 10 times");
    assertNotNull(command);
    command.execute();
    assertEquals(10, manager.getActiveCalendar().getAllEvents().size());
  }

  @Test
  public void testCreateEventSeriesForPatternAllDays() {
    IcalendarCommand command = factory.createCommand(
        "create event \"Every Day\" from 2025-05-05T10:00 to "
            + "2025-05-05T11:00 repeats MTWRFSU for 7 times");
    assertNotNull(command);
    command.execute();
    assertEquals(7, manager.getActiveCalendar().getAllEvents().size());
  }

  // ========== CreateEventSeriesCommand Tests - UNTIL pattern ==========

  @Test
  public void testCreateEventSeriesUntilPattern() {
    IcalendarCommand command = factory.createCommand(
        "create event \"Weekly Sync\" from 2025-05-05T14:00 to "
            + "2025-05-05T15:00 repeats MW until 2025-05-21");
    assertNotNull(command);
    command.execute();
    assertTrue(manager.getActiveCalendar().getAllEvents().size() >= 5);
    assertTrue(view.getLastMessage().contains("Event series created"));
  }

  @Test
  public void testCreateEventSeriesUntilPatternDaily() {
    IcalendarCommand command = factory.createCommand(
        "create event \"Daily Review\" from 2025-05-05T16:00 to "
            + "2025-05-05T16:30 repeats MTWRF until 2025-05-09");
    assertNotNull(command);
    command.execute();
    assertEquals(5, manager.getActiveCalendar().getAllEvents().size());
  }

  // ========== CreateAllDayEventSeriesCommand Tests - FOR pattern ==========

  @Test
  public void testCreateAllDayEventSeriesForPattern() {
    IcalendarCommand command = factory.createCommand(
        "create event \"Workshop\" on 2025-05-05 repeats MW for 3 times");
    assertNotNull(command);
    command.execute();
    assertEquals(3, manager.getActiveCalendar().getAllEvents().size());
    assertTrue(view.getLastMessage().contains("Event series created"));
  }

  @Test
  public void testCreateAllDayEventSeriesForPatternWeekdays() {
    IcalendarCommand command = factory.createCommand(
        "create event \"Training Week\" on 2025-05-05 repeats MTWRF for 5 times");
    assertNotNull(command);
    command.execute();
    assertEquals(5, manager.getActiveCalendar().getAllEvents().size());
  }

  // ========== CreateAllDayEventSeriesCommand Tests - UNTIL pattern ==========

  @Test
  public void testCreateAllDayEventSeriesUntilPattern() {
    IcalendarCommand command = factory.createCommand(
        "create event \"Conference\" on 2025-05-05 repeats MW until 2025-05-15");
    assertNotNull(command);
    command.execute();
    assertTrue(manager.getActiveCalendar().getAllEvents().size() >= 3);
  }

  @Test
  public void testCreateAllDayEventSeriesUntilPatternWeekend() {
    IcalendarCommand command = factory.createCommand(
        "create event \"Weekend Event\" on 2025-05-03 repeats SU until 2025-05-31");
    assertNotNull(command);
    command.execute();
    assertTrue(manager.getActiveCalendar().getAllEvents().size() >= 4);
  }

  // ========== Individual Day Code Tests ==========

  @Test
  public void testCreateEventSeriesMonday() {
    IcalendarCommand command = factory.createCommand(
        "create event \"Monday Meeting\" from 2025-05-05T10:00 to "
            + "2025-05-05T11:00 repeats M for 3 times");
    assertNotNull(command);
    command.execute();
    assertEquals(3, manager.getActiveCalendar().getAllEvents().size());
  }

  @Test
  public void testCreateEventSeriesTuesday() {
    IcalendarCommand command = factory.createCommand(
        "create event \"Tuesday Meeting\" from 2025-05-06T10:00 to "
            + "2025-05-06T11:00 repeats T for 2 times");
    assertNotNull(command);
    command.execute();
    assertEquals(2, manager.getActiveCalendar().getAllEvents().size());
  }

  @Test
  public void testCreateEventSeriesWednesday() {
    IcalendarCommand command = factory.createCommand(
        "create event \"Wednesday Meeting\" from 2025-05-07T10:00 to "
            + "2025-05-07T11:00 repeats W for 2 times");
    assertNotNull(command);
    command.execute();
    assertEquals(2, manager.getActiveCalendar().getAllEvents().size());
  }

  @Test
  public void testCreateEventSeriesThursday() {
    IcalendarCommand command = factory.createCommand(
        "create event \"Thursday Meeting\" from 2025-05-01T10:00 to "
            + "2025-05-01T11:00 repeats R for 2 times");
    assertNotNull(command);
    command.execute();
    assertEquals(2, manager.getActiveCalendar().getAllEvents().size());
  }

  @Test
  public void testCreateEventSeriesFriday() {
    IcalendarCommand command = factory.createCommand(
        "create event \"Friday Meeting\" from 2025-05-02T10:00 to "
            + "2025-05-02T11:00 repeats F for 2 times");
    assertNotNull(command);
    command.execute();
    assertEquals(2, manager.getActiveCalendar().getAllEvents().size());
  }

  @Test
  public void testCreateEventSeriesSaturday() {
    IcalendarCommand command = factory.createCommand(
        "create event \"Saturday Event\" from 2025-05-03T10:00 to "
            + "2025-05-03T11:00 repeats S for 2 times");
    assertNotNull(command);
    command.execute();
    assertEquals(2, manager.getActiveCalendar().getAllEvents().size());
  }

  @Test
  public void testCreateEventSeriesSunday() {
    IcalendarCommand command = factory.createCommand(
        "create event \"Sunday Event\" from 2025-05-04T10:00 to "
            + "2025-05-04T11:00 repeats U for 2 times");
    assertNotNull(command);
    command.execute();
    assertEquals(2, manager.getActiveCalendar().getAllEvents().size());
  }

  // ========== Combined Day Code Tests ==========

  @Test
  public void testCreateEventSeriesThursdayAndSaturday() {
    IcalendarCommand command = factory.createCommand(
        "create event \"Weekend Prep\" from 2025-05-01T10:00 to "
            + "2025-05-01T11:00 repeats RS for 4 times");
    assertNotNull(command);
    command.execute();
    assertEquals(4, manager.getActiveCalendar().getAllEvents().size());
  }

  @Test
  public void testCreateEventSeriesWeekend() {
    IcalendarCommand command = factory.createCommand(
        "create event \"Weekend Only\" from 2025-05-03T10:00 to "
            + "2025-05-03T11:00 repeats SU for 6 times");
    assertNotNull(command);
    command.execute();
    assertEquals(6, manager.getActiveCalendar().getAllEvents().size());
  }

  // ========== Edge Case Tests ==========

  @Test
  public void testCreateEventSeriesVeryLongPattern() {
    IcalendarCommand command = factory.createCommand(
        "create event \"Long Series\" from 2025-05-05T10:00 to "
            + "2025-05-05T11:00 repeats MTWRFSU for 30 times");
    assertNotNull(command);
    command.execute();
    assertEquals(30, manager.getActiveCalendar().getAllEvents().size());
  }

  @Test
  public void testCreateEventSeriesShortUntilDate() {
    IcalendarCommand command = factory.createCommand(
        "create event \"Short\" from 2025-05-05T10:00 to "
            + "2025-05-05T11:00 repeats MW until 2025-05-07");
    assertNotNull(command);
    command.execute();
    assertEquals(2, manager.getActiveCalendar().getAllEvents().size());
  }

  @Test
  public void testCreateAllDayEventSeriesAllDays() {
    IcalendarCommand command = factory.createCommand(
        "create event \"Daily Review\" on 2025-05-05 repeats MTWRFSU for 7 times");
    assertNotNull(command);
    command.execute();
    assertEquals(7, manager.getActiveCalendar().getAllEvents().size());
  }

  // ========== Calendar Command Tests ==========

  @Test
  public void testCreateCalendarCommand() {
    IcalendarCommand command = factory.createCommand(
        "create calendar --name Work --timezone America/Chicago");
    assertNotNull(command);
    assertEquals("Create calendar: Work", command.getDescription());
    command.execute();
    assertNotNull(manager.getCalendar("Work"));
  }

  @Test
  public void testEditCalendarCommand() {
    manager.createCalendar("TestCal", ZoneId.of("America/New_York"));
    IcalendarCommand command = factory.createCommand(
        "edit calendar --name TestCal --property timezone America/Los_Angeles");
    assertNotNull(command);
    assertEquals("Edit calendar: TestCal", command.getDescription());
  }

  @Test
  public void testUseCalendarCommand() {
    manager.createCalendar("Personal", ZoneId.of("America/New_York"));
    IcalendarCommand command = factory.createCommand(
        "use calendar --name Personal");
    assertNotNull(command);
    assertEquals("Use calendar: Personal", command.getDescription());
    command.execute();
    assertEquals("Personal", manager.getActiveCalendarName());
  }

  // ========== Copy Command Tests ==========

  @Test
  public void testCopyEventCommand() {
    manager.createCalendar("Target", ZoneId.of("America/New_York"));
    // First create an event
    factory.createCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00").execute();

    IcalendarCommand command = factory.createCommand(
        "copy event Meeting on 2025-05-05T10:00 --target Target to 2025-05-06T10:00");
    assertNotNull(command);
    assertEquals("Copy event: Meeting", command.getDescription());
  }

  @Test
  public void testCopyEventsOnDateCommand() {
    manager.createCalendar("Target", ZoneId.of("America/New_York"));
    IcalendarCommand command = factory.createCommand(
        "copy events on 2025-05-05 --target Target to 2025-05-10");
    assertNotNull(command);
    assertTrue(command.getDescription().contains("Copy events on"));
  }

  @Test
  public void testCopyEventsBetweenCommand() {
    manager.createCalendar("Target", ZoneId.of("America/New_York"));
    IcalendarCommand command = factory.createCommand(
        "copy events between 2025-05-05 and 2025-05-10 --target Target to 2025-06-01");
    assertNotNull(command);
    assertTrue(command.getDescription().contains("Copy events between"));
  }

  // ========== Edit Command Tests ==========

  @Test
  public void testEditSingleEventCommand() {
    // First create an event
    factory.createCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00").execute();

    IcalendarCommand command = factory.createCommand(
        "edit event subject Meeting from 2025-05-05T10:00 to "
            + "2025-05-05T11:00 with \"New Subject\"");
    assertNotNull(command);
    assertEquals("Edit event: Meeting", command.getDescription());
  }

  @Test
  public void testEditEventsFromCommand() {
    IcalendarCommand command = factory.createCommand(
        "edit events subject \"Weekly Meeting\" from 2025-05-05T10:00 with \"Updated Meeting\"");
    assertNotNull(command);
    assertTrue(command.getDescription().contains("Edit events from"));
  }

  @Test
  public void testEditSeriesCommand() {
    IcalendarCommand command = factory.createCommand(
        "edit series location \"Team Sync\" from 2025-05-05T10:00 with \"Room 101\"");
    assertNotNull(command);
    assertEquals("Edit series: Team Sync", command.getDescription());
  }

  // ========== Print Command Tests ==========

  @Test
  public void testPrintEventsOnDateCommand() {
    IcalendarCommand command = factory.createCommand(
        "print events on 2025-05-05");
    assertNotNull(command);
    assertTrue(command.getDescription().contains("Print events on"));
  }

  @Test
  public void testPrintEventsInRangeCommand() {
    IcalendarCommand command = factory.createCommand(
        "print events from 2025-05-05T10:00 to 2025-05-10T17:00");
    assertNotNull(command);
    assertTrue(command.getDescription().contains("Print events from"));
  }

  // ========== Export Command Tests ==========

  @Test
  public void testExportCalendarCommandCsv() {
    IcalendarCommand command = factory.createCommand(
        "export cal calendar.csv");
    assertNotNull(command);
    assertTrue(command.getDescription().contains("Export calendar"));
  }

  @Test
  public void testExportCalendarCommandIcs() {
    IcalendarCommand command = factory.createCommand(
        "export cal calendar.ics");
    assertNotNull(command);
    assertTrue(command.getDescription().contains("Export calendar"));
  }

  @Test
  public void testExportCalendarCommandIcal() {
    IcalendarCommand command = factory.createCommand(
        "export cal calendar.ical");
    assertNotNull(command);
    assertTrue(command.getDescription().contains("Export calendar"));
  }

  // ========== Show Status Command Tests ==========

  @Test
  public void testShowStatusCommand() {
    IcalendarCommand command = factory.createCommand(
        "show status on 2025-05-05T10:00");
    assertNotNull(command);
    assertTrue(command.getDescription().contains("Show status"));
  }

  // ========== Invalid Command Tests ==========

  @Test
  public void testInvalidCommand() {
    try {
      factory.createCommand("invalid command format");
      fail("Should throw IllegalArgumentException for invalid command");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Invalid command"));
    }
  }

  @Test
  public void testEmptyCommand() {
    try {
      factory.createCommand("");
      fail("Should throw IllegalArgumentException for empty command");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Invalid command"));
    }
  }

  @Test
  public void testWhitespaceCommand() {
    try {
      factory.createCommand("   ");
      fail("Should throw IllegalArgumentException for whitespace command");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Invalid command"));
    }
  }

  @Test
  public void testNullCommand() {
    try {
      factory.createCommand(null);
      fail("Should throw exception for null command");
    } catch (Exception e) {
      // Expected - either NullPointerException or IllegalArgumentException
    }
  }

  // ========== Date/Time Format Error Tests ==========

  @Test
  public void testCreateEventWithInvalidDateFormat() {
    try {
      factory.createCommand(
          "create event Meeting from 2025-13-45T25:00 to 2025-13-45T26:00");
      fail("Should throw exception for invalid date format");
    } catch (Exception e) {
      // Expected
    }
  }

  @Test
  public void testCreateEventWithInvalidTimeFormat() {
    try {
      factory.createCommand(
          "create event Meeting from 2025-05-05T25:99 to 2025-05-05T26:99");
      fail("Should throw exception for invalid time format");
    } catch (Exception e) {
      // Expected
    }
  }

  // ========== Parser Priority Tests ==========

  @Test
  public void testCopyEventCommandPriority() {
    manager.createCalendar("Target", ZoneId.of("America/New_York"));
    factory.createCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00").execute();

    // This should match "copy event" not "copy events"
    IcalendarCommand command = factory.createCommand(
        "copy event Meeting on 2025-05-05T10:00 --target Target to 2025-05-06T10:00");
    assertNotNull(command);
    assertTrue(command.getDescription().contains("Copy event: Meeting"));
  }

  @Test
  public void testCreateCalendarCommandParseValid() {
    IcalendarCommand command = factory.createCommand(
        "create calendar --name Work --timezone America/Chicago");
    assertNotNull(command);
    assertEquals("Create calendar: Work", command.getDescription());
  }

  @Test
  public void testCreateCalendarCommandParseWithDifferentTimezone() {
    IcalendarCommand command = factory.createCommand(
        "create calendar --name European --timezone Europe/London");
    assertNotNull(command);
    assertEquals("Create calendar: European", command.getDescription());
  }

  @Test
  public void testCreateCalendarCommandParseWithAsiaTimezone() {
    IcalendarCommand command = factory.createCommand(
        "create calendar --name Asian --timezone Asia/Tokyo");
    assertNotNull(command);
    assertEquals("Create calendar: Asian", command.getDescription());
  }

  @Test
  public void testCreateCalendarCommandParseInvalidSyntax() {
    try {
      factory.createCommand("create calendar Work America/Chicago");
      fail("Should throw IllegalArgumentException for invalid syntax");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Invalid"));
    }
  }

  @Test
  public void testCreateCalendarCommandParseInvalidTimezone() {
    try {
      factory.createCommand("create calendar --name Work --timezone Invalid/Timezone");
      fail("Should throw IllegalArgumentException for invalid timezone");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Invalid"));
    }
  }

  @Test
  public void testCreateCalendarCommandParseMissingName() {
    try {
      factory.createCommand("create calendar --timezone America/New_York");
      fail("Should throw IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Invalid"));
    }
  }

  @Test
  public void testCreateCalendarCommandParseMissingTimezone() {
    try {
      factory.createCommand("create calendar --name Work");
      fail("Should throw IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Invalid"));
    }
  }

  @Test
  public void testEditCalendarCommandParseValidTimezone() {
    manager.createCalendar("TestCal", TIMEZONE);
    IcalendarCommand command = factory.createCommand(
        "edit calendar --name TestCal --property timezone America/Los_Angeles");
    assertNotNull(command);
    assertEquals("Edit calendar: TestCal", command.getDescription());
  }

  @Test
  public void testEditCalendarCommandParseValidName() {
    manager.createCalendar("OldName", TIMEZONE);
    IcalendarCommand command = factory.createCommand(
        "edit calendar --name OldName --property name NewName");
    assertNotNull(command);
    assertEquals("Edit calendar: OldName", command.getDescription());
  }

  @Test
  public void testEditCalendarCommandParseInvalidSyntax() {
    try {
      factory.createCommand("edit calendar TestCal timezone America/Chicago");
      fail("Should throw IllegalArgumentException for invalid syntax");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Invalid"));
    }
  }

  @Test
  public void testEditCalendarCommandParseMissingProperty() {
    try {
      factory.createCommand("edit calendar --name TestCal America/Chicago");
      fail("Should throw IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Invalid"));
    }
  }

  @Test
  public void testEditCalendarCommandParseMissingValue() {
    try {
      factory.createCommand("edit calendar --name TestCal --property timezone");
      fail("Should throw IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Invalid"));
    }
  }

  @Test
  public void testUseCalendarCommandParseValid() {
    manager.createCalendar("Personal", TIMEZONE);
    IcalendarCommand command = factory.createCommand("use calendar --name Personal");
    assertNotNull(command);
    assertEquals("Use calendar: Personal", command.getDescription());
  }

  @Test
  public void testUseCalendarCommandParseWithSpacesInName() {
    manager.createCalendar("Work Calendar", TIMEZONE);
    IcalendarCommand command = factory.createCommand("use calendar --name Work Calendar");
    assertNotNull(command);
    assertEquals("Use calendar: Work Calendar", command.getDescription());
  }

  @Test
  public void testUseCalendarCommandParseInvalidSyntax() {
    try {
      factory.createCommand("use calendar Personal");
      fail("Should throw IllegalArgumentException for invalid syntax");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Invalid"));
    }
  }

  @Test
  public void testUseCalendarCommandParseMissingName() {
    try {
      factory.createCommand("use calendar --name");
      fail("Should throw IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Invalid"));
    }
  }

  @Test
  public void testUseCalendarCommandParseEmptyCommand() {
    try {
      factory.createCommand("use calendar");
      fail("Should throw IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Invalid"));
    }
  }

  @Test
  public void testCopyEventCommandParseValid() {
    manager.createCalendar("Target", TIMEZONE);
    IcalendarCommand command = factory.createCommand(
        "copy event Meeting on 2025-05-05T10:00 --target Target to 2025-05-06T10:00");
    assertNotNull(command);
    assertEquals("Copy event: Meeting", command.getDescription());
  }

  @Test
  public void testCopyEventCommandParseWithQuotedName() {
    manager.createCalendar("Target", TIMEZONE);
    IcalendarCommand command = factory.createCommand(
        "copy event \"Team Meeting\" on 2025-05-05T10:00 --target Target to 2025-05-06T10:00");
    assertNotNull(command);
    assertEquals("Copy event: Team Meeting", command.getDescription());
  }

  @Test
  public void testCopyEventCommandParseDifferentTimes() {
    manager.createCalendar("Target", TIMEZONE);
    IcalendarCommand command = factory.createCommand(
        "copy event Standup on 2025-05-05T09:00 --target Target to 2025-05-05T14:00");
    assertNotNull(command);
    assertEquals("Copy event: Standup", command.getDescription());
  }

  @Test
  public void testCopyEventCommandParseInvalidSyntax() {
    try {
      factory.createCommand("copy event Meeting 2025-05-05T10:00 Target 2025-05-06T10:00");
      fail("Should throw IllegalArgumentException for invalid syntax");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Invalid"));
    }
  }

  @Test
  public void testCopyEventCommandParseMissingOn() {
    try {
      factory.createCommand(
          "copy event Meeting 2025-05-05T10:00 --target Target to 2025-05-06T10:00");
      fail("Should throw IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Invalid"));
    }
  }

  @Test
  public void testCopyEventCommandParseMissingTarget() {
    try {
      factory.createCommand("copy event Meeting on 2025-05-05T10:00 to 2025-05-06T10:00");
      fail("Should throw IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Invalid"));
    }
  }

  @Test
  public void testCopyEventCommandParseInvalidDateFormat() {
    try {
      factory.createCommand("copy event Meeting on 2025-05-05 --target Target to 2025-05-06T10:00");
      fail("Should throw exception for invalid date format");
    } catch (Exception e) {
      //empty catch
    }
  }

  @Test
  public void testCopyEventsOnDateCommandParseValid() {
    manager.createCalendar("Target", TIMEZONE);
    IcalendarCommand command = factory.createCommand(
        "copy events on 2025-05-05 --target Target to 2025-05-10");
    assertNotNull(command);
    assertTrue(command.getDescription().contains("Copy events on"));
    assertTrue(command.getDescription().contains("2025-05-05"));
  }

  @Test
  public void testCopyEventsOnDateCommandParseSameDate() {
    manager.createCalendar("Target", TIMEZONE);
    IcalendarCommand command = factory.createCommand(
        "copy events on 2025-05-05 --target Target to 2025-05-05");
    assertNotNull(command);
    assertTrue(command.getDescription().contains("Copy events on"));
  }

  @Test
  public void testCopyEventsOnDateCommandParseDifferentMonths() {
    manager.createCalendar("Target", TIMEZONE);
    IcalendarCommand command = factory.createCommand(
        "copy events on 2025-05-05 --target Target to 2025-06-10");
    assertNotNull(command);
    assertTrue(command.getDescription().contains("Copy events on"));
  }

  @Test
  public void testCopyEventsOnDateCommandParseInvalidSyntax() {
    try {
      factory.createCommand("copy events 2025-05-05 Target 2025-05-10");
      fail("Should throw IllegalArgumentException for invalid syntax");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Invalid"));
    }
  }

  @Test
  public void testCopyEventsOnDateCommandParseMissingTarget() {
    try {
      factory.createCommand("copy events on 2025-05-05 to 2025-05-10");
      fail("Should throw IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Invalid"));
    }
  }

  @Test
  public void testCopyEventsOnDateCommandParseInvalidDateFormat() {
    try {
      factory.createCommand("copy events on 2025-13-45 --target Target to 2025-05-10");
      fail("Should throw exception for invalid date");
    } catch (Exception e) {
      //empty catch
    }
  }

  @Test
  public void testCopyEventsBetweenCommandParseValid() {
    manager.createCalendar("Target", TIMEZONE);
    IcalendarCommand command = factory.createCommand(
        "copy events between 2025-05-05 and 2025-05-10 --target Target to 2025-06-01");
    assertNotNull(command);
    assertTrue(command.getDescription().contains("Copy events between"));
    assertTrue(command.getDescription().contains("2025-05-05"));
    assertTrue(command.getDescription().contains("2025-05-10"));
  }

  @Test
  public void testCopyEventsBetweenCommandParseSameMonth() {
    manager.createCalendar("Target", TIMEZONE);
    IcalendarCommand command = factory.createCommand(
        "copy events between 2025-05-01 and 2025-05-31 --target Target to 2025-06-01");
    assertNotNull(command);
    assertTrue(command.getDescription().contains("Copy events between"));
  }

  @Test
  public void testCopyEventsBetweenCommandParseCrossMonth() {
    manager.createCalendar("Target", TIMEZONE);
    IcalendarCommand command = factory.createCommand(
        "copy events between 2025-04-25 and 2025-05-05 --target Target to 2025-06-01");
    assertNotNull(command);
    assertTrue(command.getDescription().contains("Copy events between"));
  }

  @Test
  public void testCopyEventsBetweenCommandParseInvalidSyntax() {
    try {
      factory.createCommand("copy events 2025-05-05 2025-05-10 Target 2025-06-01");
      fail("Should throw IllegalArgumentException for invalid syntax");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Invalid"));
    }
  }

  @Test
  public void testCopyEventsBetweenCommandParseMissingAnd() {
    try {
      factory.createCommand(
          "copy events between 2025-05-05 2025-05-10 --target Target to 2025-06-01");
      fail("Should throw IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Invalid"));
    }
  }

  @Test
  public void testCopyEventsBetweenCommandParseMissingTarget() {
    try {
      factory.createCommand("copy events between 2025-05-05 and 2025-05-10 to 2025-06-01");
      fail("Should throw IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Invalid"));
    }
  }

  @Test
  public void testCopyEventsBetweenCommandParseInvalidStartDate() {
    try {
      factory.createCommand(
          "copy events between 2025-13-45 and 2025-05-10 --target Target to 2025-06-01");
      fail("Should throw exception for invalid date");
    } catch (Exception e) {
      //empty catch
    }
  }

  @Test
  public void testCopyEventsBetweenCommandParseInvalidEndDate() {
    try {
      factory.createCommand(
          "copy events between 2025-05-05 and 2025-13-45 --target Target to 2025-06-01");
      fail("Should throw exception for invalid date");
    } catch (Exception e) {
      //empty catch
    }
  }

  @Test
  public void testCreateCalendarCommandExecute() {
    IcalendarCommand command = factory.createCommand(
        "create calendar --name NewCal --timezone America/Denver");
    command.execute();
    assertNotNull(manager.getCalendar("NewCal"));
    assertTrue(view.getLastMessage().contains("Calendar created: NewCal"));
  }

  @Test
  public void testEditCalendarCommandExecute() {
    manager.createCalendar("EditTest", TIMEZONE);
    IcalendarCommand command = factory.createCommand(
        "edit calendar --name EditTest --property timezone Europe/Paris");
    command.execute();
    assertEquals(ZoneId.of("Europe/Paris"), manager.getCalendarTimezone("EditTest"));
  }

  @Test
  public void testUseCalendarCommandExecute() {
    manager.createCalendar("UseTest", TIMEZONE);
    IcalendarCommand command = factory.createCommand("use calendar --name UseTest");
    command.execute();
    assertEquals("UseTest", manager.getActiveCalendarName());
    assertTrue(view.getLastMessage().contains("Now using calendar: UseTest"));
  }

  @Test
  public void testCopyEventsOnDateCommandExecute() {
    manager.createCalendar("Target", TIMEZONE);
    IcalendarCommand command = factory.createCommand(
        "copy events on 2025-05-05 --target Target to 2025-05-10");
    command.execute();
    assertTrue(view.getLastMessage().contains("Events copied to calendar: Target"));
  }

  @Test
  public void testCopyEventsBetweenCommandExecute() {
    manager.createCalendar("Target", TIMEZONE);
    IcalendarCommand command = factory.createCommand(
        "copy events between 2025-05-05 and 2025-05-10"
            + " --target Target to 2025-06-01");
    command.execute();
    assertTrue(view.getLastMessage().contains("Events copied to calendar: Target"));
  }

  @Test
  public void testEditSingleEventCommandNoEventFound() {
    IcalendarCommand command = factory.createCommand(
        "edit event subject NonExistent from 2025-05-05T10:00 to"
            + " 2025-05-05T11:00 with \"New Subject\"");
    command.execute();
    assertTrue(view.getLastError().contains("No event found"));
  }

  @Test
  public void testEditSingleEventCommandMultipleEventsFound() {
    factory.createCommand("create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00")
        .execute();
    factory.createCommand("create event Meeting from 2025-05-05T10:00 to 2025-05-05T12:00")
        .execute();
    IcalendarCommand command = factory.createCommand(
        "edit event subject Meeting from 2025-05-05T10:00 with \"New Subject\"");
    command.execute();
    assertTrue(view.getLastError().contains("Multiple events found"));
  }

  @Test
  public void testEditSingleEventCommandSuccessfulSubjectEdit() {
    factory.createCommand("create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00")
        .execute();
    IcalendarCommand command = factory.createCommand(
        "edit event subject Meeting from 2025-05-05T10:00 "
            + "to 2025-05-05T11:00 with \"Updated Meeting\"");
    command.execute();
    assertEquals("Updated Meeting", manager.getActiveCalendar().getAllEvents().get(0).getSubject());
    assertTrue(view.getLastMessage().contains("Event updated successfully"));
  }

  @Test
  public void testEditSingleEventCommandLocationEdit() {
    factory.createCommand("create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00")
        .execute();
    IcalendarCommand command = factory.createCommand(
        "edit event location Meeting from "
            + "2025-05-05T10:00 to 2025-05-05T11:00 with \"Room 101\"");
    command.execute();
    assertEquals("Room 101", manager.getActiveCalendar().getAllEvents().get(0).getLocation());
    assertTrue(view.getLastMessage().contains("Event updated successfully"));
  }

  @Test
  public void testEditSingleEventCommandDescriptionEdit() {
    factory.createCommand("create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00")
        .execute();
    IcalendarCommand command = factory.createCommand(
        "edit event description Meeting from 2025-05-05T10:00 "
            + "to 2025-05-05T11:00 with \"Important discussion\"");
    command.execute();
    assertEquals("Important discussion",
        manager.getActiveCalendar().getAllEvents().get(0).getDescription());
    assertTrue(view.getLastMessage().contains("Event updated successfully"));
  }

  @Test
  public void testEditSingleEventCommandStatusEdit() {
    factory.createCommand("create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00")
        .execute();
    IcalendarCommand command = factory.createCommand(
        "edit event status Meeting from 2025-05-05T10:00 to 2025-05-05T11:00 with private");
    command.execute();
    assertTrue(view.getLastMessage().contains("Event updated successfully"));
  }

  @Test
  public void testEditSingleEventCommandStartTimeEdit() {
    factory.createCommand("create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00")
        .execute();
    IcalendarCommand command = factory.createCommand(
        "edit event start Meeting from 2025-05-05T10:00 to 2025-05-05T11:00 with 2025-05-05T09:00");
    command.execute();
    assertTrue(view.getLastMessage().contains("Event updated successfully"));
  }

  @Test
  public void testEditSingleEventCommandEndTimeEdit() {
    factory.createCommand("create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00")
        .execute();
    IcalendarCommand command = factory.createCommand(
        "edit event end Meeting from 2025-05-05T10:00 to 2025-05-05T11:00 with 2025-05-05T12:00");
    command.execute();
    assertTrue(view.getLastMessage().contains("Event updated successfully"));
  }

  @Test
  public void testEditSingleEventCommandWithoutEndTime() {
    factory.createCommand("create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00")
        .execute();
    IcalendarCommand command = factory.createCommand(
        "edit event subject Meeting from 2025-05-05T10:00 with \"New Subject\"");
    assertNotNull(command);
    command.execute();
    assertTrue(view.getLastMessage().contains("Event updated successfully"));
  }

  @Test
  public void testEditSingleEventCommandParseInvalidSyntax() {
    try {
      factory.createCommand("edit event Meeting from 2025-05-05T10:00");
      fail("Should throw IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Invalid"));
    }
  }

  /**
   * Simple test view implementation for testing.
   */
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

    public List<String> getMessages() {
      return new ArrayList<>(messages);
    }

    public List<String> getErrors() {
      return new ArrayList<>(errors);
    }
  }
}