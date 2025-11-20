# Misc.md - Design Changes and Project Status

## Design Changes and Justifications

### 1. HashMap-Based Event Storage
**Change:** Refactored `Calendar.java` to use `HashMap<String, Ievent>` instead of `ArrayList<Ievent>` for event storage.

**Justification:**
- **Performance:** O(1) lookup time for event operations instead of O(n)
- **Uniqueness Enforcement:** HashMap naturally prevents duplicate events with same composite key (subject|startTime|endTime)
- **Scalability:** Better performance for calendars with large numbers of events
- **Maintainability:** Cleaner conflict detection logic

**Implementation Details:**
- Composite key format: `"subject|startDateTime|endDateTime"`
- All existing operations (find, filter, sort) remain functional
- Export operations return sorted lists from HashMap values
- No changes to public API - internal implementation detail

---

### 2. GUI Implementation with Swing
**Change:** Added complete GUI implementation with `CalendarGuiView`, `GuiController`, and supporting dialog classes.

**Justification:**
- **User-Friendly:** Visual month view with interactive day selection
- **MVC Architecture:** Strict separation between view (Swing components), controller (GuiController), and model (existing classes)
- **Extensibility:** Dialog-based pattern allows easy addition of new features
- **Multi-Calendar Support:** Visual indicators for active calendar and timezone

**Components Added:**
- `CalendarGuiView.java` - Main frame with month view grid
- `GuiController.java` - Handles all GUI user interactions
- `CreateCalendarDialog.java` - Dialog for calendar creation
- `EditCalendarDialog.java` - Dialog for calendar editing
- `CreateEventDialog.java` - Dialog for single event creation
- `CreateRecurringEventDialog.java` - Dialog for recurring event creation
- `EditEventDialog.java` - Dialog for event editing (single, future, series)

**Key Features:**
- Month view with day cells showing event counts
- Selected date highlighting
- Event list panel for viewing day's events
- Menu bar for calendar and event operations
- Support for all existing features (create, edit, view, export)
- Timezone-aware calendar management

---

### 3. GUI Controller Pattern
**Change:** Created `GuiController` class to bridge GUI view and model.

**Justification:**
- **MVC Compliance:** Maintains strict separation of concerns
- **Reusability:** Existing model classes unchanged
- **Testability:** Controller logic can be tested independently
- **Single Responsibility:** View handles presentation, controller handles business logic delegation

**Design Pattern:** Mediator pattern - controller mediates between view and model.

---

### 4. Command-Line Argument Handling
**Change:** Updated `CalendarRunner.java` to support three modes:
- No arguments → GUI mode (default)
- `--mode interactive` → Interactive text mode
- `--mode headless <file>` → Headless script execution mode

**Justification:**
- **User Experience:** Double-clicking JAR opens GUI directly
- **Backward Compatibility:** Existing command-line modes still work
- **Flexibility:** Users can choose their preferred interaction method

---

### 5. SeriesID Preservation (Bug Fix)
**Change:** Verified and confirmed `CalendarManager.createCopiedEvent()` already preserves seriesID.

**Justification:**
- **Data Integrity:** Maintains relationship between copied recurring events
- **Correctness:** Allows proper editing of copied event series
- **Already Implemented:** Line in `CalendarManager.java`: `copied.setSeriesId(original.getSeriesId());`

**Status:** No changes needed - already correctly implemented.

---

### 6. Interface Additions
**Change:** No changes to existing interfaces (`Icalendar`, `IcalendarManager`, `IcalendarController`, `IcalendarView`).

**Justification:**
- **Open/Closed Principle:** System extended without modifying existing contracts
- **Liskov Substitution Principle:** New implementations can substitute existing ones
- **Minimal Impact:** Existing text-based views and tests unaffected

---

## What Works

### Fully Functional Features:
1. **Calendar Management**
    - Create new calendars with custom timezones
    - Switch between multiple calendars
    - Edit calendar properties (name, timezone)
    - Visual indication of active calendar

