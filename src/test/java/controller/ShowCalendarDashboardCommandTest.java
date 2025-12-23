package controller;

import static org.junit.Assert.assertTrue;

import calendar.controller.CalendarController;
import calendar.controller.CommandContext;
import calendar.controller.commands.ShowCalendarDashboardCommand;
import calendar.model.Calendar;
import calendar.model.CalendarManager;
import calendar.model.Event;
import calendar.model.IcalendarManager;
import calendar.view.IcalendarView;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests for ShowCalendarDashboardCommand.
 * Validates dashboard command parsing and execution.
 */
public class ShowCalendarDashboardCommandTest {
  private IcalendarManager model;
  private TestView view;
  private CalendarController controller;
  private CommandContext context;
  private static final ZoneId TIMEZONE = ZoneId.of("America/New_York");

  /**
   * Setup before each test.
   */

  @Before
  public void setUp() {
    model = new CalendarManager();
    view = new TestView();
    controller = new CalendarController(model, view);
    context = new CommandContext(model, view, new HashMap<>());

    model.createCalendar("Test", TIMEZONE);
    model.setActiveCalendar("Test");
  }

  @Test
  public void testParseDashboardCommand() {
    String command = "show calendar dashboard from 2025-01-01 to 2025-01-31";
    ShowCalendarDashboardCommand cmd = ShowCalendarDashboardCommand.parse(command, context);

    cmd.execute();
    String output = view.getLastMessage();

    assertTrue(output.contains("Calendar Dashboard"));
    assertTrue(output.contains("2025-01-01"));
    assertTrue(output.contains("2025-01-31"));
  }

  @Test
  public void testDashboardCommandWithNoEvents() {
    controller.processCommand("show calendar dashboard from 2025-01-01 to 2025-01-31");

    String output = view.getLastMessage();
    assertTrue(output.contains("Total Number of Events: 0"));
  }

  @Test
  public void testDashboardCommandWithEvents() {
    Calendar calendar = (Calendar) model.getActiveCalendar();
    ZonedDateTime start1 = ZonedDateTime.of(2025, 1, 5, 10, 0, 0, 0, TIMEZONE);
    Event event1 = new Event("Meeting", start1);
    event1.setEndDateTime(start1.plusHours(1));
    event1.setLocation("online");
    calendar.addEvent(event1);

    ZonedDateTime start2 = ZonedDateTime.of(2025, 1, 10, 14, 0, 0, 0, TIMEZONE);
    Event event2 = new Event("Lunch", start2);
    event2.setEndDateTime(start2.plusHours(1));
    event2.setLocation("Office");
    calendar.addEvent(event2);

    controller.processCommand("show calendar dashboard from 2025-01-01 to 2025-01-31");

    String output = view.getLastMessage();
    assertTrue(output.contains("Total Number of Events: 2"));
    assertTrue(output.contains("Events by Subject"));
    assertTrue(output.contains("Meeting"));
    assertTrue(output.contains("Lunch"));
    assertTrue(output.contains("Average Events per Day"));
    assertTrue(output.contains("Busiest Day"));
    assertTrue(output.contains("Online Events"));
  }

  @Test
  public void testDashboardCommandOnlinePercentage() {
    Calendar calendar = (Calendar) model.getActiveCalendar();


    for (int i = 0; i < 2; i++) {
      ZonedDateTime start = ZonedDateTime.of(2025, 1, 5 + i, 10, 0, 0, 0, TIMEZONE);
      Event event = new Event("Online Meeting " + i, start);
      event.setEndDateTime(start.plusHours(1));
      event.setLocation("online");
      calendar.addEvent(event);
    }


    for (int i = 0; i < 2; i++) {
      ZonedDateTime start = ZonedDateTime.of(2025, 1, 10 + i, 10, 0, 0, 0, TIMEZONE);
      Event event = new Event("Office Meeting " + i, start);
      event.setEndDateTime(start.plusHours(1));
      event.setLocation("Office");
      calendar.addEvent(event);
    }

    controller.processCommand("show calendar dashboard from 2025-01-01 to 2025-01-31");

    String output = view.getLastMessage();
    assertTrue(output.contains("Online Events: 50.00%"));
    assertTrue(output.contains("Not Online Events: 50.00%"));
  }

  @Test(expected = IllegalArgumentException.class)
  public void testInvalidCommandFormat() {
    ShowCalendarDashboardCommand.parse("show dashboard 2025-01-01", context);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testInvalidDateFormat() {
    ShowCalendarDashboardCommand.parse("show calendar dashboard from 01-01-2025 to 01-31-2025",
        context);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testMissingToKeyword() {
    ShowCalendarDashboardCommand.parse("show calendar dashboard from 2025-01-01 2025-01-31",
        context);
  }

  @Test
  public void testDashboardWithoutActiveCalendar() {
    IcalendarManager emptyModel = new CalendarManager();
    CommandContext emptyContext = new CommandContext(emptyModel, view, new HashMap<>());

    String command = "show calendar dashboard from 2025-01-01 to 2025-01-31";
    ShowCalendarDashboardCommand cmd = ShowCalendarDashboardCommand.parse(command, emptyContext);

    try {
      cmd.execute();
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("No active calendar"));
    }
  }

  @Test
  public void testDashboardDescriptionMethod() {
    String command = "show calendar dashboard from 2025-01-01 to 2025-01-31";
    ShowCalendarDashboardCommand cmd = ShowCalendarDashboardCommand.parse(command, context);

    String description = cmd.getDescription();
    assertTrue(description.contains("2025-01-01"));
    assertTrue(description.contains("2025-01-31"));
  }

  @Test
  public void testDashboardWithMultipleMonths() {
    Calendar calendar = (Calendar) model.getActiveCalendar();

    ZonedDateTime jan = ZonedDateTime.of(2025, 1, 15, 10, 0, 0, 0, TIMEZONE);
    Event event1 = new Event("Jan Event", jan);
    event1.setEndDateTime(jan.plusHours(1));
    calendar.addEvent(event1);

    ZonedDateTime feb = ZonedDateTime.of(2025, 2, 15, 10, 0, 0, 0, TIMEZONE);
    Event event2 = new Event("Feb Event", feb);
    event2.setEndDateTime(feb.plusHours(1));
    calendar.addEvent(event2);

    controller.processCommand("show calendar dashboard from 2025-01-01 to 2025-02-28");

    String output = view.getLastMessage();
    assertTrue(output.contains("Total Number of Events: 2"));
    assertTrue(output.contains("Events by Month"));
  }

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
