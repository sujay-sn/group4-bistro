package edu.neu.csye6300.demo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Runs every PatternDemo once the application has started, in @Order order.
 * Turn it off with restaurant.demo.enabled=false in application.properties.
 */
@Component
public class PatternDemoRunner implements CommandLineRunner {

    private static final String LINE = "=".repeat(64);

    private final List<PatternDemo> demos;
    private final boolean enabled;
    private final String port;

    public PatternDemoRunner(List<PatternDemo> demos,
                             @Value("${restaurant.demo.enabled:true}") boolean enabled,
                             @Value("${server.port:8080}") String port) {
        this.demos = demos;
        this.enabled = enabled;
        this.port = port;
    }

    @Override
    public void run(String... args) {
        if (!enabled || demos.isEmpty()) {
            return;
        }
        System.out.println();
        System.out.println(LINE);
        System.out.println("  Group 4 Restaurant Ordering System: design pattern demo");
        System.out.println(LINE);
        for (PatternDemo demo : demos) {
            System.out.println();
            System.out.println("--- " + demo.getTitle() + " ---");
            System.out.println();
            demo.run();
        }
        System.out.println();
        System.out.println(LINE);
        System.out.println("  Demo finished. REST API is running at http://localhost:" + port + "/api/menu");
        System.out.println(LINE);
        System.out.println();
    }
}