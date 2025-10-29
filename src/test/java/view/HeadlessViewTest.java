package view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import calendar.view.HeadlessView;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class for HeadlessView.
 */
public class HeadlessViewTest {

  private static final String VALID_FILE =
      "/Users/dharan/f25-hw4-calendar-1-group-Team_Robust/res/commands.txt";
  private static final String FILE_WITHOUT_EXIT =
      "/Users/dharan/f25-hw4-calendar-1-group-Team_Robust/res/invalid.txt";
  private static final String EMPTY_FILE =
      "/Users/dharan/f25-hw4-calendar-1-group-Team_Robust/res/empty.txt";

  private HeadlessView view;

  private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
  private final ByteArrayOutputStream errContent = new ByteArrayOutputStream();
  private final PrintStream originalOut = System.out;
  private final PrintStream originalErr = System.err;

  /**
   * Executes before every test.
   */
  @Before
  public void setUp() throws IOException {
    view = new HeadlessView(VALID_FILE);
    System.setOut(new PrintStream(outContent));
    System.setErr(new PrintStream(errContent));
  }

  /**
   * Resets standard output/error after tests.
   */
  @After
  public void tearDown() {
    System.setOut(originalOut);
    System.setErr(originalErr);
  }

  @Test
  public void testGetCommandReturnsCommandsInOrder() {
    String command1 = view.getCommand();
    String command2 = view.getCommand();
    assertNotNull(command1);
    assertNotNull(command2);
    assertEquals("create event \"Team Meeting\" from 2025-10-10T10:00 to 2025-05-05T11:00",
        command1);
    assertEquals("create event \"Lunch\" on 2025-05-05", command2);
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

    }
    assertNull(view.getCommand());
  }

  @Test(expected = IllegalArgumentException.class)
  public void testConstructorThrowsForFileWithoutExit() throws IOException {
    new HeadlessView(FILE_WITHOUT_EXIT);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testConstructorThrowsForEmptyFile() throws IOException {
    new HeadlessView(EMPTY_FILE);
  }

  @Test
  public void testCommandsAreTrimmedAndIgnoreEmptyLines() throws IOException {
    HeadlessView localView = new HeadlessView(VALID_FILE);
    String cmd;
    while ((cmd = localView.getCommand()) != null) {
      assertFalse(cmd.trim().isEmpty());
    }
  }
}
