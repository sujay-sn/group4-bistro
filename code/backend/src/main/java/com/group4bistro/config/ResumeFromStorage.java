package com.group4bistro.config;

import org.springframework.stereotype.Component;

import com.group4bistro.facade.RestaurantFacade;

import jakarta.annotation.PostConstruct;

/**
 * Before the app takes any requests, picks up the orders kept from the last
 * run (see RestaurantFacade.resumeFromStorage). With the in-memory H2 database
 * there is nothing to pick up; with Postgres the order numbers and the
 * kitchen's tickets carry on where they stopped.
 */
@Component
public class ResumeFromStorage {

    private final RestaurantFacade facade;

    public ResumeFromStorage(RestaurantFacade facade) {
        this.facade = facade;
    }

    @PostConstruct
    public void resume() {
        facade.resumeFromStorage();
    }
}
