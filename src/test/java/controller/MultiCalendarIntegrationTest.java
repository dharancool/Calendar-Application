package controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import calendar.controller.CalendarController;
import calendar.model.CalendarManager;
import calendar.model.Ievent;
import calendar.view.IcalendarView;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Integration tests for multi-calendar functionality.
 * Tests complete workflows across multiple calendars.
 */
public class MultiCalendarIntegrationTest {
  private CalendarManager manager;
  private TestView view;
  private CalendarController controller;
  private List<String> testFiles;

  /**
   * Sets up the test environment before each test case.
   * Initializes the calendar manager, view, and controller,
   * and ensures a personal calendar is available and active.
   */

  @Before
  public void setUp() {
    manager = new CalendarManager();
    view = new TestView();
    controller = new CalendarController(manager, view);
    testFiles = new ArrayList<>();


    if (!manager.calendarExists("personal")) {
      manager.createCalendar("personal", ZoneId.of("America/New_York"));
    }
    manager.setActiveCalendar("personal");
  }

  /**
   * Cleans up any test files created during the test execution.
   * Runs after each test case.
   */

  @After
  public void tearDown() {
    for (String file : testFiles) {
      try {
        Files.deleteIfExists(Paths.get(file));
      } catch (Exception e) {
        // Ignore cleanup errors during test teardown
      }
    }
  }

  @Test
  public void testCreateAndSwitchCalendars() {
    view.addCommand("create calendar --name Work --timezone America/New_York");
    view.addCommand("create calendar --name Personal --timezone America/Los_Angeles");
    view.addCommand("use calendar --name Work");
    view.addCommand("exit");

    controller.start();

    assertTrue(manager.calendarExists("Work"));
    assertTrue(manager.calendarExists("Personal"));
    assertEquals("Work", manager.getActiveCalendarName());
  }

  @Test
  public void testCreateEventsInDifferentCalendars() {
    view.addCommand("create event \"Work Meeting\" from 2025-05-05T10:00 to 2025-05-05T11:00");
    view.addCommand("create calendar --name Work --timezone America/New_York");
    view.addCommand("use calendar --name Work");
    view.addCommand("create event \"Team Sync\" from 2025-05-06T14:00 to 2025-05-06T15:00");
    view.addCommand("exit");

    controller.start();

    // Fixed: Use "personal" (the actual default calendar name)
    assertEquals(1, manager.getCalendar("personal").getAllEvents().size());
    assertEquals(1, manager.getCalendar("Work").getAllEvents().size());
  }

