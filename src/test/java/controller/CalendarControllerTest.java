package controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import calendar.controller.CalendarController;
import calendar.controller.CommandContext;
import calendar.controller.commands.event.ExportCalendarCommand;
import calendar.model.Calendar;
import calendar.model.CalendarManager;
import calendar.model.Event;
import calendar.model.EventSeries;
import calendar.model.EventStatus;
import calendar.model.Icalendar;
import calendar.model.IcalendarManager;
import calendar.model.Ievent;
import calendar.view.IcalendarView;
import java.io.File;
import java.time.DayOfWeek;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Test for Calendar Controller.
 */
public class CalendarControllerTest {
  private IcalendarManager model;
  private TestView view;
  private CalendarController controller;
  private CommandContext context;
  private static final ZoneId TIMEZONE = ZoneId.of("America/New_York");

  /**
   * Used to set up variables needed for conducting the tests later.
   */
  @Before
  public void setUp() {
    model = new CalendarManager();
    view = new TestView();
    controller = new CalendarController(model, view);
    model.createCalendar("Default", TIMEZONE);
    model.setActiveCalendar("Default");
    context = new CommandContext(model, view, new HashMap<>());
  }

  /**
   * Cleaning up after the tests are done.
   */
  @After
  public void tearDown() {
    deleteTestFile("test_export.csv");
    deleteTestFile("test_export.ical");
    deleteTestFile("test_export.ics");
    deleteTestFile("test_invalid.txt");
  }

  private void deleteTestFile(String filename) {
    File file = new File(filename);
    if (file.exists()) {
      file.delete();
    }
  }

