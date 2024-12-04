package io.f2xy.pel;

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


    public void start(){

    }

    public void onOut(Consumer consumer){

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

        } catch (IOException e) {
            e.printStackTrace();
        }

        return null;
    }
}
