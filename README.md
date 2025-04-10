# Instructions on Running the Program

### Running GUI 
```
java -jar CalendarAppV3.jar
```
### Running in Interactive Mode
```
java -jar CalendarAppV3.jar --mode interactive
```

### Running in Headless Mode
```
java -jar CalendarAppV3.jar --mode headless <commands.txt>
```

### Basic Walkthrough of the GUI
Run this command to open the GUI
```angular2html
java -jar CalendarAppV3.jar
```
- This will open the Calendar Application.
- The application opens up with a default calendar.
#### Adding and changing a calendar
- To add a new calendar, click on "Add Calendar".
- Enter the name and select timezone from the dropdown to create a calendar.
- Once a calendar is created, it becomes the active calendar.
- The present active calendar can be seen in the dropdown.
- To change a calendar, click on the dropdown and select a calendar.

#### Visual Representation of the calendar
- The panel shows the present month, with the current day highlighted.
- Month can be changed using the arrow-keys located around the MONTH.
- To view events happening on a specific day, user need to click on a day to view events.

#### Events
- To view more info about the events, user can double-click on an event to see its details.
- To add an event, user need to click a day when the event is supposed to happen. Then, click
    "Add Event" button.
- To edit an event, user need to double-click an event and then click the "Edit" button present in 
the event details dialog box.

#### Editing Events
- When a user chooses to edit an event, it opens up a dialog box with pre-filled
event details.
- To edit the properties, simply change them as required and click "Save".

#### Export a calendar
- To export a calendar, click on "Export" button located in header panel.
- Enter the name of csv file to be exported in the prompted dialog box to export.

#### Import a calendar
- User can import calendar events from a CSV file given that the CSV file needs
to be structured and formatted as supported by Google Calendar.
- To import events, click on "Import" button located in upper panel.
- Choose the csv file to be imported and Voilà! events will be imported.

### Editing Event Properties
To add properties to an event, use the edit command:
```
-edit event name eventname from d/t to d/t with <new value>
```
- No need to use double inverted commas; the program will fetch the property value without them.

---

# Not Working Features
- Editing conflicting properties of recurring events such as start date/time, end date/time,
  repeat days, repeat until, and repeat count.
---

# Expected flow of application
- The newer calendar application does not need a user to first **create a calendar**.
- User is provided with a default calendar to work on.
---

# List of Design changes

- Model
  - *Corrections made:*
  1. *model performs file i/o* - this made us loose points in assignment 4. We corrected it by keeping
  the method name and parameters as it is but made the controller to i/o. Still we lost points in 
  assignment 5. 
     - Hence, we removed exportToCSV(String filename) method from model and replaced it with getEvents().
     - Now, model has nothing to do with file i/o and we hope not to lose points this time :)

- Controller:
  1. This assignment required View implementation, so we created a new controller - ControllerV3
  which extends 
---
# Work Distribution
- **Designing:** Equally contributed
- **Implementation:**
  - Mahip Parekh: 70%
  - Parthiv Modi: 30%
- **Testing:**
  - Mahip Parekh: 50%
  - Parthiv Modi: 50%

---

# Other Details
- Our primary focus was to design a flexible and scalable application. However, we missed our mark on implementation.

# Sometimes, recompiling main file fails to recompile other updated files. Use this before compiling
```
find . -type f -name "*.class" -delete 
```
- Deletes all class files.