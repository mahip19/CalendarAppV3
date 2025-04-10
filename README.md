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

---

# Not Working Features
- Editing conflicting properties of recurring events (except editing single instance) such as 
start date/time, end date/time, repeat days, repeat until, and repeat count.
---

# Expected flow of application
- The newer calendar application does not need a user to first **create a calendar**.
- User is provided with a default calendar to work on.
---

# List of Design changes

- Model
  - *Corrections made:*
  1. *model performs file i/o* 
     - this made us loose points in assignment 4. 
     - We corrected it by keeping the method name and parameters as it is but made the controller 
     to i/o. Though the method did not perform any type of I/o, we lost points in assignment 5. 
     - Hence, we removed *exportToCSV(String filename)* method from model and replaced it with 
     *getEvents()*.
     - Now, model has nothing to do with file i/o and we hope not to lose points this time :)

- Controller:
  1. This assignment required View implementation, so we created a new controller - ControllerV3
  which extends old controller.
  2. While planning our implementation, we realized that there would be considerable amount of 
  logic duplication and lines of code.
  3. So, we abstracted similar functionality and made an AbstractCalendarController.
  4. Now, the old controller extends the AbstractCalendarController.
  5. The newer version of controller - ControllerV3 now extends the AbstractCalendarController along
  with implementing *listeners* from *view*.
  6. The GUI is executed by overriding a protected method of Abstract class in ControllerV3.
  7. This way, previous modes of execution are preserved and the original implementation did not
  have had to be modified but just shifted to a higher order abstract class.

- View:
  1. IView interface is implemented by CalendarView class.
  2. View class uses various dialog classes to show dialog box for different 
  actions.
  3. Every action performed in View class is calling an appropriate listener from *controller*.
  4. Flow of execution:
     - User does some action and *view calls a relevant dialog* to show.
     - User *puts data* in the dialog and *submits* it.
     - View *collects data from the dialog* and *calls a relevant listener* from controller while
     passing the collected data to it.
     - Listener in the controller uses services to interact with model.
     - As soon as the listeners receives info from model, controller prompts view 
     to show status in form of a message/error and then updates the view.
     - To sum up:
       - View makes a request to controller.
       - Controller communicate with model on the request.
       - Model sends back a response to controller.
       - Controller reports the status back to view.

---
# Work Distribution
- **Designing:** 
  - Mahip Parekh: 50%
  - Parthiv Modi: 50%
- **Implementation:**
  - Mahip Parekh: 70%
  - Parthiv Modi: 30%
- **Testing:**
  - Mahip Parekh: 50%
  - Parthiv Modi: 50%

---

# Sometimes, recompiling main file fails to recompile other updated files. Use this before compiling
```
find . -type f -name "*.class" -delete 
```
- Deletes all class files.