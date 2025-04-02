import java.io.InputStreamReader;

import controller.CalendarController;
import controller.CalendarControllerV3;
import controller.IController;
import controller.service.CalendarService;
import controller.service.CalendarServiceImpl;
import controller.service.UserService;
import controller.service.UserServiceImpl;
import model.calendar.AdapterCalendar;
import model.user.User;
import model.user.UserImpl;
import view.CalendarView;
import view.IView;

/**
 * This is the main class of our application. This is where the program starts.
 * Model and its relevant service is first initiated and then the controller takes the charge
 * of program execution by calling its public method and then the MAGIC HAPPENS...ABRACADABRA...!
 */
public class CalendarApp {

  /**
   * The main method of program class which will begin the program.
   * @param args the arguments.
   */
  public static void main(String[] args) {


    // Initialize the CalendarService, CalendarController, and CalendarView
    User user = new UserImpl();
    AdapterCalendar adapterCalendar = new AdapterCalendar();
    CalendarService calendarService = new CalendarServiceImpl(adapterCalendar);
    UserService userService = new UserServiceImpl(user);

    Readable rd = new InputStreamReader(System.in);
    Appendable ap = System.out;
    CalendarController calendarController = new CalendarController(userService, rd, ap);
    IView view = new CalendarView();

    IController controller = new CalendarControllerV3(userService, rd, ap, view);
    controller.abracadabra(args);
  }



}
