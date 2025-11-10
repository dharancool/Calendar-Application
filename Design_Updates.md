# Design Decisions and Justifications

## Overview
This document explains the design decisions made when extending the calendar application to support multiple calendars, timezones, copy operations, and multiple export formats.

## Architecture

### Model-View-Controller (MVC)
The application strictly adheres to the MVC architecture:

- **Model:** Calendar, Event, EventSeries, CalendarManager, and export classes
- **View:** InteractiveView and HeadlessView for user interaction
- **Controller:** CalendarController coordinates between model and view

**Justification:** MVC provides clear separation of concerns, making the codebase maintainable and testable. Each component can be modified independently without affecting others.

## SOLID Principles

### Single Responsibility Principle (SRP)
- **CalendarManager:** Manages multiple calendars and their relationships
- **Calendar:** Manages events within a single calendar
- **Event:** Represents a single event with its properties
- **CsvExporter / ICalExporter:** Each handles one export format
- **CalendarController:** Handles command parsing and delegation

**Justification:** Each class has one reason to change, reducing coupling and improving maintainability.

### Open/Closed Principle (OCP)
- **IcalendarExporter interface:** New export formats can be added without modifying existing code
- **IcalendarManager / Icalendar interfaces:** New implementations can be added without changing clients

**Justification:** The system is open for extension but closed for modification, allowing new features without breaking existing functionality.

### Liskov Substitution Principle (LSP)
- All implementations of Icalendar can be used interchangeably
- All implementations of IcalendarExporter can be substituted without breaking the system

**Justification:** Polymorphism allows different implementations to be used seamlessly.

### Interface Segregation Principle (ISP)
- Separate interfaces for Calendar, CalendarManager, CalendarExporter
- Clients only depend on methods they actually use

**Justification:** No client is forced to depend on methods it doesn't use, reducing unnecessary dependencies.

### Dependency Inversion Principle (DIP)
- Controller depends on interfaces (IcalendarManager, IcalendarView) not concrete implementations
- High-level modules (Controller) don't depend on low-level modules (Calendar)

**Justification:** Dependencies point to abstractions, making the system flexible and testable.

## Design Patterns

### 1. Facade Pattern (CalendarManager)
**Problem:** Managing multiple calendars with different timezones and coordinating operations between them is complex.

**Solution:** CalendarManager provides a simplified interface for:
- Creating and managing multiple calendars
- Switching between calendars
- Copying events with timezone conversion
- Editing calendar properties

**Advantages:**
- Hides complexity of calendar management from controller
- Provides a single entry point for multi-calendar operations
- Encapsulates timezone conversion logic

**Limitations:**
- Adds an additional layer of indirection
- May need refactoring if calendar operations become very complex

### 2. Strategy Pattern (Export Formats)
**Problem:** Need to support multiple export formats (CSV, iCal) with potential for more in the future.

**Solution:**
- IcalendarExporter interface defines the export contract
- CsvExporter and ICalExporter provide concrete implementations
- Calendar.export() method accepts format parameter and delegates to appropriate strategy

**Advantages:**
- Easy to add new export formats without modifying Calendar class
- Export logic is isolated in separate classes
- Follows Open/Closed Principle

**Limitations:**
- Requires creating a new class for each format
- Slight overhead in instantiating strategy objects

### 3. Command Pattern (Implicit in Controller)
**Problem:** Need to parse and execute various commands from user input.

**Solution:** Controller's processCommand method acts as a command dispatcher, routing commands to appropriate handlers.

**Advantages:**
- Clear separation between command parsing and execution
- Easy to add new commands
- Supports both interactive and batch modes

**Limitations:**
- Command parsing is done with regex, which can become complex
- Could benefit from explicit Command objects for more complex scenarios

## Key Design Decisions

### 1. Multiple Calendar Management

**Decision:** Use a CalendarManager that maintains a map of calendar name to Calendar instance.

**Rationale:**
- O(1) lookup time for calendars by name
- Each calendar is independent with its own event list
- Active calendar pattern simplifies command syntax (no need to specify calendar in every event command)

**Alternatives Considered:**
- Single calendar with calendar field on each event: Rejected because it would require significant refactoring and violate SRP
- List-based storage: Rejected due to O(n) lookup time

### 2. Timezone Support

**Decision:** Store timezone at the calendar level, not at the event level.

**Rationale:**
- All events in a calendar share the same timezone context
- Simplifies event creation (no need to specify timezone each time)
- Matches real-world usage where people typically work in one timezone per calendar
- Reduces event object size and complexity

**Advantages:**
- Simpler event model
- Consistent timezone handling within a calendar
- Easy timezone conversion when copying between calendars

**Limitations:**
- Cannot have events in different timezones within the same calendar
- User must create separate calendars for different timezones

### 3. Copy Event Strategy

**Decision:** Create new event objects rather than linking to originals.

**Rationale:**
- Copied events are independent and can be edited without affecting originals
- Avoids complex object relationships
- Matches user expectations (copy = new event)

