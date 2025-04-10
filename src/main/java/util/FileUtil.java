package util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Utility class for file operations, providing methods to read content from files.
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
