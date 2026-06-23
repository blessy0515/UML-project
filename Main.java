import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;
import java.util.UUID;

/**
 * Main class that runs the menu-driven Online Food Ordering System.
 * Handles the User Interface, Session Management, and Input Validation.
 */
public class Main {
    static ArrayList<FoodItem> menu = new ArrayList<>();
    static ArrayList<Customer> customerDatabase = new ArrayList<>();
    static ArrayList<Order> orderDatabase = new ArrayList<>();
    
    static Customer loggedInCustomer = null;
    static Cart currentCart = new Cart();
    static Scanner scanner = new Scanner(System.in);
    static int orderIdCounter = 1001;

    public static void main(String[] args) {
        initializeMockMenu();
        initializeMockCustomers();

        // Start the WebServer in a background thread
        WebServer webServer = new WebServer(8080);
        Thread serverThread = new Thread(webServer::start);
        serverThread.setDaemon(true); // Allow JVM to exit when CLI menu exits
        serverThread.start();

        System.out.println("==========================================");
        System.out.println("      WELCOME TO DELICIOUS BITES!         ");
        System.out.println("==========================================");

        boolean running = true;
        while (running) {
            if (loggedInCustomer == null) {
                running = showAuthMenu();
            } else {
                running = showCustomerMenu();
            }
        }
        System.out.println("\nThank you for using Delicious Bites. Goodbye!");
    }

    /**
     * Initializes the system with some delicious mock food items (Veg & Non-Veg).
     */
    private static void initializeMockMenu() {
        menu.add(new VegFoodItem(1, "Margherita Pizza", 746.17));
        menu.add(new VegFoodItem(2, "Paneer Butter Masala", 787.67));
        menu.add(new VegFoodItem(3, "Veg Spring Rolls", 414.17));
        menu.add(new VegFoodItem(4, "Garlic Bread", 289.67));
        menu.add(new NonVegFoodItem(5, "Chicken Tikka Masala", 995.17));
        menu.add(new NonVegFoodItem(6, "Pepperoni Pizza", 912.17));
        menu.add(new NonVegFoodItem(7, "Beef Burger", 663.17));
        menu.add(new NonVegFoodItem(8, "Butter Chicken", 1036.67));
    }

    /**
     * Pre-registers a customer for testing convenience.
     */
    private static void initializeMockCustomers() {
        customerDatabase.add(new Customer("john", "password123", "John Doe", "9876543210"));
        customerDatabase.add(new Customer("jane", "pass321", "Jane Smith", "9812345678"));
    }

    /**
     * Menu displayed when no user is logged in.
     */
    private static boolean showAuthMenu() {
        System.out.println("\n--- Authentication Menu ---");
        System.out.println("1. Customer Login");
        System.out.println("2. Customer Register");
        System.out.println("3. Exit System");
        System.out.print("Enter your choice: ");

        int choice = readIntegerInput();
        switch (choice) {
            case 1:
                loginCustomer();
                break;
            case 2:
                registerCustomer();
                break;
            case 3:
                return false;
            default:
                System.out.println("Invalid choice. Please select between 1 and 3.");
        }
        return true;
    }

    /**
     * Menu displayed when a customer is logged in.
     */
    private static boolean showCustomerMenu() {
        System.out.println("\n--- Welcome, " + loggedInCustomer.getName() + " ---");
        System.out.println("1. View Food Menu");
        System.out.println("2. Add Food Item to Cart");
        System.out.println("3. View Cart");
        System.out.println("4. Update/Remove Item in Cart");
        System.out.println("5. Place Order");
        System.out.println("6. View Order Status & Bill History");
        System.out.println("7. Logout");
        System.out.print("Enter your choice: ");

        int choice = readIntegerInput();
        switch (choice) {
            case 1:
                displayMenu();
                break;
            case 2:
                addItemToCart();
                break;
            case 3:
                currentCart.displayCart();
                break;
            case 4:
                updateCartItem();
                break;
            case 5:
                placeOrder();
                break;
            case 6:
                viewOrderStatusAndHistory();
                break;
            case 7:
                System.out.println("Logging out from " + loggedInCustomer.getName() + "...");
                loggedInCustomer = null;
                currentCart.clear(); // Clear cart on logout for safety
                break;
            default:
                System.out.println("Invalid choice. Please select between 1 and 7.");
        }
        return true;
    }

