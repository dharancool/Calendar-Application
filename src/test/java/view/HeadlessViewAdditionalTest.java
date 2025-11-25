package view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import calendar.view.HeadlessView;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Additional test class for HeadlessView.
 * Tests edge cases and error handling.
 * Note: HeadlessView requires files to end with 'exit' command and skips empty lines.
 */
public class HeadlessViewAdditionalTest {
  private Path tempFile;
  private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
  private final ByteArrayOutputStream errContent = new ByteArrayOutputStream();
  private final PrintStream originalOut = System.out;
  private final PrintStream originalErr = System.err;

  /**
   * the setup for the tests.
   */
  @Before
  public void setUp() throws IOException {
    System.setOut(new PrintStream(outContent));
    System.setErr(new PrintStream(errContent));
  }

  /**
   * the cleanup for the tests.
   */
  @After
  public void tearDown() {
    System.setOut(originalOut);
    System.setErr(originalErr);
    if (tempFile != null) {
      try {
        Files.deleteIfExists(tempFile);
      } catch (IOException ignored) {
        //error catcher
      }
    }
  }

  @Test
  public void testGetCommandReturnsLinesInOrder() throws IOException {
    tempFile = Files.createTempFile("test_order", ".txt");
    Files.writeString(tempFile, "command1\ncommand2\ncommand3\nexit\n");

    HeadlessView view = new HeadlessView(tempFile.toString());

    assertEquals("command1", view.getCommand());
    assertEquals("command2", view.getCommand());
    assertEquals("command3", view.getCommand());
    assertEquals("exit", view.getCommand());
  }

  @Test
  public void testGetCommandReturnsNullAtEnd() throws IOException {
    tempFile = Files.createTempFile("test_end", ".txt");
    Files.writeString(tempFile, "only one\nexit\n");

    HeadlessView view = new HeadlessView(tempFile.toString());

    assertEquals("only one", view.getCommand());
    assertEquals("exit", view.getCommand());
    assertNull(view.getCommand());
    assertNull(view.getCommand()); // Multiple calls should return null
  }

  @Test(expected = IllegalArgumentException.class)
  public void testGetCommandWithEmptyFile() throws IOException {
    tempFile = Files.createTempFile("test_empty", ".txt");
    Files.writeString(tempFile, "");

    // Should throw IllegalArgumentException because file is empty
    new HeadlessView(tempFile.toString());
  }

  @Test(expected = IllegalArgumentException.class)
  public void testGetCommandWithOnlyWhitespace() throws IOException {
    tempFile = Files.createTempFile("test_whitespace", ".txt");
    Files.writeString(tempFile, "   \n\t\n  \n");

    // Should throw IllegalArgumentException because no valid commands (empty lines are skipped)
    new HeadlessView(tempFile.toString());
  }

  @Test
  public void testGetCommandWithMixedContent() throws IOException {
    tempFile = Files.createTempFile("test_mixed", ".txt");
    Files.writeString(tempFile, "create calendar --name Test --timezone UTC\n"
        + "  \n"
        + "use calendar --name Test\n"
        + "exit\n");

    HeadlessView view = new HeadlessView(tempFile.toString());

    // Empty lines are skipped
    assertEquals("create calendar --name Test --timezone UTC", view.getCommand());
    assertEquals("use calendar --name Test", view.getCommand());
    assertEquals("exit", view.getCommand());
    assertNull(view.getCommand());
  }

  @Test
  public void testDisplayMessage() throws IOException {
    tempFile = Files.createTempFile("test_msg", ".txt");
    Files.writeString(tempFile, "exit\n");

    HeadlessView view = new HeadlessView(tempFile.toString());
    view.displayMessage("Hello World");

    assertTrue(outContent.toString().contains("Hello World"));
  }

  @Test
  public void testDisplayMessageMultipleTimes() throws IOException {
    tempFile = Files.createTempFile("test_multi_msg", ".txt");
    Files.writeString(tempFile, "exit\n");

    HeadlessView view = new HeadlessView(tempFile.toString());
    view.displayMessage("First message");
    view.displayMessage("Second message");
    view.displayMessage("Third message");

    String output = outContent.toString();
    assertTrue(output.contains("First message"));
    assertTrue(output.contains("Second message"));
    assertTrue(output.contains("Third message"));
  }

  @Test
  public void testDisplayError() throws IOException {
    tempFile = Files.createTempFile("test_err", ".txt");
    Files.writeString(tempFile, "exit\n");

    HeadlessView view = new HeadlessView(tempFile.toString());
    view.displayError("An error occurred");

    assertTrue(errContent.toString().contains("ERROR: An error occurred"));
  }

