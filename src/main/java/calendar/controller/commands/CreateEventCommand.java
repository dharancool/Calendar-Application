package calendar.controller.commands;

import calendar.controller.IcalendarCommand;
import calendar.model.Event;
import calendar.model.EventStatus;
import calendar.model.Icalendar;
import calendar.view.IcalendarView;
import java.time.ZonedDateTime;

/**
 * Command to create a new event in a calendar.
 */
public class CreateEventCommand implements IcalendarCommand {
  private final Icalendar calendar;
  private final IcalendarView view;
  private final String name;
  private final ZonedDateTime startTime;
  private final ZonedDateTime endTime;
  private final String location;
  private final EventStatus status;

  public CreateEventCommand(Icalendar calendar, IcalendarView view, String name,
                            ZonedDateTime startTime, ZonedDateTime endTime,
                            String location, EventStatus status) {
    this.calendar = calendar;
    this.view = view;
    this.name = name;
    this.startTime = startTime;
    this.endTime = endTime;
    this.location = location;
    this.status = status;
  }

  @Override
  public void execute() {
    Event event = new Event(name, startTime, endTime, location, status);
    calendar.addEvent(event);
    view.displayMessage("Event '" + name + "' created successfully");
  }

  @Override
  public String getDescription() {
    return "Create event: " + name;
  }
}