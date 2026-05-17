package model;

/**
 * Concrete subclass of User representing a system administrator.
 *
 * Inheritance: Admin extends User
 *
 * The Admin class extends the base User authentication mechanism and adds
 * privileged operations such as updating global billing rules.
 * Only an authenticated Admin (loggedIn == true) may modify BillingManager.
 *
 * Polymorphism: Admin.login() overrides User.login() with identical contract
 * but independent logic, demonstrating that both Customer and Admin satisfy
 * the Liskov Substitution Principle for User references.
 */
public class Admin extends User {

    private String  adminLevel;
    private boolean loggedIn;

    /**
     * @param userID     unique admin ID (e.g. "A001")
     * @param username   login username
     * @param password   login password
     * @param adminLevel permission level descriptor (e.g. "SENIOR", "JUNIOR")
     */
    public Admin(String userID, String username, String password,
                 String adminLevel) {
        super(userID, username, password);
        this.adminLevel = adminLevel;
        this.loggedIn   = false;
    }

    // ── User abstract method override ─────────────────────────────────────

    /**
     * Authenticates the administrator.
     * Polymorphism: distinct from Customer.login() despite sharing the
     * same method signature defined in User.
     */
    @Override
    public boolean login(String username, String password) {
        if (getUsername().equals(username) && getPassword().equals(password)) {
            this.loggedIn = true;
            return true;
        }
        return false;
    }

    // ── Admin-specific operations ─────────────────────────────────────────

    /**
     * Delegates billing rule modification to BillingManager.
     * Enforces that only a logged-in admin can change pricing rules.
     *
     * @param manager               the global BillingManager singleton
     * @param basePricePerKg        new base rate
     * @param fragileSurcharge      new fragile fixed surcharge
     * @param heavyGoodsSurcharge   new heavy-goods per-kg surcharge
     * @return true if the update was applied, false if not logged in
     */
    public boolean updateBillingRules(BillingManager manager,
                                      double basePricePerKg,
                                      double fragileSurcharge,
                                      double heavyGoodsSurcharge) {
        if (!loggedIn) {
            return false;
        }
        manager.updateBillingRules(basePricePerKg, fragileSurcharge,
                                   heavyGoodsSurcharge);
        return true;
    }

    // ── Session management ───────────────────────────────────────────────

    public boolean isLoggedIn() { return loggedIn; }
    public void    logout()     { this.loggedIn = false; }

    // ── Getter ────────────────────────────────────────────────────────────

    public String getAdminLevel() { return adminLevel; }
}
