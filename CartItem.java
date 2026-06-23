/**
 * Helper class that represents an item in a shopping cart.
 * Shows Association / Composition (a CartItem contains a FoodItem and its quantity).
 */
public class CartItem {
    private FoodItem foodItem;
    private int quantity;

    // Constructor
    public CartItem(FoodItem foodItem, int quantity) {
        this.foodItem = foodItem;
        this.quantity = quantity;
    }

    // Getters and Setters
    public FoodItem getFoodItem() {
        return foodItem;
    }

    public void setFoodItem(FoodItem foodItem) {
        this.foodItem = foodItem;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    /**
     * Calculates the subtotal for this item (Price * Quantity).
     */
    public double getSubtotal() {
        return foodItem.getPrice() * quantity;
    }

    @Override
    public String toString() {
        return String.format("%-25s x%-3d ₹%-8.2f (Subtotal: ₹%.2f)", 
                foodItem.getName(), quantity, foodItem.getPrice(), getSubtotal());
    }

    /**
     * Serializes CartItem to JSON format.
     */
    public String toJson() {
        return String.format("{\"foodItem\":%s,\"quantity\":%d,\"subtotal\":%.2f}", 
                foodItem.toJson(), quantity, getSubtotal());
    }
}
