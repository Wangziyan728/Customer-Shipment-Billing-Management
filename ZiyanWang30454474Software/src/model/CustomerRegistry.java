package model;

import java.util.ArrayList;
import java.util.List;

/**
 * In-memory registry of registered Customer accounts.
 *
 * CustomerRegistry acts as a lightweight substitute for a persistent data
 * store.  All customer records are held in an ArrayList for the lifetime
 * of the running application; no file or database I/O is performed.
 *
 * Responsibilities (Single Responsibility Principle):
 *   – Accept and validate new customer registrations
 *   – Prevent duplicate usernames
 *   – Retrieve a Customer by username at login time
 *
 * The class auto-generates a sequential customer ID (C001, C002, …) so
 * callers do not need to manage IDs manually.
 */
public class CustomerRegistry {

    private final List<Customer> customers;
    private int idCounter;

    public CustomerRegistry() {
        this.customers  = new ArrayList<>();
        this.idCounter  = 1;
    }

    // ── Registration ──────────────────────────────────────────────────────

    /**
     * Registers a new customer account.
     *
     * The username must be unique (case-sensitive).  If the username is
     * already taken the method returns false without modifying the list.
     *
     * @param username      desired login username (must be non-empty)
     * @param password      account password (stored as-is; no encryption
     *                      in this in-memory prototype)
     * @param customerName  customer's display name
     * @param contactNumber customer's phone / contact number
     * @param address       default delivery address
     * @return true if the account was created; false if the username exists
     */
    public boolean register(String username, String password,
                            String customerName, String contactNumber,
                            Address address) {
        if (username == null || username.trim().isEmpty()) return false;
        if (password == null || password.trim().isEmpty()) return false;
        if (findByUsername(username) != null) return false;   // duplicate

        String id = String.format("C%03d", idCounter++);
        customers.add(new Customer(id, username, password,
                                   customerName, contactNumber, address));
        return true;
    }

    // ── Lookup ────────────────────────────────────────────────────────────

    /**
     * Finds a customer by username (case-sensitive).
     *
     * @param username the username to search for
     * @return the matching Customer object, or null if not found
     */
    public Customer findByUsername(String username) {
        for (Customer c : customers) {
            if (c.getUsername().equals(username)) {
                return c;
            }
        }
        return null;
    }

    // ── Utility ───────────────────────────────────────────────────────────

    /** Returns the number of registered customers. */
    public int size() { return customers.size(); }
}
