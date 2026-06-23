/**
 * Represents a Vegetarian Food Item.
 * Demonstrates Inheritance (extends FoodItem) and Polymorphism (overriding abstract methods).
 */
public class VegFoodItem extends FoodItem {

    public VegFoodItem(int id, String name, double price) {
        super(id, name, price);
    }

    /**
     * Polymorphic implementation of the abstract method.
     */
    @Override
    public String getCategorySymbol() {
        return "🟢 Veg";
    }

    /**
     * Overrides the getDetails method to append specific vegetarian info.
     */
    @Override
    public String getDetails() {
        return super.getDetails() + " (Vegetarian)";
    }
}