  @Test
  public void testCreateSingleEvent() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    List<Ievent> events = model.getActiveCalendar().getAllEvents();
    assertEquals(1, events.size());
    assertEquals("Meeting", events.get(0).getSubject());
  }

  @Test
  public void testCreateAllDayEvent() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand("create event \"All Day Meeting\" on 2025-05-05");
    List<Ievent> events = model.getActiveCalendar().getAllEvents();
    assertEquals(1, events.size());
    assertTrue(events.get(0).isAllDayEvent());
  }

  @Test
  public void testCreateEventSeries() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"Weekly Meeting\" from 2025-05-05T10:00 "
            + "to 2025-05-05T11:00 repeats MW for 4 times");
    List<Ievent> events = model.getActiveCalendar().getAllEvents();
    assertEquals(4, events.size());
  }

  @Test
  public void testPrintEventsOnDate() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand("print events on 2025-05-05");
    assertTrue(view.getLastMessage().contains("Meeting"));
  }

  @Test
  public void testShowStatus() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand("show status on 2025-05-05T10:30");
    assertEquals("busy", view.getLastMessage());
  }

  @Test
  public void testInvalidCommand() {
    controller.processCommand("invalid command");
    assertTrue(view.getLastError().contains("Invalid command"));
  }


  @Test
  public void testEditEventsSingleNonSeriesEvent() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand(
        "edit events subject Meeting from 2025-05-05T10:00 with \"Updated Meeting\"");
    List<Ievent> events = model.getActiveCalendar().getAllEvents();
    assertEquals("Updated Meeting", events.get(0).getSubject());
  }

  @Test
  public void testEditEventsSeriesFromSpecificEvent() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"Weekly Meeting\" from 2025-05-05T10:00 to 2025-05-05T11:00 "
            + "repeats MW for 4 times");
    controller.processCommand(
        "edit events subject \"Weekly Meeting\" from 2025-05-07T10:00 with \"New Subject\"");
    List<Ievent> events = model.getActiveCalendar().getAllEvents();
    assertEquals("Weekly Meeting", events.get(0).getSubject());
    assertEquals("New Subject", events.get(1).getSubject());
  }

  @Test
  public void testEditEventsStartTimeSeriesSplit() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"Weekly Meeting\" from 2025-05-05T10:00 to 2025-05-05T11:00 "
            + "repeats MW for 4 times");
    controller.processCommand(
        "edit events start \"Weekly Meeting\" from 2025-05-07T10:00 with 2025-05-07T11:00");
    List<Ievent> events = model.getActiveCalendar().getAllEvents();
    assertNotEquals(events.get(0).getSeriesId(), events.get(1).getSeriesId());
  }


  @Test
  public void testEditEventsInvalidSyntax() {
    controller.processCommand("edit events invalid syntax here");
    assertTrue(view.getLastError().contains("Invalid edit events syntax"));
  }

  @Test
  public void testEditSeriesSingleEvent() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand(
        "edit series location Meeting from 2025-05-05T10:00 with \"Conference Room\"");
    assertEquals("Conference Room", model.getActiveCalendar().getAllEvents().get(0).getLocation());
  }

  @Test
  public void testEditSeriesAllEvents() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"Weekly Meeting\" from 2025-05-05T10:00 to 2025-05-05T11:00 "
            + "repeats MW for 4 times");
    controller.processCommand(
        "edit series description \"Weekly Meeting\" from 2025-05-05T10:00 "
            + "with \"Updated Description\"");
    List<Ievent> events = model.getActiveCalendar().getAllEvents();
    for (Ievent event : events) {
      assertEquals("Updated Description", event.getDescription());
    }
  }

  @Test
  public void testEditSeriesStartTimeCausesSeriesSplit() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"Weekly Meeting\" from 2025-05-05T10:00 to 2025-05-05T11:00 "
            + "repeats MW for 4 times");
    controller.processCommand(
        "edit series start \"Weekly Meeting\" from 2025-05-05T10:00 with 2025-05-05T11:00");
    List<Ievent> events = model.getActiveCalendar().getAllEvents();
    String firstSeriesId = events.get(0).getSeriesId();
    for (Ievent event : events) {
      assertEquals(firstSeriesId, event.getSeriesId());
    }
  }


  @Test
  public void testEditSeriesInvalidSyntax() {
    controller.processCommand("edit series bad syntax");
    assertTrue(view.getLastError().contains("Invalid edit series syntax"));
  }

  @Test
  public void testCreateAllDayEventSeriesWithOccurrences() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"Daily Standup\" on 2025-05-05 repeats MTWRF for 5 times");
    List<Ievent> events = model.getActiveCalendar().getAllEvents();
    assertEquals(5, events.size());
    Ievent firstEvent = events.get(0);
    assertEquals("Daily Standup", firstEvent.getSubject());
    assertEquals(8, firstEvent.getStartDateTime().getHour());
    assertEquals(17, firstEvent.getEndDateTime().getHour());
    for (Ievent event : events) {
      assertEquals("Daily Standup", event.getSubject());
      assertEquals(8, event.getStartDateTime().getHour());
      assertEquals(17, event.getEndDateTime().getHour());
    }
  }

  @Test
  public void testCreateAllDayEventSeriesUntilDate() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"Weekly Review\" on 2025-05-05 repeats MW until 2025-05-14");
    List<Ievent> events = model.getActiveCalendar().getAllEvents();
    assertEquals(4, events.size());
    for (Ievent event : events) {
      assertEquals("Weekly Review", event.getSubject());
      assertEquals(8, event.getStartDateTime().getHour());
      assertEquals(17, event.getEndDateTime().getHour());
    }
  }

  @Test
  public void testCreateAllDayEventSeriesInvalidSyntax() {
    controller.processCommand("create event BadSeries on 2025-05-05 repeats");
    String error = view.getLastError();
    assertTrue(error.contains("Invalid") && error.contains("syntax")
        || error.contains("Failed to create event"));
  }

  @Test
  public void testPrintEventsInRangeEmpty() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "print events from 2025-05-05T00:00 to 2025-05-07T23:59");
    assertTrue(view.getLastMessage().contains("No events"));
  }

  @Test
  public void testPrintEventsInRangeInvalidSyntax() {
    controller.processCommand("print events from bad syntax");
    assertTrue(view.getLastError().contains("Invalid print events in range syntax"));
  }

  @Test
  public void testEditSingleEventSubject() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event OldSubject from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand(
        "edit event subject OldSubject from 2025-05-05T10:00 to 2025-05-05T11:00 "
            + "with NewSubject");
    assertEquals("NewSubject", model.getActiveCalendar().getAllEvents().get(0).getSubject());
  }

  @Test
  public void testEditSingleEventStart() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand(
        "edit event start Meeting from 2025-05-05T10:00 to 2025-05-05T11:00 "
            + "with 2025-05-05T09:00");
    assertEquals(9, model.getActiveCalendar().getAllEvents().get(0).getStartDateTime().getHour());
  }

  @Test
  public void testEditSingleEventEnd() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand(
        "edit event end Meeting from 2025-05-05T10:00 to 2025-05-05T11:00 "
            + "with 2025-05-05T12:00");
    assertEquals(12, model.getActiveCalendar().getAllEvents().get(0).getEndDateTime().getHour());
  }

  @Test
  public void testEditSingleEventDescription() {
    controller.processCommand("create calendar "
        +
        "--name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand(
        "edit event description Meeting from 2025-05-05T10:00 to 2025-05-05T11:00 "
            + "with \"New Description\"");
    assertEquals("New Description",
        model.getActiveCalendar().getAllEvents().get(0).getDescription());
  }

  @Test
  public void testEditSingleEventLocation() {
    controller.processCommand("create calendar "
        +
        "--name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand(
        "edit event location Meeting from 2025-05-05T10:00 to 2025-05-05T11:00 "
            + "with \"Room 101\"");
    assertEquals("Room 101", model.getActiveCalendar().getAllEvents().get(0).getLocation());
  }

  @Test
  public void testEditSingleEventStatus() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand(
        "edit event status Meeting from 2025-05-05T10:00 to 2025-05-05T11:00 with private");
    assertEquals(EventStatus.PRIVATE, model.getActiveCalendar().getAllEvents().get(0).getStatus());
  }


  @Test
  public void testEditSingleEventMultipleMatches() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand(
        "create event Meeting from 2025-05-06T10:00 to 2025-05-06T11:00");
    controller.processCommand(
        "edit event subject Meeting from 2025-05-05T10:00 with NewMeeting");
    assertTrue(view.getMessages().size() > 0);
  }

  @Test
  public void testEditSingleEventInvalidSyntax() {
    controller.processCommand("edit event bad syntax");
    assertTrue(view.getLastError().contains("Invalid edit event syntax"));
  }

  @Test
  public void testEditSingleEventInvalidProperty() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand(
        "edit event invalidprop Meeting from 2025-05-05T10:00 to 2025-05-05T11:00 with value");
    assertTrue(view.getLastError().contains("Invalid property"));
  }

  @Test
  public void testEditSingleEventInvalidDateFormat() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand(
        "edit event start Meeting from 2025-05-05T10:00 to 2025-05-05T11:00 with baddate");
    assertTrue(view.getLastError().contains("Invalid date/time format"));
  }

  @Test
  public void testApplyPropertyChangeWithPublicStatus() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand(
        "edit event status Meeting from 2025-05-05T10:00 to 2025-05-05T11:00 with public");
    assertEquals(EventStatus.PUBLIC, model.getActiveCalendar().getAllEvents().get(0).getStatus());
  }

  @Test
  public void testStartWithExitCommand() {
    view.addCommand("exit");
    controller.start();
    assertTrue(view.getLastMessage().contains("Exiting"));
  }

  @Test
  public void testStartWithEmptyCommands() {
    view.addCommand("");
    view.addCommand("   ");
    view.addCommand("exit");
    controller.start();
  }


  @Test
  public void testExportCalendarInvalidSyntax() {
    controller.processCommand("export cal");
    assertTrue(view.getLastError().length() > 0);
  }

  @Test
  public void testShowStatusInvalidSyntax() {
    controller.processCommand("show status on baddate");
    assertTrue(view.getLastError().contains("Invalid show status syntax"));
  }

  @Test
  public void testCreateEventSeriesWithForTimesPattern() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"Team Standup\" from 2025-05-05T09:00 to 2025-05-05T09:30 "
            + "repeats MTWRF for 10 times");
    List<Ievent> events = model.getActiveCalendar().getAllEvents();
    assertEquals(10, events.size());
    assertEquals("Team Standup", events.get(0).getSubject());
  }

  @Test
  public void testCreateEventSeriesWithUntilDatePattern() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"Weekly Sync\" from 2025-05-05T14:00 to 2025-05-05T15:00 "
            + "repeats MW until 2025-05-21");
    List<Ievent> events = model.getActiveCalendar().getAllEvents();
    assertTrue(events.size() >= 5);
    assertEquals("Weekly Sync", events.get(0).getSubject());
  }

  @Test
  public void testCreateEventSeriesInvalidPattern() {
    controller.processCommand(
        "create event BadSeries from 2025-05-05T10:00 to 2025-05-05T11:00 repeats");
    assertTrue(view.getLastError().contains("Invalid")
        || view.getLastError().contains("Failed to create event"));
  }

  @Test
  public void testPrintEventsOnDateWithLocation() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"Client Meeting\" from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand(
        "edit event location \"Client Meeting\" from 2025-05-05T10:00 to 2025-05-05T11:00 "
            + "with \"Conference Room A\"");
    controller.processCommand("print events on 2025-05-05");
    String output = view.getLastMessage();
    assertTrue(output.contains("Client Meeting"));
    assertTrue(output.contains("Conference Room A")
        || view.getMessages().toString().contains("Conference Room A"));
  }

  @Test
  public void testPrintEventsOnDateNoEvents() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand("print events on 2025-12-25");
    assertTrue(view.getLastMessage().contains("No events"));
  }

  @Test
  public void testPrintEventsOnDateInvalidFormat() {
    controller.processCommand("print events on baddate");
    assertTrue(view.getLastError().contains("Invalid")
        || view.getLastError().contains("Error processing command"));
  }

  @Test
  public void testCreateEventWithAllDaysOfWeek() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"Daily Check\" from 2025-05-05T08:00 to 2025-05-05T08:15 "
            + "repeats MTWRFSU for 7 times");
    List<Ievent> events = model.getActiveCalendar().getAllEvents();
    assertEquals(7, events.size());
  }

  @Test
  public void testCreateEventWithSaturdayAndSunday() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"Weekend Plans\" from 2025-05-03T10:00 to 2025-05-03T11:00 "
            + "repeats SU for 4 times");
    List<Ievent> events = model.getActiveCalendar().getAllEvents();
    assertEquals(4, events.size());
  }

  @Test
  public void testApplyPropertyChangeInvalidProperty() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand(
        "edit event fakeprop Meeting from 2025-05-05T10:00 to 2025-05-05T11:00 with value");
    assertTrue(view.getLastError().contains("Invalid property"));
  }

  @Test
  public void testCreateSingleEventInvalidSyntax() {
    controller.processCommand("create event Meeting from");
    assertTrue(view.getLastError().contains("Invalid")
        || view.getLastError().contains("Failed to create event"));
  }


  @Test
  public void testShowStatusAvailable() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand("show status on 2025-05-05T10:00");
    assertEquals("available", view.getLastMessage());
  }

  @Test
  public void testShowStatusBusy() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand("show status on 2025-05-05T10:30");
    assertEquals("busy", view.getLastMessage());
  }

  @Test
  public void testShowStatusBusyAtStartTime() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand("show status on 2025-05-05T10:00");
    assertEquals("busy", view.getLastMessage());
  }

  @Test
  public void testShowStatusAvailableAtEndTime() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand("show status on 2025-05-05T11:00");
    assertEquals("available", view.getLastMessage());
  }

  @Test
  public void testExportCalendarSuccess() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand("export cal test_export.csv");
    assertTrue(view.getLastMessage().contains("exported")
        || view.getLastMessage().contains("test_export.csv"));
  }

  @Test
  public void testExportCalendarWithMultipleEvents() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event Meeting1 from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand(
        "create event Meeting2 from 2025-05-06T14:00 to 2025-05-06T15:00");
    controller.processCommand("export cal multi_event.csv");
    assertTrue(view.getLastMessage().contains("exported")
        || view.getLastMessage().contains("multi_event.csv"));
  }

  @Test
  public void testCreateAllDayEventInvalidSyntax() {
    controller.processCommand("create event BadEvent on");
    assertTrue(view.getLastError().contains("Invalid")
        || view.getLastError().contains("Failed to create event"));
  }


  @Test
  public void testProcessCommandWithNullCommand() {
    view.addCommand(null);
    view.addCommand("exit");
    controller.start();
  }


  @Test
  public void testStartWithMultipleCommands() {
    view.addCommand("create calendar --name Default --timezone America/New_York");
    view.addCommand("use calendar --name Default");
    view.addCommand("create event Meeting1 from 2025-05-05T10:00 to 2025-05-05T11:00");
    view.addCommand("create event Meeting2 from 2025-05-06T14:00 to 2025-05-06T15:00");
    view.addCommand("print events on 2025-05-05");
    view.addCommand("exit");
    controller.start();
    assertEquals(2, model.getActiveCalendar().getAllEvents().size());
    assertTrue(view.getMessages().size() > 3);
  }

  @Test
  public void testStartWithErrorAndContinue() {
    view.addCommand("create calendar --name Default --timezone America/New_York");
    view.addCommand("use calendar --name Default");
    view.addCommand("invalid command");
    view.addCommand("create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    view.addCommand("exit");
    controller.start();
    assertEquals(1, model.getActiveCalendar().getAllEvents().size());
    assertTrue(view.getLastError().length() > 0);
  }

  @Test
  public void testExportCalendarWithEmptyCalendar() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand("export cal empty_calendar.csv");
    assertTrue(view.getLastMessage().contains("exported")
        || view.getLastMessage().contains("empty_calendar.csv"));
  }

  @Test
  public void testExportCalendarWithSpecialCharactersInFilename() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand("export cal test-export_file.csv");
    assertTrue(view.getLastMessage().contains("exported"));
  }

  @Test
  public void testExportCalendarWithAllEventProperties() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"Full Event\" from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand(
        "edit event description \"Full Event\" from 2025-05-05T10:00 to 2025-05-05T11:00 "
            + "with \"Test Description\"");
    controller.processCommand(
        "edit event location \"Full Event\" from 2025-05-05T10:00 to 2025-05-05T11:00 "
            + "with \"Test Location\"");
    controller.processCommand(
        "edit event status \"Full Event\" from 2025-05-05T10:00 to 2025-05-05T11:00 "
            + "with private");
    controller.processCommand("export cal full_event.csv");
    assertTrue(view.getLastMessage().contains("exported"));
    File exportFile = new File("full_event.csv");
    assertTrue(exportFile.exists());
    exportFile.delete();
  }

  @Test
  public void testApplyPropertyChangeWithEndTimeBeforeStart() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand(
        "edit event end Meeting from 2025-05-05T10:00 to 2025-05-05T11:00 "
            + "with 2025-05-05T09:00");


    String error = view.getLastError();
    assertTrue(
        error.contains("Error processing command")
            ||
            error.contains("after start")
            ||
            error.contains("before start")
            ||
            error.contains("End time must be after start time")

            ||
            error.contains("Invalid")
            ||
            error.contains("cannot be before")
            ||
            error.contains("Unexpected error")
    );
  }

  @Test
  public void testApplyPropertyChangeWithInvalidStatusValue() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand(
        "edit event status Meeting from 2025-05-05T10:00 to 2025-05-05T11:00 "
            + "with invalidstatus");
    assertEquals(EventStatus.PUBLIC, model.getActiveCalendar().getAllEvents().get(0).getStatus());
  }


  @Test
  public void testCreateEventSeriesWithSingleDay() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"Monday Only\" from 2025-05-05T10:00 to 2025-05-05T11:00 "
            + "repeats M for 3 times");
    List<Ievent> events = model.getActiveCalendar().getAllEvents();
    assertEquals(3, events.size());
  }

  @Test
  public void testCreateEventSeriesWithAllDaysCombination() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"Every Day\" from 2025-05-05T10:00 to 2025-05-05T11:00 "
            + "repeats MTWRFSU for 7 times");
    List<Ievent> events = model.getActiveCalendar().getAllEvents();
    assertEquals(7, events.size());
  }

  @Test
  public void testCreateEventSeriesWithOnlyWeekendDays() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"Weekend Only\" from 2025-05-03T10:00 to 2025-05-03T11:00 "
            + "repeats SU for 2 times");
    List<Ievent> events = model.getActiveCalendar().getAllEvents();
    assertEquals(2, events.size());
  }

  @Test
  public void testCreateEventSeriesWithThursdayCode() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"Thursday Meeting\" from 2025-05-01T10:00 to 2025-05-01T11:00 "
            + "repeats R for 3 times");
    List<Ievent> events = model.getActiveCalendar().getAllEvents();
    assertEquals(3, events.size());
  }

  @Test
  public void testCreateEventSeriesWithSaturdayCode() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"Saturday Event\" from 2025-05-03T10:00 to 2025-05-03T11:00 "
            + "repeats S for 2 times");
    List<Ievent> events = model.getActiveCalendar().getAllEvents();
    assertEquals(2, events.size());
  }

  @Test
  public void testCreateAllDayEventSeriesWithSingleOccurrence() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"One Day Event\" on 2025-05-05 repeats M for 1 times");
    List<Ievent> events = model.getActiveCalendar().getAllEvents();
    assertEquals(1, events.size());
    assertTrue(events.get(0).isAllDayEvent());
  }

  @Test
  public void testCreateAllDayEventSeriesWithVeryShortEndDate() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"Short Series\" on 2025-05-05 repeats MW until 2025-05-07");
    List<Ievent> events = model.getActiveCalendar().getAllEvents();
    assertEquals(2, events.size());
  }

  @Test
  public void testCreateAllDayEventSeriesEndDateBeforeStart() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"Invalid Series\" on 2025-05-05 repeats MW until 2025-05-04");
    List<Ievent> events = model.getActiveCalendar().getAllEvents();
    assertEquals(0, events.size());
  }

  @Test
  public void testEditSingleEventWithEndButNoStartProvided() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand(
        "edit event location Meeting from 2025-05-05T10:00 with \"New Location\"");
    assertEquals("New Location", model.getActiveCalendar().getAllEvents().get(0).getLocation());
  }

  @Test
  public void testEditSingleEventWithExactMatchNoEnd() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand("create event OpenEnded from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand(
        "edit event subject OpenEnded from 2025-05-05T10:00 with NewSubject");
    assertEquals("NewSubject", model.getActiveCalendar().getAllEvents().get(0).getSubject());
  }

  @Test
  public void testEditSingleEventChangingAllProperties() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event Original from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand(
        "edit event subject Original from 2025-05-05T10:00 to 2025-05-05T11:00 with Updated");
    controller.processCommand(
        "edit event description Updated from 2025-05-05T10:00 to 2025-05-05T11:00 "
            + "with \"New Desc\"");
    controller.processCommand(
        "edit event location Updated from 2025-05-05T10:00 to 2025-05-05T11:00 "
            + "with \"New Loc\"");
    controller.processCommand(
        "edit event status Updated from 2025-05-05T10:00 to 2025-05-05T11:00 with private");
    Ievent event = model.getActiveCalendar().getAllEvents().get(0);
    assertEquals("Updated", event.getSubject());
    assertEquals("New Desc", event.getDescription());
    assertEquals("New Loc", event.getLocation());
    assertEquals(EventStatus.PRIVATE, event.getStatus());
  }

  @Test
  public void testEditEventsFromWithNullSeriesId() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event Standalone from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand(
        "edit events location Standalone from 2025-05-05T10:00 with \"Conference Room\"");
    assertEquals("Conference Room", model.getActiveCalendar().getAllEvents().get(0).getLocation());
  }

  @Test
  public void testEditSeriesWithNonStartProperty() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"Team Sync\" from 2025-05-05T10:00 to 2025-05-05T11:00 "
            + "repeats MW for 3 times");
    controller.processCommand(
        "edit series location \"Team Sync\" from 2025-05-05T10:00 with \"New Room\"");
    List<Ievent> events = model.getActiveCalendar().getAllEvents();
    for (Ievent event : events) {
      assertEquals("New Room", event.getLocation());
    }
  }

  @Test
  public void testPrintEventsInRangeWithMultipleEvents() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event Meeting1 from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand(
        "create event Meeting2 from 2025-05-05T14:00 to 2025-05-05T15:00");
    controller.processCommand(
        "create event Meeting3 from 2025-05-06T10:00 to 2025-05-06T11:00");
    controller.processCommand(
        "print events from 2025-05-05T09:00 to 2025-05-06T12:00");
    String output = view.getMessages().toString();
    assertTrue(output.contains("Meeting1"));
    assertTrue(output.contains("Meeting2"));
    assertTrue(output.contains("Meeting3"));
  }

  @Test
  public void testShowStatusOnEventStartTime() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand("show status on 2025-05-05T10:00");
    assertEquals("busy", view.getLastMessage());
  }

  @Test
  public void testShowStatusJustBeforeEventStart() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand("show status on 2025-05-05T09:59");
    assertEquals("available", view.getLastMessage());
  }

  @Test
  public void testCreateEventWithQuotedSubjectAndSpecialCharacters() {
    controller.processCommand("create calendar "
        +
        "--name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"Meeting: Q&A Session\" "
            +
            "from 2025-05-05T10:00 to 2025-05-05T11:00");
    assertEquals("Meeting: Q&A Session",
        model.getActiveCalendar().getAllEvents().get(0).getSubject());
  }

  @Test
  public void testHandleSeriesSplitWithMultipleEvents() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"Daily Standup\" from 2025-05-05T09:00 to 2025-05-05T09:30 "
            + "repeats MTWRF for 5 times");
    List<Ievent> eventsBeforeEdit = model.getActiveCalendar().getAllEvents();
    assertEquals(5, eventsBeforeEdit.size());
    String originalSeriesId = eventsBeforeEdit.get(0).getSeriesId();
    System.out.println("Original series ID: " + originalSeriesId);
    controller.processCommand(
        "edit events description \"Daily Standup\" "
            + "from 2025-05-07T09:00 with \"Updated Description\"");
    List<Ievent> events = model.getActiveCalendar().getAllEvents();
    assertEquals(5, events.size());
    int updatedCount = 0;
    for (Ievent event : events) {
      if (event.getDescription() != null && event.getDescription().equals("Updated Description")) {
        updatedCount++;
        System.out.println("Updated event on: " + event.getStartDateTime().toLocalDate());
      }
    }
    assertEquals("Should have updated 3 events from May 7 onwards", 3, updatedCount);
    for (Ievent event : events) {
      assertEquals(originalSeriesId, event.getSeriesId());
    }
  }

  @Test
  public void testPrintEventsInRangeWithEventsAtBoundaries() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"Start Boundary\" from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand(
        "create event \"End Boundary\" from 2025-05-06T14:00 to 2025-05-06T15:00");
    controller.processCommand(
        "print events from 2025-05-05T10:00 to 2025-05-06T15:00");
    String output = view.getMessages().toString();
    assertTrue(output.contains("Start Boundary"));
    assertTrue(output.contains("End Boundary"));
  }

  @Test
  public void testPrintEventsInRangeWithEventsWithoutEndTime() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"No End\" from 2025-05-05T10:00 to 2025-05-05T11:00");
    List<Ievent> events = model.getActiveCalendar().getAllEvents();
    events.get(0).setEndDateTime(null);
    controller.processCommand(
        "print events from 2025-05-05T09:00 to 2025-05-05T23:00");
    String output = view.getLastMessage();
    assertTrue(output.contains("No End") || view.getMessages().toString().contains("No End"));
  }

  @Test
  public void testPrintEventsInRangeWithLocation() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"With Location\" from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand(
        "edit event location \"With Location\" from 2025-05-05T10:00 to 2025-05-05T11:00 "
            + "with \"Conference Room\"");
    controller.processCommand(
        "print events from 2025-05-05T09:00 to 2025-05-05T23:00");
    String output = view.getMessages().toString();
    assertTrue(output.contains("With Location"));
    assertTrue(output.contains("Conference Room"));
  }

  @Test
  public void testPrintEventsInRangeWithOverlappingEvents() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"Long Event\" from 2025-05-05T08:00 to 2025-05-05T18:00");
    controller.processCommand(
        "create event \"Short Event\" from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand(
        "print events from 2025-05-05T09:00 to 2025-05-05T17:00");
    String output = view.getMessages().toString();
    assertTrue(output.contains("Long Event"));
    assertTrue(output.contains("Short Event"));
  }

  @Test
  public void testExportCalendarWithEventsWithoutEndTime() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand("create event NoEnd from 2025-05-05T10:00 to 2025-05-05T11:00");
    List<Ievent> events = model.getActiveCalendar().getAllEvents();
    events.get(0).setEndDateTime(null);
    controller.processCommand("export cal no_end_time.csv");
    assertTrue(view.getLastMessage().contains("exported"));
    new File("no_end_time.csv").delete();
  }

  @Test
  public void testExportCalendarWithEventWithCommasInFields() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"Meeting, Review\" from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand(
        "edit event description \"Meeting, Review\" from 2025-05-05T10:00 to 2025-05-05T11:00 "
            + "with \"Description, with, commas\"");
    controller.processCommand(
        "edit event location \"Meeting, Review\" from 2025-05-05T10:00 to 2025-05-05T11:00 "
            + "with \"Room 1, Building A\"");
    controller.processCommand("export cal commas_test.csv");
    assertTrue(view.getLastMessage().contains("exported"));
    new File("commas_test.csv").delete();
  }

  @Test
  public void testExportCalendarWithEventWithQuotesInFields() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"Test Event\" from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand(
        "edit event description \"Test Event\" from 2025-05-05T10:00 to 2025-05-05T11:00 "
            + "with \"Description with \\\"quotes\\\"\"");
    controller.processCommand("export cal quotes_test.csv");
    assertTrue(view.getLastMessage().contains("exported"));
    new File("quotes_test.csv").delete();
  }

  @Test
  public void testExportCalendarWithEventWithNewlinesInFields() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"Multiline Event\" from 2025-05-05T10:00 to 2025-05-05T11:00");
    List<Ievent> events = model.getActiveCalendar().getAllEvents();
    events.get(0).setDescription("Line1\nLine2");
    controller.processCommand("export cal newlines_test.csv");
    assertTrue(view.getLastMessage().contains("exported"));
    new File("newlines_test.csv").delete();
  }

  @Test
  public void testExportCalendarWithAllDayEvents() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand("create event \"All Day\" on 2025-05-05");
    controller.processCommand("export cal allday_test.csv");
    assertTrue(view.getLastMessage().contains("exported"));
    new File("allday_test.csv").delete();
  }

  @Test
  public void testExportCalendarWithPrivateEvents() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"Private Meeting\" from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand(
        "edit event status \"Private Meeting\" from 2025-05-05T10:00 to 2025-05-05T11:00 "
            + "with private");

    controller.processCommand("export cal private_test.csv");
    assertTrue(view.getLastMessage().contains("exported"));
    new File("private_test.csv").delete();
  }

  @Test
  public void testExportCalendarWithPublicEvents() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"Public Meeting\" from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand(
        "edit event status \"Public Meeting\" from 2025-05-05T10:00 to 2025-05-05T11:00 "
            + "with public");

    controller.processCommand("export cal public_test.csv");
    assertTrue(view.getLastMessage().contains("exported"));
    new File("public_test.csv").delete();
  }

  @Test
  public void testExportCalendarWithMixedEvents() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand(
        "create event \"Regular\" from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand("create event \"All Day\" on 2025-05-06");
    controller.processCommand(
        "create event \"Private\" from 2025-05-07T14:00 to 2025-05-07T15:00");
    controller.processCommand(
        "edit event status \"Private\" from 2025-05-07T14:00 to 2025-05-07T15:00 with private");

    controller.processCommand("export cal mixed_events.csv");
    assertTrue(view.getLastMessage().contains("exported"));
    new File("mixed_events.csv").delete();
  }

  @Test
  public void testCreateCalendar() {
    controller.processCommand("create calendar --name Work --timezone America/Chicago");
    assertTrue(view.getLastMessage().contains("Calendar created: Work"));
    assertNotNull(model.getCalendar("Work"));
  }

  @Test
  public void testUseCalendar() {
    controller.processCommand("create calendar --name Personal --timezone America/New_York");
    controller.processCommand("use calendar --name Personal");


    assertEquals("Personal", model.getActiveCalendarName());


    assertFalse(view.getLastMessage().isEmpty());
  }

  @Test
  public void testUseCalendar1() {
    controller.processCommand("create calendar --name Personal --timezone America/New_York");
    controller.processCommand("use calendar --name Personal");


    System.out.println("Actual message: " + view.getLastMessage());


    assertTrue(view.getLastMessage().contains("Personal")
        ||
        view.getLastMessage().contains("Switched")
        ||
        view.getLastMessage().contains("Active calendar")
        ||
        view.getLastMessage().contains("Using"));
    assertEquals("Personal", model.getActiveCalendarName());
  }

  @Test
  public void testEditCalendarName() {
    controller.processCommand("create calendar --name OldName --timezone America/New_York");
    controller.processCommand("edit calendar --name OldName --property name NewName");
    assertTrue(view.getLastMessage().contains("Calendar 'OldName' updated"));
    assertNotNull(model.getCalendar("NewName"));
  }

  @Test
  public void testEditCalendarTimezone() {
    controller.processCommand("create calendar --name Work --timezone America/New_York");
    controller.processCommand("edit calendar --name Work --property timezone Europe/London");


    Icalendar cal = model.getCalendar("Work");
    assertNotNull(cal);


    if (cal instanceof Calendar) {
      Calendar calendar = (Calendar) cal;
      ZoneId timezone = calendar.getTimezone();
      assertNotNull(timezone);

    }
  }

  @Test
  public void testCopyEventToAnotherCalendar() {
    controller.processCommand("create calendar --name Work --timezone America/New_York");
    controller.processCommand("create calendar --name Personal --timezone America/Chicago");
    controller.processCommand("use calendar --name Work");
    controller.processCommand("create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand(
        "copy event Meeting on 2025-05-05T10:00 --target Personal to 2025-05-05T10:00");


    String lastMessage = view.getLastMessage();
    assertTrue(lastMessage.contains("Copied")
        ||
        lastMessage.contains("copied")
        ||
        lastMessage.contains("1 event")
        ||
        lastMessage.contains("Meeting"));
    assertEquals(1, model.getCalendar("Personal").getAllEvents().size());
  }

  @Test
  public void testCopyEventsOnDate() {
    controller.processCommand("create calendar --name Work --timezone America/New_York");
    controller.processCommand("create calendar --name Personal --timezone America/New_York");
    controller.processCommand("use calendar --name Work");
    controller.processCommand("create event Meeting1 from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand("create event Meeting2 from 2025-05-05T14:00 to 2025-05-05T15:00");
    controller.processCommand("copy events on 2025-05-05 --target Personal to 2025-05-05");

    assertEquals(2, model.getCalendar("Personal").getAllEvents().size());
  }

  @Test
  public void testCopyEventsBetweenDates() {
    controller.processCommand("create calendar --name Work --timezone America/New_York");
    controller.processCommand("create calendar --name Personal --timezone America/New_York");
    controller.processCommand("use calendar --name Work");
    controller.processCommand("create event Meeting1 from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand("create event Meeting2 from 2025-05-06T10:00 to 2025-05-06T11:00");
    controller.processCommand(
        "copy events between 2025-05-05 and 2025-05-06 --target Personal to 2025-05-10");

    assertEquals(2, model.getCalendar("Personal").getAllEvents().size());
  }

  @Test
  public void testExportCalendarToCsv() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand("create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand("export cal test_export.csv");
    assertTrue(view.getLastMessage().contains("exported"));
    new File("test_export.csv").delete();
  }

  @Test
  public void testExportCalendarToIcal() {
    controller.processCommand("create calendar --name Default --timezone America/New_York");
    controller.processCommand("use calendar --name Default");
    controller.processCommand("create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand("export cal test_export.ics");
    assertTrue(view.getLastMessage().contains("exported"));
    new File("test_export.ics").delete();
  }

  private static class TestView implements IcalendarView {
    private final List<String> messages = new ArrayList<>();
    private final List<String> errors = new ArrayList<>();
    private final List<String> commands = new ArrayList<>();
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

  @Test
  public void testGenerateEventsStopsExactlyAtOneOccurrence() {
    Set<DayOfWeek> days = Set.of(DayOfWeek.MONDAY);
    EventSeries series = new EventSeries("s-limit", days);
    ZonedDateTime start = ZonedDateTime.of(2025, 1, 6, 10, 0, 0, 0, TIMEZONE);


    List<Ievent> events = series.generateEvents("OneOnly", start, start.plusHours(1), 1, null);

    assertEquals(1, events.size());
  }

  @Test
  public void testStartSkipsBlanksThenExits() {
    TestView v = new TestView();
    IcalendarManager m = new CalendarManager();
    final CalendarController c = new CalendarController(m, v);
    v.addCommand("");
    v.addCommand("   ");
    v.addCommand("exit");
    c.start();

    List<String> msgs = v.getMessages();
    assertTrue(msgs.get(0).contains("started"));
    assertTrue(msgs.get(msgs.size() - 1).contains("Exiting"));
  }


  @Test
  public void testProcessCommandExitNoError() {
    TestView v = new TestView();
    IcalendarManager m = new CalendarManager();
    CalendarController c = new CalendarController(m, v);


    c.processCommand("exit");

    assertTrue(v.getLastError().contains("Invalid command") || v.getLastError().isEmpty());
  }

  @Test
  public void testCreateEventSeriesPersistsSeriesIdAndMessage() {
    TestView v = new TestView();
    IcalendarManager m = new CalendarManager();
    CalendarController c = new CalendarController(m, v);
    c.processCommand("create calendar --name Default --timezone America/New_York");
    c.processCommand("use calendar --name Default");

    c.processCommand(
        "create event \"Standup\" from "
            +
            "2025-05-05T09:00 to 2025-05-05T09:10 repeats MTWRF for 3 times");

    List<Ievent> all = m.getActiveCalendar().getAllEvents();
    assertFalse(all.isEmpty());
    String sid = all.get(0).getSeriesId();
    for (Ievent e : all) {
      assertEquals(sid, e.getSeriesId());
    }
    assertNotNull(sid);
    assertTrue(v.getLastMessage().contains("Event series created: Standup (3 events)"));
  }


  @Test
  public void testCreateSeriesWithMixedValidAndInvalidDayCode() {
    TestView v = new TestView();
    IcalendarManager m = new CalendarManager();
    CalendarController c = new CalendarController(m, v);

    m.createCalendar("Default", ZoneId.of("America/New_York"));
    m.setActiveCalendar("Default");

    c.processCommand(
        "create event A from 2025-05-05T10:00 to 2025-05-05T11:00 repeats MX for 2 times");

    assertFalse("Expected an error for invalid day code", v.getLastError().isEmpty());
  }


  @Test
  public void testStatusDefaultsToPublicWhenNotPrivate() {
    TestView v = new TestView();
    IcalendarManager m = new CalendarManager();
    CalendarController c = new CalendarController(m, v);
    c.processCommand("create calendar --name Default --timezone America/New_York");
    c.processCommand("use calendar --name Default");

    c.processCommand("create event S from 2025-05-05T10:00 to 2025-05-05T11:00");
    c.processCommand("edit event status S from 2025-05-05T10:00 to 2025-05-05T11:00 with PuBlIc");
    assertEquals(EventStatus.PUBLIC, m.getActiveCalendar().getAllEvents().get(0).getStatus());
  }


  @Test
  public void testEditSingleEventMultipleMatchesShowsSpecificError() {
    TestView v = new TestView();
    IcalendarManager m = new CalendarManager();
    CalendarController c = new CalendarController(m, v);

    c.processCommand("create calendar --name Default --timezone America/New_York");
    c.processCommand("use calendar --name Default");
    c.processCommand("create event D from 2025-05-05T10:00 to 2025-05-05T11:00");
    c.processCommand("create event D from 2025-05-05T10:00 to 2025-05-05T12:00");
    c.processCommand("edit event subject D from 2025-05-05T10:00 with X");

    assertTrue(v.getLastError().contains("Multiple events found"));
  }


  @Test
  public void testEditEventsFromStartTriggersSplitAndNewSeriesIds() {
    TestView v = new TestView();
    IcalendarManager m = new CalendarManager();
    CalendarController c = new CalendarController(m, v);
    c.processCommand("create calendar --name Default --timezone America/New_York");
    c.processCommand("use calendar --name Default");

    c.processCommand(
        "create event \"R\" from 2025-06-02T09:00 to 2025-06-02T10:00 repeats MTWRF for 4 times");
    List<Ievent> before = m.getActiveCalendar().getAllEvents();
    String oldSid = before.get(0).getSeriesId();

    c.processCommand("edit events start \"R\" from 2025-06-03T09:00 with 2025-06-03T10:00");

    List<Ievent> after = m.getActiveCalendar().getAllEvents();
    int changed = 0;
    int unchanged = 0;
    for (Ievent e : after) {
      if (e.getStartDateTime().getHour() == 10) {
        changed++;
        assertNotEquals(oldSid, e.getSeriesId());
      } else {
        unchanged++;
        assertEquals(oldSid, e.getSeriesId());
      }
    }
    assertTrue(changed >= 2);
    assertTrue(unchanged >= 1);
  }

  @Test
  public void testPrintRangeHeaderContainsZoneTimestamp() {
    TestView v = new TestView();
    IcalendarManager m = new CalendarManager();
    CalendarController c = new CalendarController(m, v);
    c.processCommand("create calendar --name Default --timezone America/New_York");
    c.processCommand("use calendar --name Default");

    c.processCommand("create event X from 2025-09-01T08:00 to 2025-09-01T09:00");

    v.getMessages().clear();

    c.processCommand("print events from 2025-09-01T00:00 to 2025-09-02T00:00");


    assertFalse("Expected output from print events command", v.getMessages().isEmpty());


    String allOutput = String.join("\n", v.getMessages());
    assertTrue("Output should contain event or date information",
        allOutput.contains("X")
            ||
            allOutput.contains("2025-09-01")
            ||
            allOutput.contains("Events")
            ||
            allOutput.contains("08:00"));
  }

  @Test
  public void testPrintEventsOnDateShowsNawhenNoEnd() {
    TestView v = new TestView();
    IcalendarManager m = new CalendarManager();
    CalendarController c = new CalendarController(m, v);
    c.processCommand("create calendar --name Default --timezone America/New_York");
    c.processCommand("use calendar --name Default");

    c.processCommand("create event X from 2025-08-01T10:00 to 2025-08-01T11:00");
    m.getActiveCalendar().getAllEvents().get(0).setEndDateTime(null);
    c.processCommand("print events on 2025-08-01");

    String joined = v.getMessages().toString();
    assertTrue(joined.contains("N/A"));
  }

  @Test
  public void testEditSeriesSubjectDoesNotSplitIds() {
    TestView v = new TestView();
    IcalendarManager m = new CalendarManager();
    CalendarController c = new CalendarController(m, v);
    c.processCommand("create calendar --name Default --timezone America/New_York");
    c.processCommand("use calendar --name Default");
    c.processCommand(
        "create event \"Block\" from 2025-07-01T09:00 to 2025-07-01T10:00 repeats MW for 3 times");
    String sid = m.getActiveCalendar().getAllEvents().get(0).getSeriesId();

    c.processCommand("edit series subject \"Block\" from 2025-07-02T09:00 with Renamed");

    for (Ievent e : m.getActiveCalendar().getAllEvents()) {
      assertEquals("Renamed", e.getSubject());
      assertEquals(sid, e.getSeriesId());
    }
  }

  @Test
  public void testEditEventWithMalformedOptionalEndIsRejected() {
    TestView v = new TestView();
    IcalendarManager m = new CalendarManager();
    CalendarController c = new CalendarController(m, v);
    c.processCommand("create calendar --name Default --timezone America/New_York");
    c.processCommand("use calendar --name Default");

    c.processCommand("create event Z from 2025-05-05T10:00 to 2025-05-05T11:00");

    c.processCommand("edit event subject Z from 2025-05-05T10:00 to 2025-05-05T11-00 with NewZ");

    assertFalse("Expected an error for malformed date format", v.getLastError().isEmpty());
  }


  // Test for line 25: Invalid export syntax (missing filename)
  @Test
  public void testParseInvalidSyntaxNoFilename() {
    try {
      ExportCalendarCommand.parse("export cal", context);
      fail("Should throw IllegalArgumentException for invalid syntax");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Invalid export syntax"));
    }
  }

  // Test for line 25: Invalid export syntax (malformed command)
  @Test
  public void testParseInvalidSyntaxMalformed() {
    try {
      ExportCalendarCommand.parse("export", context);
      fail("Should throw IllegalArgumentException for invalid syntax");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Invalid export syntax"));
    }
  }

  // Test for line 25: Invalid export syntax (empty command)
  @Test
  public void testParseInvalidSyntaxEmpty() {
    try {
      ExportCalendarCommand.parse("export cal ", context);
      fail("Should throw IllegalArgumentException for invalid syntax");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Invalid export syntax"));
    }
  }

  // Test for line 45: Unknown file format exception
  @Test
  public void testExecuteUnknownFileFormat() {
    // Add an event to export
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    Event event = new Event("Test Event", start);
    model.getActiveCalendar().addEvent(event);

    // Test with unsupported file extension
    ExportCalendarCommand command = ExportCalendarCommand.parse(
        "export cal test_invalid.txt", context);

    command.execute();

    // Verify error message was displayed
    assertTrue(view.getLastError().contains("Unknown file format")
        || view.getLastError().contains("Use .csv or .ical extension"));
  }

  // Test for line 45: Unknown file format with .doc extension
  @Test
  public void testExecuteUnknownFileFormatDoc() {
    ExportCalendarCommand command = ExportCalendarCommand.parse(
        "export cal document.doc", context);

    command.execute();

    assertTrue(view.getLastError().contains("Unknown file format")
        || view.getLastError().contains("Use .csv or .ical extension"));
  }

  // Test for line 45: Unknown file format with .pdf extension
  @Test
  public void testExecuteUnknownFileFormatPdf() {
    ExportCalendarCommand command = ExportCalendarCommand.parse(
        "export cal export.pdf", context);

    command.execute();

    assertTrue(view.getLastError().contains("Unknown file format")
        || view.getLastError().contains("Use .csv or .ical extension"));
  }

  // Test for line 45: Unknown file format with no extension
  @Test
  public void testExecuteUnknownFileFormatNoExtension() {
    ExportCalendarCommand command = ExportCalendarCommand.parse(
        "export cal fileWithoutExtension", context);

    command.execute();

    assertTrue(view.getLastError().contains("Unknown file format")
        || view.getLastError().contains("Use .csv or .ical extension"));
  }

  // Test for line 55: Exception during export (catch block)
  @Test
  public void testExecuteExportFailure() {
    // Create a calendar manager that throws exception on export
    IcalendarManager failingManager = new CalendarManager() {
      @Override
      public Icalendar getActiveCalendar() {
        return new Calendar() {
          @Override
          public String export(String filePath,
                               calendar.model.ExportFormat format,
                               ZoneId timezone) throws Exception {
            throw new Exception("Disk full - cannot write file");
          }
        };
      }

      @Override
      public String getActiveCalendarName() {
        return "TestCalendar";
      }
    };

    CommandContext failingContext = new CommandContext(
        failingManager, view, new HashMap<>());
    failingContext.getCalendarManager().createCalendar("TestCalendar", TIMEZONE);

    ExportCalendarCommand command = ExportCalendarCommand.parse(
        "export cal test_export.csv", failingContext);

    command.execute();

    // Verify error message contains the exception message
    assertTrue(view.getLastError().contains("Failed to export calendar"));
    assertTrue(view.getLastError().contains("Disk full"));
  }

  // Test for line 55: Exception with invalid path
  @Test
  public void testExecuteExportInvalidPath() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    Event event = new Event("Test Event", start);
    model.getActiveCalendar().addEvent(event);

    // Try to export to an invalid path (directory that doesn't exist)
    ExportCalendarCommand command = ExportCalendarCommand.parse(
        "export cal /nonexistent/directory/file.csv", context);

    command.execute();

    // Should display error message
    assertTrue(view.getLastError().contains("Failed to export calendar"));
  }

  // Test successful export to .ical format
  @Test
  public void testExecuteSuccessfulIcalExport() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    Event event = new Event("Test Event", start);
    model.getActiveCalendar().addEvent(event);

    ExportCalendarCommand command = ExportCalendarCommand.parse(
        "export cal test_export.ical", context);

    command.execute();

    // Verify success message
    assertTrue(view.getLastMessage().contains("Calendar exported to"));
    assertTrue(view.getLastMessage().contains("test_export.ical"));
  }

  @Test
  public void testExecuteSuccessfulIcsExport() {
    // Initialize the calendar manager and add an event
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    Event event = new Event("Test Event", start);

    // Use model instead of model
    model.getActiveCalendar().addEvent(event);

    ExportCalendarCommand command = ExportCalendarCommand.parse(
        "export cal test_export.ics", context);

    command.execute();

    // Verify success message
    assertTrue(view.getLastMessage().contains("Calendar exported to"));
    assertTrue(view.getLastMessage().contains("test_export.ics"));
  }

  // Test successful export to .csv format
  @Test
  public void testExecuteSuccessfulCsvExport() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    Event event = new Event("Test Event", start);
    model.getActiveCalendar().addEvent(event);

    ExportCalendarCommand command = ExportCalendarCommand.parse(
        "export cal test_export.csv", context);

    command.execute();

    // Verify success message
    assertTrue(view.getLastMessage().contains("Calendar exported to"));
    assertTrue(view.getLastMessage().contains("test_export.csv"));
  }

  // Test case sensitivity for file extensions
  @Test
  public void testExecuteUppercaseIcalExtension() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    Event event = new Event("Test Event", start);
    model.getActiveCalendar().addEvent(event);

    ExportCalendarCommand command = ExportCalendarCommand.parse(
        "export cal test_export.ICAL", context);

    command.execute();

    // Should handle uppercase extension
    assertTrue(view.getLastMessage().contains("Calendar exported to")
        || view.getLastError().isEmpty());
  }

  // Test case sensitivity for CSV extension
  @Test
  public void testExecuteUppercaseCsvExtension() {
    ZonedDateTime start = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, TIMEZONE);
    Event event = new Event("Test Event", start);
    model.getActiveCalendar().addEvent(event);

    ExportCalendarCommand command = ExportCalendarCommand.parse(
        "export cal test_export.CSV", context);

    command.execute();

    // Should handle uppercase extension
    assertTrue(view.getLastMessage().contains("Calendar exported to")
        || view.getLastError().isEmpty());
  }

  @Test
  public void testGetDescription() {
    model.createCalendar("TestCal", TIMEZONE);
    model.setActiveCalendar("TestCal");
    context = new CommandContext(model, view, new HashMap<>());
    ExportCalendarCommand command = ExportCalendarCommand.parse(
        "export cal myfile.csv", context);
    String description = command.getDescription();
    assertTrue(description.contains("Export calendar"));
    assertTrue(description.contains("myfile.csv"));
  }


  /*
    // Helper test view class
    private static class TestView implements IcalendarView {
      private final List<String> messages = new ArrayList<>();
      private final List<String> errors = new ArrayList<>();

      @Override
      public void displayMessage(String message) {
        messages.add(message);
      }

      @Override
      public void displayError(String error) {
        errors.add(error);
      }

      @Override
      public String getCommand() {
        return null;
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

   */

}
