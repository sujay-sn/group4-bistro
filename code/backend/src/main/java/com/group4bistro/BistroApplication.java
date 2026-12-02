package com.group4bistro;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for Group 4 Bistro, the restaurant ordering system.
 *
 * This is the only class with a main method.
 * Starting the app also runs the console pattern demo (see the demo package),
 * which can be turned off with bistro.demo.enabled=false.
 */
@SpringBootApplication
public class BistroApplication {

    public static void main(String[] args) {
        SpringApplication.run(BistroApplication.class, args);
    }
}
