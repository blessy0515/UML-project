/**
 * Abstract class representing a Payment.
 * Demonstrates Inheritance and Polymorphism (via abstract method processPayment).
 */
public abstract class Payment {
    private double amount;
    private String paymentId;
    private String status;

    // Constructor
    public Payment(double amount, String paymentId) {
        this.amount = amount;
        this.paymentId = paymentId;
        this.status = "PENDING";
    }

    // Getters and Setters
    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Abstract method to process payment (Polymorphism).
     * Different payment methods (UPI, Card) will implement their own validation.
     */
    public abstract boolean processPayment();
}