    /**
     * Registers a new customer into the database with validations.
     */
    private static void registerCustomer() {
        System.out.println("\n--- Customer Registration ---");
        System.out.print("Enter Name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }

        System.out.print("Enter Phone Number: ");
        String phone = scanner.nextLine().trim();
        // Validation: phone must be numeric and length > 5
        if (phone.isEmpty() || !phone.matches("\\d+")) {
            System.out.println("Registration Failed: Phone number must be numeric.");
            return;
        }

        System.out.print("Enter Username: ");
        String username = scanner.nextLine().trim().toLowerCase();
        if (username.isEmpty()) {
            System.out.println("Username cannot be empty.");
            return;
        }

        // Check if username already exists
        for (Customer c : customerDatabase) {
            if (c.getUsername().equals(username)) {
                System.out.println("Registration Failed: Username is already taken.");
                return;
            }
        }

        System.out.print("Enter Password: ");
        String password = scanner.nextLine().trim();
        if (password.length() < 4) {
            System.out.println("Registration Failed: Password must be at least 4 characters.");
            return;
        }

        Customer newCustomer = new Customer(username, password, name, phone);
        customerDatabase.add(newCustomer);
        System.out.println("Registration Successful! You can now log in.");
    }

    /**
     * Authenticates existing customer.
     */
    private static void loginCustomer() {
        System.out.println("\n--- Customer Login ---");
        System.out.print("Enter Username: ");
        String username = scanner.nextLine().trim().toLowerCase();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine().trim();

        for (Customer customer : customerDatabase) {
            if (customer.getUsername().equals(username)) {
                if (customer.checkPassword(password)) {
                    loggedInCustomer = customer;
                    currentCart = new Cart(); // New active cart
                    System.out.println("Login Successful! Welcome back, " + customer.getName() + ".");
                    return;
                } else {
                    System.out.println("Login Failed: Incorrect password.");
                    return;
                }
            }
        }
        System.out.println("Login Failed: Username not found.");
    }

    /**
     * Displays all available food items using polymorphism.
     */
    private static void displayMenu() {
        System.out.println("\n========== FOOD MENU ==========");
        for (FoodItem item : menu) {
            System.out.println(item.getDetails());
        }
        System.out.println("===============================");
    }

    /**
     * Adds an item to the shopping cart.
     */
    private static void addItemToCart() {
        displayMenu();
        System.out.print("Enter Food Item ID to add: ");
        int itemId = readIntegerInput();

        FoodItem selectedItem = findFoodItemById(itemId);
        if (selectedItem == null) {
            System.out.println("Item not found in menu.");
            return;
        }

        System.out.print("Enter Quantity: ");
        int quantity = readIntegerInput();
        if (quantity <= 0) {
            System.out.println("Quantity must be greater than 0.");
            return;
        }

        currentCart.addItem(selectedItem, quantity);
        System.out.println(quantity + " x " + selectedItem.getName() + " added to cart.");
    }

    /**
     * Updates the quantity of a cart item, or removes it.
     */
    private static void updateCartItem() {
        if (currentCart.isEmpty()) {
            System.out.println("Your cart is empty.");
            return;
        }
        currentCart.displayCart();

        System.out.print("Enter Food Item ID to update/remove: ");
        int itemId = readIntegerInput();

        CartItem existingItem = null;
        for (CartItem ci : currentCart.getItems()) {
            if (ci.getFoodItem().getId() == itemId) {
                existingItem = ci;
                break;
            }
        }

        if (existingItem == null) {
            System.out.println("Item not found in your cart.");
            return;
        }

        System.out.print("Enter new quantity (Enter 0 to remove): ");
        int quantity = readIntegerInput();

        if (quantity < 0) {
            System.out.println("Quantity cannot be negative.");
            return;
        }

        boolean updated = currentCart.updateQuantity(itemId, quantity);
        if (updated) {
            if (quantity == 0) {
                System.out.println("Item removed from cart.");
            } else {
                System.out.println("Cart updated successfully.");
            }
        } else {
            System.out.println("Failed to update cart.");
        }
    }

    /**
     * Performs checkout and places the order.
     */
    private static void placeOrder() {
        if (currentCart.isEmpty()) {
            System.out.println("Your cart is empty. Add food items before placing an order.");
            return;
        }

        System.out.println("\n--- Order Checkout ---");
        currentCart.displayCart();

        System.out.println("Select Payment Method:");
        System.out.println("1. UPI Payment");
        System.out.println("2. Debit/Credit Card Payment");
        System.out.print("Choose payment option: ");
        int payChoice = readIntegerInput();

        Payment payment = null;
        double amount = currentCart.getTotalPrice();
        String transactionId = UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        if (payChoice == 1) {
            System.out.print("Enter UPI ID (e.g., name@okaxis): ");
            String upiId = scanner.nextLine().trim();
            payment = new UPIPayment(amount, transactionId, upiId);
        } else if (payChoice == 2) {
            System.out.print("Enter 16-digit Card Number: ");
            String cardNum = scanner.nextLine().trim();
            System.out.print("Enter Expiry Date (MM/YY): ");
            String expiry = scanner.nextLine().trim();
            payment = new CardPayment(amount, transactionId, cardNum, expiry);
        } else {
            System.out.println("Invalid payment option. Checkout cancelled.");
            return;
        }

        // Process payment (Polymorphic call)
        boolean paymentSuccess = payment.processPayment();
        if (paymentSuccess) {
            Order order = new Order(orderIdCounter++, loggedInCustomer, currentCart.getItems(), amount, payment);
            orderDatabase.add(order);
            currentCart.clear();
            System.out.println("\nOrder placed successfully!");
            order.generateBill();
        } else {
            System.out.println("Order placement failed due to payment issues.");
        }
    }

    /**
     * Displays all orders placed by the current logged-in customer and allows checking details.
     */
    private static void viewOrderStatusAndHistory() {
        ArrayList<Order> customerOrders = new ArrayList<>();
        for (Order o : orderDatabase) {
            if (o.getCustomer().getUsername().equals(loggedInCustomer.getUsername())) {
                customerOrders.add(o);
            }
        }

        if (customerOrders.isEmpty()) {
            System.out.println("You have not placed any orders yet.");
            return;
        }

        // Dynamically simulate status changes for demonstration
        simulateOrderStatusUpdates(customerOrders);

        System.out.println("\n--- Your Order History ---");
        System.out.printf("%-10s %-12s %-10s %-12s\n", "Order ID", "Total Amount", "Pay Status", "Order Status");
        System.out.println("--------------------------------------------------");
        for (Order o : customerOrders) {
            System.out.printf("#%-9d ₹%-11.2f %-10s %-12s\n", 
                    o.getOrderId(), 
                    o.getTotalAmount(), 
                    o.getPayment().getStatus(), 
                    o.getStatus());
        }
        System.out.println("--------------------------------------------------");
        System.out.print("Enter Order ID to view full invoice/bill (or 0 to return): ");
        int viewId = readIntegerInput();
        if (viewId == 0) return;

        boolean found = false;
        for (Order o : customerOrders) {
            if (o.getOrderId() == viewId) {
                o.generateBill();
                found = true;
                break;
            }
        }
        if (!found) {
            System.out.println("Order ID not found in your history.");
        }
    }

    /**
     * Simulates simple background advancement of order status between checks.
     * Order goes: PLACED -> PREPARING -> OUT_FOR_DELIVERY -> DELIVERED.
     */
    private static void simulateOrderStatusUpdates(ArrayList<Order> customerOrders) {
        for (Order o : customerOrders) {
            if (o.getStatus().equals("PLACED")) {
                o.setStatus("PREPARING");
            } else if (o.getStatus().equals("PREPARING")) {
                o.setStatus("OUT_FOR_DELIVERY");
            } else if (o.getStatus().equals("OUT_FOR_DELIVERY")) {
                o.setStatus("DELIVERED");
            }
        }
    }

    /**
     * Helper to search for a FoodItem in the menu by ID.
     */
    private static FoodItem findFoodItemById(int id) {
        for (FoodItem item : menu) {
            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }

    /**
     * Helper method to safely read integer input and prevent infinite loops / crashes.
     */
    private static int readIntegerInput() {
        while (true) {
            try {
                int input = scanner.nextInt();
                scanner.nextLine(); // consume newline
                return input;
            } catch (InputMismatchException e) {
                System.out.print("Invalid input. Please enter a valid number: ");
                scanner.nextLine(); // clear buffer
            }
        }
    }
}
