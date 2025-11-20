package view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import calendar.view.HeadlessView;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class for HeadlessView.
 */
public class HeadlessViewTest {

  private HeadlessView view;
  private Path tempValidFile;
  private Path tempInvalidFile;
  private Path tempEmptyFile;

  private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
  private final ByteArrayOutputStream errContent = new ByteArrayOutputStream();
  private final PrintStream originalOut = System.out;
  private final PrintStream originalErr = System.err;

  /**
   * Executes before every test.
   */
  @Before
  public void setUp() throws IOException {
    tempValidFile = Files.createTempFile("valid_commands", ".txt");
    Files.writeString(tempValidFile, "create calendar --name Test --timezone America/New_York\n"
        + "create event \"Team Meeting\" from 2025-10-10T10:00 to 2025-10-10T11:00\n"
        + "create event \"Lunch\" on 2025-05-05\n"
        + "exit\n");

    tempInvalidFile = Files.createTempFile("invalid_commands", ".txt");
    Files.writeString(tempInvalidFile, "create calendar --name TestCal"
        +
        " --timezone America/New_York\n"
        + "use calendar --name TestCal\n"
        + "create event \"Valid Event\" from 2025-01-20T10:00 to 2025-01-20T11:00\n"
        + "invalid command without exit\n");

    tempEmptyFile = Files.createTempFile("empty_commands", ".txt");
    Files.writeString(tempEmptyFile, "");

    view = new HeadlessView(tempValidFile.toString());
    System.setOut(new PrintStream(outContent));
    System.setErr(new PrintStream(errContent));
  }

  /**
   * Resets standard output/error after tests.
   */
  @After
  public void tearDown() throws IOException {
    System.setOut(originalOut);
    System.setErr(originalErr);
    if (tempValidFile != null) {
      Files.deleteIfExists(tempValidFile);
    }
    if (tempInvalidFile != null) {
      Files.deleteIfExists(tempInvalidFile);
    }
    if (tempEmptyFile != null) {
      Files.deleteIfExists(tempEmptyFile);
    }
  }

  @Test
  public void testGetCommandReturnsCommandsInOrder() {
    String command1 = view.getCommand();
    String command2 = view.getCommand();
    String command3 = view.getCommand();
    assertNotNull(command1);
    assertNotNull(command2);
    assertNotNull(command3);
    assertEquals("create calendar --name Test --timezone America/New_York", command1);
    assertEquals("create event \"Team Meeting\" from 2025-10-10T10:00 to 2025-10-10T11:00",
        command2);
    assertEquals("create event \"Lunch\" on 2025-05-05", command3);
  }

  @Test
  public void testGetCommandPrintsCommand() {
    String command = view.getCommand();
    assertTrue(outContent.toString().contains("> " + command));
  }

  @Test
  public void testDisplayMessagePrintsToOut() {
    String message = "Hello World";
    view.displayMessage(message);
    assertTrue(outContent.toString().contains(message));
  }

  @Test
  public void testDisplayErrorPrintsToErr() {
    String error = "Some error";
    view.displayError(error);
    assertTrue(errContent.toString().contains("ERROR: " + error));
  }

  @Test
  public void testGetCommandReturnsNullAfterAllCommands() {
    String cmd;
    while ((cmd = view.getCommand()) != null) {
      // consume all commands
    }
    assertNull(view.getCommand());
  }

  @Test(expected = IllegalArgumentException.class)
  public void testConstructorThrowsForFileWithoutExit() throws IOException {
    new HeadlessView(tempInvalidFile.toString());
  }

  @Test(expected = IllegalArgumentException.class)
  public void testConstructorThrowsForEmptyFile() throws IOException {
    new HeadlessView(tempEmptyFile.toString());
  }

  @Test
  public void testCommandsAreTrimmedAndIgnoreEmptyLines() throws IOException {
    String cmd;
    while ((cmd = view.getCommand()) != null) {
      assertFalse(cmd.trim().isEmpty());
    }
  }

  @Test
  public void testMultipleDisplayMessages() {
    view.displayMessage("Message 1");
    view.displayMessage("Message 2");
    view.displayMessage("Message 3");
    String output = outContent.toString();
    assertTrue(output.contains("Message 1"));
    assertTrue(output.contains("Message 2"));
    assertTrue(output.contains("Message 3"));
  }

  @Test
  public void testMultipleDisplayErrors() {
    view.displayError("Error 1");
    view.displayError("Error 2");
    String errors = errContent.toString();
    assertTrue(errors.contains("ERROR: Error 1"));
    assertTrue(errors.contains("ERROR: Error 2"));
  }

  @Test
  public void testExitCommandIsLast() {
    String cmd;
    String lastCmd = null;
    while ((cmd = view.getCommand()) != null) {
      lastCmd = cmd;
    }
    assertEquals("exit", lastCmd);
  }
}
