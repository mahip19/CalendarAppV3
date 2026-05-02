# CalendarAppV4

CalendarAppV4 is the final local iteration of my Java desktop calendar project. It builds on the earlier CalendarAppV3 work with a cleaner command-driven architecture, a richer Swing GUI, timezone-aware event scheduling, CSV interoperability with Google Calendar, event copying across calendars, and a new analytics dashboard.

This branch preserves the recovered V4 implementation so the project history remains tied to the original CalendarApp repository instead of appearing as a brand-new standalone repo.

![CalendarAppV4 GUI](res/Our%20GUI%20of%20Calendar%20APP.png)

## Highlights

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

| Calendar GUI | Calendar operations | Event operations |
| --- | --- | --- |
| ![Main GUI](res/Our%20GUI%20of%20Calendar%20APP.png) | ![Calendar operations](res/Screenshots%20of%20Calendar%20Operations/GUI%20OP-1.png) | ![Event operations](res/Screenshots%20of%20Calendar%20Operations/GUI%20OP-2.png) |

| Created in Google Calendar | Imported into Google Calendar | UML |
| --- | --- | --- |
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

## Design Patterns And Concepts

- Command pattern for CLI/headless actions.
- Factory pattern for command creation.
- MVC-style separation between view, controller, and model.
- Interface-driven model contracts through `ICalendarManager`, `IEventManager`, `IRecurringEventManager`, and `IEvent`.
- Singleton-style `ConsoleWriter` for consistent console output.
- Timezone-aware scheduling with `ZoneId` and `ZonedDateTime`.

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