**Implementation:**
- Calculate time offset between source and target dates
- Convert times between timezones
- Preserve event properties (subject, location, description, etc.)
- Maintain series ID to keep recurring event relationships

**Advantages:**
- Simple to implement and understand
- No shared state between source and target
- Timezone conversion handled automatically

**Limitations:**
- Increases memory usage (duplicated events)
- No link back to original event

### 4. Export Format Detection

**Decision:** Automatically detect format from file extension.

**Rationale:**
- User-friendly (no need to specify format explicitly)
- Follows convention used by other applications
- Reduces command complexity

**Supported Extensions:**
- .csv → CSV format
- .ical, .ics → iCal format

**Advantages:**
- Intuitive for users
- Prevents format/extension mismatches
- Single export command for all formats

**Limitations:**
- Cannot override extension-based detection
- Requires specific file extensions

### 5. iCal Format Implementation

**Decision:** Implement RFC 5545 compliant iCal format.

**Rationale:**
- Industry standard format
- Compatible with Google Calendar, Apple Calendar, Outlook, etc.
- Supports all event properties (timezone, recurrence, privacy)

**Key Features:**
- VTIMEZONE component for timezone info
- Proper date/time formatting (DTSTART, DTEND)
- CLASS property for privacy (PUBLIC/PRIVATE)
- RRULE for recurring events (stored as separate events with series ID)

**Advantages:**
- Universal compatibility
- Rich feature support
- Future-proof format

**Limitations:**
- More complex than CSV
- Larger file size

### 6. Active Calendar Pattern

**Decision:** Require users to set an active calendar before event operations.

**Rationale:**
- Reduces verbosity (don't need --calendar flag on every command)
- Matches mental model of "working on" a specific calendar
- Prevents accidental operations on wrong calendar

**Commands Requiring Active Calendar:**
- All event creation commands
- All event editing commands
- Event query commands
- Export commands
- Copy event commands (source calendar)

**Advantages:**
- Simpler command syntax
- Clear context for operations
- Prevents errors

**Limitations:**
- Requires extra step (use calendar)
- User must remember which calendar is active

## Data Structure Choices

### Calendar Storage
**Choice:** HashMap<String, Icalendar>

**Rationale:**
- O(1) lookup by name
- Natural key (calendar name)
- No duplicates automatically enforced

### Event Storage
**Choice:** ArrayList<Ievent>

**Rationale:**
- Flexible size
- Good for sequential access
- Easy to sort chronologically
- Supports filtering with streams

**Alternatives Considered:**
- TreeSet: Rejected because we need to allow duplicate-subject events
- LinkedList: Rejected due to poor random access performance

### Timezone Storage
**Choice:** ZoneId from java.time

**Rationale:**
- Built-in Java class
- Supports all IANA timezones
- Integrated with ZonedDateTime
- Handles DST automatically

## Extensibility

The design supports future extensions:

### Easy to Add:
1. **New export formats:** Implement IcalendarExporter interface
2. **New calendar properties:** Add to CalendarManager's edit method
3. **New event properties:** Add to Event class and EventProperty enum
4. **New commands:** Add handler methods in Controller
5. **Calendar-level features:** Extend IcalendarManager interface

### Moderate Effort:
1. **Event sharing between calendars:** Would require event reference system
2. **Calendar categories/groups:** Would require additional management layer
3. **Event reminders:** Would require new event property and notification system
4. **Undo/redo functionality:** Would require command history and memento pattern

### Significant Refactoring:
1. **Database persistence:** Would require repository pattern and data access layer
2. **Multi-user support:** Would require authentication and access control
3. **Real-time synchronization:** Would require observer pattern and network layer
4. **Web interface:** Would require REST API and frontend framework

## Testing Considerations

### Testability Features:
- Dependency injection (Controller accepts interfaces)
- Pure functions where possible
- Clear separation of concerns
- Mock-friendly interfaces

### Test Coverage:
- Unit tests for each model class
- Controller tests with mocked dependencies
- Integration tests for full workflows
- Edge case tests (timezone boundaries, DST, etc.)

## Performance Considerations

### Time Complexity:
- Calendar lookup: O(1) via HashMap
- Event lookup: O(n) via linear search (acceptable for personal calendars)
- Event insertion: O(n log n) due to sorting
- Copy operations: O(n) where n is number of events to copy

### Space Complexity:
- Proportional to number of calendars × events per calendar
- Timezone info cached at calendar level (not per event)
- Export operations use streaming to handle large calendars

### Optimization Opportunities:
- Index events by date for faster queries
- Lazy load calendars from persistence
- Stream export for very large calendars
- Cache commonly accessed data

## Conclusion

This design successfully extends the calendar application while maintaining:
- **MVC architecture:** Clear separation of concerns
- **SOLID principles:** Each class has a single responsibility
- **Design patterns:** Facade, Strategy, Command patterns appropriately applied
- **Extensibility:** Easy to add new features
- **Maintainability:** Well-organized, documented code
- **Testability:** Interfaces and dependency injection support testing

The design prioritizes clarity and flexibility over premature optimization, making it suitable for the current scope while being extensible for future requirements.
