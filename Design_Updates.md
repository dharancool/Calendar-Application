# Design Decisions and Justifications

## Architecture

### Model-View-Controller (MVC)
The application strictly adheres to the MVC architecture:

- **Model:** Calendar, Event, EventSeries, CalendarManager, and export classes
- **View:** InteractiveView and HeadlessView for user interaction
- **Controller:** CalendarController coordinates between model and view

## SOLID Principles

### Single Responsibility Principle (SRP)
- **CalendarManager:** Manages multiple calendars and their relationships
- **Calendar:** Manages events within a single calendar
- **Event:** Represents a single event with its properties
- **EventSeries:** Manages generation of recurring events
- **CsvExporter / IcalExporter:** Each handles one export format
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
- Separate interfaces for Icalendar, IcalendarManager, IcalendarExporter, and Ievent
- Clients only depend on methods they actually use

**Justification:** No client is forced to depend on methods it doesn't use, reducing unnecessary dependencies.

### Dependency Inversion Principle (DIP)
- Controller depends on interfaces (IcalendarManager, Icalendar) not concrete implementations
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


### 2. Strategy Pattern (Export Formats)
**Problem:** Need to support multiple export formats (CSV, iCal) with potential for more in the future.

**Solution:**
- IcalendarExporter interface defines the export contract
- CsvExporter and IcalExporter provide concrete implementations
- Calendar.export() method accepts format parameter and delegates to appropriate strategy


### 3. Command Pattern (Implicit in Controller)
**Problem:** Need to parse and execute various commands from user input.

**Solution:** Controller's processCommand method acts as a command dispatcher, routing commands to appropriate handlers.


## Key Design Decisions

### 1. Multiple Calendar Management

**Decision:** Use a CalendarManager that maintains two maps: calendar name to Icalendar instance and calendar name to timezone.

**Rationale:**
- O(1) lookup time for calendars by name
- Separate timezone storage allows timezone modification without calendar recreation
- Each calendar is independent with its own event list
- Active calendar pattern simplifies command syntax (no need to specify calendar in every event command)

**Alternatives Considered:**
- Single calendar with calendar field on each event: Rejected because it would require significant refactoring and violate SRP
- List-based storage: Rejected due to O(n) lookup time

### 2. Timezone Support

**Decision:** Store timezone both in Calendar object and separately in CalendarManager's calendarTimezones map.

**Rationale:**
- Calendar maintains its timezone internally for operations
- CalendarManager maintains a separate map for efficient timezone queries and modifications
- All events in a calendar share the same timezone context
- Simplifies event creation (no need to specify timezone each time)
- Enables timezone changes without recreating the calendar


### 3. Copy Event Strategy

**Decision:** Create new event objects using helper method createCopiedEvent() rather than linking to originals.

**Rationale:**
- Copied events are independent and can be edited without affecting originals
- Avoids complex object relationships
- Matches user expectations (copy = new event)

**Implementation:**
- Calculate duration between start and end times
- Convert times between timezones using withZoneSameInstant()
- Preserve all event properties (subject, location, description, status, seriesId)
- Handle null end times appropriately


### 4. Export Format Detection

**Decision:** Automatically detect format from file extension with explicit methods for each format.

**Rationale:**
- User-friendly (no need to specify format explicitly)
- Follows convention used by other applications
- Provides both auto-detection and explicit methods

**Supported Extensions:**
- .csv -> CSV format
- .ical, .ics -> iCal format
- Default to CSV for unrecognized extensions

**Methods:**
- exportToCsv() - explicit CSV export
- exportToIcal() - explicit iCal export
- export() - auto-detects based on extension


### 5. iCal Format Implementation

**Decision:** Implement RFC 5545 compliant iCal format with IcalExporter class.

**Rationale:**
- Industry standard format
- Compatible with Google Calendar, Apple Calendar, Outlook, etc.
- Supports all event properties

**Key Features:**
- Proper VCALENDAR structure with VERSION 2.0
- Unique UID generation using UUID
- DTSTAMP for creation timestamp
- Timezone-aware DTSTART/DTEND with TZID parameter
- All-day events use VALUE=DATE format
- CLASS property for privacy (PUBLIC/PRIVATE)
- X-SERIES-ID for preserving series relationships
- Proper text escaping for special characters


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


### 7. Event Series Implementation

**Decision:** Generate individual events from series rather than using recurrence rules.

**Rationale:**
- Simpler to implement and manage
- Each event can be edited independently
- No complex recurrence rule parsing
- Series relationship maintained via seriesId

**Implementation:**
- EventSeries generates list of events based on repeat days
- Events are added individually to calendar
- Series ID links related events
- Supports both occurrence count and end date termination


