/**
 * Represents a Non-Vegetarian Food Item.
 * Demonstrates Inheritance (extends FoodItem) and Polymorphism (overriding abstract methods).
 */
public class NonVegFoodItem extends FoodItem {

    public NonVegFoodItem(int id, String name, double price) {
        super(id, name, price);
    }

    /**
     * Polymorphic implementation of the abstract method.
     */
    @Override
    public String getCategorySymbol() {
        return "🔴 Non-Veg";
    }

    /**
     * Overrides the getDetails method to append non-vegetarian specific info.
     */
    @Override
    public String getDetails() {
        return super.getDetails() + " (Non-Vegetarian)";
    }
}
