package edu.neu.csye6300.domain.menu;

/**
 * Builds the restaurant's default menu.
 *
 * Every dish is created through a MenuItemFactory (Factory Method) and placed
 * into a tree of MenuCategory objects (Composite). Mains has nested
 * sub-categories to show that the tree can be any depth.
 *
 * Milestone 1 keeps the menu in memory. In Milestone 2 this seed data moves
 * into the database, and the seeder only runs when the database is empty.
 */
public class MenuSeeder {

    public MenuCategory buildDefaultMenu() {
        MenuItemFactory starters = new StarterFactory();
        MenuItemFactory mains = new MainCourseFactory();
        MenuItemFactory desserts = new DessertFactory();
        MenuItemFactory beverages = new BeverageFactory();

        MenuCategory root = new MenuCategory("MENU", "Group 4 Bistro", "Full restaurant menu");

        MenuCategory starterCategory = new MenuCategory("C-STARTERS", "Starters", "Small plates to share");
        starterCategory.add(starters.createItem("S101", "Garlic Bread", "Toasted ciabatta with garlic herb butter", 6.50, true));
        starterCategory.add(starters.createItem("S102", "Chicken Wings", "Six wings tossed in buffalo sauce", 9.75, false));
        starterCategory.add(starters.createItem("S103", "Tomato Basil Soup", "Slow-cooked tomatoes with fresh basil", 7.25, true));

        MenuCategory pasta = new MenuCategory("C-PASTA", "Pasta", "Fresh pasta dishes");
        pasta.add(mains.createItem("M201", "Spaghetti Bolognese", "Beef ragu with parmesan", 16.50, false));
        pasta.add(mains.createItem("M202", "Penne Arrabbiata", "Spicy tomato and garlic sauce", 14.00, true));

        MenuCategory grill = new MenuCategory("C-GRILL", "From the Grill", "Cooked to order");
        grill.add(mains.createItem("M203", "Classic Cheeseburger", "Beef patty, cheddar, house sauce, fries", 15.25, false));
        grill.add(mains.createItem("M204", "Grilled Salmon", "Atlantic salmon with lemon butter and greens", 22.00, false));

        MenuCategory mainCategory = new MenuCategory("C-MAINS", "Mains", "Hearty plates");
        mainCategory.add(pasta);
        mainCategory.add(grill);
        mainCategory.add(mains.createItem("M205", "Paneer Tikka Masala", "Grilled paneer in a creamy tomato curry with rice", 17.50, true));

        MenuCategory dessertCategory = new MenuCategory("C-DESSERTS", "Desserts", "Something sweet");
        dessertCategory.add(desserts.createItem("D301", "Chocolate Lava Cake", "Warm cake with a molten center", 8.50, true));
        dessertCategory.add(desserts.createItem("D302", "New York Cheesecake", "Classic baked cheesecake with berry compote", 7.75, true));

        MenuCategory beverageCategory = new MenuCategory("C-BEVERAGES", "Beverages", "Hot and cold drinks");
        beverageCategory.add(beverages.createItem("B401", "Fresh Lemonade", "Squeezed in house", 4.50, true));
        beverageCategory.add(beverages.createItem("B402", "Iced Latte", "Double espresso over ice", 5.25, true));
        beverageCategory.add(beverages.createItem("B403", "Sparkling Water", "500 ml bottle", 3.00, true));

        root.add(starterCategory);
        root.add(mainCategory);
        root.add(dessertCategory);
        root.add(beverageCategory);
        return root;
    }
}
