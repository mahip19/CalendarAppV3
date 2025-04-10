
### Basic Walkthrough of the GUI
Run this command to open the GUI
```angular2html
java -jar CalendarAppV3.jar
```
- This will open the Calendar Application.
- The application opens up with a default calendar.

![image](/images/main%20app.png)


#### Adding and changing a calendar
- To add a **new calendar**, click on **"Add Calendar"**.
- Enter the name and select timezone from the dropdown to create a calendar.
- Once a calendar is created, it becomes the active calendar.
- The present **active calendar** can be seen already **selected in the dropdown**.
- To **change a calendar**, select a calendar from the dropdown.

![image](/images/AddCal.png)
![image](/images/AddCalSuccess.png)


#### Editing a calendar
- User can edit the active/selected calendar using **"Edit Calendar"** button.
- User can give a **new name and/or timezone** to the calendar. To save, click **"Save"**.
- If the calendar can be edited, user will be shown a success-popup.

![image](/images/EditCal.png)
![image](/images/EditCalSuccess.png)


#### Visual Representation of the calendar
- The panel shows the **present month**, with the **highlighted present day**.
- **Month** can be changed using the **arrow-keys** located around the present month.
- To **view events** happening on a specific day, user need to **click on a day** to view events.
- User will be shown a list of names of events happening on clicked day.

![image](/images/EventsDisplay.png)

#### Events
- To view **more info** about the events, user can **double-click an event** to view its details.

![image](/images/EventDetails.png)

#### Add Event/s
- To add an event, user need to **click a day** when the event is supposed to happen. Then, click
  **"Add Event"** button.
- User will be prompted with a dialog box where event details can be filled.
- Event name, start and end date time are mandatory fields.
- Once required details are filled, click **"Ok"** to add event/s.

![image](/images/AddSingleEvent.png)

#### Editing Events
- To edit an event, user need to **double-click an event** and then click the **"Edit"** button present in
  the event details dialog box.
- When a user chooses to edit an event, it opens up a dialog box with **current
  event details**.
- To edit the properties, simply change them as required and click **"Save"**.

![image](/images/EditEvent.png)
![image](/images/EditEventSuccess.png)
![image](/images/ShowEditedEvent.png)

#### Export a calendar
- To export a calendar, click on **"Export"** button located in header panel.
- Enter the **name of csv file** to be exported in the prompted dialog box to export.

![image](/images/ExportCal.png)
![image](/images/ExportedCalPath.png)

#### Import a calendar
- User can import calendar events from a **CSV file** given that the CSV file needs
  to be structured and formatted **as supported by Google Calendar**.
- To import events, click on **"Import"** button located in upper panel.
- Choose the csv file to be imported and Voilà! events will be imported.

![image](/images/ImportCal.png)
![image](/images/ImportCalSuccess.png)
![image](/images/ImportedEvents.png)

##### Note:
- By default, calendar opens up in a windowed screen and to some devices, all the buttons
may not be visible
- To avoid that, just maximize the application.
- This behavior is dependant on the device screen resolution.
