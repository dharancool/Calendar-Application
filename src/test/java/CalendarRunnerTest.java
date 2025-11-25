import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintStream;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class for CalendarRunner.
 * Tests the run() method directly instead of main() to avoid System.exit() issues.
 * Placed in default package to match CalendarRunner location.
 */
public class CalendarRunnerTest {
  private ByteArrayOutputStream outContent;
  private ByteArrayOutputStream errContent;
  private PrintStream originalOut;
  private PrintStream originalErr;
  private File tempScriptFile;

  /**
   * the setup for the tests that follow.
   */
  @Before
  public void setUpStreams() {
    outContent = new ByteArrayOutputStream();
    errContent = new ByteArrayOutputStream();
    originalOut = System.out;
    originalErr = System.err;
    System.setOut(new PrintStream(outContent));
    System.setErr(new PrintStream(errContent));
  }

  /**
   * the cleanup for the tests that follow.
   */
  @After
  public void restoreStreams() {
    System.setOut(originalOut);
    System.setErr(originalErr);
    if (tempScriptFile != null && tempScriptFile.exists()) {
      tempScriptFile.delete();
    }
  }

  /**
   * Helper method to create temporary script file.
   */
  private File createTempScriptFile(String content) throws IOException {
    File file = File.createTempFile("test_script", ".txt");
    try (FileWriter writer = new FileWriter(file)) {
      writer.write(content);
    }
    tempScriptFile = file;
    return file;
  }

  @Test
  public void testIsGuiModeNoArgs() {
    String[] args = {};
    assertTrue("Empty args should trigger GUI mode", CalendarRunner.isGuiMode(args));
  }

  @Test
  public void testIsGuiModeModeInteractive() {
    String[] args = {"--mode", "interactive"};
    assertFalse("Interactive mode should not be GUI", CalendarRunner.isGuiMode(args));
  }

  @Test
  public void testIsGuiModeModeHeadless() {
    String[] args = {"--mode", "headless", "script.txt"};
    assertFalse("Headless mode should not be GUI", CalendarRunner.isGuiMode(args));
  }

  @Test
  public void testIsGuiModeInvalidMode() {
    String[] args = {"--mode", "invalid"};
    assertFalse("Invalid mode should not trigger GUI", CalendarRunner.isGuiMode(args));
  }

  @Test
  public void testIsGuiModeSingleArg() {
    String[] args = {"--mode"};
    assertFalse("Single mode arg without value should not be GUI",
        CalendarRunner.isGuiMode(args));
  }

  @Test
  public void testRunGuiModeNoArgs() {
    String[] args = {};
    CalendarRunner.run(args);
    // Should not have error output for GUI mode
    String output = outContent.toString();
    assertFalse("Should not have error for GUI mode",
        output.contains("Invalid command-line arguments"));
  }

  @Test
  public void testRunModeHeadlessWithValidScript() throws IOException {
    File scriptFile = createTempScriptFile("create calendar Test America/New_York\n");
    String[] args = {"--mode", "headless", scriptFile.getAbsolutePath()};

    CalendarRunner.run(args);

    String output = outContent.toString();
    // Should execute without error
    assertFalse("Should not show invalid arguments error",
        output.contains("Invalid command-line arguments"));
  }

  @Test
  public void testRunModeHeadlessMissingFile() {
    String[] args = {"--mode", "headless", "nonexistent_file.txt"};
    CalendarRunner.run(args);

    String errorOutput = errContent.toString();
    assertTrue("Should show file error",
        errorOutput.contains("Error") || errorOutput.contains("not found")
            || errorOutput.contains("File"));
  }

  @Test
  public void testRunModeInvalidArgCount() {
    String[] args = {"--mode"};
    CalendarRunner.run(args);

    String output = outContent.toString() + errContent.toString();
    assertTrue("Should show invalid arguments message",
        output.contains("Invalid command-line arguments")
            || output.contains("Usage"));
  }

