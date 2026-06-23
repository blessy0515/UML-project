/**
 * Represents UPI Payment (Google Pay, PhonePe, Paytm, etc.).
 * Demonstrates Inheritance (extends Payment) and Polymorphism (overrides processPayment).
 */
public class UPIPayment extends Payment {
    private String upiId;

    // Constructor
    public UPIPayment(double amount, String paymentId, String upiId) {
        super(amount, paymentId);
        this.upiId = upiId;
    }

    /**
     * Polymorphic implementation of processPayment.
     * Simulates basic verification of UPI ID format (must contain '@').
     */
    @Override
    public boolean processPayment() {
        System.out.println("Processing UPI Payment of ₹" + getAmount() + "...");
        
        // Simple mock validation: UPI ID must contain '@'
        if (upiId != null && upiId.contains("@")) {
            setStatus("COMPLETED");
            System.out.println("UPI Payment Successful! Transaction Reference: " + getPaymentId());
            return true;
        } else {
            setStatus("FAILED");
            System.out.println("UPI Payment Failed! Invalid UPI ID format.");
            return false;
        }
    }
}
