package io.f2xy.pel;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

/**
 * Test class for PE (Process Executor)
 *
 * @author Hakan GÜR
 * @version 1
 */
public class PETest {

    @Test
    public void testSimpleCommandExecution() throws Exception {
        int exitCode = PE.run("echo");
        assertEquals(0, exitCode, "Echo command should return exit code 0");
    }

    @Test
    public void testCommandWithArgsAndOutput() throws Exception {
        List<String> output = PE.run("echo", "test output");
        assertNotNull(output, "Output should not be null");
        assertFalse(output.isEmpty(), "Output should not be empty");
        assertEquals("test output", output.get(0), "Output should match input");
    }

    @Test
    public void testCommandWithMultipleArgs() throws Exception {
        List<String> output = PE.run("echo", "hello", "world");
        assertNotNull(output, "Output should not be null");
        assertFalse(output.isEmpty(), "Output should not be empty");
        assertTrue(output.get(0).contains("hello"), "Output should contain 'hello'");
    }

    @Test
    public void testListDirectory() throws Exception {
        List<String> output = PE.run("ls", "-la");
        assertNotNull(output, "Output should not be null");
        assertFalse(output.isEmpty(), "Directory listing should not be empty");
    }
}
