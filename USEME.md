# Calendar Application - Instructions

## Overview
This is a command-line calendar application that supports multiple calendars with different timezones, event management, and exporting in multiple formats. It can run in both interactive and headless modes.

## Building the Application

### Prerequisites
- Java 11 or higher
- Gradle

### Creating the JAR File
From the project root directory, run:
\`\`\`bash
./gradlew jar
\`\`\`

On Windows (Command Prompt):
\`\`\`bash
gradlew.bat jar
\`\`\`

This will create a JAR file in the `build/libs/` directory named `calendar-1.0-SNAPSHOT.jar`.

## Running the Application

### Interactive Mode
Interactive mode allows you to type commands one at a time and see immediate results.
\`\`\`bash
java -jar build/libs/calendar-1.0-SNAPSHOT.jar --mode interactive
\`\`\`

Example session:
\`\`\`
> create calendar --name Work --timezone America/New_York
Calendar created: Work (Timezone: America/New_York)

> use calendar --name Work
Now using calendar: Work

> create event "Team Meeting" from 2025-05-05T10:00 to 2025-05-05T11:00
Event created: Team Meeting

> print events on 2025-05-05
Events on 2025-05-05:
• Team Meeting from 10:00 to 11:00

> exit
Exiting calendar application.
\`\`\`

### Headless Mode
Headless mode reads commands from a text file and executes them sequentially.
\`\`\`bash
java -jar build/libs/calendar-1.0-SNAPSHOT.jar --mode headless res/commands.txt
\`\`\`

**Important:** The command file MUST end with an `exit` command, or the application will display an error.

## Supported Commands

### Calendar Management Commands

#### Creating a Calendar

**Create a new calendar with a timezone:**
\`\`\`
create calendar --name <calName> --timezone <area/location>
\`\`\`
Example:
\`\`\`
create calendar --name Work --timezone America/New_York
create calendar --name Personal --timezone Europe/Paris
create calendar --name Meetings --timezone Asia/Tokyo
\`\`\`

**Note:** Calendar names must be unique. Timezone format follows [IANA Time Zone Database](https://en.wikipedia.org/wiki/List_of_tz_database_time_zones) (e.g., America/New_York, Europe/London, Asia/Kolkata).

#### Editing a Calendar

**Change calendar properties (name or timezone):**
\`\`\`
edit calendar --name <name-of-calendar> --property <property-name> <new-property-value>
\`\`\`
Examples:
\`\`\`
edit calendar --name Work --property timezone America/Chicago
edit calendar --name Work --property name Office
\`\`\`

**Valid properties:** `name`, `timezone`

#### Using a Calendar

**Set the active calendar context:**
\`\`\`
use calendar --name <name-of-calendar>
\`\`\`
Example:
\`\`\`
use calendar --name Work
\`\`\`

**Note:** You must use a calendar before creating, editing, or querying events. All event operations work on the active calendar.

### Event Management Commands

All event commands below work on the currently active calendar. Use `use calendar --name <name>` to switch calendars.

#### Creating Single Events

**Create a timed event:**
\`\`\`
create event <subject> from <YYYY-MM-DDThh:mm> to <YYYY-MM-DDThh:mm>
\`\`\`
Example:
\`\`\`
create event "Doctor Appointment" from 2025-05-10T14:00 to 2025-05-10T15:30
\`\`\`

**Create an all-day event:**
\`\`\`
create event <subject> on <YYYY-MM-DD>
\`\`\`
Example:
\`\`\`
create event "Birthday Party" on 2025-06-15
\`\`\`

**Note:** For multi-word subjects, use double quotes.

#### Creating Event Series (Recurring Events)

**Repeat for a specific number of times:**
\`\`\`
create event <subject> from <YYYY-MM-DDThh:mm> to <YYYY-MM-DDThh:mm> repeats <days> for <N> times
\`\`\`
Example:
\`\`\`
create event "Weekly Standup" from 2025-05-05T09:00 to 2025-05-05T09:30 repeats MWF for 10 times
\`\`\`

**Repeat until a specific date:**
\`\`\`
create event <subject> from <YYYY-MM-DDThh:mm> to <YYYY-MM-DDThh:mm> repeats <days> until <YYYY-MM-DD>
\`\`\`
Example:
\`\`\`
create event "Gym Session" from 2025-05-05T06:00 to 2025-05-05T07:00 repeats TR until 2025-06-30
\`\`\`

**All-day recurring events:**
\`\`\`
create event <subject> on <YYYY-MM-DD> repeats <days> for <N> times
create event <subject> on <YYYY-MM-DD> repeats <days> until <YYYY-MM-DD>
\`\`\`
Example:
\`\`\`
create event "Office Closed" on 2025-05-05 repeats SU for 8 times
\`\`\`

**Day codes:**
- M = Monday
- T = Tuesday
- W = Wednesday
- R = Thursday (R for thuRsday to avoid conflict with T)
- F = Friday
- S = Saturday
- U = Sunday (U for sUnday to avoid conflict with S)

#### Editing Events

**Edit a single event instance:**
\`\`\`
edit event <property> <subject> from <YYYY-MM-DDThh:mm> to <YYYY-MM-DDThh:mm> with <new_value>
\`\`\`
Example:
\`\`\`
edit event subject "Team Meeting" from 2025-05-05T10:00 to 2025-05-05T11:00 with "Project Review"
edit event location "Team Meeting" from 2025-05-05T10:00 to 2025-05-05T11:00 with "Room 302"
\`\`\`

**Edit this event and all future events in a series:**
\`\`\`
edit events <property> <subject> from <YYYY-MM-DDThh:mm> with <new_value>
\`\`\`
Example:
\`\`\`
edit events start "Weekly Standup" from 2025-05-12T09:00 with 2025-05-12T09:30
\`\`\`

**Edit all events in a series:**
\`\`\`
edit series <property> <subject> from <YYYY-MM-DDThh:mm> with <new_value>
\`\`\`
Example:
\`\`\`
edit series location "Weekly Standup" from 2025-05-05T09:00 with "Conference Room A"
\`\`\`

**Available properties:**
- `subject` - Event title/name
- `start` - Start date and time (format: YYYY-MM-DDThh:mm)
- `end` - End date and time (format: YYYY-MM-DDThh:mm)
- `description` - Longer description text
- `location` - Physical or online location
- `status` - Either "public" or "private"

### Copying Events Between Calendars

#### Copy a Single Event

**Copy a specific event to another calendar:**
\`\`\`
copy event <eventName> on <YYYY-MM-DDThh:mm> --target <calendarName> to <YYYY-MM-DDThh:mm>
\`\`\`
Example:
\`\`\`
copy event "Team Meeting" on 2025-05-05T10:00 --target Personal to 2025-05-12T10:00
\`\`\`

**Note:** The "to" date/time is in the target calendar's timezone.

#### Copy Events on a Date

**Copy all events on a specific date:**
\`\`\`
copy events on <YYYY-MM-DD> --target <calendarName> to <YYYY-MM-DD>
\`\`\`
Example:
\`\`\`
copy events on 2025-05-05 --target Personal to 2025-05-12
\`\`\`

**Note:** Times remain the same but are converted to the target calendar's timezone.

#### Copy Events in a Date Range

**Copy all events within a date range:**
\`\`\`
copy events between <YYYY-MM-DD> and <YYYY-MM-DD> --target <calendarName> to <YYYY-MM-DD>
\`\`\`
Example:
\`\`\`
copy events between 2025-05-01 and 2025-05-31 --target Archive to 2025-06-01
\`\`\`

**Note:**
- Both start and end dates are inclusive
- For event series that partly overlap, only events within the range are copied
- Series status is retained in the destination calendar

### Querying Events

**View events on a specific date:**
\`\`\`
print events on <YYYY-MM-DD>
\`\`\`
Example:
\`\`\`
print events on 2025-05-15
\`\`\`

**View events in a date/time range:**
\`\`\`
print events from <YYYY-MM-DDThh:mm> to <YYYY-MM-DDThh:mm>
\`\`\`
Example:
\`\`\`
print events from 2025-05-01T00:00 to 2025-05-31T23:59
\`\`\`

**Check availability at a specific time:**
\`\`\`
show status on <YYYY-MM-DDThh:mm>
\`\`\`
Example:
\`\`\`
show status on 2025-05-15T14:00
\`\`\`
Output: Either `busy` or `available`

### Exporting Calendar

The application automatically detects the export format based on the file extension.

**Export to CSV file (Google Calendar compatible):**
\`\`\`
export cal <filename.csv>
\`\`\`
Example:
\`\`\`
export cal my_calendar.csv
\`\`\`

**Export to iCal file (Google Calendar, Apple Calendar, etc.):**
\`\`\`
export cal <filename.ical>
\`\`\`
or
\`\`\`
export cal <filename.ics>
\`\`\`
Example:
\`\`\`
export cal my_calendar.ical
\`\`\`

**Note:**
- The application will display the absolute path of the created file
- CSV and iCal files can be imported directly into Google Calendar
- Extension must be `.csv`, `.ical`, or `.ics`

### Exiting

**Exit the application:**
\`\`\`
exit
\`\`\`

## Example Command Files

### res/commands.txt (Valid Commands)
\`\`\`
create calendar --name Work --timezone America/New_York
create calendar --name Personal --timezone America/Los_Angeles
use calendar --name Work
create event "Morning Standup" from 2025-01-20T09:00 to 2025-01-20T09:30 repeats MTWRF for 20 times
create event "Team Meeting" from 2025-01-20T14:00 to 2025-01-20T15:00
edit event location "Team Meeting" from 2025-01-20T14:00 to 2025-01-20T15:00 with "Conference Room A"
copy event "Team Meeting" on 2025-01-20T14:00 --target Personal to 2025-01-27T14:00
export cal work_calendar.csv
export cal work_calendar.ical
exit
\`\`\`

### res/invalid.txt (Contains Invalid Command)
\`\`\`
create calendar --name TestCal --timezone America/New_York
use calendar --name TestCal
create event "Valid Event" from 2025-01-20T10:00 to 2025-01-20T11:00
create invalid event without proper format
print events on 2025-01-20
exit
\`\`\`

## Important Notes

1. **Date/Time Formats:**
    - Date: `YYYY-MM-DD` (e.g., 2025-05-15)
    - Time: `hh:mm` in 24-hour format (e.g., 14:30 for 2:30 PM)
    - DateTime: `YYYY-MM-DDThh:mm` (e.g., 2025-05-15T14:30)

2. **Timezones:** Each calendar has its own timezone. All times for events in that calendar are interpreted in that timezone.

3. **Calendar Context:** You must use `use calendar --name <name>` before performing event operations.

4. **Multi-word Subjects:** Enclose in double quotes (e.g., "Team Meeting")

5. **All-Day Events:** Defined as 8:00 AM to 5:00 PM in the calendar's timezone

6. **Event Series:** Single events in a series cannot span multiple days (must start and end on the same day)

7. **Duplicate Events:** Two events cannot have the same subject, start date/time, and end date/time within the same calendar

8. **Command File Requirement:** Headless mode files MUST end with the `exit` command

9. **Copy Operations:** When copying events between calendars with different timezones, times are automatically converted to maintain the same local time in the target timezone

10. **Export Formats:** The file extension determines the format (.csv for CSV, .ical or .ics for iCal)

## Timezone Support

Common timezone examples:
- **US:** America/New_York, America/Chicago, America/Denver, America/Los_Angeles
- **Europe:** Europe/London, Europe/Paris, Europe/Berlin, Europe/Rome
- **Asia:** Asia/Tokyo, Asia/Hong_Kong, Asia/Kolkata, Asia/Dubai
- **Australia:** Australia/Sydney, Australia/Melbourne
- **Other:** Pacific/Auckland, Africa/Cairo, America/Toronto

For a complete list, see the [IANA Time Zone Database](https://en.wikipedia.org/wiki/List_of_tz_database_time_zones).
