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

**Steps:**
1. Click on a date that has events
2. Click **Edit Events** button in the right panel
3. Select the event to edit from dropdown
4. Choose property to edit:
    - **subject** - Change event name
    - **start** - Change start time (HH:MM format)
    - **end** - Change end time (HH:MM format)
    - **location** - Change or add location
    - **description** - Change or add description
5. Enter new value
6. **Choose Edit Scope:**
    - **Single Event** - Edit only this one occurrence
    - **This & Future** - Edit this and all future occurrences in the series
    - **All in Series** - Edit all occurrences in the recurring series
7. Click **Save**

**Result:** Event(s) updated. Calendar refreshes to show changes.

---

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

#### Keyboard Shortcuts

**Menu Access (Platform-Dependent):**
- **Alt+C** - Open Calendar menu (Windows/Linux)
- **Alt+E** - Open Event menu (Windows/Linux)

---

### Visual Indicators

- **Yellow Background** - Today's date
- **Blue Border** - Selected date
- **Event Count Badge** - Shows "X event(s)" on days with events
- **Gray Background (Hover)** - Mouse hover effect
- **Active Calendar Label** - Shows current calendar and timezone at top

---

### Error Handling

The GUI provides friendly error messages for:
- **Empty required fields** - "Subject cannot be empty"
- **Invalid date format** - Use YYYY-MM-DD
- **Invalid time format** - Use HH:MM (24-hour)
- **Invalid timezone** - Must be valid IANA timezone
- **No active calendar** - Prompts to create or select calendar first
- **Event conflicts** - Shows which event causes conflict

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

## Example Workflows

### Workflow 1: Personal Task Management

**GUI:**
1. Launch application (default calendar created)
2. Click on today's date
3. Click "Add Event"
4. Create: "Morning Workout" 06:00-07:00
5. Create recurring: "Check Emails" 09:00-09:15, repeat MTWRF for 30 times
6. Navigate months to plan ahead
7. Export calendar for backup

