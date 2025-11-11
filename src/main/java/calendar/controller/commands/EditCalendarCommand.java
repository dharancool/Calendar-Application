package calendar.controller.commands;

import calendar.controller.IcalendarCommand;
import calendar.model.CalendarProperty;
import calendar.model.Icalendar;
import calendar.model.IcalendarManager;
import calendar.view.IcalendarView;

/**
 * Command to edit a calendar property.
 */
public class EditCalendarCommand implements IcalendarCommand {
  private final IcalendarManager manager;
  private final IcalendarView view;
  private final String calendarName;
  private final CalendarProperty property;
  private final String value;

  public EditCalendarCommand(IcalendarManager manager, IcalendarView view,
                             String calendarName, CalendarProperty property, String value) {
    this.manager = manager;
    this.view = view;
    this.calendarName = calendarName;
    this.property = property;
    this.value = value;
  }

  @Override
  public void execute() {
    Icalendar calendar = manager.getCalendar(calendarName);
    if (calendar == null) {
      throw new IllegalArgumentException("Calendar '" + calendarName + "' not found");
    }

    // If changing name, need to update in manager
    if (property == CalendarProperty.NAME) {
      String oldName = calendar.getName();
      calendar.modifyProperty(property, value);
      manager.removeCalendar(oldName);
      manager.createCalendar(value, calendar.getTimezone());
      // Copy events to new calendar
      Icalendar newCalendar = manager.getCalendar(value);
      calendar.getAllEvents().forEach(newCalendar::addEvent);
    } else {
      calendar.modifyProperty(property, value);
    }

    view.displayMessage("Calendar property updated successfully");
  }

  @Override
  public String getDescription() {
    return "Edit calendar: " + calendarName;
  }
}