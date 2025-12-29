# Calendar Management Application
![img.png](img.png)

## 🎯 Project Overview

This calendar application was developed as part of a software engineering course to showcase clean code practices and robust software architecture. It supports multiple calendars with different timezones, recurring events, event analytics, and exports to industry-standard formats (CSV and iCal).

### Key Features

- **Multi-Calendar Management**: Create and manage multiple calendars with independent timezones
- **Flexible Event Creation**: Support for single events, recurring events with custom patterns
- **Calendar Analytics Dashboard**: Comprehensive analytics including busiest days, event distribution by weekday/week/month, and online vs offline event tracking
- **Cross-Calendar Operations**: Copy events between calendars with automatic timezone conversion
- **Multiple Interfaces**: GUI (Swing), interactive CLI, and headless script execution
- **Export Capabilities**: Export calendars to CSV (Google Calendar compatible) and iCal format (Apple Calendar, Outlook compatible)
- **Smart Conflict Detection**: Prevents overlapping events with intelligent time conflict checking

## 🏗️ Architecture & Design

### MVC Architecture

The application strictly follows the Model-View-Controller pattern:

- **Model**: `Calendar`, `Event`, `EventSeries`, `CalendarManager`, `DashboardAnalytics`
- **View**: `CalendarGuiView`, `InteractiveView`, `HeadlessView`, `DashboardPanel`
- **Controller**: `CalendarController`, `GuiController`, `CommandFactory`

### SOLID Principles

**Single Responsibility Principle**
- Each class has one well-defined responsibility (e.g., `CalendarManager` manages calendars, `DashboardAnalytics` computes metrics)

**Open/Closed Principle**
- New export formats can be added via `IcalendarExporter` interface without modifying existing code
- New commands can be added via `IcalendarCommand` interface

**Liskov Substitution Principle**
- All implementations of `Icalendar` and `IcalendarExporter` are fully interchangeable

**Interface Segregation Principle**
- Focused interfaces: `Icalendar`, `IcalendarManager`, `IcalendarExporter`, `Ievent`

**Dependency Inversion Principle**
- Controllers depend on abstractions (interfaces) rather than concrete implementations

### Design Patterns

- **Command Pattern**: Text commands are encapsulated as command objects with factory pattern for creation
- **Strategy Pattern**: Export formats implemented as interchangeable strategies
- **Facade Pattern**: `CalendarManager` provides simplified interface for complex multi-calendar operations
- **Mediator Pattern**: `GuiController` mediates between view components and model

## 🚀 Getting Started

### Prerequisites

- Java Development Kit (JDK) 11 or higher
- Gradle 7.0+ (wrapper included)

### Building the Application

```bash
# On macOS/Linux
./gradlew clean build jar

# On Windows
gradlew.bat clean build jar
```

This creates the executable JAR: `build/libs/calendar-1.0-SNAPSHOT.jar`

### Running the Application

**GUI Mode (Default)**
```bash
java -jar build/libs/calendar-1.0-SNAPSHOT.jar
```
Or simply double-click the JAR file.

**Interactive CLI Mode**
```bash
java -jar build/libs/calendar-1.0-SNAPSHOT.jar --mode interactive
```

**Headless Script Mode**
```bash
java -jar build/libs/calendar-1.0-SNAPSHOT.jar --mode headless res/commands.txt
```

## 📊 Calendar Analytics Dashboard

The dashboard feature provides comprehensive analytics for any date range:

- **Total event count** and breakdown by subject
- **Weekly and monthly distribution** of events
- **Weekday analysis** showing event patterns across days of the week
- **Average events per day** in the selected period
- **Busiest and least busy days** identification
- **Online vs offline event percentage** (events with location "online" are tracked separately)

### Using Dashboard

**GUI**: Navigate to the "Dashboard" tab, select date range, and view comprehensive metrics

**CLI**:
```bash
show calendar dashboard from 2025-01-01 to 2025-01-31
```

## 🧪 Testing

The project includes comprehensive JUnit 4 test coverage:

```bash
# Run all tests
./gradlew test

# View coverage report
./gradlew jacocoTestReport
# Report available at: build/reports/jacoco/test/html/index.html

# Run mutation testing
./gradlew pitest
# Report available at: build/reports/pitest/index.html
```

### Test Coverage

