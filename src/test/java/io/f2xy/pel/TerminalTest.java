package io.f2xy.pel;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class TerminalTest {

    private static final boolean IS_WINDOWS = System.getProperty("os.name").toLowerCase().startsWith("windows");

    @Test
    public void testShellCommandExecution() {
        String command = IS_WINDOWS ? "cmd.exe /c echo Hello World" : "sh -c 'echo Hello World'";
        // It seems the Terminal.shell() method already prepends "cmd.exe /c" or "sh -c"
        command = "echo Hello World";
        String output = Terminal.shell(command);
        assertNotNull(output, "Output should not be null");
        assertTrue(output.contains("Hello World"), "Output should contain 'Hello World'. Output was: " + output);
    }

    @Test
    public void testInteractiveShell() throws InterruptedException {
        Terminal terminal = new Terminal();
        try {
            List<String> outputCollector = new ArrayList<>();
            CountDownLatch latch = new CountDownLatch(1); // To wait for specific output

            terminal.onOut(line -> {
                System.out.println("Received: " + line); // For debugging during test execution
                outputCollector.add(line);
                if (line.contains("TestOutput123")) { // Specific output to signal completion
                    latch.countDown();
                }
            });

            terminal.start(); // Starts the interactive shell

            // Wait a brief moment for the shell to initialize if necessary
            // This is less critical now with CountDownLatch for specific output,
            // but might still be useful if the shell itself takes time to be ready for commands.
            Thread.sleep(200);

            terminal.sendCommand("echo TestOutput123");

            // Wait for the specific output or timeout
            boolean received = latch.await(5, TimeUnit.SECONDS);

            assertTrue(received, "Did not receive expected output in time for 'TestOutput123'.");
            assertTrue(outputCollector.stream().anyMatch(s -> s.contains("TestOutput123")),
                    "Output collector should contain 'TestOutput123'. Collected: " + String.join("\n", outputCollector));

        } finally {
            terminal.stop(); // Clean up the terminal process
        }
    }
}

// Consider adding an @AfterEach method if multiple tests create Terminal instances
// and need cleanup. For a single test, finally block or direct call is also fine.
// @AfterEach
// void tearDown() {
//     if (terminal != null) { // Assuming terminal is a field in the test class
//         terminal.stop();
//     }
// }
