package util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * A utility class for reading file.
 */
public class FileUtil {
  /**
   * This method reads a file line-line and stores them in a list of strings.
   * @param filepath the provided file.
   * @return list of commands.
   * @throws IOException if invalid file
   */
  public static List<String> readCommands(String filepath) throws IOException {
    // reads commands from file
    return Files.readAllLines(Path.of(filepath));
  }
}
