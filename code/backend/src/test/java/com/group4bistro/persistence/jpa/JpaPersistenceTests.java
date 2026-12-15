package com.group4bistro.persistence.jpa;

import com.group4bistro.domain.menu.MenuCategory;
import com.group4bistro.domain.menu.MenuComponent;
import com.group4bistro.domain.menu.MenuItem;
import com.group4bistro.domain.order.BaseOrderItem;
import com.group4bistro.domain.order.ExtraCheese;
import com.group4bistro.domain.order.MakeItCombo;
import com.group4bistro.domain.order.Order;
import com.group4bistro.domain.order.OrderBuilder;
import com.group4bistro.domain.order.OrderItem;
import com.group4bistro.persistence.MenuRepository;
import com.group4bistro.persistence.OrderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Runs against the real H2 database from the dev profile.
 */
@SpringBootTest(properties = "bistro.demo.enabled=false")
public class JpaPersistenceTests {

    @Autowired
    private MenuRepository menuRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private MenuCategoryJpaRepository categoryRows;

    @Autowired
    private MenuItemJpaRepository itemRows;

    @Test
    public void springUsesTheDatabaseRepositories() {
        assertInstanceOf(JpaMenuRepository.class, menuRepository);
        assertInstanceOf(JpaOrderRepository.class, orderRepository);
    }

    @Test
    public void menuIsSeededIntoTheDatabaseAndRebuiltAsATree() {
        MenuCategory menu = menuRepository.getMenu();

        assertEquals(13, itemRows.count());
        assertTrue(categoryRows.count() > 1);
        assertEquals(13, menu.countItems());

        MenuComponent mains = menu.getChildren().get(1);
        assertEquals("Mains", mains.getName());
        assertEquals("Pasta", mains.getChildren().get(0).getName());

        MenuItem salmon = menuRepository.findItemById("M204").orElseThrow();
        assertEquals("Grilled Salmon", salmon.getName());
        assertEquals("Main line", salmon.getStation());
    }

    @Test
    public void decoratedOrderSurvivesARoundTrip() {
        MenuItem burger = menuRepository.findItemById("M203").orElseThrow();
        MenuItem lemonade = menuRepository.findItemById("B401").orElseThrow();
        OrderItem burgerWithExtras = new MakeItCombo(new ExtraCheese(new BaseOrderItem(burger)));
        Order original = new Order("TEST-1", 5, "Alex", List.of(burgerWithExtras, new BaseOrderItem(lemonade)), "No onions");

        orderRepository.save(original);
        Order loaded = orderRepository.findById("TEST-1").orElseThrow();

        assertEquals(original.getTableNumber(), loaded.getTableNumber());
        assertEquals(original.getCustomerName(), loaded.getCustomerName());
        assertEquals(original.getNotes(), loaded.getNotes());
        assertEquals(2, loaded.getItems().size());
        assertEquals(burgerWithExtras.getDescription(), loaded.getItems().get(0).getDescription());
        assertEquals(burgerWithExtras.getPrice(), loaded.getItems().get(0).getPrice(), 0.001);
        assertEquals(original.getSubtotal(), loaded.getSubtotal(), 0.001);
    }

    @Test
    public void savingAgainReplacesTheOrderLines() {
        MenuItem soup = menuRepository.findItemById("S103").orElseThrow();
        MenuItem cake = menuRepository.findItemById("D301").orElseThrow();
        orderRepository.save(new Order("TEST-2", 2, "Kim", List.of(new BaseOrderItem(soup), new BaseOrderItem(cake)), ""));
        orderRepository.save(new Order("TEST-2", 2, "Kim", List.of(new BaseOrderItem(cake)), ""));

        Order loaded = orderRepository.findById("TEST-2").orElseThrow();
        assertEquals(1, loaded.getItems().size());
        assertEquals("Chocolate Lava Cake", loaded.getItems().get(0).getDescription());
    }

    @Test
    public void findAllReturnsOrdersInPlacingOrder() {
        MenuItem water = menuRepository.findItemById("B403").orElseThrow();
        orderRepository.save(new Order("TEST-3", 1, "", List.of(new BaseOrderItem(water)), ""));
        orderRepository.save(new Order("TEST-4", 1, "", List.of(new BaseOrderItem(water)), ""));

        List<String> ids = orderRepository.findAll().stream().map(Order::getId).toList();
        assertTrue(ids.indexOf("TEST-3") < ids.indexOf("TEST-4"));
    }

    @Test
    public void sentTimeIsStoredAndClearedWithTheOrder() {
        MenuItem water = menuRepository.findItemById("B403").orElseThrow();
        orderRepository.save(new Order("TEST-5", 1, "", List.of(new BaseOrderItem(water)), ""));
        Instant sent = Instant.now().truncatedTo(ChronoUnit.MICROS);

        orderRepository.saveSentAt("TEST-5", sent);
        assertEquals(sent, orderRepository.findSentTimes().get("TEST-5"));

        orderRepository.saveSentAt("TEST-5", null);
        assertFalse(orderRepository.findSentTimes().containsKey("TEST-5"));
    }

    @Test
    public void nextOrderNumberSkipsNumbersThatStoredOrdersUse() {
        MenuItem water = menuRepository.findItemById("B403").orElseThrow();
        int number = orderRepository.nextOrderNumber();
        orderRepository.save(new Order(OrderBuilder.idFor(number + 1), 1, "", List.of(new BaseOrderItem(water)), ""));
        orderRepository.save(new Order(OrderBuilder.idFor(number + 2), 1, "", List.of(new BaseOrderItem(water)), ""));

        assertEquals(number + 3, orderRepository.nextOrderNumber());
    }

    @Test
    public void nextOrderNumberIsUniqueAcrossConnections() throws Exception {
        ExecutorService copies = Executors.newFixedThreadPool(4);
        try {
            List<Future<Integer>> numbers = new ArrayList<>();
            for (int i = 0; i < 80; i++) {
                numbers.add(copies.submit(orderRepository::nextOrderNumber));
            }
            Set<Integer> distinct = new HashSet<>();
            for (Future<Integer> number : numbers) {
                distinct.add(number.get(10, TimeUnit.SECONDS));
            }
            assertEquals(80, distinct.size());
        } finally {
            copies.shutdownNow();
        }
    }

    @Test
    public void highestOrderNumberIgnoresIdsInAnotherFormat() {
        MenuItem water = menuRepository.findItemById("B403").orElseThrow();
        orderRepository.save(new Order("ORD-987654", 1, "", List.of(new BaseOrderItem(water)), ""));
        orderRepository.save(new Order("TEST-6", 1, "", List.of(new BaseOrderItem(water)), ""));

        assertEquals(987654, orderRepository.findHighestOrderNumber());
    }
}
