package view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import calendar.view.InteractiveView;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import org.junit.Test;


/**
 * Test calss for interactive view.
 */
public class InteractiveViewTest {

  @Test
  public void testGetCommandWithInput() {

    ByteArrayInputStream in = new ByteArrayInputStream("hello\n".getBytes());
    System.setIn(in);

    ByteArrayOutputStream out = new ByteArrayOutputStream();
    System.setOut(new PrintStream(out));

    InteractiveView view = new InteractiveView();
    String cmd = view.getCommand();

    assertEquals("hello", cmd);
    assertTrue(out.toString().contains("> "));
  }

  @Test
  public void testGetCommandReturnsNullWhenNoInput() {
    ByteArrayInputStream in = new ByteArrayInputStream(new byte[0]);
    System.setIn(in);

    InteractiveView view = new InteractiveView();
    String cmd = view.getCommand();

    assertNull(cmd);
  }

  @Test
  public void testDisplayMessage() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    System.setOut(new PrintStream(out));

    InteractiveView view = new InteractiveView();
    view.displayMessage("Hello World");

    assertTrue(out.toString().contains("Hello World"));
  }

  @Test
  public void testDisplayError() {
    ByteArrayOutputStream err = new ByteArrayOutputStream();
    System.setErr(new PrintStream(err));

    InteractiveView view = new InteractiveView();
    view.displayError("Failure");

    assertTrue(err.toString().contains("ERROR: Failure"));
  }


}
