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
  - To facilitate extension to our old Calendar, we made a new interface - AdvanceCalendar.
  - Newer calendar needed two properties - name and timezone. So, we used a wrapper class
    i.e Adapter calendar, inspired from Adapter Design pattern.
  - So, our Adapter calendar now implements AdvanceCalender while extending the old Calendar
    interface.
  - Apart from that, based on the newer interpretation of *edit* command, we modified a condition
    in our old Calendar model implementation (event startdatetime can be on or after given
    startdatetime).
  - *Corrections made:*
  1. Even though we had created a Factory, model was using Builder most of the places. We changed
     that and now Factory is used.

- Controller:
  - Updated *Command Factory* by adding three new *Command Handlers*
    for newer commands.
  - Created a new service - UserService which will connect controller to *User* class in model
  - In CalendarService, when controller sends a request to add a new event to calendar,
    *autoDecline* is set *TRUE* by default.
  - Controller now takes a UserService to instantiate i.e A user is needed to initiate the
    controller.
  - Appended logic in controller which restricts user from creating an event unless and until a
    calendar is created and used.
  -  *Corrections made:*
  1. We realised that our last design was using **VIEW** which served no special purpose, it also
  carried out tasks which were supposed to be performed by **controller**. So, we took **view** out 
  of the picture and made the program start from **controller**. 
  2. Also, we made the **controller** to use *readable and appendable* for input and output 
  respectively. So that our input and output sources are not hard-coded.
  3. Previously, the export of calendar events to a file was carried out by model, which made the
     mode to perform I/O operations. We changed that and now controller does that and not the model.
  4. *print event/s* command did not printed in expect format. But now it does.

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