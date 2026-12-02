package com.group4bistro;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Smoke test: the Spring context starts with every bean wired up.
 */
@SpringBootTest(properties = "bistro.demo.enabled=false")
public class BistroApplicationTests {

    @Test
    public void contextLoads() {
    }
}