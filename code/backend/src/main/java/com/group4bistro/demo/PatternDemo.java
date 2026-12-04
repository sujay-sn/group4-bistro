package com.group4bistro.demo;

/**
 * One section of the startup console demo.
 *
 * Each subsystem has its own implementation, annotated with Spring's
 * @Component and @Order; the runner prints them in that order (menu,
 * orders, kitchen, then pricing and payment).
 */
public interface PatternDemo {

    String getTitle();

    void run();
}