import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.io.StringWriter;

import controller.CalendarController;
import controller.CommandFactory;
import controller.commands.CopyEventsCalendarHandler;
import controller.commands.ExportCalendarHandler;
import controller.commands.UserStatusHandler;
import controller.service.UserService;
import controller.service.UserServiceImpl;
import model.user.User;
import model.user.UserImpl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * This file contains tests for the calendar controller.
 */
public class TestForCalController {
  private final PrintStream originalOut = System.out;
  private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();

  @Before
  public void setUp() {
    System.setOut(new PrintStream(outContent));
  }

  @After
  public void restoreStreams() {
    System.setOut(originalOut);
  }

  //invalid command

  // use without creating

  // event without creating

  // create

  // use

  @Test
  public void testCalController() {
    User user = new UserImpl();
    UserService userService = new UserServiceImpl(user);
    Readable rd = new StringReader("");
    Appendable ap = new StringWriter();
    CalendarController calController = new CalendarController(userService,
            new StringReader("this is an invalid command\n"), ap);
    calController.abracadabra(new String[]{"--mode", "interactive"});
    assertEquals("This is Calendar. Start by entering your first command :)\n",
            ap.toString());
    assertEquals("unexpected command: this is an invalid command",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testCalControllerInvalid() {
    User user = new UserImpl();
    UserService userService = new UserServiceImpl(user);
    Readable rd = new StringReader("this is an invalid command\n");
    Appendable ap = new StringWriter();
    CalendarController calController = new CalendarController(userService, rd, null);
    assertEquals("Invalid command. Service, readable or appendable is null.",
            outContent.toString().trim().replace("\r\n", "\n"));
    outContent.reset();

    calController = new CalendarController(userService, null, ap);
    assertEquals("Invalid command. Service, readable or appendable is null.",
            outContent.toString().trim().replace("\r\n", "\n"));
    outContent.reset();

    calController = new CalendarController(null, rd, ap);
    assertEquals("Invalid command. Service, readable or appendable is null.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testCalController2() {
    User user = new UserImpl();
    UserService userService = new UserServiceImpl(user);
    Readable rd = new StringReader("");
    Appendable ap = new StringWriter();
    CalendarController calController = new CalendarController(userService, rd, ap);
    calController.abracadabra(new String[]{"--mode", "interactive"});
    String output = outContent.toString().trim().replace("\r\n", "\n");
    assertEquals("", output);
    outContent.reset();

    //    calController.processCommand("\n");
    calController = new CalendarController(userService, new StringReader("\n"), ap);
    calController.abracadabra(new String[]{"--mode", "interactive"});
    assertEquals("", output);
    outContent.reset();

    //    calController.processCommand(" \n");
    calController = new CalendarController(userService, new StringReader(" \n"), ap);
    calController.abracadabra(new String[]{"--mode", "interactive"});
    assertEquals("", output);
    outContent.reset();

    //    calController.processCommand("asd");
    calController = new CalendarController(userService, new StringReader("asd"), ap);
    calController.abracadabra(new String[]{"--mode", "interactive"});
    assertEquals("unexpected command: asd\n",
            outContent.toString().replace("\r\n", "\n"));
    //outContent.reset();
  }

  @Test
  public void testCalController3() {
    User user = new UserImpl();
    UserService userService = new UserServiceImpl(user);
    Readable rd = new StringReader("print events on 2024-02-01\n");
    Appendable ap = new StringWriter();
    CalendarController calController = new CalendarController(userService, rd, ap);
    calController.abracadabra(new String[]{"--mode", "interactive"});
    assertEquals("Create or Use a calendar before proceeding further.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testCalController4() {
    User user = new UserImpl();
    UserService userService = new UserServiceImpl(user);
    Readable rd = new StringReader("edit calendar --name name --property name name");
    Appendable ap = new StringWriter();
    CalendarController calController = new CalendarController(userService, rd, ap);
    calController.abracadabra(new String[]{"--mode", "interactive"});
    assertEquals("Create or Use a calendar before proceeding further.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testCalController5() {
    User user = new UserImpl();
    UserService userService = new UserServiceImpl(user);
    Readable rd = new StringReader("create calendar --name cal --timezone \"America/New_York\"");
    Appendable ap = new StringWriter();
    CalendarController calController = new CalendarController(userService, rd, ap);
    calController.abracadabra(new String[]{"--mode", "interactive"});
    assertEquals("Creating Calendar cal with timezone America/New_York\n"
                    + "Calendar created.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testCalController6() {
    User user = new UserImpl();
    UserService userService = new UserServiceImpl(user);
    Readable rd = new StringReader("create calendar --name cal --timezone \"America/New_York\"");
    Appendable ap = new StringWriter();
    CalendarController calController = new CalendarController(userService, rd, ap);
    calController.abracadabra(new String[]{"--mode", "interactive"});
    outContent.reset();

    calController = new CalendarController(userService,
            new StringReader("edit calendar --name cal --property name name"),
            ap);
    calController.abracadabra(new String[]{"--mode", "interactive"});
    assertEquals("Create or Use a calendar before proceeding further.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testCalController7() {
    User user = new UserImpl();
    UserService userService = new UserServiceImpl(user);
    Readable rd = new StringReader(
            "create calendar --name cal --timezone \"America/New_York\"\n"
                    + "use calendar --name cal");
    Appendable ap = new StringWriter();
    CalendarController calController = new CalendarController(userService, rd, ap);
    calController.abracadabra(new String[]{"--mode", "interactive"});


    assertEquals("Creating Calendar cal with timezone America/New_York\n"
                    + "Calendar created.\n"
                    + "Active calendar: cal",
            outContent.toString().trim().replace("\r\n", "\n"));
    outContent.reset();

    calController = new CalendarController(userService,
            new StringReader("create calendar --name cal1 --timezone \"America/New_York\"\n"
                    + "use calendar --name cal1\n"
                    + "create event e1 from 2024-01-01T11:00 to 2024-01-01T12:00"),
            ap);
    calController.abracadabra(new String[]{"--mode", "interactive"});
    assertEquals("Creating Calendar cal1 with timezone America/New_York\n"
                    + "Calendar created.\n"
                    + "Active calendar: cal1\n"
                    + "Event created: e1",
            outContent.toString().trim().replace("\r\n", "\n"));
    outContent.reset();

    calController = new CalendarController(userService,
            new StringReader("create calendar --name cal2 --timezone \"America/New_York\"\n"
                    + "use calendar --name cal2\n"
                    + "create event e2 from 2024-01-01T11:00 to 2024-01-01T12:00\n"
                    + "edit event --name e2 from 2024-01-01T11:00 to 2024-01-01T12:00 with e3"),
            ap);
    calController.abracadabra(new String[]{"--mode", "interactive"});
    assertEquals("Creating Calendar cal2 with timezone America/New_York\n"
                    + "Calendar created.\n"
                    + "Active calendar: cal2\n"
                    + "Event created: e2\n"
                    + "Editing from: 2024-01-01T11:00 to: 2024-01-01T12:00, new Value: e3\n"
                    + "Extracted new Value with from-to-with structure: e3\n"
                    + "Editing a single event.",
            outContent.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void theOneWithCommandFactory() {
    CommandFactory commandFactory = new CommandFactory();
    assertTrue(commandFactory.getHandler("export cal newfile.csv")
            instanceof ExportCalendarHandler);
  }

  @Test
  public void theOneWithCommandFactory2() {
    CommandFactory commandFactory = new CommandFactory();
    assertTrue(commandFactory.getHandler("show status on 2024-01-01T11:00")
            instanceof UserStatusHandler);
  }

  @Test
  public void theOneWithCommandFactory3() {
    CommandFactory commandFactory = new CommandFactory();
    assertTrue(commandFactory.getHandler("copy event e1 on 2024-01-01T11:00 "
            + "--target cal1 to 2024-01-01T12:00")
            instanceof CopyEventsCalendarHandler);
    assertTrue(commandFactory.getHandler("copy events on 2024-01-01 "
            + "--target cal1 to 2024-01-01T12:00 ")
            instanceof CopyEventsCalendarHandler);
    assertNull(commandFactory.getHandler(""));
  }


  @Test
  public void testCalController9() {
    User user = new UserImpl();
    UserService userService = new UserServiceImpl(user);
    Readable rd = new StringReader("");
    Appendable ap = new StringWriter();
    CalendarController calController = new CalendarController(userService, rd, ap);
    calController.abracadabra(new String[]{"mode", "interactive"});

    assertEquals("Usage: java CalendarApp --mode <mode> [filepath]\n"
                    + "Modes:\n"
                    + "  --mode interactive   : Run in interactive mode.\n"
                    + "  --mode headless <filepath> : Run in headless mode with commands from the "
                    + "specified file.\n"
                    + "Example:\n"
                    + "  java CalendarApp --mode interactive\n"
                    + "  java CalendarApp --mode headless commands.txt",
            ap.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testCalController10() {
    User user = new UserImpl();
    UserService userService = new UserServiceImpl(user);
    Readable rd = new StringReader("");
    Appendable ap = new StringWriter();
    CalendarController calController = new CalendarController(userService, rd, ap);
    calController.abracadabra(new String[]{""});
    assertEquals("Usage: java CalendarApp --mode <mode> [filepath]\n"
                    + "Modes:\n"
                    + "  --mode interactive   : Run in interactive mode.\n"
                    + "  --mode headless <filepath> : Run in headless mode with commands from the "
                    + "specified file.\n"
                    + "Example:\n"
                    + "  java CalendarApp --mode interactive\n"
                    + "  java CalendarApp --mode headless commands.txt",
            ap.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testCalController11() {
    User user = new UserImpl();
    UserService userService = new UserServiceImpl(user);
    Readable rd = new StringReader("");
    Appendable ap = new StringWriter();
    CalendarController calController = new CalendarController(userService, rd, ap);
    calController.abracadabra(new String[]{"--mode"});
    assertEquals("Usage: java CalendarApp --mode <mode> [filepath]\n"
                    + "Modes:\n"
                    + "  --mode interactive   : Run in interactive mode.\n"
                    + "  --mode headless <filepath> : Run in headless mode with commands from the "
                    + "specified file.\n"
                    + "Example:\n"
                    + "  java CalendarApp --mode interactive\n"
                    + "  java CalendarApp --mode headless commands.txt",
            ap.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testCalController12() {
    User user = new UserImpl();
    UserService userService = new UserServiceImpl(user);
    Readable rd = new StringReader("");
    Appendable ap = new StringWriter();
    CalendarController calController = new CalendarController(userService, rd, ap);
    calController.abracadabra(new String[]{"--mode", "headless", "thisisafile.csv"});
    assertEquals("",
            ap.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testCalController13() {
    User user = new UserImpl();
    UserService userService = new UserServiceImpl(user);
    Readable rd = new StringReader("asd");
    Appendable ap = new StringWriter();
    CalendarController calController = new CalendarController(userService, rd, ap);
    calController.abracadabra(new String[]{"--mode", "interactive"});

    assertEquals("This is Calendar. Start by entering your first command :)",
            ap.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testCalController14() {
    User user = new UserImpl();
    UserService userService = new UserServiceImpl(user);
    Readable rd = new StringReader("exit");
    Appendable ap = new StringWriter();
    CalendarController calController = new CalendarController(userService, rd, ap);
    calController.abracadabra(new String[]{"--mode", "interactive"});

    assertEquals("This is Calendar. Start by entering your first command :)\n"
            + "Hope you see you again. Goodbye!",
            ap.toString().trim().replace("\r\n", "\n"));
  }

  @Test
  public void testCalController15() {
    User user = new UserImpl();
    UserService userService = new UserServiceImpl(user);
    Readable rd = new StringReader("\n\n\nasd");
    Appendable ap = new StringWriter();
    CalendarController calController = new CalendarController(userService, rd, ap);
    calController.abracadabra(new String[]{"--mode", "interactive"});
    assertEquals("unexpected command: asd\n",
            outContent.toString().replace("\r\n", "\n"));
  }

  @Test
  public void testCalController16() {
    User user = new UserImpl();
    UserService userService = new UserServiceImpl(user);
    Readable rd = new StringReader("\n\n");
    Appendable ap = new StringWriter();
    CalendarController calController = new CalendarController(userService, rd, ap);
    calController.abracadabra(new String[]{"--mode", "headless", "testcommands.txt"});
    assertEquals("Error reading file: java.nio.file.NoSuchFileException: testcommands.txt\n",
            outContent.toString().replace("\r\n", "\n"));
  }

  @Test
  public void testCalController17() {
    User user = new UserImpl();
    UserService userService = new UserServiceImpl(user);
    Readable rd = new StringReader("");
    Appendable ap = new StringWriter();
    CalendarController calController = new CalendarController(userService, rd, ap);
    calController.abracadabra(new String[]{"--mode", "headless",
        "D:\\MSCS - work\\Sem1\\CalendarAppV2\\src\\main\\java\\validCommandsForV2.txt"});
    assertEquals("Creating Calendar cal with timezone Asia/Kolkata\n" +
                    "Calendar created.\n" +
                    "Creating Calendar cal2 with timezone Europe/Paris\n" +
                    "Calendar created.\n" +
                    "Active calendar: cal\n" +
                    "Event created: e1\n" +
                    "Event created: recur\n" +
                    "* e1 2024-01-01T10:00 2024-01-01T11:00 \n" +
                    "* recur 2024-01-01T19:00 2024-01-01T20:00 \n" +
                    "* recur 2024-01-02T19:00 2024-01-02T20:00 \n" +
                    "* recur 2024-01-04T19:00 2024-01-04T20:00 \n" +
                    "* recur 2024-01-08T19:00 2024-01-08T20:00 \n" +
                    "* recur 2024-01-09T19:00 2024-01-09T20:00 \n" +
                    "Event copied successfully.\n" +
                    "Active calendar: cal2\n" +
                    "* e1 2024-04-01T11:00 2024-04-01T12:00 \n" +
                    "Active calendar: cal\n" +
                    "Events copied successfully.\n" +
                    "Active calendar: cal2\n" +
                    "* e1 2024-04-03T06:30 2024-04-03T07:30 \n" +
                    "* recur 2024-04-03T15:30 2024-04-03T16:30 \n" +
                    "Events copied successfully.\n" +
                    "Active calendar: cal2\n" +
                    "* e1 2024-04-01T11:00 2024-04-01T12:00 \n" +
                    "* e1 2024-04-03T06:30 2024-04-03T07:30 \n" +
                    "* recur 2024-04-03T15:30 2024-04-03T16:30 \n" +
                    "calendar edited successfully\n" +
                    "calendar edited successfully\n" +
                    "Active calendar: calwithchangedname\n" +
                    "* e1 2024-01-01T06:30 2024-01-01T07:30 \n" +
                    "* recur 2024-01-01T15:30 2024-01-01T16:30 \n" +
                    "* recur 2024-01-02T15:30 2024-01-02T16:30 \n" +
                    "* recur 2024-01-04T15:30 2024-01-04T16:30 \n" +
                    "* recur 2024-01-08T15:30 2024-01-08T16:30 \n" +
                    "* recur 2024-01-09T15:30 2024-01-09T16:30 \n" +
                    "Exiting headless mode...\n",
            outContent.toString().replace("\r\n", "\n"));
  }

  @Test
  public void testCalController18() {
    User user = new UserImpl();
    UserService userService = new UserServiceImpl(user);
    Readable rd = new StringReader("\n\n");
    Appendable ap = new StringWriter();
    CalendarController calController = new CalendarController(userService, rd, ap);
    calController.abracadabra(new String[]{"--mode", "headless"});
    assertEquals("Error: File path is required for headless mode.\n" +
                    "Usage: java CalendarApp --mode <mode> [filepath]\n" +
                    "Modes:\n" +
                    "  --mode interactive   : Run in interactive mode.\n" +
                    "  --mode headless <filepath> : Run in headless mode with commands from the " +
                    "specified file.\n" +
                    "Example:\n" +
                    "  java CalendarApp --mode interactive\n" +
                    "  java CalendarApp --mode headless commands.txt\n",
            ap.toString().replace("\r\n", "\n"));
  }

  @Test
  public void testCalController19() {
    User user = new UserImpl();
    UserService userService = new UserServiceImpl(user);
    Readable rd = new StringReader("\n\n");
    Appendable ap = new StringWriter();
    CalendarController calController = new CalendarController(userService, rd, ap);
    calController.abracadabra(new String[]{"--mode", "invincible"});
    assertEquals("Error: Invalid mode specified.\n",
            outContent.toString().replace("\r\n", "\n"));
    assertEquals("Usage: java CalendarApp --mode <mode> [filepath]\n" +
                    "Modes:\n" +
                    "  --mode interactive   : Run in interactive mode.\n" +
                    "  --mode headless <filepath> : Run in headless mode with commands from the " +
                    "specified file.\n" +
                    "Example:\n" +
                    "  java CalendarApp --mode interactive\n" +
                    "  java CalendarApp --mode headless commands.txt\n",
            ap.toString().replace("\r\n", "\n"));
  }

  @Test
  public void testCalController20() {
    User user = new UserImpl();
    UserService userService = new UserServiceImpl(user);
    Readable rd = new StringReader("\n\n");
    Appendable ap = new StringWriter();
    CalendarController calController = new CalendarController(userService, rd, ap);
    calController.abracadabra(new String[]{"--mode", "headless",
        "D:\\MSCS - work\\Sem1\\CalendarAppV2\\src\\main\\java\\newerlistofcommands.txt"});
    assertEquals("Exiting headless mode...\n",
            outContent.toString().replace("\r\n", "\n"));
  }

}


