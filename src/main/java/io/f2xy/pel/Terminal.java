package io.f2xy.pel;

import io.f2xy.pel.reader.LineReader;
import io.f2xy.pel.writer.LineWriter;

import java.io.IOException;
import java.util.function.Consumer;

/**
 * 19 Dec 2023
 *
 * @author Hakan GÜR
 * @version 1
 **/
public class Terminal {

    private static boolean isWindows = System.getProperty("os.name").toLowerCase().startsWith("windows");


    private Consumer<String> onOutCallback;
    private ProcContext procContext;

    public void start() {
        String shellCommand = isWindows ? "cmd.exe" : "sh";

        procContext = new ProcContext().run(shellCommand);

        if (onOutCallback != null) {
            procContext.reader(new LineReader(onOutCallback));
            procContext.errorReader(new LineReader(onOutCallback)); // Sending errors to the same consumer
        }

        // procContext.writer(new LineWriter(System.out)); // Example, not for System.in
        // Setup writer for process input
        procContext.writer(new LineWriter(null)); // Will be connected by ProcessStarter

        try {
            ProcessStarter.start(procContext);

            // Start a new thread to read from System.in and send to process
            Thread inputThread = new Thread(() -> {
                try (java.util.Scanner scanner = new java.util.Scanner(System.in)) {
                    while (procContext.getProcess() != null && procContext.getProcess().isAlive() && scanner.hasNextLine()) {
                        String line = scanner.nextLine();
                        sendCommand(line);
                    }
                } catch (Exception e) {
                    if (onOutCallback != null) {
                        onOutCallback.accept("Error reading input: " + e.getMessage());
                    }
                }
            });
            inputThread.setName("Terminal-Input-Thread");
            inputThread.setDaemon(true); // So it doesn't prevent JVM shutdown
            inputThread.start();

        } catch (IOException e) {
        } catch (IOException e) {
            e.printStackTrace();
            if (onOutCallback != null) {
                onOutCallback.accept("Error starting terminal: " + e.getMessage());
            }
        }
    }

    public void onOut(Consumer<String> consumer) {
        this.onOutCallback = consumer;
    }

    public void sendCommand(String command) {
        if (procContext != null && procContext.getWriter() != null && procContext.getProcess() != null && procContext.getProcess().isAlive()) {
            try {
                ((LineWriter) procContext.getWriter()).write(command);
            } catch (IOException e) {
                if (onOutCallback != null) {
                    onOutCallback.accept("Error sending command: " + e.getMessage());
                }
            }
        }
    }

    public void stop() {
        if (procContext != null && procContext.getProcess() != null && procContext.getProcess().isAlive()) {
            procContext.getProcess().destroy();
            try {
                procContext.getProcess().waitFor(5, java.util.concurrent.TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("Terminal stop interrupted while waiting for process exit.");
            }
            if (procContext.getProcess().isAlive()) {
                procContext.getProcess().destroyForcibly();
            }
        }
        // TODO: Consider stopping the inputThread explicitly if it doesn't exit automatically
        // For example, by interrupting it or using a volatile boolean flag.
        // However, since it's a daemon thread and checks procContext.getProcess().isAlive(),
        // it should terminate when the process is destroyed.
    }

    public static String shell(String command) {

        ProcessBuilder builder = new ProcessBuilder();

        if(isWindows) {
            builder.command("cmd.exe", "/c", command);
        }else {
            builder.command("sh", "-c", command);
        }

        try {
            Process process = builder.start();
            java.io.InputStream inputStream = process.getInputStream();
            java.util.Scanner scanner = new java.util.Scanner(inputStream).useDelimiter("\\A");
            String output = scanner.hasNext() ? scanner.next() : "";
            scanner.close();
            return output;
        } catch (IOException e) {
            e.printStackTrace();
        }

        return null;
    }
}
