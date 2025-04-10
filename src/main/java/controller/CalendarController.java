package controller;

import controller.service.UserService;

/**
 * The controller uses services to perform tasks provided by view. Here, the calendar uses
 * readable and appendable objects so that the controller is not strongly coupled to a specific
 * type of IO.
 */
public class CalendarController extends AbstractCalendarController {

  /**
   * Initializes the service part of application.
   * @param userService the service.
   */
  public CalendarController(UserService userService, Readable readable, Appendable appendable) {
    super(userService, readable, appendable);
  }

  // All methods now inherited from AbstractCalendarController
}