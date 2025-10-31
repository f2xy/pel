package io.f2xy.pel;

import io.f2xy.pel.reader.LineReader;
import io.f2xy.pel.writer.LineWriter;

import java.io.File;
import java.util.List;
import java.util.Scanner;

/**
 * Main class demonstrating the usage of P.E.L. library
 *
 * @author Hakan GÜR
 * @version 1
 */
public class Main {

    public static void main(String[] args) throws Exception {
        System.out.println("=== Java Process Execute Library (P.E.L.) Demo ===\n");

        // Demo 1: Simple command execution
        demo1SimpleCommand();

        // Demo 2: Command with arguments and output capture
        demo2CommandWithArgs();

        // Demo 3: Interactive process with working directory
        demo3WorkingDirectory();

        // Demo 4: Async execution with callbacks
        demo4AsyncExecution();

        System.out.println("\n=== All demos completed! ===");
    }

    /**
     * Demo 1: Execute a simple command and get exit code
     */
    private static void demo1SimpleCommand() throws Exception {
        System.out.println("Demo 1: Simple Command Execution");
        System.out.println("---------------------------------");

        int exitCode = PE.run("echo");
        System.out.println("Exit code: " + exitCode);
        System.out.println();
    }

    /**
     * Demo 2: Execute command with arguments and capture output
     */
    private static void demo2CommandWithArgs() throws Exception {
        System.out.println("Demo 2: Command with Arguments");
        System.out.println("-------------------------------");

        List<String> output = PE.run("echo", "Hello from P.E.L.!");
        System.out.println("Output:");
        output.forEach(line -> System.out.println("  " + line));
        System.out.println();
    }

    /**
     * Demo 3: Execute command in specific working directory
     */
    private static void demo3WorkingDirectory() throws Exception {
        System.out.println("Demo 3: Working Directory");
        System.out.println("-------------------------");

        ProcContext context = new ProcContext()
                .run("pwd")
                .workingDir("/tmp")
                .reader(new LineReader(
                        line -> System.out.println("Current dir: " + line),
                        null
                ));

        ProcessStarter.start(context).waitFor();
        System.out.println();
    }

    /**
     * Demo 4: Asynchronous execution with callbacks
     */
    private static void demo4AsyncExecution() throws Exception {
        System.out.println("Demo 4: Async Execution with Callbacks");
        System.out.println("---------------------------------------");

        ProcContext context = new ProcContext()
                .run("echo")
                .args("Async execution completed!")
                .reader(new LineReader(
                        line -> System.out.println("Output: " + line),
                        null
                ))
                .onError(error -> System.err.println("Error: " + error.getMessage()))
                .onFinish(() -> System.out.println("Process finished!"));

        PE.run(context);

        // Wait a bit for async execution to complete
        Thread.sleep(500);
        System.out.println();
    }
}