**Command Line:**
\`\`\`bash
java -jar build/libs/calendar-1.0-SNAPSHOT.jar --mode interactive

# (In interactive session)
create event "Morning Workout" from 2025-01-21T06:00 to 2025-01-21T07:00
create event "Check Emails" from 2025-01-21T09:00 to 2025-01-21T09:15 repeats MTWRF for 30 times
export cal personal.csv
exit
\`\`\`

---

### Workflow 2: Multi-Calendar Work Setup

**GUI:**
1. Create calendars: Work, Personal, Family
2. Switch to Work calendar
3. Create recurring team meetings
4. Switch to Personal calendar
5. Create personal appointments
6. Switch between calendars to view different schedules

**Command Line:**
\`\`\`bash
create calendar --name Work --timezone America/New_York
create calendar --name Personal --timezone America/New_York
create calendar --name Family --timezone America/Chicago

use calendar --name Work
create event "Team Standup" from 2025-01-20T09:00 to 2025-01-20T09:30 repeats MTWRF for 20 times
create event "Sprint Planning" from 2025-01-20T14:00 to 2025-01-20T16:00

use calendar --name Personal
create event "Dentist Appointment" from 2025-01-22T10:00 to 2025-01-22T11:00
\`\`\`

---

## Troubleshooting

### GUI Won't Open - CRITICAL FIX

**Symptoms:** Window doesn't appear when running JAR or from IntelliJ

**ROOT CAUSE IDENTIFIED:** The previous code was calling `System.exit(0)` immediately after launching the GUI, which killed the window before it could appear. This has been FIXED.

**Solutions:**

1. **REBUILD THE PROJECT (REQUIRED):**
   \`\`\`bash
   ./gradlew clean build jar
   \`\`\`
   Then try running again. The new build includes the fix that prevents premature JVM exit.

2. **Run from IntelliJ IDEA (Recommended for Testing):**
    - Navigate to `src/main/java/CalendarRunner.java`
    - Right-click on the file
    - Select **"Run 'CalendarRunner.main()'"** (NOT "Run with Coverage" or Debug)
    - Make sure **NO program arguments** are entered in Run Configuration
    - The GUI window should appear within 2-3 seconds
    - **Console should show:** "GUI window launched successfully"

3. **Run from Command Line:**
   \`\`\`bash
   java -jar build/libs/calendar-1.0-SNAPSHOT.jar
   \`\`\`
   You should see "GUI window launched successfully" in terminal, then the window appears.

4. **Verify the Fix is Applied:**
   After rebuilding, check that:
    - When you run the GUI, the console shows "GUI window launched successfully"
    - The terminal/console does NOT immediately return to prompt (it stays running)
    - Closing the GUI window terminates the program

   If the console immediately returns to prompt without showing the GUI, the old version is still running.

5. **Check Java Version:**
   \`\`\`bash
   java -version
   \`\`\`
   Must be Java 11 or higher. If lower, update your JDK.

6. **Check for Hidden Windows (Multi-Monitor Issue):**
    - **Mac:** Press **Cmd+Tab** to cycle through open applications
    - **Windows:** Press **Alt+Tab** to see all windows
    - **Linux:** Press **Alt+Tab** or check Activities/Window list
    - The window might have opened on a different monitor

7. **For Mac Users - Grant Permissions:**
    - Go to **System Preferences → Security & Privacy → Privacy**
    - Check **Screen Recording** and **Accessibility** sections
    - Add **IntelliJ IDEA** or **Java** to allowed apps
    - Restart IntelliJ after granting permissions
    - If prompted about blocking, click "Open Anyway"

8. **For Windows Users:**
    - Run Command Prompt as **Administrator**
    - Check if Windows Defender blocked the JAR:
        - Windows Security → Virus & threat protection → Protection history
    - Ensure Java is in system PATH:
      \`\`\`cmd
      where java
      \`\`\`

9. **For IntelliJ Users - Reset Configuration:**
    - **File → Invalidate Caches → Invalidate and Restart**
    - **Build → Rebuild Project**
    - Delete existing Run Configurations:
        - Run → Edit Configurations → Select CalendarRunner → Click "-" to remove
        - Run the file again to create fresh configuration
    - Make sure Gradle sync completed successfully (check bottom right status bar)

10. **Verify Main Class in JAR:**
    \`\`\`bash
    jar -tf build/libs/calendar-1.0-SNAPSHOT.jar | grep CalendarRunner
    \`\`\`
    Should show: `CalendarRunner.class`

    Check manifest:
    \`\`\`bash
    unzip -p build/libs/calendar-1.0-SNAPSHOT.jar META-INF/MANIFEST.MF
    \`\`\`
    Should contain: `Main-Class: CalendarRunner`

11. **Test with Simple GUI Program:**
    If nothing works, test if your Java supports GUI:
    Create a file `TestGUI.java`:
    \`\`\`java
    import javax.swing.*;
    public class TestGUI {
    public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
    JFrame frame = new JFrame("Test");
    frame.setSize(300, 200);
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.setVisible(true);
    System.out.println("Window created");
    });
    }
    }
    \`\`\`
    Compile and run:
    \`\`\`bash
    javac TestGUI.java
    java TestGUI
    \`\`\`
    If this doesn't show a window, your Java installation doesn't support GUI (headless JRE).

**Technical Explanation:**

The fix changes how the application handles GUI mode:
- **Before:** Used `invokeAndWait()` then immediately called `System.exit(0)`, killing the GUI
- **After:** Uses `invokeLater()` and only calls `System.exit()` for non-GUI modes
- The main thread returns but the Swing Event Dispatch Thread (EDT) keeps running
- The GUI window stays open until you close it manually

---

### "Invalid Timezone" Error

**Cause:** Timezone string not recognized

**Solution:** Use IANA timezone format:
- ✅ `America/New_York`
- ✅ `Europe/London`
- ❌ `EST` (not supported)
- ❌ `GMT-5` (not supported)

**Find Your Timezone:**
- GUI: Use dropdown menu (common timezones)
- Full list: https://en.wikipedia.org/wiki/List_of_tz_database_time_zones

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

**Exported Calendars:**
- Saved in project root directory
- Example: `work_calendar.csv`, `personal.ical`

---

## System Requirements

- **Java:** Version 11 or higher
- **OS:** Mac, Windows, Linux (any with JVM)
- **Memory:** Minimum 128MB RAM
- **Display:** Minimum 1000x700 resolution for GUI

---

## Mode Comparison

| Feature | GUI | Interactive | Headless |
|---------|-----|-------------|----------|
| Visual month view | ✅ | ❌ | ❌ |
| Point-and-click | ✅ | ❌ | ❌ |
| Type commands | ❌ | ✅ | ✅ |
| Script execution | ❌ | ❌ | ✅ |
| Immediate feedback | ✅ | ✅ | ✅ |
| Best for | Daily use | Power users | Automation |

---

## Additional Resources

- **Valid Commands:** See `res/commands.txt`
- **Invalid Command Examples:** See `res/invalid.txt`
- **Design Decisions:** See `Design_Updates.md`
- **Feature Status:** See `res/Misc.md`

---

## Contact and Support

If you encounter issues:
1. Check this USEME guide
2. Verify Java version (`java -version`)
3. Rebuild JAR (`./gradlew clean build jar`)
4. Check `res/Misc.md` for known limitations
