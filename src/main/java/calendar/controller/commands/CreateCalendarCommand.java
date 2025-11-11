package calendar.controller.commands;

import calendar.controller.IcalendarCommand;
import calendar.model.IcalendarManager;
import calendar.view.IcalendarView;
import java.time.ZoneId;

/**
 * Command to create a new calendar with a name and timezone.
 */
public class CreateCalendarCommand implements IcalendarCommand {
  private final IcalendarManager manager;
  private final IcalendarView view;
  private final String name;
  private final ZoneId timezone;

  public CreateCalendarCommand(IcalendarManager manager, IcalendarView view,
                               String name, ZoneId timezone) {
    this.manager = manager;
    this.view = view;
    this.name = name;
    this.timezone = timezone;
  }

  @Override
  public void execute() {
    manager.createCalendar(name, timezone);
    view.displayMessage("Calendar '" + name + "' created successfully with timezone " + timezone);
  }

  @Override
  public String getDescription() {
    return "Create calendar: " + name;
  }
}