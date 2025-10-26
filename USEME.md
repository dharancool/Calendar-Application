# Calendar Application - User Guide

## Overview
This is a command-line calendar application that supports creating, editing, and querying events. It can run in both interactive and headless modes.

## Building the Application

### Prerequisites
- Java 11 or higher
- Gradle (included via Gradle Wrapper)

### Creating the JAR File
From the project root directory, run:
```bash
./gradlew jar
```

On Windows:
```bash
gradlew.bat jar
```

This will create a JAR file in the `build/libs/` directory.

## Running the Application

### Interactive Mode
Interactive mode allows you to type commands one at a time and see immediate results.
```bash
java -jar build/libs/calendar.jar --mode interactive
```

Example session:
```
> create event "Team Meeting" from 2025-05-05T10:00 to 2025-05-05T11:00
Event created: Team Meeting

> print events on 2025-05-05
Events on 2025-05-05:
  • Team Meeting from 10:00 to 11:00

> exit
Exiting calendar application.
```

### Headless Mode
Headless mode reads commands from a text file and executes them sequentially.
```bash
java -jar build/libs/calendar.jar --mode headless res/commands.txt
```

**Important:** The command file MUST end with an `exit` command, or the application will display an error.

## Supported Commands

### Creating Single Events

**Create a timed event:**
```
create event <subject> from <YYYY-MM-DDThh:mm> to <YYYY-MM-DDThh:mm>
```
Example:
```
create event "Doctor Appointment" from 2025-05-10T14:00 to 2025-05-10T15:30
```

**Create an all-day event:**
```
create event <subject> on <YYYY-MM-DD>
```
Example:
```
create event "Birthday Party" on 2025-06-15
```

**Note:** For multi-word subjects, use double quotes.

### Creating Event Series (Recurring Events)

**Repeat for a specific number of times:**
```
create event <subject> from <YYYY-MM-DDThh:mm> to <YYYY-MM-DDThh:mm> repeats <days> for <N> times
```
Example:
```
create event "Weekly Standup" from 2025-05-05T09:00 to 2025-05-05T09:30 repeats MWF for 10 times
```

**Repeat until a specific date:**
```
create event <subject> from <YYYY-MM-DDThh:mm> to <YYYY-MM-DDThh:mm> repeats <days> until <YYYY-MM-DD>
```
Example:
```
create event "Gym Session" from 2025-05-05T06:00 to 2025-05-05T07:00 repeats TR until 2025-06-30
```

**All-day recurring events:**
```
create event <subject> on <YYYY-MM-DD> repeats <days> for <N> times
create event <subject> on <YYYY-MM-DD> repeats <days> until <YYYY-MM-DD>
```
Example:
```
create event "Office Closed" on 2025-05-05 repeats SU for 8 times
```

**Day codes:**
- M = Monday
- T = Tuesday
- W = Wednesday
- R = Thursday (R for thuRsday to avoid conflict with T)
- F = Friday
- S = Saturday
- U = Sunday (U for sUnday to avoid conflict with S)

### Editing Events

**Edit a single event instance:**
```
edit event <property> <subject> from <YYYY-MM-DDThh:mm> to <YYYY-MM-DDThh:mm> with <new_value>
```
Example:
```
edit event subject "Team Meeting" from 2025-05-05T10:00 to 2025-05-05T11:00 with "Project Review"
edit event location "Team Meeting" from 2025-05-05T10:00 to 2025-05-05T11:00 with "Room 302"
```

**Edit this event and all future events in a series:**
```
edit events <property> <subject> from <YYYY-MM-DDThh:mm> with <new_value>
```
Example:
```
edit events start "Weekly Standup" from 2025-05-12T09:00 with 2025-05-12T09:30
```

**Edit all events in a series:**
```
edit series <property> <subject> from <YYYY-MM-DDThh:mm> with <new_value>
```
Example:
```
edit series location "Weekly Standup" from 2025-05-05T09:00 with "Conference Room A"
```

**Available properties:**
- `subject` - Event title/name
- `start` - Start date and time (format: YYYY-MM-DDThh:mm)
- `end` - End date and time (format: YYYY-MM-DDThh:mm)
- `description` - Longer description text
- `location` - Physical or online location
- `status` - Either "public" or "private"

### Querying Events

**View events on a specific date:**
```
print events on <YYYY-MM-DD>
```
Example:
```
print events on 2025-05-15
```

**View events in a date/time range:**
```
print events from <YYYY-MM-DDThh:mm> to <YYYY-MM-DDThh:mm>
```
Example:
```
print events from 2025-05-01T00:00 to 2025-05-31T23:59
```

**Check availability at a specific time:**
```
show status on <YYYY-MM-DDThh:mm>
```
Example:
```
show status on 2025-05-15T14:00
```
Output: Either `busy` or `available`

### Exporting Calendar

**Export to CSV file (Google Calendar compatible):**
```
export cal <filename.csv>
```
Example:
```
export cal my_calendar.csv
```

The application will display the absolute path of the created file. You can import this CSV file directly into Google Calendar.

### Exiting

**Exit the application:**
```
exit
```

## Example Command Files

### res/commands.txt (Valid Commands)
```
create event "Morning Standup" from 2025-05-05T09:00 to 2025-05-05T09:30 repeats MTWRF for 20 times
create event "Lunch Break" on 2025-05-10
edit event location "Morning Standup" from 2025-05-05T09:00 to 2025-05-05T09:30 with "Zoom"
print events on 2025-05-05
show status on 2025-05-05T09:15
export cal calendar_export.csv
exit
```

### res/invalid.txt (Contains Invalid Command)
```
create event "Valid Event" from 2025-05-05T10:00 to 2025-05-05T11:00
create invalid command syntax
print events on 2025-05-05
exit
```

## Important Notes

1. **Date/Time Formats:**
   - Date: `YYYY-MM-DD` (e.g., 2025-05-15)
   - Time: `hh:mm` in 24-hour format (e.g., 14:30 for 2:30 PM)
   - DateTime: `YYYY-MM-DDThh:mm` (e.g., 2025-05-15T14:30)

2. **Timezone:** All times are in EST timezone.

3. **Multi-word Subjects:** Enclose in double quotes (e.g., "Team Meeting")

4. **All-Day Events:** Defined as 8:00 AM to 5:00 PM

5. **Event Series:** Single events in a series cannot span multiple days (must start and end on the same day)

6. **Duplicate Events:** Two events cannot have the same subject, start date/time, and end date/time

7. **Command File Requirement:** Headless mode files MUST end with the `exit` command

## Error Handling

The application provides descriptive error messages for:
- Invalid command syntax
- Missing required parameters
- Invalid date/time formats
- Duplicate events
- Events not found
- File I/O errors

Errors are displayed but do not crash the application - you can continue entering commands.

## Troubleshooting

**Issue:** "Command file must end with 'exit' command"
- **Solution:** Add `exit` as the last line in your command file

**Issue:** "Invalid date/time format"
- **Solution:** Ensure you're using the correct format (YYYY-MM-DD or YYYY-MM-DDThh:mm)

**Issue:** "Multiple events found. Please be more specific."
- **Solution:** Provide the end date/time to uniquely identify the event

**Issue:** JAR file not found
- **Solution:** Run `./gradlew jar` first to build the JAR file

## Contact & Support

For issues or questions, please refer to the project documentation or contact the development team.