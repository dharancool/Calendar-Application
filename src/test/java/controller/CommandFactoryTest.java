package controller;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import calendar.controller.IcalendarCommand;
import calendar.controller.CommandContext;
import calendar.controller.CommandFactory;
import calendar.model.CalendarManager;
import calendar.view.IcalendarView;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

/**
 * Comprehensive test suite for CommandFactory class.
 * Tests command parsing and factory pattern implementation.
 */
public class CommandFactoryTest {
  private CommandFactory factory;
  private CommandContext context;
  private TestView view;
  private CalendarManager manager;

  @Before
  public void setUp() {
    view = new TestView();
    manager = new CalendarManager();
    context = new CommandContext(manager, view);
    factory = new CommandFactory(context);
  }

  // Calendar management commands
  @Test
  public void testCreateIcalendarCommand() {
    IcalendarCommand command = factory.createCommand(
        "create calendar --name Work --timezone America/New_York");
    assertNotNull(command);
    assertTrue(command.getDescription().contains("Create calendar"));
  }

  @Test
  public void testEditIcalendarCommand() {
    manager.createCalendar("Test", context.getActiveTimezone());
    IcalendarCommand command = factory.createCommand(
        "edit calendar --name Test --property name NewName");
    assertNotNull(command);
    assertTrue(command.getDescription().contains("Edit calendar"));
  }

  @Test
  public void testUseIcalendarCommand() {
    manager.createCalendar("Work", context.getActiveTimezone());
    IcalendarCommand command = factory.createCommand("use calendar --name Work");
    assertNotNull(command);
    assertTrue(command.getDescription().contains("Use calendar"));
  }

  // Copy commands
  @Test
  public void testCopyEventCommand() {
    manager.createCalendar("Target", context.getActiveTimezone());
    IcalendarCommand command = factory.createCommand(
        "copy event Meeting on 2025-05-05T10:00 --target Target to 2025-05-06T10:00");
    assertNotNull(command);
    assertTrue(command.getDescription().contains("Copy event"));
  }

  @Test
  public void testCopyEventsOnDateCommand() {
    manager.createCalendar("Target", context.getActiveTimezone());
    IcalendarCommand command = factory.createCommand(
        "copy events on 2025-05-05 --target Target to 2025-05-10");
    assertNotNull(command);
    assertTrue(command.getDescription().contains("Copy events on date"));
  }

  @Test
  public void testCopyEventsBetweenCommand() {
    manager.createCalendar("Target", context.getActiveTimezone());
    IcalendarCommand command = factory.createCommand(
        "copy events between 2025-05-01 and 2025-05-31 --target Target to 2025-06-01");
    assertNotNull(command);
    assertTrue(command.getDescription().contains("Copy events between"));
  }

  // Event creation commands
  @Test
  public void testCreateSingleEventCommand() {
    IcalendarCommand command = factory.createCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    assertNotNull(command);
  }

  @Test
  public void testCreateAllDayEventCommand() {
    IcalendarCommand command = factory.createCommand("create event Holiday on 2025-05-05");
    assertNotNull(command);
  }

  @Test
  public void testCreateEventSeriesCommand() {
    IcalendarCommand command = factory.createCommand(
        "create event \"Weekly Meeting\" from 2025-05-05T10:00 to 2025-05-05T11:00 "
            + "repeats MW for 4 times");
    assertNotNull(command);
  }

  @Test
  public void testCreateAllDayEventSeriesCommand() {
    IcalendarCommand command = factory.createCommand(
        "create event \"Daily Standup\" on 2025-05-05 repeats MTWRF for 5 times");
    assertNotNull(command);
  }

  // Edit commands
  @Test
  public void testEditSingleEventCommand() {
    IcalendarCommand command = factory.createCommand(
        "edit event subject Meeting from 2025-05-05T10:00 to 2025-05-05T11:00 with NewMeeting");
    assertNotNull(command);
  }

  @Test
  public void testEditEventsFromCommand() {
    IcalendarCommand command = factory.createCommand(
        "edit events subject Meeting from 2025-05-05T10:00 with NewMeeting");
    assertNotNull(command);
  }

  @Test
  public void testEditSeriesCommand() {
    IcalendarCommand command = factory.createCommand(
        "edit series location Meeting from 2025-05-05T10:00 with \"Room 101\"");
    assertNotNull(command);
  }