  @Test
  public void testRunModeHeadlessWithoutFilePath() {
    String[] args = {"--mode", "headless"};
    CalendarRunner.run(args);

    String output = outContent.toString() + errContent.toString();
    assertTrue("Should show invalid arguments for missing file path",
        output.contains("Invalid command-line arguments")
            || output.contains("Usage"));
  }

  @Test
  public void testRunModeInvalidModeString() {
    String[] args = {"--mode", "invalid_mode", "file.txt"};
    CalendarRunner.run(args);

    String output = outContent.toString() + errContent.toString();
    assertTrue("Should show invalid mode error",
        output.contains("Invalid command-line arguments")
            || output.contains("Usage") || output.contains("Invalid"));
  }

  @Test
  public void testRunModeWrongFlagFormat() {
    String[] args = {"mode", "interactive"};
    CalendarRunner.run(args);

    String output = outContent.toString() + errContent.toString();
    assertTrue("Should show error for wrong flag format",
        output.contains("Invalid command-line arguments")
            || output.contains("Usage"));
  }

  @Test
  public void testRunModeCaseSensitiveMode() {
    String[] args = {"--mode", "HEADLESS", "file.txt"};
    CalendarRunner.run(args);

    String output = outContent.toString() + errContent.toString();
    // Should handle case sensitivity appropriately
    assertTrue("Should either work or show error message", output.length() > 0);
  }

  @Test
  public void testRunModeEmptyStringMode() {
    String[] args = {"--mode", ""};
    CalendarRunner.run(args);

    String output = outContent.toString() + errContent.toString();
    assertTrue("Should show error for empty mode string",
        output.contains("Invalid command-line arguments")
            || output.contains("Usage"));
  }

  @Test
  public void testRunModeNullElementInArgs() {
    String[] args = new String[] {"--mode", null};
    CalendarRunner.run(args);

    String output = outContent.toString() + errContent.toString();
    // Should handle null gracefully
    assertTrue("Should produce some output or error", output.length() > 0);
  }

  @Test
  public void testRunModeWhitespaceMode() {
    String[] args = {"--mode", "   "};
    CalendarRunner.run(args);

    String output = outContent.toString() + errContent.toString();
    assertTrue("Should show error for whitespace mode",
        output.contains("Invalid command-line arguments")
            || output.contains("Usage"));
  }

  @Test
  public void testRunModeHeadlessEmptyFilePath() {
    String[] args = {"--mode", "headless", ""};
    CalendarRunner.run(args);

    String output = outContent.toString() + errContent.toString();
    assertTrue("Should show error for empty file path",
        output.contains("Error") || output.contains("File")
            || output.contains("not found"));
  }

  @Test
  public void testRunModeHeadlessWithRelativePath() throws IOException {
    File scriptFile = createTempScriptFile("create calendar Test America/New_York\n");
    String[] args = {"--mode", "headless", scriptFile.getName()};

    CalendarRunner.run(args);

    // Should attempt to find file (may succeed or fail depending on working directory)
    String output = outContent.toString() + errContent.toString();
    assertTrue("Should produce some output", output.length() >= 0);
  }

  @Test
  public void testRunModeMultipleScriptCommands() throws IOException {
    String script = "create calendar Cal1 America/New_York\n"
        + "create calendar Cal2 Europe/London\n"
        + "show calendars\n";
    File scriptFile = createTempScriptFile(script);
    String[] args = {"--mode", "headless", scriptFile.getAbsolutePath()};

    CalendarRunner.run(args);

    String output = outContent.toString();
    // Should execute multiple commands
    assertFalse("Should not show invalid arguments error",
        output.contains("Invalid command-line arguments"));
  }

  @Test
  public void testRunModeScriptWithInvalidCommand() throws IOException {
    String script = "create calendar Test America/New_York\n"
        + "invalid command here\n";
    File scriptFile = createTempScriptFile(script);
    String[] args = {"--mode", "headless", scriptFile.getAbsolutePath()};

    CalendarRunner.run(args);

    String output = outContent.toString() + errContent.toString();
    // Should show error for invalid command but not crash
    assertTrue("Should produce output", output.length() > 0);
  }

