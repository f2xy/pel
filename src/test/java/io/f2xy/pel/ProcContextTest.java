package io.f2xy.pel;

import io.f2xy.pel.reader.LineReader;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Test class for ProcContext
 *
 * @author Hakan GÜR
 * @version 1
 */
public class ProcContextTest {

    @Test
    public void testFluentAPIChaining() {
        ProcContext context = new ProcContext()
                .run("echo")
                .args("test")
                .workingDir("/tmp")
                .addEnvironment("TEST_VAR", "test_value");

        assertEquals("echo", context.getCommand());
        assertArrayEquals(new String[]{"test"}, context.getArgs());
        assertEquals("/tmp", context.getWorkingDir().getPath());
        assertEquals("test_value", context.getEnvironments().get("TEST_VAR"));
    }

    @Test
    public void testWorkingDirWithString() {
        ProcContext context = new ProcContext()
                .run("pwd")
                .workingDir("/tmp");

        assertNotNull(context.getWorkingDir());
        assertEquals("/tmp", context.getWorkingDir().getPath());
    }

    @Test
    public void testWorkingDirWithFile() {
        File tmpDir = new File("/tmp");
        ProcContext context = new ProcContext()
                .run("pwd")
                .workingDir(tmpDir);

        assertNotNull(context.getWorkingDir());
        assertEquals(tmpDir.getPath(), context.getWorkingDir().getPath());
    }

    @Test
    public void testReaderSetup() throws Exception {
        List<String> lines = new ArrayList<>();
        LineReader reader = new LineReader(lines::add, null);

        ProcContext context = new ProcContext()
                .run("echo")
                .args("test line")
                .reader(reader);

        ProcessStarter.start(context).waitFor();

        assertNotNull(context.getReader());
        assertFalse(lines.isEmpty(), "Reader should capture output");
        assertEquals("test line", lines.get(0));
    }

    @Test
    public void testEnvironmentVariables() {
        ProcContext context = new ProcContext()
                .run("env")
                .addEnvironment("VAR1", "value1")
                .addEnvironment("VAR2", "value2");

        assertEquals(2, context.getEnvironments().size());
        assertEquals("value1", context.getEnvironments().get("VAR1"));
        assertEquals("value2", context.getEnvironments().get("VAR2"));
    }

    @Test
    public void testCallbackSetup() {
        boolean[] errorCalled = {false};
        boolean[] finishCalled = {false};

        ProcContext context = new ProcContext()
                .run("echo")
                .onError(error -> errorCalled[0] = true)
                .onFinish(() -> finishCalled[0] = true);

        assertNotNull(context.getErrorCallback());
        assertNotNull(context.getFinishCallback());
    }
}
