package controllerTests;

import calendar.model.Calendar;
import calendar.controller.CalendarController;
import calendar.model.Icalendar;
import calendar.model.Ievent;
import calendar.view.IcalendarView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.*;

class CalendarControllerTest {
  private Icalendar model;
  private TestView view;
  private CalendarController controller;

  @BeforeEach
  void setUp() {
    model = new Calendar();
    view = new TestView();
    controller = new CalendarController(model, view);
  }

  @Test
  void testCreateSingleEvent() {
    controller.processCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");

    List<IEvent> events = model.getAllEvents();
    assertEquals(1, events.size());
    assertEquals("Meeting", events.get(0).getSubject());
  }

  @Test
  void testCreateAllDayEvent() {
    controller.processCommand("create event \"All Day Meeting\" on 2025-05-05");

    List<IEvent> events = model.getAllEvents();
    assertEquals(1, events.size());
    assertTrue(events.get(0).isAllDayEvent());
  }

  @Test
  void testCreateEventSeries() {
    controller.processCommand(
        "create event \"Weekly Meeting\" from 2025-05-05T10:00 to 2025-05-05T11:00 repeats MW for 4 times");
    List<IEvent> events = model.getAllEvents();
    assertEquals(4, events.size());
  }

  @Test
  void testPrintEventsOnDate() {
    controller.processCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand("print events on 2025-05-05");
    assertTrue(view.getLastMessage().contains("Meeting"));
  }

  @Test
  void testShowStatus() {
    controller.processCommand(
        "create event Meeting from 2025-05-05T10:00 to 2025-05-05T11:00");
    controller.processCommand("show status on 2025-05-05T10:30");

    assertEquals("busy", view.getLastMessage());
  }

  @Test
  void testInvalidCommand() {
    controller.processCommand("invalid command");

    assertTrue(view.getLastError().contains("Invalid command"));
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
