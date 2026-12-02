package edu.neu.csye6300;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Group 4 Restaurant Ordering System.
 *
 * Per course conventions, this is the only class with a main method.
 * Starting the app also runs the console pattern demo (see the demo package),
 * which can be turned off with restaurant.demo.enabled=false.
 */
@SpringBootApplication
public class Driver {

    public static void main(String[] args) {
        SpringApplication.run(Driver.class, args);
    }
}
