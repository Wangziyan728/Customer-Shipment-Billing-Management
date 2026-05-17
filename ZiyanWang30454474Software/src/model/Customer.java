package model;

import interfaces.Updatable;

/**
 * Concrete subclass of User representing a customer of the logistics system.
 *
 * Inheritance: Customer extends User
 * Implements: Updatable (allowing field-level modification of personal info)
 *
 * A Customer holds personal details (name, contact, delivery address) and
 * maintains a session flag (loggedIn).  The overridden login() method uses
 * polymorphism: calling login() on a User reference that holds a Customer
 * object will execute this implementation, not Admin's.
 *
 * Polymorphism example:
 *   User u = new Customer(...);
 *   u.login("john", "pass");   // dispatches to Customer.login()
 */
public class Customer extends User implements Updatable {

    private String  customerName;
    private String  contactNumber;
    private Address deliveryAddress;
    private boolean loggedIn;

    /**
     * @param userID          unique customer ID (e.g. "C001")
     * @param username        login username
     * @param password        login password
     * @param customerName    real name of the customer
     * @param contactNumber   mobile or phone number
     * @param deliveryAddress default delivery address (Address object)
     */
    public Customer(String userID, String username, String password,
                    String customerName, String contactNumber,
                    Address deliveryAddress) {
        super(userID, username, password);
        this.customerName    = customerName;
        this.contactNumber   = contactNumber;
        this.deliveryAddress = deliveryAddress;
        this.loggedIn        = false;
    }

    // ── User abstract method override ─────────────────────────────────────

    /**
     * Authenticates the customer.  Sets loggedIn = true on success.
     * Polymorphism: this implementation differs from Admin.login().
     */
    @Override
    public boolean login(String username, String password) {
        if (getUsername().equals(username) && getPassword().equals(password)) {
            this.loggedIn = true;
            return true;
        }
        return false;
    }

    // ── Updatable interface implementation ────────────────────────────────

    /**
     * Updates a personal information field by name.
     * Supported fields: "customerName", "contactNumber",
     * and address sub-fields: "address.province", "address.city",
     * "address.district", "address.street", "address.postalCode".
     */
    @Override
    public boolean update(String field, String newValue) {
        if (newValue == null || newValue.trim().isEmpty()) {
            return false;
        }
        switch (field) {
            case "customerName":
                this.customerName = newValue.trim();
                return true;
            case "contactNumber":
                this.contactNumber = newValue.trim();
                return true;
            case "address.province":
                if (deliveryAddress != null) { deliveryAddress.setProvince(newValue.trim());      return true; }
                return false;
            case "address.city":
                if (deliveryAddress != null) { deliveryAddress.setCity(newValue.trim());          return true; }
                return false;
            case "address.district":
                if (deliveryAddress != null) { deliveryAddress.setDistrict(newValue.trim());      return true; }
                return false;
            case "address.street":
                if (deliveryAddress != null) { deliveryAddress.setDetailedStreet(newValue.trim()); return true; }
                return false;
            case "address.postalCode":
                if (deliveryAddress != null) { deliveryAddress.setPostalCode(newValue.trim());    return true; }
                return false;
            default:
                return false;
        }
    }

    /** Validates that all required personal fields are populated. */
    @Override
    public boolean validate() {
        return customerName    != null && !customerName.isEmpty()
            && contactNumber   != null && !contactNumber.isEmpty()
            && deliveryAddress != null;
    }

    // ── Session management ───────────────────────────────────────────────

    public boolean isLoggedIn() { return loggedIn; }
    public void    logout()     { this.loggedIn = false; }

    // ── Getters / Setters ─────────────────────────────────────────────────

    public String  getCustomerName()    { return customerName; }
    public String  getContactNumber()   { return contactNumber; }
    public Address getDeliveryAddress() { return deliveryAddress; }

    public void setCustomerName(String customerName)       { this.customerName = customerName; }
    public void setContactNumber(String contactNumber)     { this.contactNumber = contactNumber; }
    public void setDeliveryAddress(Address deliveryAddress){ this.deliveryAddress = deliveryAddress; }
}