- **Model Layer**: Complete coverage of business logic, edge cases, and error conditions
- **Controller Layer**: Command parsing, execution, and state management
- **Non-GUI Tests**: All tests are designed to run without GUI pop-ups for CI/CD compatibility

## 📂 Project Structure

```
calendar/
├── src/
│   ├── main/java/
│   │   ├── calendar/
│   │   │   ├── model/           # Business logic and data models
│   │   │   │   ├── Calendar.java
│   │   │   │   ├── Event.java
│   │   │   │   ├── EventSeries.java
│   │   │   │   ├── CalendarManager.java
│   │   │   │   └── DashboardAnalytics.java
│   │   │   ├── controller/      # Command processing and coordination
│   │   │   │   ├── CalendarController.java
│   │   │   │   ├── GuiController.java
│   │   │   │   ├── CommandFactory.java
│   │   │   │   └── commands/    # Individual command implementations
│   │   │   └── view/            # User interface components
│   │   │       ├── CalendarGuiView.java
│   │   │       ├── DashboardPanel.java
│   │   │       ├── InteractiveView.java
│   │   │       └── HeadlessView.java
│   │   └── CalendarRunner.java  # Application entry point
│   └── test/java/               # Comprehensive test suite
│       ├── model/
│       └── controller/
├── res/                         # Resources and sample scripts
├── build.gradle                 # Build configuration
└── README.md
```

## 💡 Technical Highlights

### HashMap-Based Event Storage
Events are stored using `HashMap<String, Ievent>` with composite keys (`subject|startTime|endTime`) for O(1) lookup performance and natural duplicate prevention.

### Timezone-Aware Operations
All calendars maintain their own timezone context. Cross-calendar event copying automatically handles timezone conversion using Java's `ZonedDateTime` API.

### Recurring Event Generation
Recurring events are generated as individual event instances with shared `seriesId`, allowing independent editing while maintaining series relationships.

### Industry-Standard Export
- **CSV Export**: Google Calendar compatible format
- **iCal Export**: RFC 5545 compliant format compatible with Apple Calendar, Outlook, and other iCalendar-supporting applications

## 📚 Documentation

- [USEME.md](USEME.md) - Comprehensive user guide with examples for all features
- [Design_Updates.md](Design_Updates.md) - Detailed design decisions and justifications
- Javadoc comments throughout codebase

## 🛠️ Development Tools

- **Build Tool**: Gradle 8.12.1
- **Testing**: JUnit 4.13.2
- **Code Quality**: Checkstyle for style enforcement
- **Coverage**: JaCoCo for test coverage analysis
- **Mutation Testing**: PITest for test quality validation

## 📝 Sample Commands

```bash
# Create a calendar
create calendar --name Work --timezone America/New_York

# Switch to calendar
use calendar --name Work

# Create an event
create event "Team Meeting" from 2025-01-20T14:00 to 2025-01-20T15:00

# Create recurring event
create event "Daily Standup" from 2025-01-20T09:00 to 2025-01-20T09:30 repeats MTWRF for 20 times

# View analytics
show calendar dashboard from 2025-01-01 to 2025-01-31

# Export calendar
export cal work_calendar.ical
```

## 🎓 Learning Outcomes

This project demonstrates:
- Deep understanding of object-oriented design principles (SOLID)
- Proficiency in design patterns (Command, Strategy, Facade, Mediator)
- Experience with MVC architecture in both GUI and CLI contexts
- Test-driven development with comprehensive test coverage
- Clean code practices and maintainable software architecture
- Working with dates, times, and timezones in Java
- GUI development with Java Swing


## Future Enhancements:


Phase 1: RESTful API Development

- Migrate core business logic to Spring Boot application
- Implement RESTful endpoints for all calendar operations
- Add Spring Security for authentication and authorization
- Integrate JWT tokens for stateless authentication
- Implement rate limiting and API versioning


Phase 2: Database Integration

- Add PostgreSQL/MySQL for persistent storage
- Implement JPA/Hibernate for ORM mapping
- Design optimized database schema with proper indexing
- Add full-text search capabilities

## 📄 License

This project was developed as coursework and is available for educational purposes.

---

- **Developers**: Gangatharan Idayachandiran, Kunal Juvvala
- **Course**: Programming Design Paradigm 
- **Year**: 2025