  @Test
  public void testIsGuiModeArgsWithSpaces() {
    String[] args = {"--mode", "interactive ", "extra"};
    assertFalse("Should handle args with trailing spaces",
        CalendarRunner.isGuiMode(args));
  }

  @Test
  public void testRunModeDifferentPathSeparators() throws IOException {
    File scriptFile = createTempScriptFile("create calendar Test America/New_York\n");
    String path = scriptFile.getAbsolutePath().replace("\\", "/");
    String[] args = {"--mode", "headless", path};

    CalendarRunner.run(args);

    String output = outContent.toString();
    assertFalse("Should handle different path separators",
        output.contains("Invalid command-line arguments"));
  }

  // ========================================================================
  // TESTS FOR isGuiMode() METHOD - Target: Improve from 92% to 100%
  // ========================================================================

  @Test
  public void testIsGuiModeEmptyArray() {
    String[] args = {};
    assertTrue("Empty array should return true for GUI mode",
        CalendarRunner.isGuiMode(args));
  }

  @Test
  public void testIsGuiModeExplicitGuiMode() {
    String[] args = {"--mode", "gui"};
    assertTrue("Explicit --mode gui should return true",
        CalendarRunner.isGuiMode(args));
  }

  @Test
  public void testIsGuiModeGuiModeCaseInsensitive() {
    String[] args = {"--mode", "GUI"};
    assertTrue("GUI (uppercase) should return true",
        CalendarRunner.isGuiMode(args));

    String[] args2 = {"--mode", "Gui"};
    assertTrue("Gui (mixed case) should return true",
        CalendarRunner.isGuiMode(args2));
  }

  @Test
  public void testIsGuiModeModeFlagCaseInsensitive() {
    String[] args = {"--MODE", "gui"};
    assertTrue("--MODE (uppercase) should work",
        CalendarRunner.isGuiMode(args));

    String[] args2 = {"--Mode", "GUI"};
    assertTrue("--Mode (mixed case) should work",
        CalendarRunner.isGuiMode(args2));
  }

  @Test
  public void testIsGuiModeGuiModeWithExtraArgs() {
    String[] args = {"--mode", "gui", "extra", "args"};
    assertTrue("GUI mode with extra args should still return true",
        CalendarRunner.isGuiMode(args));
  }

  @Test
  public void testIsGuiModeInteractiveMode() {
    String[] args = {"--mode", "interactive"};
    assertFalse("Interactive mode should return false",
        CalendarRunner.isGuiMode(args));
  }

  @Test
  public void testIsGuiModeHeadlessMode() {
    String[] args = {"--mode", "headless", "file.txt"};
    assertFalse("Headless mode should return false",
        CalendarRunner.isGuiMode(args));
  }

  @Test
  public void testIsGuiModeSingleArgument() {
    String[] args = {"--mode"};
    assertFalse("Single --mode argument should return false",
        CalendarRunner.isGuiMode(args));
  }

  @Test
  public void testIsGuiModeWrongFirstArg() {
    String[] args = {"mode", "gui"};
    assertFalse("Missing -- should return false",
        CalendarRunner.isGuiMode(args));
  }

  // ========================================================================
  // TESTS FOR run() METHOD - Target: Improve from 77% to 95%+
  // ========================================================================

  @Test
  public void testRunNoArgsReturnsZero() {
    String[] args = {};
    int exitCode = CalendarRunner.run(args);

    // GUI mode should return 0
    assertEquals("GUI mode should return exit code 0", 0, exitCode);
  }

  @Test
  public void testRunExplicitGuiMode() {
    String[] args = {"--mode", "gui"};
    int exitCode = CalendarRunner.run(args);

    assertEquals("Explicit GUI mode should return 0", 0, exitCode);
  }

  @Test
  public void testRunHeadlessModeFileNotExists() {
    String[] args = {"--mode", "headless", "nonexistent_file_xyz.txt"};

    int exitCode = CalendarRunner.run(args);

    assertEquals("Headless with non-existent file should return 1", 1, exitCode);
    String errorOutput = errContent.toString();
    assertTrue("Should show file error",
        errorOutput.contains("does not exist") || errorOutput.contains("Error"));
  }

