/**
 * Represents Card Payment (Debit/Credit).
 * Demonstrates Inheritance (extends Payment) and Polymorphism (overrides processPayment).
 */
public class CardPayment extends Payment {
    private String cardNumber;
    private String expiryDate;

    // Constructor
    public CardPayment(double amount, String paymentId, String cardNumber, String expiryDate) {
        super(amount, paymentId);
        this.cardNumber = cardNumber;
        this.expiryDate = expiryDate;
    }

    /**
     * Polymorphic implementation of processPayment.
     * Simulates basic verification of card length and date format.
     */
    @Override
    public boolean processPayment() {
        System.out.println("Processing Card Payment of ₹" + getAmount() + "...");
        
        // Simple mock validation: card number must be 16 digits and expiry contains a slash
        if (cardNumber != null && cardNumber.length() == 16 && expiryDate != null && expiryDate.contains("/")) {
            setStatus("COMPLETED");
            System.out.println("Card Payment Successful! Auth Code: " + getPaymentId());
            return true;
        } else {
            setStatus("FAILED");
            System.out.println("Card Payment Failed! Invalid card details.");
            return false;
        }
    }
}
