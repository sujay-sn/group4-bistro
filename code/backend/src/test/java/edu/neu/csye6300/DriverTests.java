package edu.neu.csye6300;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Smoke test: the Spring context starts with every bean wired up.
 */
@SpringBootTest(properties = "restaurant.demo.enabled=false")
public class DriverTests {

    @Test
    public void contextLoads() {
    }
}