# CalendarAppV4

CalendarAppV4 is the final local iteration of my Java desktop calendar project. It builds on the earlier CalendarAppV3 work with a cleaner command-driven architecture, a richer Swing GUI, timezone-aware event scheduling, CSV interoperability with Google Calendar, event copying across calendars, and a new analytics dashboard.

The main engineering focus of this version is object-oriented design: commands are modeled as extensible objects, domain behavior is separated behind interfaces, shared event behavior is captured in an abstract base class, and the GUI/controller/model layers are kept distinct enough that new features can be added without rewriting the whole application.

This branch preserves the recovered V4 implementation so the project history remains tied to the original CalendarApp repository instead of appearing as a brand-new standalone repo.

![CalendarAppV4 GUI](res/Our%20GUI%20of%20Calendar%20APP.png)

## Highlights

- OOP-first Java design using interfaces, abstract classes, encapsulated managers, and command objects.
- SOLID-oriented structure, especially open/closed command extension and dependency inversion through interfaces.
- Command, Factory, MVC-style separation, Singleton-style console output, and Template Method-style shared command behavior.
- Java Swing desktop calendar with month navigation and current-day highlighting.
- Multiple named calendars with independent timezones.
- Single, all-day, and recurring event creation.
- Conflict detection when scheduling events.
- Event editing for individual events and multiple matching events.
- Event copying between calendars with timezone-aware conversion.
- Google Calendar-compatible CSV export and GUI CSV import.
- Dashboard summary for date ranges, including busiest day, weekday distribution, event-name counts, daily average, and online/offline event ratio.
- Interactive CLI and headless command-file modes.
- Passing Maven/JUnit test suite on this workspace.

## Screenshots

| Calendar GUI                                         | Calendar operations                                                                 | Event operations                                                                 |
| ---------------------------------------------------- | ----------------------------------------------------------------------------------- | -------------------------------------------------------------------------------- |
| ![Main GUI](res/Our%20GUI%20of%20Calendar%20APP.png) | ![Calendar operations](res/Screenshots%20of%20Calendar%20Operations/GUI%20OP-1.png) | ![Event operations](res/Screenshots%20of%20Calendar%20Operations/GUI%20OP-2.png) |

| Created in Google Calendar                                                              | Imported into Google Calendar                                                                          | UML                         |
| --------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------ | --------------------------- |
| ![Created events in Google Calendar](res/Created%20Events%20in%20Google%20Calendar.png) | ![Imported Google Calendar events](res/Imported%20events%20into%20my%20calendar%20from%20Google_s.png) | ![UML diagram](res/UML.png) |

## Dashboard Feature

V4 adds an analytics dashboard that can be opened from the GUI or executed as a command:

```text
show calendar dashboard from <dateString> to <dateString>
```

Example output:

```text
Dashboard summary
------------------------
Total number of events: 40

Total number of events by weekdays:
  MONDAY: 4
  TUESDAY: 10
  WEDNESDAY: 10

Total number of events by name:
  Lab: 10
  onlineclasses: 22
  recitation: 8

Average number of events per day: 1.33

Busiest day: 2025-04-01 with 2 events.
Least busy day: 2025-04-03 with 1 events.

Percentage of events that were online and not online:
  Online: 55.00%
  Not online: 45.00%
```

The dashboard logic lives in `model.EventAnalytics`, while `controller.ShowDashboardCommand` connects the command parser, current calendar, date range, and formatted output.

## Architecture

```text
src/main/java
├── calendar
│   └── CalendarApp.java
├── controller
│   ├── command classes
│   ├── CalendarHandler.java
│   ├── GUICalendarHandler.java
│   └── CommandFactory.java
├── exporter
│   └── CalendarExporter.java
├── model
│   ├── CalendarManager.java
│   ├── EventManager.java
│   ├── RecurringEventManager.java
│   └── EventAnalytics.java
└── view
    ├── CalendarGUIView.java
    ├── ConsoleWriter.java
    └── IView.java
```

- `calendar` contains the application entry point and mode selection.
- `controller` parses commands and maps each command to a dedicated command object.
- `model` owns calendars, events, recurrence expansion, timezone adjustment, conflict checks, and analytics.
- `exporter` handles Google Calendar-style CSV export.
- `view` contains the Swing GUI and console output abstraction.

## OOP And SOLID Design

This project was designed around object-oriented boundaries rather than putting all calendar logic in one controller. The goal was to make the application easier to extend as requirements changed from CLI commands, to headless mode, to GUI mode, to analytics.

