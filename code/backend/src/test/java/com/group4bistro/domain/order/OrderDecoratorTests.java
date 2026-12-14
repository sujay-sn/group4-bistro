package com.group4bistro.domain.order;

import com.group4bistro.domain.menu.MainCourseFactory;
import com.group4bistro.domain.menu.MenuItem;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class OrderDecoratorTests {

    private final MenuItem burger = new MainCourseFactory()
            .createItem("M203", "Classic Cheeseburger", "", 15.25, false);

    @Test
    public void plainItemUsesTheMenuNameAndPrice() {
        OrderItem item = new BaseOrderItem(burger);
        assertEquals("Classic Cheeseburger", item.getDescription());
        assertEquals(15.25, item.getPrice(), 0.001);
    }

    @Test
    public void stackedAddOnsExtendDescriptionAndPrice() {
        OrderItem item = new MakeItCombo(new ExtraCheese(new BaseOrderItem(burger)));
        assertEquals("Classic Cheeseburger + Extra Cheese + Combo", item.getDescription());
        assertEquals(21.25, item.getPrice(), 0.001);
    }

    @Test
    public void sameAddOnCanBeAppliedTwice() {
        OrderItem item = new ExtraSpicy(new ExtraSpicy(new BaseOrderItem(burger)));
        assertEquals("Classic Cheeseburger + Extra Spicy + Extra Spicy", item.getDescription());
        assertEquals(16.75, item.getPrice(), 0.001);
    }

    @Test
    public void addOnCodesMapToTheirDecorators() {
        OrderItem item = AddOn.fromCode("extra_cheese").applyTo(new BaseOrderItem(burger));
        assertInstanceOf(ExtraCheese.class, item);
    }

    @Test
    public void addOnLabelsAndPricesMatchTheirDecorators() {
        for (AddOn addOn : AddOn.values()) {
            OrderItem item = addOn.applyTo(new BaseOrderItem(burger));
            assertEquals("Classic Cheeseburger + " + addOn.getLabel(), item.getDescription());
            assertEquals(15.25 + addOn.getPrice(), item.getPrice(), 0.001);
        }
    }

    @Test
    public void unknownAddOnCodeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> AddOn.fromCode("GOLD_LEAF"));
    }

    @Test
    public void eachAddOnNamesItself() {
        AddOnDecorator combo = new MakeItCombo(new ExtraCheese(new BaseOrderItem(burger)));
        assertEquals("Combo", combo.getLabel());
        assertEquals("Extra Cheese", ((AddOnDecorator) combo.getWrapped()).getLabel());
    }
}
