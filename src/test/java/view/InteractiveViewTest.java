package view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import calendar.view.InteractiveView;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class for InteractiveView.
 * Tests the interactive command-line interface.
 */
public class InteractiveViewTest {
  private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
  private final ByteArrayOutputStream errContent = new ByteArrayOutputStream();
  private final PrintStream originalOut = System.out;
  private final PrintStream originalErr = System.err;
  private final InputStream originalIn = System.in;

  /**
   * the setup for the tests.
   */
  @Before
  public void setUp() {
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
    System.setIn(originalIn);
  }

  @Test
  public void testDisplayMessage() {
    InteractiveView view = new InteractiveView();
    view.displayMessage("Test message");

    assertTrue(outContent.toString().contains("Test message"));
  }

  @Test
  public void testDisplayMessageMultipleTimes() {
    InteractiveView view = new InteractiveView();
    view.displayMessage("Message 1");
    view.displayMessage("Message 2");
    view.displayMessage("Message 3");

    String output = outContent.toString();
    assertTrue(output.contains("Message 1"));
    assertTrue(output.contains("Message 2"));
    assertTrue(output.contains("Message 3"));
  }

  @Test
  public void testDisplayError() {
    InteractiveView view = new InteractiveView();
    view.displayError("Error occurred");

    assertTrue(errContent.toString().contains("ERROR: Error occurred"));
  }

  @Test
  public void testDisplayErrorMultipleTimes() {
    InteractiveView view = new InteractiveView();
    view.displayError("Error 1");
    view.displayError("Error 2");

    String errors = errContent.toString();
    assertTrue(errors.contains("ERROR: Error 1"));
    assertTrue(errors.contains("ERROR: Error 2"));
  }

  @Test
  public void testGetCommandFromInputStream() {
    String simulatedInput = "create event Test from 2025-05-05T10:00 to 2025-05-05T11:00\n";
    System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));

    InteractiveView view = new InteractiveView();
    String command = view.getCommand();

    assertNotNull(command);
    assertEquals("create event Test from 2025-05-05T10:00 to 2025-05-05T11:00", command);
  }

  @Test
  public void testGetCommandMultipleLines() {
    String simulatedInput = "command1\ncommand2\ncommand3\n";
    System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));

    InteractiveView view = new InteractiveView();

    String cmd1 = view.getCommand();
    String cmd2 = view.getCommand();
    String cmd3 = view.getCommand();

    assertEquals("command1", cmd1);
    assertEquals("command2", cmd2);
    assertEquals("command3", cmd3);
  }

  @Test
  public void testGetCommandReturnsNullOnEmptyInput() {
    System.setIn(new ByteArrayInputStream(new byte[0]));

    InteractiveView view = new InteractiveView();
    String command = view.getCommand();

    assertNull(command);
  }

  @Test
  public void testDisplayMessageWithSpecialCharacters() {
    InteractiveView view = new InteractiveView();
    view.displayMessage("Event: Q1 Review (All Teams) - 10:00 AM");

    assertTrue(outContent.toString().contains("Event: Q1 Review (All Teams)"));
  }

  @Test
  public void testDisplayErrorWithSpecialCharacters() {
    InteractiveView view = new InteractiveView();
    view.displayError("Error: Invalid timezone 'Fake/Zone'");

    assertTrue(errContent.toString().contains("Invalid timezone"));
  }

  @Test
  public void testGetCommandWithExitCommand() {
    String simulatedInput = "exit\n";
    System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));

    InteractiveView view = new InteractiveView();
    String command = view.getCommand();

    assertNotNull(command);
    assertEquals("exit", command);
  }

  @Test
  public void testGetCommandWithComplexCommand() {
    String simulatedInput =
        "create event \"Weekly Meeting\" from 2025-05-05T10:00 "
            + "to 2025-05-05T11:00 repeats MW for 4 times\n";
    System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));

    InteractiveView view = new InteractiveView();
    String command = view.getCommand();

    assertNotNull(command);
    assertTrue(command.contains("Weekly Meeting"));
    assertTrue(command.contains("repeats"));
  }

  @Test
  public void testDisplayMessageEmptyString() {
    InteractiveView view = new InteractiveView();
    view.displayMessage("");

    // Should handle empty message gracefully - just adds a newline
    assertNotNull(outContent.toString());
  }

  @Test
  public void testDisplayErrorEmptyString() {
    InteractiveView view = new InteractiveView();
    view.displayError("");

    // Should handle empty error gracefully
    assertTrue(errContent.toString().contains("ERROR:"));
  }

  @Test
  public void testViewConstructorInitialization() {
    InteractiveView view = new InteractiveView();

    // View should be instantiated without throwing
    assertNotNull(view);
  }

  @Test
  public void testPromptDisplayedOnGetCommand() {
    String simulatedInput = "test\n";
    System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));

    InteractiveView view = new InteractiveView();
    view.getCommand();

    // The view displays "> " prompt
    assertTrue(outContent.toString().contains("> "));
  }
}