| Principle             | How it appears in the project                                                                                                                                                                                                                                          |
| --------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Encapsulation         | `CalendarManager` owns calendar selection and calendar lookup, while `EventManager` owns scheduling, conflict detection, event retrieval, and event updates. The rest of the app asks these objects to perform operations instead of directly mutating internal lists. |
| Abstraction           | Interfaces such as `ICalendarManager`, `IEventManager`, `IRecurringEventManager`, `IEvent`, `ICommand`, and `IView` define contracts between layers. Controllers depend on behavior, not concrete storage details.                                                     |
| Inheritance           | `AEvent` centralizes common event state and behavior such as start/end validation, overlap checks, and display formatting. `Event` provides the concrete event implementation. `ACommand` centralizes shared command helpers for concrete command classes.             |
| Polymorphism          | Each command implements `ICommand.execute(...)`, so `CommandParser` can execute any command object through the same interface. Event operations also work against `IEvent` rather than hard-coding one concrete event type.                                            |
| Single Responsibility | Command classes handle one user action each, `CalendarExporter` handles CSV export, `EventAnalytics` handles dashboard calculations, and `CalendarGUIView` handles Swing presentation.                                                                                 |
| Open/Closed Principle | Adding the dashboard feature required adding `ShowDashboardCommand` and registering it in `CommandFactory`; existing command classes did not need to be rewritten. The same pattern supports adding more commands later.                                               |
| Dependency Inversion  | High-level controllers use interfaces such as `ICalendarManager` and `IView`, which keeps command execution and GUI coordination separate from the concrete model/view implementations.                                                                                |

## Design Patterns And Concepts

### Command Pattern

Every user operation is represented as a command object. Examples include:

- `CreateCalendarCommand`
- `CreateEventCommand`
- `EditSingleEventCommand`
- `EditMultipleEventsCommand`
- `CopyEventCommand`
- `CopyEventsOnCommand`
- `CopyEventsBetweenCommand`
- `ExportCalendarCommand`
- `ShowDashboardCommand`

Each class implements `ICommand`, which gives the command layer a stable execution contract:

```java
void execute(String command, ICalendarManager calendarManager, String mode) throws Exception;
```

This made the CLI and headless modes easier to grow because adding behavior usually means adding a new command class, not expanding one large conditional controller.

### Factory Pattern

`CommandFactory` maps raw command prefixes to command objects. For example, `show calendar dashboard from ...` resolves to `ShowDashboardCommand`, while `copy events between ...` resolves to `CopyEventsBetweenCommand`.

This keeps command creation in one place and keeps `CommandParser` focused on orchestration:

```text
raw input -> CommandFactory -> ICommand -> execute(...)
```

### MVC-Style Separation

The project separates application responsibilities into layers:

- Model: `Calendar`, `CalendarManager`, `EventManager`, `RecurringEventManager`, `EventAnalytics`
- Controller: `CalendarHandler`, `GUICalendarHandler`, `CommandParser`, command classes
- View: `CalendarGUIView`, `IView`, `ConsoleWriter`

The GUI does not directly own core scheduling rules. The model does not know about Swing components. Controllers translate user actions into model operations and update the view.

### Template Method-Style Shared Command Behavior

`ACommand` provides shared helper behavior for concrete commands, such as:

- retrieving the current calendar
- retrieving a target calendar
- splitting command strings
- parsing target clauses
- writing output consistently

Concrete commands reuse this shared behavior and implement only their specific action.

### Interface-Driven Design

Core behavior is expressed through interfaces:

- `ICalendarManager` for calendar creation, selection, lookup, and editing
- `IEventManager` for scheduling, conflict checks, retrieval, updates, recurrence creation, and timezone adjustment
- `IRecurringEventManager` for recurring event expansion
- `IEvent` for event behavior
- `ICommand` for executable commands
- `IView` for GUI-facing view operations

This makes the project easier to test and reason about because collaborators depend on contracts instead of concrete implementation details.

### Singleton-Style Console Output

`ConsoleWriter` centralizes console output through a single shared instance. This keeps command classes from each inventing their own output mechanism and makes CLI/headless output more consistent.

### Timezone-Aware Domain Modeling

V4 uses `ZoneId` and `ZonedDateTime` for calendar/event time handling. Calendar timezone edits delegate to `EventManager.adjustTimezone(...)`, and event copying between calendars accounts for target calendar timezone.

## Tech Stack

- Java 11
- Java Swing
- Maven
- JUnit 4.13.2
- CSV import/export

## Getting Started

### Prerequisites

- Java 11 or newer
- Maven 3.x

### Build

```bash
mvn clean package
```

### Run GUI Mode

```bash
java -cp target/classes calendar.CalendarApp
```

Or run the packaged jar included under `res`:

```bash
java -jar res/CalendarApp.jar
```

### Run Interactive Mode

```bash
java -cp target/classes calendar.CalendarApp --mode interactive
```

### Run Headless Mode

```bash
java -cp target/classes calendar.CalendarApp --mode headless src/main/java/calendar/validCommandsForV4.txt
```

## Command Examples

```text
create calendar --name Work --timezone America/New_York
use calendar --name Work
create event Meeting from 2025-03-24T09:00 to 2025-03-24T10:00
create event Lab from 2025-04-01T11:00 to 2025-04-01T12:00 repeats MTWRF for 10 times
print events from 2025-04-01T00:00 to 2025-04-30T23:59
show calendar dashboard from 2025-04-01 to 2025-04-30
export cal exportToThis.csv
```

## Testing

Run:

```bash
mvn test
```

Verification on this branch:

```text
mvn -q test
```

Result: passing, with Java deprecation warnings from tests that use `System.setSecurityManager`.

## Known Limitations

- GUI import is supported, but interactive/headless import is not currently implemented.
- CSV import uses a simple comma split, so quoted CSV fields containing commas should be hardened in a future pass.
- `CalendarGUIView` is feature-rich but large; a future refactor should split forms/dialogs into smaller view classes.
- The bundled jar and sample CSV files are preserved from the recovered local V4 folder.
