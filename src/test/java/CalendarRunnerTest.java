//import static org.junit.Assert.assertEquals;
//import static org.junit.Assert.assertTrue;
//
//import CalendarRunner;
//import java.io.ByteArrayOutputStream;
//import java.io.File;
//import java.io.FileWriter;
//import java.io.IOException;
//import java.io.PrintStream;
//import org.junit.After;
//import org.junit.Before;
//import org.junit.Test;
//
///**
// * Test class for CalendarRunner.
// * Tests the run() method directly instead of main() to avoid System.exit() issues.
// */
//public class CalendarRunnerTest {
//  private ByteArrayOutputStream outContent;
//  private ByteArrayOutputStream errContent;
//  private PrintStream originalOut;
//  private PrintStream originalErr;
//
//  /**
//   * Set up streams before each test.
//   */
//  @Before
//  public void setUpStreams() {
//    outContent = new ByteArrayOutputStream();
//    errContent = new ByteArrayOutputStream();
//    originalOut = System.out;
//    originalErr = System.err;
//    System.setOut(new PrintStream(outContent));
//    System.setErr(new PrintStream(errContent));
//  }
//
//  /**
//   * Restore streams after each test.
//   */
//  @After
//  public void restoreStreams() {
//    System.setOut(originalOut);
//    System.setErr(originalErr);
//  }
//
//  @Test
//  public void testExceptionPrintStackTraceIsCalled() throws IOException {
//    File tempFile = File.createTempFile("test_exception", ".txt");
//    tempFile.delete();
//    tempFile.createNewFile();
//    tempFile.deleteOnExit();
//    FileWriter writer = new FileWriter(tempFile);
//    writer.write("no exit command\n");
//    writer.close();
//    String filePath = tempFile.getAbsolutePath();
//    String[] args = new String[] {"--mode", "headless", filePath};
//    int exitCode = CalendarRunner.run(args);
//    assertEquals("Should return exit code 1 on exception", 1, exitCode);
//    String errorOutput = errContent.toString();
//    assertTrue("printStackTrace should be called - stack trace should appear in stderr",
//        errorOutput.contains("Error starting application")
//            || errorOutput.contains("at ")
//            || errorOutput.contains("Exception"));
//  }
//
//  @Test
//  public void testExceptionStackTraceContainsDetails() {
//    String invalidPath = "/\0invalid\0path\0/file.txt";
//    String[] args = new String[] {"--mode", "headless", invalidPath};
//    int exitCode = CalendarRunner.run(args);
//    assertEquals("Should return exit code 1", 1, exitCode);
//    String errorOutput = errContent.toString();
//    assertTrue("Error message should be printed",
//        errorOutput.contains("Error starting application")
//            || errorOutput.contains("Command file does not exist"));
//    assertTrue("Stack trace should be printed to stderr",
//        errorOutput.length() > 50);
//  }
//
//  @Test
//  public void testRunWithNoArguments() {
//    String[] args = new String[0];
//    int exitCode = CalendarRunner.run(args);
//    assertEquals("Should return exit code 1", 1, exitCode);
//    String errorOutput = errContent.toString();
//    assertTrue("Should show usage message",
//        errorOutput.contains("Usage: java -jar calendar.jar"));
//    assertTrue("Should mention interactive mode",
//        errorOutput.contains("Interactive mode"));
//    assertTrue("Should mention headless mode",
//        errorOutput.contains("Headless mode"));
//  }
//
//  @Test
//  public void testRunWithOnlyOneArgument() {
//    String[] args = new String[] {"--mode"};
//    int exitCode = CalendarRunner.run(args);
//    assertEquals("Should return exit code 1", 1, exitCode);
//    String errorOutput = errContent.toString();
//    assertTrue("Should show usage message",
//        errorOutput.contains("Usage: java -jar calendar.jar"));
//  }
//
//  @Test
//  public void testRunWithInvalidFirstArgument() {
//    String[] args = new String[] {"--invalid", "interactive"};
//    int exitCode = CalendarRunner.run(args);
//    assertEquals("Should return exit code 1", 1, exitCode);
//    String errorOutput = errContent.toString();
//    assertTrue("Should show error about first argument",
//        errorOutput.contains("First argument must be '--mode'"));
//  }
//
//  @Test
//  public void testRunWithInvalidMode() {
//    String[] args = new String[] {"--mode", "invalid"};
//    int exitCode = CalendarRunner.run(args);
//    assertEquals("Should return exit code 1", 1, exitCode);
//    String errorOutput = errContent.toString();
//    assertTrue("Should show invalid mode error",
//        errorOutput.contains("Invalid mode: invalid"));
//    assertTrue("Should mention valid modes",
//        errorOutput.contains("Mode must be 'interactive' or 'headless'"));
//  }
//
//  @Test
//  public void testRunWithHeadlessModeButNoFile() {
//    String[] args = new String[] {"--mode", "headless"};
//    int exitCode = CalendarRunner.run(args);
//    assertEquals("Should return exit code 1", 1, exitCode);
//    String errorOutput = errContent.toString();
//    assertTrue("Should show error about missing command file",
//        errorOutput.contains("Headless mode requires a command file"));
//  }
//
//  @Test
//  public void testRunWithHeadlessModeAndNonexistentFile() {
//    String[] args = new String[] {"--mode", "headless", "nonexistent_file.txt"};
//    int exitCode = CalendarRunner.run(args);
//    assertEquals("Should return exit code 1", 1, exitCode);
//    String errorOutput = errContent.toString();
//    assertTrue("Should show error about file not existing",
//        errorOutput.contains("Command file does not exist")
//            || errorOutput.contains("Error starting application"));
//  }
//
//  @Test
//  public void testRunWithHeadlessModeAndValidFile() throws IOException {
//    File tempFile = File.createTempFile("test_commands", ".txt");
//    tempFile.deleteOnExit();
//    FileWriter writer = new FileWriter(tempFile);
//    writer.write("create event TestEvent from 2025-05-05T10:00 to 2025-05-05T11:00\n");
//    writer.write("print events on 2025-05-05\n");
//    writer.write("exit\n");
//    writer.close();
//    String[] args = new String[] {"--mode", "headless", tempFile.getAbsolutePath()};
//    int exitCode = CalendarRunner.run(args);
//    assertEquals("Should return exit code 0 for success", 0, exitCode);
//    String output = outContent.toString();
//    assertTrue("Should show calendar started message or event output",
//        output.contains("Calendar application started")
//            || output.contains("TestEvent")
//            || output.contains("Event created"));
//  }
//
//  @Test
//  public void testRunWithHeadlessModeAndFileWithoutExit() throws IOException {
//    File tempFile = File.createTempFile("test_commands_no_exit", ".txt");
//    tempFile.deleteOnExit();
//    FileWriter writer = new FileWriter(tempFile);
//    writer.write("create event TestEvent from 2025-05-05T10:00 to 2025-05-05T11:00\n");
//    writer.close();
//    String[] args = new String[] {"--mode", "headless", tempFile.getAbsolutePath()};
//    int exitCode = CalendarRunner.run(args);
//    assertEquals("Should return exit code 1 for error", 1, exitCode);
//    String errorOutput = errContent.toString();
//    assertTrue("Should show error about exit command",
//        errorOutput.contains("Error starting application"));
//  }
//
//  @Test
//  public void testRunWithHeadlessModeUpperCase() throws IOException {
//    File tempFile = File.createTempFile("test_upper", ".txt");
//    tempFile.deleteOnExit();
//    FileWriter writer = new FileWriter(tempFile);
//    writer.write("exit\n");
//    writer.close();
//    String[] args = new String[] {"--mode", "HEADLESS", tempFile.getAbsolutePath()};
//    int exitCode = CalendarRunner.run(args);
//    assertEquals("Should return exit code 0 for success", 0, exitCode);
//    String output = outContent.toString();
//    assertTrue("Should show some output", output.length() > 0);
//  }
//
//  @Test
//  public void testRunWithHeadlessModeMixedCase() throws IOException {
//    File tempFile = File.createTempFile("test_mixed", ".txt");
//    tempFile.deleteOnExit();
//    FileWriter writer = new FileWriter(tempFile);
//    writer.write("exit\n");
//    writer.close();
//    String[] args = new String[] {"--mode", "HeAdLeSs", tempFile.getAbsolutePath()};
//    int exitCode = CalendarRunner.run(args);
//    assertEquals("Should return exit code 0 for success", 0, exitCode);
//    String output = outContent.toString();
//    assertTrue("Should show some output", output.length() > 0);
//  }
//
//  @Test
//  public void testRunWithEmptyCommandFile() throws IOException {
//    File tempFile = File.createTempFile("test_empty", ".txt");
//    tempFile.deleteOnExit();
//    FileWriter writer = new FileWriter(tempFile);
//    writer.close();
//    String[] args = new String[] {"--mode", "headless", tempFile.getAbsolutePath()};
//    int exitCode = CalendarRunner.run(args);
//    assertEquals("Should return exit code 1 for error", 1, exitCode);
//    String errorOutput = errContent.toString();
//    assertTrue("Should show error message",
//        errorOutput.contains("Error starting application"));
//  }
//
//  @Test
//  public void testRunWithCommandFileWithOnlyWhitespace() throws IOException {
//    File tempFile = File.createTempFile("test_whitespace", ".txt");
//    tempFile.deleteOnExit();
//    FileWriter writer = new FileWriter(tempFile);
//    writer.write("   \n");
//    writer.write("\t\n");
//    writer.write("  \n");
//    writer.close();
//    String[] args = new String[] {"--mode", "headless", tempFile.getAbsolutePath()};
//    int exitCode = CalendarRunner.run(args);
//    assertEquals("Should return exit code 1 for error", 1, exitCode);
//    String errorOutput = errContent.toString();
//    assertTrue("Should show error message",
//        errorOutput.contains("Error starting application"));
//  }
//
//  @Test
//  public void testRunWithValidHeadlessFileMultipleCommands() throws IOException {
//    File tempFile = File.createTempFile("test_multiple", ".txt");
//    tempFile.deleteOnExit();
//    FileWriter writer = new FileWriter(tempFile);
//    writer.write("create event Event1 from 2025-05-05T10:00 to 2025-05-05T11:00\n");
//    writer.write("create event Event2 from 2025-05-06T14:00 to 2025-05-06T15:00\n");
//    writer.write("print events on 2025-05-05\n");
//    writer.write("print events on 2025-05-06\n");
//    writer.write("show status on 2025-05-05T10:30\n");
//    writer.write("exit\n");
//    writer.close();
//    String[] args = new String[] {"--mode", "headless", tempFile.getAbsolutePath()};
//    int exitCode = CalendarRunner.run(args);
//    assertEquals("Should return exit code 0 for success", 0, exitCode);
//    String output = outContent.toString();
//    assertTrue("Should process multiple commands",
//        output.contains("Event1") || output.contains("Event2")
//            || output.contains("Calendar application started")
//            || output.contains("Event created"));
//  }
//
//  @Test
//  public void testRunWithHeadlessModeAndDirectory() {
//    File tempDir = new File(System.getProperty("java.io.tmpdir"));
//    String[] args = new String[] {"--mode", "headless", tempDir.getAbsolutePath()};
//    int exitCode = CalendarRunner.run(args);
//    assertEquals("Should return exit code 1 for directory", 1, exitCode);
//    String errorOutput = errContent.toString();
//    assertTrue("Should show error about file",
//        errorOutput.contains("Command file does not exist"));
//  }
//
//  @Test
//  public void testRunWithHeadlessModeAndValidFileWithErrors() throws IOException {
//    File tempFile = File.createTempFile("test_errors", ".txt");
//    tempFile.deleteOnExit();
//    FileWriter writer = new FileWriter(tempFile);
//    writer.write("invalid command here\n");
//    writer.write("another bad command\n");
//    writer.write("exit\n");
//    writer.close();
//    String[] args = new String[] {"--mode", "headless", tempFile.getAbsolutePath()};
//    int exitCode = CalendarRunner.run(args);
//    assertEquals("Should return exit code 0 even with command errors", 0, exitCode);
//  }
//
//  @Test
//  public void testMainCallsSystemExit() {
//    // Arrange
//    final boolean[] exited = {false};
//    SecurityManager originalSecurityManager = System.getSecurityManager();
//    System.setSecurityManager(new SecurityManager() {
//      @Override
//      public void checkPermission(java.security.Permission perm) {
//        // Allow all
//      }
//
//      @Override
//      public void checkExit(int status) {
//        exited[0] = true;
//        throw new SecurityException("Intercepted System.exit(" + status + ")");
//      }
//    });
//
//    try {
//      // Act
//      CalendarRunner.main(new String[0]);
//    } catch (SecurityException e) {
//      assertTrue("System.exit should have been called", exited[0]);
//    } finally {
//      System.setSecurityManager(originalSecurityManager);
//    }
//  }
//
//  @Test
//  public void testRunTriggersExceptionAndPrintsStackTrace() throws IOException {
//    // Create a temporary directory where a file is expected, to trigger IOException
//    File tempDir = new File(System.getProperty("java.io.tmpdir"), "testDir_" + System.nanoTime());
//    assertTrue(tempDir.mkdir());  // Create as directory instead of file
//
//    String[] args = {"--mode", "headless", tempDir.getAbsolutePath()};
//
//    int exitCode = CalendarRunner.run(args);
//    assertEquals("Should return exit code 1 on exception", 1, exitCode);
//
//    String errOutput = errContent.toString().trim();
//    assertTrue("Error output should not be empty", errOutput.length() > 0);
//
//    boolean hasStackTrace = errOutput.contains("Exception")
//        || errOutput.contains("at ")
//        || errOutput.contains("Caused by:");
//
//    assertTrue("printStackTrace output should be visible in stderr:\n" + errOutput,
//        hasStackTrace);
//  }
//
//  @Test
//  public void testMainInvokesSystemExit() {
//    final SecurityManager originalSm = System.getSecurityManager();
//    final int[] exitStatus = new int[] {Integer.MIN_VALUE};
//    System.setSecurityManager(new SecurityManager() {
//      @Override
//      public void checkPermission(java.security.Permission perm) {
//      }
//
//      @Override
//      public void checkExit(int status) {
//        exitStatus[0] = status;
//        throw new SecurityException("Intercepted System.exit(" + status + ")");
//      }
//    });
//
//    try {
//      try {
//        CalendarRunner.main(new String[0]);
//        org.junit.Assert.fail("Expected System.exit to be called (SecurityException)");
//      } catch (SecurityException se) {
//        org.junit.Assert.assertEquals("System.exit should be called with status 1", 1,
//            exitStatus[0]);
//      }
//    } finally {
//      System.setSecurityManager(originalSm);
//    }
//  }
//
//  @Test
//  public void testRunWithInvalidModeFlag() {
//    java.io.ByteArrayOutputStream errContent = new java.io.ByteArrayOutputStream();
//    System.setErr(new java.io.PrintStream(errContent));
//    String[] args = {"--modex", "interactive"};
//    int exitCode = CalendarRunner.run(args);
//    org.junit.Assert.assertEquals("Should return exit code 1 for invalid flag", 1, exitCode);
//    org.junit.Assert.assertTrue(
//        "Error message should mention invalid mode flag",
//        errContent.toString().contains("First argument must be '--mode'")
//    );
//  }
//
//  @Test
//  public void testMainExitsWhenModeFlagIsInvalid() {
//    final SecurityManager originalSm = System.getSecurityManager();
//    final int[] exitStatus = new int[] { Integer.MIN_VALUE };
//    System.setSecurityManager(new SecurityManager() {
//      @Override
//      public void checkPermission(java.security.Permission perm) {
//      }
//
//      @Override
//      public void checkExit(int status) {
//        exitStatus[0] = status;
//        throw new SecurityException("Intercepted System.exit(" + status + ")");
//      }
//    });
//
//    java.io.ByteArrayOutputStream err = new java.io.ByteArrayOutputStream();
//    System.setErr(new java.io.PrintStream(err));
//    try {
//      try {
//        CalendarRunner.main(new String[]{"--modex", "interactive"});
//        org.junit.Assert.fail("Expected System.exit to be called for invalid mode flag");
//      } catch (SecurityException se) {
//        org.junit.Assert.assertEquals(
//            "System.exit should be called with status 1", 1, exitStatus[0]);
//        org.junit.Assert.assertTrue(
//            "Error message should indicate invalid flag",
//            err.toString().contains("First argument must be '--mode'")
//        );
//      }
//    } finally {
//      System.setSecurityManager(originalSm);
//    }
//  }
//
//}
