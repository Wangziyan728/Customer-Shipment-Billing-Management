package model;

/**
 * Abstract parent class representing any user of the Express Logistics system.
 *
 * Inheritance: User is the root of the user hierarchy.
 *   Customer extends User  (handles personal shipment operations)
 *   Admin    extends User  (handles system configuration)
 *
 * Declaring User as abstract enforces that no generic "User" object can be
 * instantiated directly – only concrete subclasses make sense in this domain.
 * The abstract login() method guarantees that every subclass provides its own
 * authentication logic, enabling polymorphic login handling.
 *
 * SOLID – Liskov Substitution Principle: anywhere a User reference is held,
 * a Customer or Admin object can be substituted without altering behaviour.
 */
public abstract class User {

    private String userID;
    private String username;
    private String password;     // stored as plain text for this in-memory demo

    /**
     * Base constructor shared by all subclasses via super().
     *
     * @param userID   unique system identifier
     * @param username login name
     * @param password login password
     */
    protected User(String userID, String username, String password) {
        this.userID   = userID;
        this.username = username;
        this.password = password;
    }

    /**
     * Authenticates this user against the supplied credentials.
     * Each subclass must implement its own logic (polymorphism).
     *
     * @param username the entered username
     * @param password the entered password
     * @return true if credentials are valid
     */
    public abstract boolean login(String username, String password);

    // ── Getters ───────────────────────────────────────────────────────────

    public String getUserID()   { return userID; }
    public String getUsername() { return username; }

    /**
     * Password is kept protected so only this class and its subclasses can
     * compare credentials directly, preventing accidental external exposure.
     */
    protected String getPassword() { return password; }

    // ── Setter ────────────────────────────────────────────────────────────

    public void setPassword(String password) { this.password = password; }
}
