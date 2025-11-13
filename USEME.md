# Calendar Application - USEME.md

### Prerequisites
- Java 11 or higher
- Gradle

### Build
```bash
# Linux/Mac
./gradlew jar

Creates JAR file in `build/libs/calendar-1.0-SNAPSHOT.jar`

### Run

**Interactive Mode** - Type commands one at a time:
```bash
java -jar build/libs/calendar-1.0-SNAPSHOT.jar --mode interactive
```

**Headless Mode** - Execute commands from file:
```bash
java -jar build/libs/calendar-1.0-SNAPSHOT.jar --mode headless res/commands.txt
```
⚠️ Command file must end with `exit` command

## Command Reference

### Calendar Management

#### Create Calendar
```
create calendar --name <name> --timezone <area/location>
```
Example: `create calendar --name Work --timezone America/New_York`

#### Edit Calendar
```
edit calendar --name <name> --property <property> <value>
```
Properties: `name`, `timezone`  
Example: `edit calendar --name Work --property timezone America/Chicago`

#### Switch Active Calendar
```
use calendar --name <name>
```
Example: `use calendar --name Work`

⚠️ **Important:** You must use a calendar before creating or managing events

### Event Management

#### Create Events

**Single timed event:**
```
create event "<subject>" from YYYY-MM-DDThh:mm to YYYY-MM-DDThh:mm
```
Example: `create event "Team Meeting" from 2025-05-05T10:00 to 2025-05-05T11:00`

**All-day event:**
```
create event "<subject>" on YYYY-MM-DD
```
Example: `create event "Company Holiday" on 2025-07-04`

#### Create Recurring Events

**Repeat N times:**
```
create event "<subject>" from YYYY-MM-DDThh:mm to YYYY-MM-DDThh:mm repeats <days> for N times
```
Example: `create event "Standup" from 2025-05-05T09:00 to 2025-05-05T09:30 repeats MWF for 10 times`

**Repeat until date:**
```
create event "<subject>" from YYYY-MM-DDThh:mm to YYYY-MM-DDThh:mm repeats <days> until YYYY-MM-DD
```
Example: `create event "Gym" from 2025-05-05T06:00 to 2025-05-05T07:00 repeats TR until 2025-06-30`

#### Edit Events

**Single instance:**
```
edit event <property> "<subject>" from YYYY-MM-DDThh:mm to YYYY-MM-DDThh:mm with <value>
```

**This and future in series:**
```
edit events <property> "<subject>" from YYYY-MM-DDThh:mm with <value>
```

**Entire series:**
```
edit series <property> "<subject>" from YYYY-MM-DDThh:mm with <value>
```

**Properties:** `subject`, `start`, `end`, `description`, `location`, `status`

### Copy Events

**Single event:**
```
copy event "<name>" on YYYY-MM-DDThh:mm --target <calendar> to YYYY-MM-DDThh:mm
```

**All events on date:**
```
copy events on YYYY-MM-DD --target <calendar> to YYYY-MM-DD
```

**Date range:**
```
copy events between YYYY-MM-DD and YYYY-MM-DD --target <calendar> to YYYY-MM-DD
```

### Query Events

**View events on date:**
```
print events on YYYY-MM-DD
```

**View events in range:**
```
print events from YYYY-MM-DDThh:mm to YYYY-MM-DDThh:mm
```

**Check availability:**
```
show status on YYYY-MM-DDThh:mm
```
Returns: `busy` or `available`

### Export Calendar

**CSV format (Google Calendar compatible):**
```
export cal filename.csv
```

**iCal format :**
```
export cal filename.ical
```


### Exit Application
```
exit
```

## Commands.txt example

```bash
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
```