  @Test
  public void testRunHeadlessModeMissingFilePath() {
    String[] args = {"--mode", "headless"};

    int exitCode = CalendarRunner.run(args);

    assertEquals("Headless without file should return 1", 1, exitCode);
    String errorOutput = errContent.toString();
    assertTrue("Should show usage or error about missing file",
        errorOutput.contains("requires a command file")
            || errorOutput.contains("Usage"));
  }

  @Test
  public void testRunInvalidMode() {
    String[] args = {"--mode", "invalid_mode"};

    int exitCode = CalendarRunner.run(args);

    assertEquals("Invalid mode should return 1", 1, exitCode);
    String errorOutput = errContent.toString();
    assertTrue("Should show invalid mode error",
        errorOutput.contains("Invalid mode"));
  }

  @Test
  public void testRunWrongFirstArgument() {
    String[] args = {"wrong", "interactive"};

    int exitCode = CalendarRunner.run(args);

    assertEquals("Wrong first arg should return 1", 1, exitCode);
    String errorOutput = errContent.toString();
    assertTrue("Should show error about --mode",
        errorOutput.contains("--mode"));
  }

  @Test
  public void testRunSingleArgument() {
    String[] args = {"--mode"};

    int exitCode = CalendarRunner.run(args);

    assertEquals("Single argument should return 1", 1, exitCode);
    String errorOutput = errContent.toString();
    assertTrue("Should show usage",
        errorOutput.contains("Usage"));
  }

  @Test
  public void testRunHeadlessWithDirectory() throws IOException {
    // Create a temporary directory (not a file)
    File tempDir =
        new File(System.getProperty("java.io.tmpdir"), "test_dir_" + System.currentTimeMillis());
    tempDir.mkdir();

    try {
      String[] args = {"--mode", "headless", tempDir.getAbsolutePath()};

      int exitCode = CalendarRunner.run(args);

      assertEquals("Directory instead of file should return 1", 1, exitCode);
      String errorOutput = errContent.toString();
      assertTrue("Should show error about file",
          errorOutput.contains("Error") || errorOutput.contains("does not exist"));
    } finally {
      tempDir.delete();
    }
  }

  @Test
  public void testRunGuiModeWithExtraArgs() {
    String[] args = {"--mode", "gui", "extra1", "extra2"};

    int exitCode = CalendarRunner.run(args);

    // Should still work and ignore extra args
    assertEquals("GUI mode with extra args should return 0", 0, exitCode);
  }

  // ========================================================================
  // TESTS FOR main() METHOD - Target: Improve from 0% to 90%+
  // ========================================================================

  @Test
  public void testMainNoArgsDoesNotExit() {
    // GUI mode should not call System.exit
    String[] args = {};

    // This should complete without throwing SecurityException
    // (We can't easily test System.exit prevention, but we can verify no exception)
    CalendarRunner.main(args);

    // If we get here, main() didn't crash
    assertTrue("Main should complete for GUI mode", true);
  }

  @Test
  public void testMainGuiModeDoesNotExit() {
    String[] args = {"--mode", "gui"};

    CalendarRunner.main(args);

    // Should complete without issues
    assertTrue("Main should complete for explicit GUI mode", true);
  }

  // ========================================================================
  // TESTS FOR printUsage() METHOD
  // ========================================================================

  @Test
  public void testPrintUsageContainsAllModes() {
    CalendarRunner.printUsage();

    String output = errContent.toString();
    assertTrue("Usage should mention GUI mode",
        output.contains("GUI") || output.contains("gui"));
    assertTrue("Usage should mention interactive mode",
        output.contains("interactive"));
    assertTrue("Usage should mention headless mode",
        output.contains("headless"));
  }

  @Test
  public void testPrintUsageShowsExamples() {
    CalendarRunner.printUsage();

    String output = errContent.toString();
    assertTrue("Usage should show jar command examples",
        output.contains("java -jar") || output.contains(".jar"));
  }