  @Test
  public void testDisplayErrorMultipleTimes() throws IOException {
    tempFile = Files.createTempFile("test_multi_err", ".txt");
    Files.writeString(tempFile, "exit\n");

    HeadlessView view = new HeadlessView(tempFile.toString());
    view.displayError("Error 1");
    view.displayError("Error 2");

    String errors = errContent.toString();
    assertTrue(errors.contains("ERROR: Error 1"));
    assertTrue(errors.contains("ERROR: Error 2"));
  }

  @Test
  public void testDisplayMessageWithSpecialCharacters() throws IOException {
    tempFile = Files.createTempFile("test_special", ".txt");
    Files.writeString(tempFile, "exit\n");

    HeadlessView view = new HeadlessView(tempFile.toString());
    view.displayMessage("Special: àéïõü @#$%^&*()");

    assertTrue(outContent.toString().contains("Special:"));
  }

  @Test
  public void testDisplayMessageWithNewlines() throws IOException {
    tempFile = Files.createTempFile("test_newline", ".txt");
    Files.writeString(tempFile, "exit\n");

    HeadlessView view = new HeadlessView(tempFile.toString());
    view.displayMessage("Line 1\nLine 2\nLine 3");

    String output = outContent.toString();
    assertTrue(output.contains("Line 1"));
    assertTrue(output.contains("Line 2"));
    assertTrue(output.contains("Line 3"));
  }

  @Test(expected = IOException.class)
  public void testConstructorWithNonexistentFile() throws IOException {
    new HeadlessView("/nonexistent/path/to/file_that_does_not_exist.txt");
  }

  @Test
  public void testGetCommandWithLongLines() throws IOException {
    tempFile = Files.createTempFile("test_long", ".txt");
    StringBuilder longLine = new StringBuilder();
    for (int i = 0; i < 1000; i++) {
      longLine.append("word ");
    }
    Files.writeString(tempFile, longLine.toString() + "\nexit\n");

    HeadlessView view = new HeadlessView(tempFile.toString());
    String command = view.getCommand();

    assertNotNull(command);
    assertTrue(command.length() > 4000);
  }

  @Test
  public void testGetCommandPreservesQuotes() throws IOException {
    tempFile = Files.createTempFile("test_quotes", ".txt");
    Files.writeString(tempFile,
        "create event \"My Event\" from 2025-05-05T10:00 "
            + "to 2025-05-05T11:00\nexit\n");

    HeadlessView view = new HeadlessView(tempFile.toString());
    String command = view.getCommand();

    assertTrue(command.contains("\"My Event\""));
  }

  @Test
  public void testIntegrationWithCalendarCommands() throws IOException {
    tempFile = Files.createTempFile("test_integration", ".txt");
    Files.writeString(tempFile,
        "create calendar --name Integration --timezone America/New_York\n"
            + "use calendar --name Integration\n"
            + "create event Test from 2025-05-05T10:00 to 2025-05-05T11:00\n"
            + "print events on 2025-05-05\n"
            + "exit\n");

    HeadlessView view = new HeadlessView(tempFile.toString());

    assertEquals("create calendar --name Integration --timezone America/New_York",
        view.getCommand());
    assertEquals("use calendar --name Integration", view.getCommand());
    assertEquals("create event Test from 2025"
        + "-05-05T10:00 to 2025-05-05T11:00", view.getCommand());
    assertEquals("print events on 2025-05-05", view.getCommand());
    assertEquals("exit", view.getCommand());
    assertNull(view.getCommand());
  }

  @Test(expected = IllegalArgumentException.class)
  public void testConstructorWithoutExitCommand() throws IOException {
    tempFile = Files.createTempFile("test_no_exit", ".txt");
    Files.writeString(tempFile, "command1\ncommand2\n");

    // Should throw because file doesn't end with 'exit'
    new HeadlessView(tempFile.toString());
  }

  @Test
  public void testCommandsAreTrimmed() throws IOException {
    tempFile = Files.createTempFile("test_trim", ".txt");
    Files.writeString(tempFile, "  command with spaces  \nexit\n");

    HeadlessView view = new HeadlessView(tempFile.toString());
    String command = view.getCommand();

    assertEquals("command with spaces", command);
  }

  @Test
  public void testGetCommandPrintsPrompt() throws IOException {
    tempFile = Files.createTempFile("test_prompt", ".txt");
    Files.writeString(tempFile, "test command\nexit\n");

    HeadlessView view = new HeadlessView(tempFile.toString());
    view.getCommand();

    assertTrue(outContent.toString().contains("> "));
  }
}