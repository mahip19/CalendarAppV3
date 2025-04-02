import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.util.List;

import util.ExceptionHandler;
import util.FileUtil;

import static org.junit.Assert.assertEquals;

/**
 * This test file tests two utility classes - Exceptionhandler and FilesUtil.
 */
public class TestForUtils {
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

  @Test
  public void testExceptionHandler() {
    ExceptionHandler exceptionHandler = new ExceptionHandler();
    exceptionHandler.handleInvalidCommandException(new Exception());
    assertEquals("Invalid command. null", outContent.toString().trim());
  }

  @Test
  public void testFileUtil() throws IOException {
    FileUtil fileUtil = new FileUtil();
    List<String> output = fileUtil.readCommands(
            "D:\\MSCS - work\\Sem1\\CalendarAppV2\\src\\main\\java\\testcommands.txt");
    assertEquals(32, output.size());
  }
}