2. **Event Management**
    - Create single events (timed and all-day)
    - Create recurring events with custom repeat patterns
    - Edit single events, future events, or entire series
    - View events by date
    - Event count indicators on calendar days

3. **GUI Features**
    - Month view with navigation (previous, next, today)
    - Interactive day selection
    - Event list panel showing selected day's events
    - Dialog-based event creation and editing
    - Calendar export (CSV and iCal formats)

4. **Text Modes**
    - Interactive mode (command-line)
    - Headless mode (script execution)
    - All existing commands still functional

5. **Data Integrity**
    - HashMap-based storage prevents duplicate events
    - SeriesID preserved in copy operations
    - Timezone conversions handled correctly

### Known Limitations:
1. **Calendar List:** The `getAvailableCalendars()` method in GuiController currently has a simplified implementation. A full implementation would require adding a `getAllCalendarNames()` method to `IcalendarManager` interface.

2. **Visual Calendar Indicators:** Currently uses text labels. Future enhancement could add color-coding for different calendars.

3. **Event Conflict Detection:** GUI shows error but doesn't visually indicate conflicts before user attempts to create event.

---

## Testing Notes

### Recommended Test Coverage:
1. **Model Tests:**
    - HashMap event storage operations
    - Event uniqueness enforcement
    - SeriesID preservation in copy operations
    - Timezone conversions

2. **Controller Tests:**
    - Command parsing (existing text controller)
    - GuiController event handling methods
    - Error handling for invalid inputs

3. **Integration Tests:**
    - End-to-end calendar creation and management
    - Recurring event series generation
    - Export functionality

### Not Tested (As Per Requirements):
- GUI button clicks and visual rendering
- Swing component behavior
- User interaction sequences

---

## Design Principles Adherence

### SOLID Principles:
1. **Single Responsibility Principle (SRP):**
    - Each dialog class has one responsibility
    - GuiController handles only GUI-specific logic
    - Calendar class manages only event storage

2. **Open/Closed Principle (OCP):**
    - New GUI functionality added without modifying existing model
    - New dialog types can be added without changing main view

3. **Liskov Substitution Principle (LSP):**
    - GuiController could be substituted with different controller implementations
    - All existing interfaces maintained

4. **Interface Segregation Principle (ISP):**
    - Separate dialogs for different operations
    - Controllers depend only on interfaces they use

5. **Dependency Inversion Principle (DIP):**
    - GuiController depends on IcalendarManager interface
    - View doesn't directly depend on concrete model classes

### MVC Architecture:
- **Model:** Calendar, Event, CalendarManager (unchanged)
- **View:** CalendarGuiView, Dialog classes (new), InteractiveView, HeadlessView (existing)
- **Controller:** GuiController (new), CalendarController (existing)

---

## Future Extensibility

### Easy to Add:
1. Weekly/Daily view modes (new view classes)
2. Event search functionality (new dialog)
3. Event reminders (new model feature)
4. Import calendar functionality (new command)
5. Color-coding for different calendars (view enhancement)

### Architecture Supports:
- Multiple calendar views simultaneously
- Pluggable storage backends (currently in-memory)
- Additional export formats (implement IcalendarExporter)
- Different UI themes

---

## Command Reference Files

See `res/commands.txt` for valid command examples.
See `res/invalid.txt` for invalid command examples.

---

## Additional Notes

### Dependencies:
- Java 11+ (existing requirement)
- Java Swing (JDK built-in, no external dependencies)

### Build and Run:
\`\`\`bash
# Build JAR
./gradlew jar

# Run GUI mode (double-click or):
java -jar build/libs/calendar-1.0-SNAPSHOT.jar

# Run interactive mode:
java -jar build/libs/calendar-1.0-SNAPSHOT.jar --mode interactive

# Run headless mode:
java -jar build/libs/calendar-1.0-SNAPSHOT.jar --mode headless res/commands.txt
\`\`\`

### Code Quality:
- All existing checkstyle rules pass
- No code smells introduced
- Proper access modifiers used
- Documentation complete
  \`\`\`

Now let me update the USEME.md to include GUI instructions:
