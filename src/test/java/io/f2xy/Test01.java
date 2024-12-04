package io.f2xy;

import io.f2xy.pel.PE;
import io.f2xy.pel.ProcContext;
import io.f2xy.pel.reader.LineReader;
import org.buildobjects.process.ProcBuilder;
import org.junit.jupiter.api.Test;

import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 07 Dec 2023
 *
 * @author Hakan GÜR
 * @version 1
 **/
public class Test01 {

    public static void main(String[] args) {
        //System.out.println(PE.run("cmd /c echo test"));

        //System.out.println(PE.shell("echo test"));

    }

    @Test
    public void test00(){

    }

    //@Test
    public void test1(){
        String output = ProcBuilder.run("tasklist","");

        System.out.println(output);

        //ProcResult result = new ProcBuilder("cmd", "/c echo test").run();

        //System.out.println(result.getOutputString());
        //System.out.println(result.getExitValue());

    }


}