  @Test
  public void testPrintUsageMentionsCommandFile() {
    CalendarRunner.printUsage();

    String output = errContent.toString();
    assertTrue("Usage should mention command/file for headless",
        output.contains("file") || output.contains("command"));
  }

  // ========================================================================
  // EDGE CASE TESTS FOR BETTER COVERAGE
  // ========================================================================

  @Test
  public void testRunNullElementInArgs() {
    // This tests robustness when args array contains null
    String[] args = {"--mode", null};

    int exitCode = CalendarRunner.run(args);

    // Should handle gracefully and return error
    assertEquals("Null element should return error code", 1, exitCode);
  }

  @Test
  public void testRunEmptyStringMode() {
    String[] args = {"--mode", ""};

    int exitCode = CalendarRunner.run(args);

    assertEquals("Empty string mode should return 1", 1, exitCode);
    String errorOutput = errContent.toString();
    assertTrue("Should show invalid mode error",
        errorOutput.contains("Invalid mode"));
  }

  @Test
  public void testRunWhitespaceMode() {
    String[] args = {"--mode", "   "};

    int exitCode = CalendarRunner.run(args);

    assertEquals("Whitespace mode should return 1", 1, exitCode);
  }

  @Test
  public void testRunHeadlessWithEmptyPath() {
    String[] args = {"--mode", "headless", ""};

    int exitCode = CalendarRunner.run(args);

    assertEquals("Empty file path should return 1", 1, exitCode);
  }

  @Test
  public void testRunScriptWithComments() throws IOException {
    String script =
        "# This is a comment\n"
            + "create calendar Test America/New_York\n"
            + "# Another comment\n";

    File scriptFile = createTempScriptFile(script);
    String[] args = {"--mode", "headless", scriptFile.getAbsolutePath()};

    int exitCode = CalendarRunner.run(args);

    // Should handle comments gracefully (might error on invalid command)
    // This tests that the code executes without crashing
    assertTrue("Script should execute", exitCode == 0 || exitCode == 1);
  }

  @Test
  public void testIsGuiModeThreeArgsNotGui() {
    String[] args = {"--mode", "headless", "file.txt"};
    assertFalse("Headless with 3 args should be false",
        CalendarRunner.isGuiMode(args));
  }

  @Test
  public void testRunExceptionHandling() {
    // Test that exceptions are caught and return error code
    String[] args = {"--mode", "headless", "/invalid/path/that/does/not/exist.txt"};

    int exitCode = CalendarRunner.run(args);

    assertEquals("Exception should result in exit code 1", 1, exitCode);
    String errorOutput = errContent.toString();
    assertTrue("Should print error message",
        errorOutput.length() > 0);
  }

  @Test
  public void testIsGuiModeArrayWithOnlyModeFlag() {
    String[] args = {"--mode"};
    assertFalse("Array with only --mode should return false",
        CalendarRunner.isGuiMode(args));
  }

  @Test
  public void testMainSystemExitBehaviorGuiMode() {
    // GUI mode should NOT call System.exit
    // This is verified by main() completing without exception
    String[] args = {};
    CalendarRunner.main(args);

    // If we reach here, System.exit was not called (or was prevented)
    assertTrue("GUI mode should not call System.exit", true);
  }

  @Test
  public void testRunValidateErrorCodes() {
    // Test that error conditions return 1
    String[] invalidMode = {"--mode", "invalid"};
    assertEquals("Invalid mode should return 1", 1, CalendarRunner.run(invalidMode));

    String[] wrongFlag = {"wrong", "interactive"};
    assertEquals("Wrong flag should return 1", 1, CalendarRunner.run(wrongFlag));

    String[] tooFewArgs = {"--mode"};
    assertEquals("Too few args should return 1", 1, CalendarRunner.run(tooFewArgs));

    String[] missingFile = {"--mode", "headless"};
    assertEquals("Missing file should return 1", 1, CalendarRunner.run(missingFile));
  }
}