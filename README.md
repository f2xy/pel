# Java Process Execute Library (P.E.L.)

A simple and powerful Java library for executing external processes with full control over input/output streams, working directory, environment variables, and asynchronous execution.

## Features

- Simple API for executing external processes
- Capture and process stdout/stderr streams
- Line-based or stream-based I/O handling
- Support for working directory and environment variables
- Synchronous and asynchronous execution
- Fluent API for easy configuration
- Built-in error handling with callbacks
- Java 17+ compatible

## Installation

### Maven

```xml
<dependency>
    <groupId>io.f2xy</groupId>
    <artifactId>pel</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

### Build from Source

```bash
git clone https://github.com/f2xy/pel.git
cd pel
mvn clean install
```

## Quick Start

### Simple Command Execution

```java
import io.f2xy.pel.PE;

// Execute a command and get exit code
int exitCode = PE.run("echo");
System.out.println("Exit code: " + exitCode);
```

### Command with Arguments and Output Capture

```java
import io.f2xy.pel.PE;
import java.util.List;

// Execute command and capture output lines
List<String> output = PE.run("echo", "Hello World!");
output.forEach(System.out::println);
```

### Advanced Usage with ProcContext

```java
import io.f2xy.pel.ProcContext;
import io.f2xy.pel.ProcessStarter;
import io.f2xy.pel.reader.LineReader;

// Create a context with custom configuration
ProcContext context = new ProcContext()
    .run("ls")
    .args("-la")
    .workingDir("/tmp")
    .addEnvironment("MY_VAR", "value")
    .reader(new LineReader(
        line -> System.out.println("Output: " + line),
        (line, error) -> System.err.println("Error reading: " + error)
    ));

// Execute and wait
ProcessStarter.start(context).waitFor();
```

### Asynchronous Execution

```java
import io.f2xy.pel.PE;
import io.f2xy.pel.ProcContext;
import io.f2xy.pel.reader.LineReader;

ProcContext context = new ProcContext()
    .run("long-running-command")
    .reader(new LineReader(
        line -> System.out.println(line),
        null
    ))
    .onError(error -> System.err.println("Error: " + error.getMessage()))
    .onFinish(() -> System.out.println("Process completed!"));

// Execute asynchronously
PE.run(context);
```

### Writing to Process Input

```java
import io.f2xy.pel.ProcContext;
import io.f2xy.pel.ProcessStarter;
import io.f2xy.pel.writer.LineWriter;
import io.f2xy.pel.reader.LineReader;

LineWriter writer = new LineWriter();
LineReader reader = new LineReader(
    line -> System.out.println("Response: " + line),
    null
);

ProcContext context = new ProcContext()
    .run("cat")
    .writer(writer)
    .reader(reader);

ProcessStarter.start(context);

// Send input to the process
writer.send("Hello from P.E.L.!");
```

## API Overview

### PE Class

The main entry point for simple process execution.

- `int run(String cmd)` - Execute a command and return exit code
- `List<String> run(String cmd, String... args)` - Execute command with args and capture output
- `void run(ProcContext context)` - Execute with full control using ProcContext

### ProcContext Class

Fluent API for configuring process execution.

**Configuration Methods:**
- `run(String command)` - Set the command to execute
- `args(String... args)` - Set command arguments
- `workingDir(String path)` - Set working directory
- `workingDir(File dir)` - Set working directory
- `addEnvironment(String key, String value)` - Add environment variable
- `reader(StreamReader reader)` - Set stdout reader
- `errorReader(StreamReader reader)` - Set stderr reader
- `writer(StreamWriter writer)` - Set stdin writer
- `onError(Callback<Throwable> error)` - Set error callback
- `onFinish(ThrowableRunnable finish)` - Set completion callback

**Execution Methods:**
- `waitFor()` - Wait for process to complete
- `exitProcess()` - Gracefully terminate the process

### StreamReader Interface

Interface for reading process output.

**Implementations:**
- `LineReader` - Read output line by line

### StreamWriter Interface

Interface for writing to process input.

**Implementations:**
- `LineWriter` - Write lines to process stdin

## Examples

### Example 1: Directory Listing

```java
List<String> files = PE.run("ls", "-la", "/tmp");
files.forEach(System.out::println);
```

### Example 2: Git Commands

```java
ProcContext context = new ProcContext()
    .run("git")
    .args("status")
    .workingDir("/path/to/repo")
    .reader(new LineReader(
        line -> System.out.println(line),
        null
    ));

ProcessStarter.start(context).waitFor();
```

### Example 3: Custom Environment

```java
ProcContext context = new ProcContext()
    .run("env")
    .addEnvironment("CUSTOM_VAR", "custom_value")
    .reader(new LineReader(
        line -> {
            if (line.contains("CUSTOM_VAR")) {
                System.out.println("Found: " + line);
            }
        },
        null
    ));

ProcessStarter.start(context).waitFor();
```

## Running the Demo

```bash
# Compile and run the main demo
mvn clean compile exec:java -Dexec.mainClass="io.f2xy.pel.Main"

# Or build jar and run
mvn clean package
java -jar target/pel-1.0-SNAPSHOT.jar
```

## Running Tests

```bash
mvn test
```

## Requirements

- Java 17 or higher
- Maven 3.6+ (for building)

## License

This project is licensed under the terms specified in the LICENSE file.

## Author

**Hakan GÜR**

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## Issues

If you encounter any issues, please report them on the GitHub issues page.
