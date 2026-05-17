package controller;

import model.Admin;
import model.BillingManager;
import model.PackagingOption;
import view.ConsoleView;

/**
 * MVC – Controller Layer (Admin side)
 *
 * AdminController receives admin inputs, applies business-rule validation,
 * delegates operations to the Admin model and BillingManager, then instructs
 * ConsoleView to display results.
 *
 * No System.out calls exist here – all output is routed through ConsoleView,
 * keeping the Controller free from presentation concerns.
 */
public class AdminController {

    private final Admin       currentAdmin;
    private final ConsoleView view;

    public AdminController(Admin admin, ConsoleView view) {
        this.currentAdmin = admin;
        this.view         = view;
    }

    // ── Authentication ─────────────────────────────────────────────────────

    public boolean login(String username, String password) {
        return currentAdmin.login(username, password);
    }

    public void logout() {
        currentAdmin.logout();
        view.displayMessage("Admin logged out.");
    }

    // ── Use Case UC3: Modify Billing Rules ────────────────────────────────

    /**
     * Validates input, then delegates the update to Admin → BillingManager.
     *
     * @return true if the update was applied
     */
    public boolean modifyBillingRules(double basePricePerKg,
                                      double fragileSurcharge,
                                      double heavyGoodsSurcharge) {
        if (!currentAdmin.isLoggedIn()) {
            view.displayError("Admin must be logged in to modify billing rules.");
            return false;
        }
        if (basePricePerKg <= 0) {
            view.displayError("Base price per kg must be greater than zero.");
            return false;
        }
        if (fragileSurcharge < 0 || heavyGoodsSurcharge < 0) {
            view.displayError("Surcharge values cannot be negative.");
            return false;
        }
        boolean result = currentAdmin.updateBillingRules(
                BillingManager.getInstance(),
                basePricePerKg, fragileSurcharge, heavyGoodsSurcharge);
        if (result) {
            view.displaySuccess("Billing rules updated successfully.");
            view.displayBillingRules(BillingManager.getInstance());
        }
        return result;
    }

    // ── Modify Packaging Option Prices ──────────────────────────────────────

    /**
     * Updates the prices of all five packaging options.
     * Changes take effect immediately for all subsequent waybill creations.
     */
    public boolean modifyPackagingPrices(double smallBox, double mediumBox,
                                         double largeBox, double waterproofFilm,
                                         double bubbleWrap) {
        if (!currentAdmin.isLoggedIn()) {
            view.displayError("Admin must be logged in to modify packaging prices.");
            return false;
        }
        if (smallBox < 0 || mediumBox < 0 || largeBox < 0
                || waterproofFilm < 0 || bubbleWrap < 0) {
            view.displayError("Packaging prices cannot be negative.");
            return false;
        }
        PackagingOption.SMALL_BOX.setCost(smallBox);
        PackagingOption.MEDIUM_BOX.setCost(mediumBox);
        PackagingOption.LARGE_BOX.setCost(largeBox);
        PackagingOption.WATERPROOF_FILM.setCost(waterproofFilm);
        PackagingOption.BUBBLE_WRAP.setCost(bubbleWrap);
        view.displaySuccess("Packaging prices updated successfully.");
        view.displayPackagingPrices();
        return true;
    }

    // ── View billing rules ────────────────────────────────────────────────

    public void viewBillingRules() {
        if (!currentAdmin.isLoggedIn()) {
            view.displayError("Admin must be logged in.");
            return;
        }
        view.displayBillingRules(BillingManager.getInstance());
        view.displayPackagingPrices();
    }

    // ── Getter ────────────────────────────────────────────────────────────

    public Admin getCurrentAdmin() { return currentAdmin; }
}