  @Test
  public void testCopyEventBetweenCalendars() {
    view.addCommand("create calendar --name Source --timezone America/New_York");
    view.addCommand("create calendar --name Target --timezone America/New_York");
    view.addCommand("use calendar --name Source");
    view.addCommand("create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    view.addCommand("copy event Meeting on 2025-05-05T10:00 --target Target to 2025-05-06T10:00");
    view.addCommand("exit");

    controller.start();

    assertEquals(1, manager.getCalendar("Source").getAllEvents().size());
    assertEquals(1, manager.getCalendar("Target").getAllEvents().size());
  }

  @Test
  public void testCopyEventsOnDate() {
    view.addCommand("create calendar --name Archive --timezone America/New_York");
    view.addCommand("create event \"Morning Meeting\" from 2025-05-05T09:00 to 2025-05-05T10:00");
    view.addCommand("create event \"Lunch\" from 2025-05-05T12:00 to 2025-05-05T13:00");
    view.addCommand("create event \"Afternoon Review\" from 2025-05-05T15:00 to 2025-05-05T16:00");
    view.addCommand("copy events on 2025-05-05 --target Archive to 2025-05-10");
    view.addCommand("exit");

    controller.start();

    // Fixed: Use "personal" instead of "default"
    assertEquals(3, manager.getCalendar("personal").getAllEvents().size());
    assertEquals(3, manager.getCalendar("Archive").getAllEvents().size());
  }

  @Test
  public void testCopyEventsBetweenDates() {
    view.addCommand("create calendar --name Backup --timezone America/New_York");
    view.addCommand("create event Event1 from 2025-05-01T10:00 to 2025-05-01T11:00");
    view.addCommand("create event Event2 from 2025-05-03T10:00 to 2025-05-03T11:00");
    view.addCommand("create event Event3 from 2025-05-05T10:00 to 2025-05-05T11:00");
    view.addCommand("copy events between 2025-05-02 and 2025-05-04 --target Backup to 2025-06-01");
    view.addCommand("exit");

    controller.start();

    assertEquals(1, manager.getCalendar("Backup").getAllEvents().size());
  }

  @Test
  public void testEditCalendarName() {
    view.addCommand("create calendar --name OldName --timezone America/New_York");
    view.addCommand("edit calendar --name OldName --property name NewName");
    view.addCommand("exit");

    controller.start();

    assertTrue(manager.calendarExists("NewName"));
  }

  @Test
  public void testEditCalendarTimezone() {
    view.addCommand("create calendar --name Travel --timezone America/New_York");
    view.addCommand("edit calendar --name Travel --property timezone Asia/Tokyo");
    view.addCommand("exit");

    controller.start();

    assertEquals(ZoneId.of("Asia/Tokyo"), manager.getCalendarTimezone("Travel"));
  }

  @Test
  public void testExportToIcalFormat() {
    String filePath = "test_multi_calendar.ical";
    testFiles.add(filePath);

    view.addCommand("create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    view.addCommand("export cal " + filePath);
    view.addCommand("exit");

    controller.start();

    File exportFile = new File(filePath);
    assertTrue(exportFile.exists());
  }

  @Test
  public void testCompleteWorkflow() {
    String csvPath = "test_workflow.csv";
    String icalPath = "test_workflow.ical";
    testFiles.add(csvPath);
    testFiles.add(icalPath);

    view.addCommand("create calendar --name Work --timezone America/New_York");
    view.addCommand("create calendar --name Personal --timezone America/Los_Angeles");
    view.addCommand("use calendar --name Work");
    view.addCommand("create event \"Team Meeting\" from 2025-05-05T10:00 to 2025-05-05T11:00");
    view.addCommand("edit event description \"Team Meeting\" from "
        +
        "2025-05-05T10:00 to 2025-05-05T11:00 with \"Q2 Planning\"");
    view.addCommand("copy event \"Team Meeting\" on "
        +
        "2025-05-05T10:00 --target Personal to 2025-05-06T10:00");
    view.addCommand("export cal " + csvPath);
    view.addCommand("use calendar --name Personal");
    view.addCommand("export cal " + icalPath);
    view.addCommand("exit");

    controller.start();

    assertTrue(new File(csvPath).exists());
    assertTrue(new File(icalPath).exists());
    assertEquals(1, manager.getCalendar("Work").getAllEvents().size());
    assertEquals(1, manager.getCalendar("Personal").getAllEvents().size());
  }

  @Test
  public void testTimezoneConversionWorkflow() {
    view.addCommand("create calendar --name NY --timezone America/New_York");
    view.addCommand("create calendar --name Tokyo --timezone Asia/Tokyo");
    view.addCommand("use calendar --name NY");
    view.addCommand("create event \"Conference Call\" "
        +
        "from 2025-05-05T09:00 to 2025-05-05T10:00");
    view.addCommand("copy event \"Conference Call\" "
        +
        "on 2025-05-05T09:00 --target Tokyo to 2025-05-05T22:00");
    view.addCommand("exit");

    controller.start();

    manager.setActiveCalendar("Tokyo");
    List<Ievent> tokyoEvents = manager.getActiveCalendar().getAllEvents();
    assertEquals(1, tokyoEvents.size());
    assertEquals(22, tokyoEvents.get(0).getStartDateTime().getHour());
  }

  @Test
  public void testCopyAllDayEvents() {
    view.addCommand("create calendar --name Holidays --timezone America/New_York");
    view.addCommand("create event \"Independence Day\" on 2025-07-04");
    view.addCommand("copy event \"Independence Day\" "
        +
        "on 2025-07-04T08:00 --target Holidays to 2026-07-04T08:00");
    view.addCommand("exit");

    controller.start();

    assertEquals(1, manager.getCalendar("personal").getAllEvents().size());
    assertEquals(1, manager.getCalendar("Holidays").getAllEvents().size());
  }

  @Test
  public void testCopyEventSeries() {
    view.addCommand("create calendar --name Weekly --timezone America/New_York");
    view.addCommand("create event \"Standup\" "
        +
        "from 2025-05-05T09:00 to 2025-05-05T09:30 repeats MTWRF for 5 times");
    view.addCommand("copy events between 2025-05-05 and 2025-05-09 --target Weekly to 2025-06-01");
    view.addCommand("exit");

    controller.start();

    // Fixed: Use "personal" instead of "default"
    assertEquals(5, manager.getCalendar("personal").getAllEvents().size());
    assertTrue(manager.getCalendar("Weekly").getAllEvents().size() >= 5);
  }

  @Test
  public void testPrintEventsAcrossCalendars() {
    view.addCommand("create calendar --name Work --timezone America/New_York");
    view.addCommand("create event Meeting1 from 2025-05-05T10:00 to 2025-05-05T11:00");
    view.addCommand("use calendar --name Work");
    view.addCommand("create event Meeting2 from 2025-05-05T14:00 to 2025-05-05T15:00");
    view.addCommand("print events on 2025-05-05");
    view.addCommand("exit");

    controller.start();

    String output = view.getMessages().toString();
    assertTrue(output.contains("Meeting2"));
  }

  // Test view implementation
  private static class TestView implements IcalendarView {
    private final List<String> commands = new ArrayList<>();
    private final List<String> messages = new ArrayList<>();
    private final List<String> errors = new ArrayList<>();
    private int commandIndex = 0;

    @Override
    public String getCommand() {
      if (commandIndex < commands.size()) {
        return commands.get(commandIndex++);
      }
      return null;
    }

    public void addCommand(String command) {
      commands.add(command);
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