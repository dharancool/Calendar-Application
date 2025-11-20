# Calendar Application - USEME.md

### Prerequisites
- Java 11 or higher
- Gradle

### Build
\`\`\`bash
# Linux/Mac
./gradlew jar

Creates JAR file in `build/libs/calendar-1.0-SNAPSHOT.jar`

### Run

**Interactive Mode** - Type commands one at a time:
\`\`\`bash
java -jar build/libs/calendar-1.0-SNAPSHOT.jar --mode interactive
\`\`\`

**Headless Mode** - Execute commands from file:
\`\`\`bash
java -jar build/libs/calendar-1.0-SNAPSHOT.jar --mode headless res/commands.txt
\`\`\`
⚠️ Command file must end with `exit` command

**GUI Mode** - Launch GUI (default):
\`\`\`bash
java -jar build/libs/calendar-1.0-SNAPSHOT.jar
\`\`\`

Or simply double-click the JAR file.

## Command Reference

### Calendar Management

#### Create Calendar
\`\`\`
create calendar --name <name> --timezone <area/location>
\`\`\`
Example: `create calendar --name Work --timezone America/New_York`

#### Edit Calendar
\`\`\`
edit calendar --name <name> --property <property> <value>
\`\`\`
Properties: `name`, `timezone`  
Example: `edit calendar --name Work --property timezone America/Chicago`

#### Switch Active Calendar
\`\`\`
use calendar --name <name>
\`\`\`
Example: `use calendar --name Work`

⚠️ **Important:** You must use a calendar before creating or managing events

### Event Management

#### Create Events

**Single timed event:**
\`\`\`
create event "<subject>" from YYYY-MM-DDThh:mm to YYYY-MM-DDThh:mm
\`\`\`
Example: `create event "Team Meeting" from 2025-05-05T10:00 to 2025-05-05T11:00`

**All-day event:**
\`\`\`
create event "<subject>" on YYYY-MM-DD
\`\`\`
Example: `create event "Company Holiday" on 2025-07-04`

#### Create Recurring Events

**Repeat N times:**
\`\`\`
create event "<subject>" from YYYY-MM-DDThh:mm to YYYY-MM-DDThh:mm repeats <days> for N times
\`\`\`
Example: `create event "Standup" from 2025-05-05T09:00 to 2025-05-05T09:30 repeats MWF for 10 times`

**Repeat until date:**
\`\`\`
create event "<subject>" from YYYY-MM-DDThh:mm to YYYY-MM-DDThh:mm repeats <days> until YYYY-MM-DD
\`\`\`
Example: `create event "Gym" from 2025-05-05T06:00 to 2025-05-05T07:00 repeats TR until 2025-06-30`

#### Edit Events

**Single instance:**
\`\`\`
edit event <property> "<subject>" from YYYY-MM-DDThh:mm to YYYY-MM-DDThh:mm with <value>
\`\`\`

**This and future in series:**
\`\`\`
edit events <property> "<subject>" from YYYY-MM-DDThh:mm with <value>
\`\`\`

**Entire series:**
\`\`\`
edit series <property> "<subject>" from YYYY-MM-DDThh:mm with <value>
\`\`\`

**Properties:** `subject`, `start`, `end`, `description`, `location`, `status`

### Copy Events

**Single event:**
\`\`\`
copy event "<name>" on YYYY-MM-DDThh:mm --target <calendar> to YYYY-MM-DDThh:mm
\`\`\`

**All events on date:**
\`\`\`
copy events on YYYY-MM-DD --target <calendar> to YYYY-MM-DD
\`\`\`

**Date range:**
\`\`\`
copy events between YYYY-MM-DD and YYYY-MM-DD --target <calendar> to YYYY-MM-DD
\`\`\`

### Query Events

**View events on date:**
\`\`\`
print events on YYYY-MM-DD
\`\`\`

**View events in range:**
\`\`\`
print events from YYYY-MM-DDThh:mm to YYYY-MM-DDThh:mm
\`\`\`

**Check availability:**
\`\`\`
show status on YYYY-MM-DDThh:mm
\`\`\`
Returns: `busy` or `available`

### Export Calendar

**CSV format (Google Calendar compatible):**
\`\`\`
export cal filename.csv
\`\`\`

**iCal format :**
\`\`\`
export cal filename.ical
\`\`\`


### Exit Application
\`\`\`
exit
\`\`\`

## GUI Mode

### Starting the GUI

**Launch GUI (default):**
\`\`\`bash
java -jar build/libs/calendar-1.0-SNAPSHOT.jar
\`\`\`

Or simply double-click the JAR file.

### Using the GUI

#### Calendar Management

**Create a New Calendar:**
1. Click `Calendar` → `Create New Calendar`
2. Enter calendar name
3. Select timezone from dropdown (or type custom IANA timezone)
4. Click `Create`

**Switch Between Calendars:**
1. Click `Calendar` → `Switch Calendar`
2. Select calendar from list
3. Click OK

**Edit Calendar Properties:**
1. Click `Calendar` → `Edit Calendar`
2. Select property to edit (`name` or `timezone`)
3. Enter new value
4. Click `Save`

**Active Calendar Indicator:**
- Top of screen shows current active calendar and its timezone
- All operations apply to the active calendar

---

#### Event Management

**Create a Single Event:**
1. Select a date by clicking on it in the calendar grid (or use current selection)
2. Click `Event` → `Create Event` or click `Add Event` button in event panel
3. Fill in event details:
    - Subject (required)
    - Date (YYYY-MM-DD format)
    - Start Time (HH:MM format)
    - End Time (HH:MM format)
    - Location (optional)
    - Description (optional)
    - Check "All Day Event" for 8am-5pm events
4. Click `Create`

**Create a Recurring Event:**
1. Click `Event` → `Create Recurring Event`
2. Fill in event details (same as single event)
3. Select repeat days (check boxes for Sun-Sat)
4. Choose repeat pattern:
    - "Repeat N times" - enter number of occurrences
    - "Until date" - enter end date (YYYY-MM-DD)
5. Click `Create`

**View Events:**
- Click any date in the calendar to see events for that day
- Event list appears in right panel
- Event count shown on each day in calendar grid
- Today's date highlighted in yellow
- Selected date highlighted in blue

**Edit Events:**
1. Select a date with events
2. Click `Edit Events` button in event panel
3. Select event from dropdown
4. Choose property to edit (subject, start, end, location, description)
5. Enter new value
6. Choose edit scope:
    - "Single Event" - edit only this instance
    - "This & Future" - edit this and future occurrences in series
    - "All in Series" - edit all occurrences in series
7. Click `Save`

---

#### Calendar Navigation

**Month View:**
- Current month and year displayed at top
- Use `<< Previous` and `Next >>` buttons to navigate months
- Click `Today` button to return to current month

**Day Selection:**
- Click any day cell to select it
- Selected day's events appear in right panel
- Hover over days to see hover effect

---

#### Export Calendar

**Export to CSV or iCal:**
1. Click `Calendar` → `Export Calendar`
2. Choose format: `CSV Format` or `iCal Format`
3. Enter filename (without extension)
4. Click OK
5. Success message shows full file path

**Export Formats:**
- CSV: Google Calendar compatible format
- iCal: RFC 5545 compliant format (works with Apple Calendar, Outlook, etc.)

---

### GUI Screenshots

See `res/` folder for screenshot of the GUI showing:
- Month view with calendar grid
- Navigation controls
- Event list panel
- Menu bar with operations

---

### Tips for Using the GUI

1. **Always create or select a calendar first** before creating events
2. **Use the Today button** to quickly return to current date
3. **Check the active calendar indicator** to know which calendar you're working on
4. **Recurring events** show event count on each day they occur
5. **Edit scope** allows flexible management of recurring event series
6. **Export regularly** to backup your calendar data

---

### Keyboard and Mouse Shortcuts

- **Click day cell** - Select date and view events
- **Hover over day** - Highlight effect
- **Alt+C** - Access Calendar menu (platform-dependent)
- **Alt+E** - Access Event menu (platform-dependent)

---

## Mode Comparison

| Feature | GUI Mode | Interactive Mode | Headless Mode |
|---------|----------|------------------|---------------|
| Visual month view | ✓ | ✗ | ✗ |
| Interactive day selection | ✓ | ✗ | ✗ |
| Dialog-based input | ✓ | ✗ | ✗ |
| Command typing | ✗ | ✓ | ✓ (from file) |
| Script execution | ✗ | ✗ | ✓ |
| Best for | Daily use | Automation | Batch operations |

---

## Commands.txt example

\`\`\`bash
# Create calendars
create calendar --name Work --timezone America/New_York
create calendar --name Personal --timezone America/Los_Angeles

# Work with Work calendar
use calendar --name Work
create event "Morning Standup" from 2025-01-20T09:00 to 2025-01-20T09:30 repeats MTWRF for 10 times
create event "Team Meeting" from 2025-01-20T14:00 to 2025-01-20T15:00
edit event location "Team Meeting" from 2025-01-20T14:00 to 2025-01-20T15:00 with "Conference Room "

# Copy to Personal calendar
copy event "Team Meeting" on 2025-01-20T14:00 --target Personal to 2025-01-27T14:00

# Export and exit
export cal work_calendar.csv
export cal work_calendar.ical
exit
