package calendar.controller.commands;

import calendar.controller.IcalendarCommand;
import calendar.model.Icalendar;
import calendar.model.Ievent;
import calendar.view.IcalendarView;
import java.time.ZonedDateTime;

/**
 * Command to copy an event from source calendar to target calendar.
 */
public class CopyEventCommand implements IcalendarCommand {
  private final Icalendar sourceCalendar;
  private final Icalendar targetCalendar;
  private final IcalendarView view;
  private final String eventName;
  private final ZonedDateTime sourceStartTime;
  private final ZonedDateTime targetStartTime;

  public CopyEventCommand(Icalendar sourceCalendar, Icalendar targetCalendar,
                          IcalendarView view, String eventName,
                          ZonedDateTime sourceStartTime, ZonedDateTime targetStartTime) {
    this.sourceCalendar = sourceCalendar;
    this.targetCalendar = targetCalendar;
    this.view = view;
    this.eventName = eventName;
    this.sourceStartTime = sourceStartTime;
    this.targetStartTime = targetStartTime;
  }

  @Override
  public void execute() {
    Ievent sourceEvent = sourceCalendar.findEvent(eventName, sourceStartTime);
    if (sourceEvent == null) {
      throw new IllegalArgumentException("Event '" + eventName + "' not found at specified time");
    }
    ZonedDateTime targetTimeInZone = targetStartTime.withZoneSameInstant(
        targetCalendar.getTimezone());
    Ievent copiedEvent = sourceEvent.copyToTime(targetTimeInZone);
    targetCalendar.addEvent(copiedEvent);
    view.displayMessage("Event copied successfully to " + targetCalendar.getName());
  }

  @Override
  public String getDescription() {
    return "Copy event: " + eventName;
  }
}