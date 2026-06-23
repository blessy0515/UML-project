/**
 * Represents a Customer in the food ordering system.
 * Demonstrates Encapsulation by shielding direct access to password, username, phone, and name.
 */
public class Customer {
    private String username;
    private String password;
    private String name;
    private String phoneNumber;

    // Constructor
    public Customer(String username, String password, String name, String phoneNumber) {
        this.username = username;
        this.password = password;
        this.name = name;
        this.phoneNumber = phoneNumber;
    }

    // Getters and Setters (Encapsulation)
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    // No getter for password to maintain security.
    public void setPassword(String password) {
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    /**
     * Checks if the provided password matches the customer's password.
     * Encapsulates authentication logic.
     */
    public boolean checkPassword(String inputPassword) {
        return this.password.equals(inputPassword);
    }
}
