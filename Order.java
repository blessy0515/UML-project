import java.util.ArrayList;

/**
 * Represents an Order placed by a Customer.
 * Contains composition relations with Customer, CartItem, and Payment.
 */
public class Order {
    private int orderId;
    private Customer customer;
    private ArrayList<CartItem> items;
    private double totalAmount;
    private Payment payment;
    private String status;

    // Constructor
    public Order(int orderId, Customer customer, ArrayList<CartItem> cartItems, double totalAmount, Payment payment) {
        this.orderId = orderId;
        this.customer = customer;
        // Deep copy the cart items so that clearing the cart doesn't erase order history
        this.items = new ArrayList<>();
        for (CartItem item : cartItems) {
            this.items.add(new CartItem(item.getFoodItem(), item.getQuantity()));
        }
        this.totalAmount = totalAmount;
        this.payment = payment;
        this.status = "PLACED";
    }

    // Getters and Setters
    public int getOrderId() {
        return orderId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public ArrayList<CartItem> getItems() {
        return items;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Generates and prints the receipt/bill for this order.
     */
    public void generateBill() {
        System.out.println("\n==========================================");
        System.out.println("            DELICIOUS BITES INVOICE       ");
        System.out.println("==========================================");
        System.out.printf("Order ID:   #%05d\n", orderId);
        System.out.printf("Customer:   %s\n", customer.getName());
        System.out.printf("Phone:      %s\n", customer.getPhoneNumber());
        System.out.println("------------------------------------------");
        System.out.printf("%-20s %-5s %-8s %-8s\n", "Item Name", "Qty", "Price", "Subtotal");
        System.out.println("------------------------------------------");
        for (CartItem item : items) {
            System.out.printf("%-20.20s %-5d ₹%-7.2f ₹%-7.2f\n", 
                    item.getFoodItem().getName(), 
                    item.getQuantity(), 
                    item.getFoodItem().getPrice(), 
                    item.getSubtotal());
        }
        System.out.println("------------------------------------------");
        System.out.printf("Total Amount:                         ₹%.2f\n", totalAmount);
        System.out.println("==========================================");
        System.out.println("Payment Details:");
        String payMethod = (payment instanceof UPIPayment) ? "UPI" : "Card";
        System.out.printf("  Method:       %s\n", payMethod);
        System.out.printf("  Reference ID: %s\n", payment.getPaymentId());
        System.out.printf("  Payment Status: %s\n", payment.getStatus());
        System.out.printf("  Order Status:   %s\n", status);
        System.out.println("==========================================");
        System.out.println("        Thank you for ordering with us!   ");
        System.out.println("==========================================\n");
    }

    /**
     * Serializes Order to JSON format.
     */
    public String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{")
          .append("\"orderId\":").append(orderId).append(",")
          .append("\"totalAmount\":").append(totalAmount).append(",")
          .append("\"status\":\"").append(status).append("\",")
          .append("\"paymentMethod\":\"").append(payment instanceof UPIPayment ? "UPI" : "Card").append("\",")
          .append("\"paymentId\":\"").append(payment.getPaymentId()).append("\",")
          .append("\"paymentStatus\":\"").append(payment.getStatus()).append("\",")
          .append("\"items\":[");
        for (int i = 0; i < items.size(); i++) {
            sb.append(items.get(i).toJson());
            if (i < items.size() - 1) {
                sb.append(",");
            }
        }
        sb.append("]}");
        return sb.toString();
    }
}
