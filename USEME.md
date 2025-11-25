# Calendar Application - User Guide

## Quick Start

### Building the Application

Build the JAR file using Gradle:

\`\`\`bash
# On Mac/Linux
./gradlew clean build jar

# On Windows
gradlew.bat clean build jar
\`\`\`

This creates the JAR file: `build/libs/calendar-1.0-SNAPSHOT.jar`

---

## Running the Application

The calendar application supports **three modes**:

### 1. GUI Mode (Default)

Launch the graphical user interface by running the JAR without arguments:

\`\`\`bash
java -jar build/libs/calendar-1.0-SNAPSHOT.jar
\`\`\`

Or simply **double-click** the JAR file on Mac or Windows.

**What to Expect:**
- A window will open showing a month view calendar
- You can click on days to view events
- Use the menu bar to create calendars and events
- Navigation buttons to move between months

**IMPORTANT:** The GUI window may take 2-3 seconds to appear. Be patient!

---

### 2. Interactive Mode

Type commands one at a time in an interactive terminal session:

\`\`\`bash
java -jar build/libs/calendar-1.0-SNAPSHOT.jar --mode interactive
\`\`\`

**Usage:**
- Type commands and press Enter
- The program responds immediately
- Type `exit` to quit

---

### 3. Headless Mode

Execute commands from a script file:

\`\`\`bash
java -jar build/libs/calendar-1.0-SNAPSHOT.jar --mode headless res/commands.txt
\`\`\`

**Requirements:**
- Script file must end with `exit` command
- See `res/commands.txt` for example scripts
- See `res/invalid.txt` for examples of invalid commands

---

## GUI Mode - Complete Guide

### Starting the GUI

**Method 1: Command Line**
\`\`\`bash
java -jar build/libs/calendar-1.0-SNAPSHOT.jar
\`\`\`

**Method 2: Double-Click**
Simply double-click `calendar-1.0-SNAPSHOT.jar` in your file explorer

**Method 3: From IntelliJ**
1. Right-click `CalendarRunner.java`
2. Select "Run 'CalendarRunner.main()'"
3. GUI will open automatically (no arguments needed)

---

### Using the GUI

#### First Launch

When you first open the GUI:
1. A **default calendar** is automatically created in your system timezone
2. You'll see the current month displayed
3. Today's date is highlighted in **yellow**
4. The active calendar name appears at the top

---

### Calendar Management

#### Create a New Calendar

**Steps:**
1. Click **Calendar** → **Create New Calendar**
2. Enter a calendar name (e.g., "Work", "Personal", "Family")
3. Select timezone from dropdown (or type custom IANA timezone like "Europe/Paris")
4. Click **Create**

**Result:** Calendar is created and automatically set as active.

---

#### Switch Between Calendars

**Steps:**
1. Click **Calendar** → **Switch Calendar**
2. Select a calendar from the list
3. Click **OK**

**Result:** The selected calendar becomes active. All operations now affect this calendar.

---

#### Edit Calendar Properties

**Steps:**
1. Click **Calendar** → **Edit Calendar**
2. Select property to edit:
    - **name** - Change calendar name
    - **timezone** - Change calendar timezone
3. Enter new value
4. Click **Save**

**Timezone Examples:**
- `America/New_York` - Eastern Time
- `America/Chicago` - Central Time
- `America/Los_Angeles` - Pacific Time
- `Europe/London` - UK Time
- `Asia/Tokyo` - Japan Time

---

#### Export Calendar

**Steps:**
1. Ensure the calendar you want to export is active
2. Click **Calendar** → **Export Calendar**
3. Choose format:
    - **CSV Format** - Compatible with Google Calendar
    - **iCal Format** - Compatible with Apple Calendar, Outlook, etc.
4. Enter filename (extension added automatically)
5. Click **OK**

**Result:** File saved in project root directory. Success dialog shows full path.

---

### Event Management

#### Create a Single Event

**Method 1: Using Menu**
1. Click **Event** → **Create Event**

**Method 2: Using Button**
1. Select a date by clicking on it in the calendar
2. Click **Add Event** button in the right panel

**Fill in Event Details:**
- **Subject** (required) - Event name
- **Date** (YYYY-MM-DD format) - Pre-filled with selected date
- **Start Time** (HH:MM format) - e.g., `09:00`
- **End Time** (HH:MM format) - e.g., `10:00`
- **All Day Event** - Check this for all-day events (8am-5pm)
- **Location** (optional) - Where the event takes place
- **Description** (optional) - Additional details

**Click Create**

**Result:** Event appears in the calendar. Day shows event count badge.

---

#### Create a Recurring Event

**Steps:**
1. Click **Event** → **Create Recurring Event**
2. Fill in basic event details (same as single event)
3. **Select Repeat Days:** Check boxes for days event should repeat
    - Sun, Mon, Tue, Wed, Thu, Fri, Sat
    - Example: Check Mon, Wed, Fri for MWF schedule
4. **Choose Repeat Pattern:**
    - **Repeat N times** - Select this and enter number (e.g., `10` times)
    - **Until date** - Select this and enter end date (YYYY-MM-DD)
5. Click **Create**

**Result:** Multiple events created on selected days. Each occurrence shows in calendar.

**Example:**
- Subject: "Team Standup"
- Days: Mon, Tue, Wed, Thu, Fri (weekdays)
- Pattern: Repeat 20 times
- Result: 20 standup meetings on weekdays starting from selected date

---

#### View Events

**Viewing Events on a Day:**
1. Click any day in the calendar grid
2. Selected day highlights in **blue**
3. Right panel shows all events for that day

**Event Information Displayed:**
- Event subject (title)
- Time range (start - end)
- Location (if set)

**Day Badges:**
- Days with events show count: "X event(s)"
- Hover over days to see highlight effect

---

#### Edit Events



### Navigation

#### Month Navigation

**Previous Month:**
- Click **<< Previous** button

**Next Month:**
- Click **Next >>** button

**Return to Current Month:**
- Click **Today** button
- This also selects today's date

---


## Command-Line Mode Guide

### Interactive Mode Commands

All commands from headless mode work in interactive mode. Type one command at a time.

---

### Calendar Commands

#### Create Calendar
\`\`\`
create calendar --name <name> --timezone <area/location>
\`\`\`

**Examples:**
\`\`\`
create calendar --name Work --timezone America/New_York
create calendar --name Personal --timezone America/Los_Angeles
create calendar --name Family --timezone Europe/London
\`\`\`

---

#### Switch Active Calendar
\`\`\`
use calendar --name <name>
\`\`\`

**Example:**
\`\`\`
use calendar --name Work
\`\`\`

**Important:** You must use (activate) a calendar before creating events.

---

#### Edit Calendar
\`\`\`
edit calendar --name <name> --property <property> <value>
\`\`\`

**Properties:** `name`, `timezone`

**Examples:**
\`\`\`
edit calendar --name Work --property timezone America/Chicago
edit calendar --name OldName --property name NewName
\`\`\`

---

### Event Commands

#### Create Single Event (Timed)
\`\`\`
create event "<subject>" from YYYY-MM-DDThh:mm to YYYY-MM-DDThh:mm
\`\`\`

**Examples:**
\`\`\`
create event "Team Meeting" from 2025-01-20T14:00 to 2025-01-20T15:00
create event "Lunch with Client" from 2025-01-22T12:00 to 2025-01-22T13:30
\`\`\`

---

#### Create All-Day Event
\`\`\`
create event "<subject>" on YYYY-MM-DD
\`\`\`

**Example:**
\`\`\`
create event "Company Holiday" on 2025-07-04
create event "Conference Day" on 2025-03-15
\`\`\`

---

#### Create Recurring Event (N Times)
\`\`\`
create event "<subject>" from YYYY-MM-DDThh:mm to YYYY-MM-DDThh:mm repeats <days> for N times
\`\`\`

**Day Codes:**
- U=Sunday, M=Monday, T=Tuesday, W=Wednesday, R=Thursday, F=Friday, S=Saturday

**Examples:**
\`\`\`
create event "Daily Standup" from 2025-01-20T09:00 to 2025-01-20T09:30 repeats MTWRF for 20 times
create event "Weekend Workout" from 2025-01-18T08:00 to 2025-01-18T09:00 repeats US for 8 times
\`\`\`

---

#### Create Recurring Event (Until Date)
\`\`\`
create event "<subject>" from YYYY-MM-DDThh:mm to YYYY-MM-DDThh:mm repeats <days> until YYYY-MM-DD
\`\`\`

**Example:**
\`\`\`
create event "Yoga Class" from 2025-01-20T18:00 to 2025-01-20T19:00 repeats MW until 2025-06-30
\`\`\`

---

### Edit Event Commands

#### Edit Single Event
\`\`\`
edit event <property> "<subject>" from YYYY-MM-DDThh:mm to YYYY-MM-DDThh:mm with <value>
\`\`\`

**Properties:** `subject`, `start`, `end`, `location`, `description`, `status`

**Example:**
\`\`\`
edit event location "Team Meeting" from 2025-01-20T14:00 to 2025-01-20T15:00 with "Conference Room A"
edit event subject "Old Name" from 2025-01-20T10:00 to 2025-01-20T11:00 with "New Name"
\`\`\`

---

#### Edit Future Events in Series
\`\`\`
edit events <property> "<subject>" from YYYY-MM-DDThh:mm with <value>
\`\`\`

**Example:**
\`\`\`
edit events location "Daily Standup" from 2025-01-25T09:00 with "Zoom Link"
\`\`\`

**Effect:** Updates this event and all future occurrences in the series.

---

#### Edit Entire Series
\`\`\`
edit series <property> "<subject>" from YYYY-MM-DDThh:mm with <value>
\`\`\`

**Example:**
\`\`\`
edit series start "Yoga Class" from 2025-01-20T18:00 with 19:00
\`\`\`

**Effect:** Updates all occurrences in the series.

---

### Query Commands

#### View Events on Date
\`\`\`
print events on YYYY-MM-DD
\`\`\`

**Example:**
\`\`\`
print events on 2025-01-20
\`\`\`

---

#### View Events in Range
\`\`\`
print events from YYYY-MM-DDThh:mm to YYYY-MM-DDThh:mm
\`\`\`

**Example:**
\`\`\`
print events from 2025-01-20T00:00 to 2025-01-25T23:59
\`\`\`

---

#### Check Availability
\`\`\`
show status on YYYY-MM-DDThh:mm
\`\`\`

**Returns:** `busy` or `available`

**Example:**
\`\`\`
show status on 2025-01-20T14:30
\`\`\`

---

### Copy Commands

#### Copy Single Event
\`\`\`
copy event "<name>" on YYYY-MM-DDThh:mm --target <calendar> to YYYY-MM-DDThh:mm
\`\`\`

**Example:**
\`\`\`
copy event "Team Meeting" on 2025-01-20T14:00 --target Personal to 2025-01-27T14:00
\`\`\`

---

#### Copy All Events on Date
\`\`\`
copy events on YYYY-MM-DD --target <calendar> to YYYY-MM-DD
\`\`\`

**Example:**
\`\`\`
copy events on 2025-01-20 --target Personal to 2025-01-27
\`\`\`

---

#### Copy Events in Date Range
\`\`\`
copy events between YYYY-MM-DD and YYYY-MM-DD --target <calendar> to YYYY-MM-DD
\`\`\`

**Example:**
\`\`\`
copy events between 2025-01-20 and 2025-01-25 --target Personal to 2025-02-01
\`\`\`

---

### Export Commands

#### Export to CSV
\`\`\`
export cal filename.csv
\`\`\`

**Example:**
\`\`\`
export cal work_calendar.csv
\`\`\`

**Result:** Creates Google Calendar compatible CSV file.

---

#### Export to iCal
\`\`\`
export cal filename.ical
\`\`\`

**Example:**
\`\`\`
export cal work_calendar.ical
\`\`\`

**Result:** Creates RFC 5545 compliant iCalendar file compatible with Apple Calendar, Outlook, etc.

---

### Exit Command
\`\`\`
exit
\`\`\`

Exits interactive or headless mode.




---

## File Locations

**JAR File:**
\`\`\`
build/libs/calendar-1.0-SNAPSHOT.jar
\`\`\`

**Example Scripts:**
\`\`\`
res/commands.txt    - Valid commands
res/invalid.txt     - Invalid commands
\`\`\`