  // Query commands
  @Test
  public void testPrintEventsOnDateCommand() {
    IcalendarCommand command = factory.createCommand("print events on 2025-05-05");
    assertNotNull(command);
  }

  @Test
  public void testPrintEventsInRangeCommand() {
    IcalendarCommand command = factory.createCommand(
        "print events from 2025-05-05T10:00 to 2025-05-05T17:00");
    assertNotNull(command);
  }

  @Test
  public void testShowStatusCommand() {
    IcalendarCommand command = factory.createCommand("show status on 2025-05-05T10:00");
    assertNotNull(command);
  }

  // Export commands
  @Test
  public void testExportCalendarCsvCommand() {
    IcalendarCommand command = factory.createCommand("export cal calendar.csv");
    assertNotNull(command);
  }

  @Test
  public void testExportCalendarICalCommand() {
    IcalendarCommand command = factory.createCommand("export cal calendar.ical");
    assertNotNull(command);
  }

  @Test
  public void testExportCalendarIcsCommand() {
    IcalendarCommand command = factory.createCommand("export cal calendar.ics");
    assertNotNull(command);
  }

  // Exit command
  @Test
  public void testExitCommand() {
    IcalendarCommand command = factory.createCommand("exit");
    assertNotNull(command);
    assertTrue(command.getDescription().contains("Exit"));
  }

  // Invalid commands
  @Test
  public void testInvalidCommand() {
    assertThrows(IllegalArgumentException.class,
        () -> factory.createCommand("invalid command"));
  }

  @Test
  public void testEmptyCommand() {
    assertThrows(IllegalArgumentException.class,
        () -> factory.createCommand(""));
  }

  @Test
  public void testNullCommand() {
    assertThrows(IllegalArgumentException.class,
        () -> factory.createCommand(null));
  }

  @Test
  public void testWhitespaceCommand() {
    assertThrows(IllegalArgumentException.class,
        () -> factory.createCommand("   "));
  }

  // Edge cases
  @Test
  public void testCommandWithExtraSpaces() {
    IcalendarCommand command = factory.createCommand(
        "create   event   Meeting   on   2025-05-05");
    assertNotNull(command);
  }

  @Test
  public void testCommandWithQuotedSubject() {
    IcalendarCommand command = factory.createCommand(
        "create event \"Important Meeting\" from 2025-05-05T10:00 to 2025-05-05T11:00");
    assertNotNull(command);
  }

  @Test
  public void testCommandCaseInsensitivity() {
    IcalendarCommand command = factory.createCommand(
        "CREATE EVENT Meeting FROM 2025-05-05T10:00 TO 2025-05-05T11:00");
    assertNotNull(command);
  }

  @Test
  public void testCreateCalendarWithInvalidTimezone() {
    assertThrows(Exception.class,
        () -> factory.createCommand("create calendar --name Test --timezone Invalid/Zone"));
  }

  @Test
  public void testCopyEventToNonexistentCalendar() {
    IcalendarCommand command = factory.createCommand(
        "copy event Meeting on 2025-05-05T10:00 --target Nonexistent to 2025-05-06T10:00");
    assertNotNull(command);
    // Exception will be thrown during execution, not parsing
  }

  @Test
  public void testEditCalendarInvalidProperty() {
    manager.createCalendar("Test", context.getActiveTimezone());
    IcalendarCommand command = factory.createCommand(
        "edit calendar --name Test --property invalid value");
    assertNotNull(command);
    // Exception will be thrown during execution, not parsing
  }

  @Test
  public void testCreateEventWithInvalidDateFormat() {
    assertThrows(Exception.class,
        () -> factory.createCommand("create event Meeting from baddate to baddate"));
  }

  @Test
  public void testMultipleConsecutiveCommands() {
    IcalendarCommand cmd1 = factory.createCommand(
        "create calendar --name Work --timezone America/New_York");
    IcalendarCommand cmd2 = factory.createCommand("use calendar --name Work");
    IcalendarCommand cmd3 = factory.createCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");

    assertNotNull(cmd1);
    assertNotNull(cmd2);
    assertNotNull(cmd3);
  }

  // Test view implementation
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

    public List<String> getMessages() {
      return new ArrayList<>(messages);
    }

    public List<String> getErrors() {
      return new ArrayList<>(errors);
    }
  }
}
