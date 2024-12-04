package io.f2xy.pel;

import io.f2xy.pel.reader.LineReader;
import io.f2xy.pel.writer.LineWriter;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

/**
 * 22 Dec 2023
 *
 * @author Hakan GÜR
 * @version 1
 **/
public class Main {

    public static void main(String[] args) throws IOException, InterruptedException {

        //printEnv();
        //printProp();

        //cmdTest();

        //windowsExeTest();

//        List<String> lines = runCommand("tasklist");
        List<String> lines = PE.run("ping", "127.0.0.1");

        System.out.println("-- process lines --");
        for(String line : lines) {
            System.out.println(line);
        }
        System.out.println("-------------------");

        //System.out.println(PE.run("cmd /c echo test"));

        //System.out.println(PE.shell("echo test"));


    }


    private static void windowsExeTest(){

        try {
            PE.run("calc");
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }

    }

    private static void cmdTest(){

        boolean isWindows = System.getProperty("os.name").toLowerCase().startsWith("windows");
        String cmd = isWindows ? "cmd" : "sh";

        LineWriter lineWriter = new LineWriter();

        ProcContext procContext = new ProcContext()
                .run(cmd)
                .reader(new LineReader(System.out::println, Main::printError))
                .errorReader(new LineReader(System.err::println, Main::printError))
                .writer(lineWriter)
                .onError(Throwable::printStackTrace)
                .onFinish(() -> {
                    System.exit(0);
                });

        PE.run(procContext);

        Scanner scanner = new Scanner(System.in);

        String line;
        while ((line = scanner.nextLine()) != null) {

            lineWriter.send(line);

            //System.out.println("Test>" + line);
        }
    }

    public static void printError(String value, Throwable throwable) {
        throwable.printStackTrace();
    }

    public static void printEnv(){
        System.out.println("------------------------------------------------------------------------------------");

        for(String key : System.getenv().keySet()){
            System.out.println(key + " : " + System.getenv(key));
        }

        System.out.println("------------------------------------------------------------------------------------");
    }

    public static void printProp(){
        System.out.println("------------------------------------------------------------------------------------");

        for(String prop : System.getProperties().stringPropertyNames()){
            System.out.println(prop + " : " + System.getProperty(prop) );
        }

        System.out.println("------------------------------------------------------------------------------------");
    }
}
