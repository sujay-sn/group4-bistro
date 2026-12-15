package com.group4bistro.domain.order;

import com.group4bistro.domain.menu.BeverageFactory;
import org.junit.jupiter.api.Test;

import java.util.OptionalInt;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class OrderBuilderTests {

    private final OrderItem lemonade = new BaseOrderItem(
            new BeverageFactory().createItem("B401", "Fresh Lemonade", "", 4.50, true));

    @Test
    public void buildsAnOrderFromEveryPart() {
        Order order = new OrderBuilder()
                .forTable(5)
                .customer("Alex")
                .addItem(lemonade)
                .addItem(new ExtraCheese(lemonade))
                .notes("No ice")
                .build();
        assertTrue(order.getId().matches("ORD-\\d{4,}"));
        assertEquals(5, order.getTableNumber());
        assertEquals("Alex", order.getCustomerName());
        assertEquals("No ice", order.getNotes());
        assertEquals(2, order.getItems().size());
        assertEquals(10.50, order.getSubtotal(), 0.001);
    }

    @Test
    public void customerAndNotesAreOptional() {
        Order order = new OrderBuilder().forTable(1).addItem(lemonade).build();
        assertEquals("", order.getCustomerName());
        assertEquals("", order.getNotes());
    }

    @Test
    public void eachOrderGetsANewId() {
        Order first = new OrderBuilder().forTable(1).addItem(lemonade).build();
        Order second = new OrderBuilder().forTable(1).addItem(lemonade).build();
        assertNotEquals(first.getId(), second.getId());
    }

    @Test
    public void numberedByTakesTheNumberFromTheGivenSource() {
        Order order = new OrderBuilder().numberedBy(() -> 4321).forTable(1).addItem(lemonade).build();
        assertEquals("ORD-4321", order.getId());
    }

    @Test
    public void aBuildThatFailsTakesNoNumber() {
        AtomicInteger taken = new AtomicInteger();
        OrderBuilder empty = new OrderBuilder().numberedBy(taken::incrementAndGet).forTable(1);

        assertThrows(IllegalArgumentException.class, empty::build);
        assertEquals(0, taken.get());
    }

    @Test
    public void idForPutsThePrefixOnANumber() {
        assertEquals("ORD-1001", OrderBuilder.idFor(1001));
        assertEquals(OptionalInt.of(1001), OrderBuilder.numberOf(OrderBuilder.idFor(1001)));
    }

    @Test
    public void numberOfReadsTheNumberInAnOrderId() {
        assertEquals(OptionalInt.of(1004), OrderBuilder.numberOf("ORD-1004"));
        assertEquals(OptionalInt.empty(), OrderBuilder.numberOf("TEST-1"));
        assertEquals(OptionalInt.empty(), OrderBuilder.numberOf("ORD-x"));
        assertEquals(OptionalInt.empty(), OrderBuilder.numberOf(null));
    }

    @Test
    public void rejectsAnOrderWithNoItems() {
        assertThrows(IllegalArgumentException.class, () -> new OrderBuilder().forTable(2).build());
    }

    @Test
    public void rejectsAMissingOrInvalidTable() {
        assertThrows(IllegalArgumentException.class, () -> new OrderBuilder().addItem(lemonade).build());
        assertThrows(IllegalArgumentException.class,
                () -> new OrderBuilder().forTable(-3).addItem(lemonade).build());
    }
}
