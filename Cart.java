import java.util.ArrayList;

/**
 * Represents a Customer's Shopping Cart.
 * Demonstrates the use of ArrayList to manage data dynamically.
 */
public class Cart {
    private ArrayList<CartItem> items;

    // Constructor
    public Cart() {
        this.items = new ArrayList<>();
    }

    /**
     * Adds an item to the cart. If the item already exists, updates its quantity.
     * Overloaded method helper or logic showing robust data handling.
     */
    public void addItem(FoodItem foodItem, int quantity) {
        for (CartItem item : items) {
            if (item.getFoodItem().getId() == foodItem.getId()) {
                item.setQuantity(item.getQuantity() + quantity);
                return;
            }
        }
        items.add(new CartItem(foodItem, quantity));
    }

    /**
     * Removes an item from the cart by Food Item ID.
     */
    public boolean removeItem(int foodItemId) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getFoodItem().getId() == foodItemId) {
                items.remove(i);
                return true;
            }
        }
        return false;
    }

    /**
     * Updates quantity of an item in the cart.
     */
    public boolean updateQuantity(int foodItemId, int quantity) {
        if (quantity <= 0) {
            return removeItem(foodItemId);
        }
        for (CartItem item : items) {
            if (item.getFoodItem().getId() == foodItemId) {
                item.setQuantity(quantity);
                return true;
            }
        }
        return false;
    }

    /**
     * Calculates the total price of all items in the cart.
     */
    public double getTotalPrice() {
        double total = 0.0;
        for (CartItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    /**
     * Clears all items in the cart.
     */
    public void clear() {
        items.clear();
    }

    /**
     * Checks if the cart is empty.
     */
    public boolean isEmpty() {
        return items.isEmpty();
    }

    /**
     * Gets the list of items in the cart.
     */
    public ArrayList<CartItem> getItems() {
        return items;
    }

    /**
     * Prints the cart contents.
     */
    public void displayCart() {
        if (items.isEmpty()) {
            System.out.println("Your cart is empty.");
            return;
        }
        System.out.println("\n--- Your Shopping Cart ---");
        for (CartItem item : items) {
            System.out.println(item);
        }
        System.out.printf("Total Amount: ₹%.2f\n", getTotalPrice());
        System.out.println("--------------------------");
    }

    /**
     * Serializes Cart to JSON format.
     */
    public String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"items\":[");
        for (int i = 0; i < items.size(); i++) {
            sb.append(items.get(i).toJson());
            if (i < items.size() - 1) {
                sb.append(",");
            }
        }
        sb.append(String.format("],\"totalPrice\":%.2f}", getTotalPrice()));
        return sb.toString();
    }
}
