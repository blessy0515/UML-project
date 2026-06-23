/**
 * Abstract class representing a generic Food Item.
 * Demonstrates the concept of Encapsulation (private fields with public getters/setters)
 * and serves as the parent class for Inheritance.
 */
public abstract class FoodItem {
    // Encapsulated fields
    private int id;
    private String name;
    private double price;

    // Constructor to initialize food item
    public FoodItem(int id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    // Getter and Setter methods (Encapsulation)
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    /**
     * Abstract method to get the category symbol (Polymorphism).
     * Subclasses VegFoodItem and NonVegFoodItem will override this to return Veg or Non-Veg tags.
     */
    public abstract String getCategorySymbol();

    /**
     * Helper method to print food details.
     * Combines category symbol, id, name, and price.
     */
    public String getDetails() {
        return String.format("%s [ID: %03d] %-20s - ₹%.2f", getCategorySymbol(), id, name, price);
    }

    /**
     * Serializes FoodItem to JSON format.
     */
    public String toJson() {
        return String.format("{\"id\":%d,\"name\":\"%s\",\"price\":%.2f,\"category\":\"%s\",\"isVeg\":%b}",
                id, name, price, getCategorySymbol(), (this instanceof VegFoodItem));
    }
}
