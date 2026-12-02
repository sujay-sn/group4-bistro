package com.group4bistro.demo;

/**
 * One section of the startup console demo.
 *
 * Each teammate adds their own class implementing this, annotated with
 * Spring's @Component and @Order, so demos never conflict in one shared file.
 * Order values: menu 10, orders 20, kitchen 30, pricing and payment 40.
 */
public interface PatternDemo {

    String getTitle();

    void run();
}