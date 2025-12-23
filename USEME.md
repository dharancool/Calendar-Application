# Calendar Application - User Guide


## Table of Contents

1. [Getting Started](#getting-started)
2. [GUI Mode](#gui-mode)
3. [Command-Line Mode](#command-line-mode)
4. [Calendar Analytics Dashboard](#calendar-analytics-dashboard)
5. [Common Workflows](#common-workflows)
6. [Troubleshooting](#troubleshooting)

---

## Getting Started

### Building the Application

First, build the JAR file using Gradle:

```bash
# On macOS/Linux
./gradlew clean build jar

# On Windows
gradlew.bat clean build jar
```

This creates the executable: `build/libs/calendar-1.0-SNAPSHOT.jar`

### Running Modes

The application supports three modes:

**1. GUI Mode (Recommended for new users)**
```bash
java -jar build/libs/calendar-1.0-SNAPSHOT.jar
```
Or double-click the JAR file.

**2. Interactive CLI Mode**
```bash
java -jar build/libs/calendar-1.0-SNAPSHOT.jar --mode interactive
```

**3. Headless Script Mode**
```bash
java -jar build/libs/calendar-1.0-SNAPSHOT.jar --mode headless res/commands.txt
```

---

## GUI Mode

### First Launch

When you first open the GUI:
1. A default calendar is automatically created in your system timezone
2. The current month is displayed
3. Today's date is highlighted in yellow
4. The active calendar name appears at the top

### Calendar Management

#### Creating a New Calendar

1. Click **Calendar → Create New Calendar**
2. Enter a name (e.g., "Work", "Personal", "School")
3. Select or type a timezone (e.g., "America/New_York", "Europe/London")
4. Click **Create**

The new calendar becomes active automatically.

#### Switching Between Calendars

1. Click **Calendar → Switch Calendar**
2. Select the calendar from the dropdown
3. Click **OK**

All operations now apply to the selected calendar.

#### Editing Calendar Properties

1. Click **Calendar → Edit Calendar**
2. Choose what to edit:
    - **name**: Change the calendar name
    - **timezone**: Update the timezone
3. Enter the new value
4. Click **Save**

#### Exporting a Calendar

1. Ensure the correct calendar is active
2. Click **Calendar → Export Calendar**
3. Choose format:
    - **CSV**: Compatible with Google Calendar
    - **iCal**: Compatible with Apple Calendar, Outlook, etc.
4. Enter filename (extension added automatically)
5. Click **OK**

The file is saved in the project directory.

### Event Management

#### Creating a Single Event

**Using the Menu:**
1. Click **Event → Create Event**

**Using the Add Button:**
1. Click a date in the calendar
2. Click **Add Event** in the right panel

**Fill in the details:**
- **Subject** (required): Event name
- **Date** (YYYY-MM-DD): Pre-filled with selected date
- **Start Time** (HH:MM): e.g., 09:00
- **End Time** (HH:MM): e.g., 10:00
- **All Day Event**: Check for all-day events (8 AM - 5 PM)
- **Location** (optional): Event location
- **Description** (optional): Additional details

Click **Create** to save.

#### Creating a Recurring Event

1. Click **Event → Create Recurring Event**
2. Fill in basic event details
3. **Select Repeat Days**: Check boxes for days the event should repeat
    - Example: Mon, Wed, Fri for a MWF class schedule
4. **Choose Repeat Pattern**:
    - **Repeat N times**: Enter number (e.g., 10)
    - **Until date**: Enter end date (YYYY-MM-DD)
5. Click **Create**

Multiple events are created on the selected days.

#### Viewing Events

**Daily View:**
1. Click any day in the calendar
2. The day highlights in blue
3. Events for that day appear in the right panel

**Event Information Shows:**
- Subject (title)
- Time range
- Location (if set)

**Visual Indicators:**
- Days with events show "X event(s)"
- Today is highlighted in yellow
- Selected day is highlighted in blue

### Dashboard Analytics

#### Viewing Calendar Analytics

1. Click the **Dashboard** tab at the top
2. Select the date range:
    - **From Date** (YYYY-MM-DD)
    - **To Date** (YYYY-MM-DD)
3. Click **Show Dashboard**

The dashboard displays:
- Total number of events
- Events grouped by subject
- Events by weekday (Sun-Sat)
- Events by week number
- Events by month
- Average events per day
- Busiest day and least busy day
- Percentage of online vs offline events

### Navigation

**Moving Between Months:**
- Click **<< Previous** for previous month
- Click **Next >>** for next month
- Click **Today** to return to current month and today's date

---

## Command-Line Mode

### Interactive Mode

Launch interactive mode and type commands one at a time:

```bash
java -jar build/libs/calendar-1.0-SNAPSHOT.jar --mode interactive
```

Type `exit` to quit.

### Calendar Commands

#### Create a Calendar

```bash
create calendar --name <name> --timezone <area/location>
```

**Examples:**
```bash
create calendar --name Work --timezone America/New_York
create calendar --name Personal --timezone America/Los_Angeles
create calendar --name Family --timezone Europe/London
```

#### Switch Active Calendar

```bash
use calendar --name <name>
```

**Example:**
```bash
use calendar --name Work
```

**Important:** You must activate a calendar before creating events!

#### Edit Calendar Properties

```bash
edit calendar --name <name> --property <property> <value>
```

**Properties:** `name`, `timezone`

**Examples:**
```bash
edit calendar --name Work --property timezone America/Chicago
edit calendar --name OldName --property name NewName
```

### Event Commands

#### Create a Timed Event

```bash
create event "<subject>" from YYYY-MM-DDThh:mm to YYYY-MM-DDThh:mm
```

**Examples:**
```bash
create event "Team Meeting" from 2025-01-20T14:00 to 2025-01-20T15:00
create event "Lunch" from 2025-01-22T12:00 to 2025-01-22T13:30
```

#### Create an All-Day Event

```bash
create event "<subject>" on YYYY-MM-DD
```

**Examples:**
```bash
create event "Holiday" on 2025-07-04
create event "Conference" on 2025-03-15
```

#### Create a Recurring Event (N Times)

```bash
create event "<subject>" from YYYY-MM-DDThh:mm to YYYY-MM-DDThh:mm repeats <days> for N times
```

**Day Codes:**
- U = Sunday
- M = Monday
- T = Tuesday
- W = Wednesday
- R = Thursday
- F = Friday
- S = Saturday

**Examples:**
```bash
create event "Standup" from 2025-01-20T09:00 to 2025-01-20T09:30 repeats MTWRF for 20 times
create event "Workout" from 2025-01-18T08:00 to 2025-01-18T09:00 repeats US for 8 times
```

#### Create a Recurring Event (Until Date)

```bash
create event "<subject>" from YYYY-MM-DDThh:mm to YYYY-MM-DDThh:mm repeats <days> until YYYY-MM-DD
```

**Example:**
```bash
create event "Yoga" from 2025-01-20T18:00 to 2025-01-20T19:00 repeats MW until 2025-06-30
```

### Editing Events

#### Edit a Single Event

```bash
edit event <property> "<subject>" from YYYY-MM-DDThh:mm to YYYY-MM-DDThh:mm with <value>
```

**Properties:** `subject`, `start`, `end`, `location`, `description`, `status`

**Example:**
```bash
edit event location "Team Meeting" from 2025-01-20T14:00 to 2025-01-20T15:00 with "Room A"
```

#### Edit Future Events in Series

```bash
edit events <property> "<subject>" from YYYY-MM-DDThh:mm with <value>
```

**Example:**
```bash
edit events location "Standup" from 2025-01-25T09:00 with "Zoom"
```

This updates the specified event and all future occurrences.

#### Edit Entire Series

```bash
edit series <property> "<subject>" from YYYY-MM-DDThh:mm with <value>
```

**Example:**
```bash
edit series start "Yoga" from 2025-01-20T18:00 with 19:00
```

This updates all events in the series.

### Query Commands

#### View Events on a Specific Date

```bash
print events on YYYY-MM-DD
```

**Example:**
```bash
print events on 2025-01-20
```

#### View Events in a Date Range

```bash
print events from YYYY-MM-DDThh:mm to YYYY-MM-DDThh:mm
```

**Example:**
```bash
print events from 2025-01-20T00:00 to 2025-01-25T23:59
```

#### Check Availability

```bash
show status on YYYY-MM-DDThh:mm
```

**Returns:** `busy` or `available`

**Example:**
```bash
show status on 2025-01-20T14:30
```

### Copying Events

#### Copy a Single Event

```bash
copy event "<name>" on YYYY-MM-DDThh:mm --target <calendar> to YYYY-MM-DDThh:mm
```

**Example:**
```bash
copy event "Meeting" on 2025-01-20T14:00 --target Personal to 2025-01-27T14:00
```

#### Copy All Events on a Date

```bash
copy events on YYYY-MM-DD --target <calendar> to YYYY-MM-DD
```

**Example:**
```bash
copy events on 2025-01-20 --target Personal to 2025-01-27
```

#### Copy Events in a Date Range

```bash
copy events between YYYY-MM-DD and YYYY-MM-DD --target <calendar> to YYYY-MM-DD
```

**Example:**
```bash
copy events between 2025-01-20 and 2025-01-25 --target Personal to 2025-02-01
```

### Export Commands

#### Export to CSV

```bash
export cal filename.csv
```

**Example:**
```bash
export cal work_calendar.csv
```

Creates a Google Calendar compatible CSV file.

#### Export to iCal

```bash
export cal filename.ical
```

**Example:**
```bash
export cal work_calendar.ical
```

Creates an RFC 5545 compliant iCalendar file.

---

## Calendar Analytics Dashboard

### Using Dashboard in CLI

After activating a calendar, use:

```bash
show calendar dashboard from YYYY-MM-DD to YYYY-MM-DD
```

**Example:**
```bash
use calendar --name Work
show calendar dashboard from 2025-01-01 to 2025-01-31
```

### Dashboard Metrics Explained

**Total Events**: Count of all events in the selected period

**Events by Subject**: Breakdown showing how many events of each type (e.g., "Meeting: 15", "Call: 8")

**Events by Weekday**: Distribution across Sunday through Saturday showing which days are busiest

**Events by Week**: Events grouped by ISO week number (e.g., "Week 3: 12 events")

**Events by Month**: Events grouped by month (e.g., "January: 45 events")

**Average Per Day**: Total events divided by number of days in the range

**Busiest/Least Busy Days**: Specific dates with the most and fewest events

**Online vs Offline**: Percentage of events with location set to "online" vs other locations or no location

---

## Common Workflows

### Setting Up Your Work Calendar

```bash
# Launch interactive mode
java -jar build/libs/calendar-1.0-SNAPSHOT.jar --mode interactive

# Create work calendar
create calendar --name Work --timezone America/New_York

# Calendar is now active
create event "Team Standup" from 2025-01-20T09:00 to 2025-01-20T09:30 repeats MTWRF for 30 times
create event "Weekly Review" from 2025-01-20T16:00 to 2025-01-20T17:00 repeats F for 12 times

# View a specific day
print events on 2025-01-20

# Check analytics
show calendar dashboard from 2025-01-01 to 2025-03-31

# Export for backup
export cal work_backup.ical
```

### Managing Multiple Calendars

```bash
# Create personal calendar
create calendar --name Personal --timezone America/Los_Angeles

# Create family calendar
create calendar --name Family --timezone America/Los_Angeles

# Add events to personal calendar (it's active)
create event "Gym" from 2025-01-20T18:00 to 2025-01-20T19:00 repeats MWF for 20 times

# Switch to family calendar
use calendar --name Family

# Add family events
create event "Family Dinner" from 2025-01-21T19:00 to 2025-01-21T20:30 repeats U for 10 times

# Copy an event from personal to family
copy event "Gym" on 2025-01-20T18:00 --target Family to 2025-01-21T10:00
```

### Analyzing Your Schedule

```bash
# Switch to the calendar you want to analyze
use calendar --name Work

# View monthly analytics
show calendar dashboard from 2025-01-01 to 2025-01-31

# Compare quarters
show calendar dashboard from 2025-01-01 to 2025-03-31
show calendar dashboard from 2025-04-01 to 2025-06-30
```

---

## Troubleshooting

### GUI window doesn't appear
- Wait 2-3 seconds, it may take time to load
- Check console for error messages
- Ensure you have Java 11 or higher: `java -version`

### "No active calendar" error
- You must activate a calendar before creating events
- Use: `use calendar --name <YourCalendarName>`

### Date format errors
- Dates must be in YYYY-MM-DD format (e.g., 2025-01-20)
- Times must be in HH:MM format (e.g., 14:30)
- Date-times combine them: YYYY-MM-DDThh:mm (e.g., 2025-01-20T14:30)

### Event not showing in calendar
- Verify the correct calendar is active
- Check the date is in the currently displayed month
- Try refreshing by navigating away and back

### Export file not found
- Files are saved in the project root directory
- Check the console for the full file path
- Ensure you have write permissions

### Timezone issues
- Use IANA timezone names: "America/New_York", "Europe/London", "Asia/Tokyo"
- Find valid timezones: https://en.wikipedia.org/wiki/List_of_tz_database_time_zones

---

## File Locations

**Application JAR:**
```
build/libs/calendar-1.0-SNAPSHOT.jar
```

**Sample Command Scripts:**
```
res/commands.txt    - Valid commands examples
res/invalid.txt     - Invalid commands examples
```

**Exported Files:**
- Saved in project root directory
- Named as specified during export
- Extensions: .csv or .ical

---

## Additional Resources

- See `README.md` for architecture and design details
- See `Design_Updates.md` for design decisions and justifications
- Run tests: `./gradlew test`
- View test coverage: `./gradlew jacocoTestReport`

---

## Support

If you encounter issues:
1. Check this guide for common solutions
2. Review error messages in the console
3. Verify your Java version is 11 or higher
4. Ensure the JAR was built successfully

---
