package controller;

import model.Address;
import model.BillingManager;
import model.Coupon;
import model.Customer;
import model.FragileWaybill;
import model.HeavyGoodsWaybill;
import model.PackagingOption;
import model.Payment;
import model.StandardWaybill;
import model.Waybill;
import model.state.PaidState;
import notice.ShipmentNotice;
import view.ConsoleView;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * MVC – Controller Layer (Customer side)
 *
 * CustomerController handles all customer-facing use cases (UC1–UC14).
 * It reads user input via Scanner, validates it, calls Model methods,
 * and delegates display to ConsoleView.
 *
 * Refactoring Applied: Extract Method (Week 8)
 * Before refactoring, all waybill-creation logic resided in a single long
 * method (~60 lines) that mixed login checking, notice display, input
 * validation, ID generation, and object construction.  That method was
 * decomposed into the private helpers below, each with a single
 * responsibility:
 *   checkLogin()            – session guard
 *   showAndAcknowledgeNotice() – UC13 notice flow
 *   generateWaybillID()     – ID generation
 *   parsePositiveDouble()   – input parsing + validation
 *
 * This makes each public method short, readable, and independently testable.
 */
public class CustomerController {

    private final Customer    currentCustomer;
    private final ConsoleView view;
    private final List<Waybill> waybills;
    private final Scanner     scanner;

    private int waybillCounter = 1;
    private int paymentCounter = 1;

    public CustomerController(Customer customer, ConsoleView view, Scanner scanner) {
        this.currentCustomer = customer;
        this.view            = view;
        this.waybills        = new ArrayList<>();
        this.scanner         = scanner;
    }

    // ── UC1: Customer Login ───────────────────────────────────────────────

    public boolean login(String username, String password) {
        return currentCustomer.login(username, password);
    }

    public void logout() {
        currentCustomer.logout();
        view.displayMessage("Customer logged out.");
    }

    // ── UC4: Modify Customer Personal Information ─────────────────────────

    public boolean modifyCustomerInfo(String field, String newValue) {
        if (!checkLogin()) return false;
        boolean result = currentCustomer.update(field, newValue);
        if (result) {
            view.displaySuccess("Field '" + field + "' updated.");
        } else {
            view.displayError("Update failed. Unsupported field or invalid value: " + field);
        }
        return result;
    }

    // ── UC5: Query Customer Personal Information ──────────────────────────

    public void viewCustomerInfo() {
        if (!checkLogin()) return;
        view.displayCustomerInfo(currentCustomer);
    }

    // ── UC6: Create Standard Shipment Waybill ────────────────────────────

    public Waybill createStandardWaybill(double weight,
                                         Address destination,
                                         int estimatedDeliveryDays) {
        if (!checkLogin())               return null;
        if (!showAndAcknowledgeNotice()) return null;

        String id = generateWaybillID("STD");
        StandardWaybill waybill = new StandardWaybill(
                id, currentCustomer.getUserID(), weight, destination,
                estimatedDeliveryDays);
        waybills.add(waybill);
        view.displaySuccess("Standard waybill created: " + id);
        view.displayWaybill(waybill);
        configurePackaging(waybill);
        view.displayWaybillCostSummary(waybill);
        return waybill;
    }

    // ── UC7: Create Fragile Shipment Waybill ─────────────────────────────

    public Waybill createFragileWaybill(double weight,
                                        Address destination,
                                        String packagingRequirement) {
        if (!checkLogin())               return null;
        if (!showAndAcknowledgeNotice()) return null;

        String id = generateWaybillID("FRG");
        FragileWaybill waybill = new FragileWaybill(
                id, currentCustomer.getUserID(), weight, destination,
                packagingRequirement);
        waybills.add(waybill);
        view.displaySuccess("Fragile waybill created: " + id);
        view.displayWaybill(waybill);
        configurePackaging(waybill);
        view.displayWaybillCostSummary(waybill);
        return waybill;
    }

    // ── UC8: Create Heavy Goods Shipment Waybill ─────────────────────────

    public Waybill createHeavyGoodsWaybill(double weight,
                                            Address destination,
                                            double weightThreshold) {
        if (!checkLogin())               return null;
        if (!showAndAcknowledgeNotice()) return null;

        String id = generateWaybillID("HVY");
        HeavyGoodsWaybill waybill = new HeavyGoodsWaybill(
                id, currentCustomer.getUserID(), weight, destination,
                weightThreshold);
        waybills.add(waybill);
        view.displaySuccess("Heavy-goods waybill created: " + id);
        view.displayWaybill(waybill);
        configurePackaging(waybill);
        view.displayWaybillCostSummary(waybill);
        return waybill;
    }

    // ── UC9: Estimate Shipment Freight ────────────────────────────────────

    public double estimateFreight(String waybillType, double weight) {
        if (!checkLogin()) return -1.0;
        double estimate = BillingManager.getInstance()
                .calculateEstimatedFreight(waybillType, weight);
        view.displayMessage(String.format(
                "Estimated freight for %s (%.2f kg): ¥%.2f",
                waybillType, weight, estimate));
        return estimate;
    }

    // ── UC10: Modify Unpaid Waybill ───────────────────────────────────────

    public boolean modifyUnpaidWaybill(String waybillID,
                                       String field,
                                       String newValue) {
        if (!checkLogin()) return false;
        Waybill w = findWaybillById(waybillID);
        if (w == null) {
            view.displayError("Waybill not found: " + waybillID);
            return false;
        }
        boolean result = w.update(field, newValue);
        if (result) {
            view.displaySuccess("Waybill " + waybillID + " updated.");
        } else {
            view.displayError("Waybill update failed. Check field name, value, or state.");
        }
        return result;
    }

    // ── UC11: Process Payment ─────────────────────────────────────────────

    public boolean processPayment(String waybillID,
                                  Payment.PaymentMethod method,
                                  Coupon coupon) {
        if (!checkLogin()) return false;
        Waybill w = findWaybillById(waybillID);
        if (w == null) {
            view.displayError("Waybill not found: " + waybillID);
            return false;
        }
        if (!w.getCurrentState().canPay()) {
            view.displayError("Cannot pay waybill in state: " + w.getStateName());
            return false;
        }

        String  pid     = generatePaymentID();
        Payment payment = new Payment(pid, waybillID, w.getTotalCost(), method);
        if (coupon != null) {
            payment.applyCoupon(coupon);
        }

        view.displayPaymentConfirmation(w, payment);
        System.out.print("Confirm payment? (y / n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();

        if ("y".equals(confirm)) {
            payment.processPayment();
            w.transitionState(new PaidState());
            view.displaySuccess("Payment successful. Reference: " + pid);
            return true;
        }
        view.displayMessage("Payment cancelled.");
        return false;
    }

    // ── UC12: Configure Packaging Options ────────────────────────────────

    public void configurePackaging(Waybill waybill) {
        boolean configuring = true;
        while (configuring) {
            view.displayPackagingMenu();
            // Show accumulated selections so the customer knows what they have
            if (!waybill.getPackagingService().getSelectedOptions().isEmpty()) {
                view.displayMessage("Current basket: "
                        + waybill.getPackagingService().getSummary());
            }
            String input = scanner.nextLine().trim();
            model.PackagingService ps = waybill.getPackagingService();
            switch (input) {
                case "1":
                    ps.addOption(PackagingOption.SMALL_BOX);
                    view.displaySuccess(
                        String.format("Added: Small Cardboard Box (+\u00a5%.2f) \u2013 enter 0 to finish.",
                                PackagingOption.SMALL_BOX.getCost()));
                    break;
                case "2":
                    ps.addOption(PackagingOption.MEDIUM_BOX);
                    view.displaySuccess(
                        String.format("Added: Medium Cardboard Box (+\u00a5%.2f) \u2013 enter 0 to finish.",
                                PackagingOption.MEDIUM_BOX.getCost()));
                    break;
                case "3":
                    ps.addOption(PackagingOption.LARGE_BOX);
                    view.displaySuccess(
                        String.format("Added: Large Cardboard Box (+\u00a5%.2f) \u2013 enter 0 to finish.",
                                PackagingOption.LARGE_BOX.getCost()));
                    break;
                case "4":
                    ps.addOption(PackagingOption.WATERPROOF_FILM);
                    view.displaySuccess(
                        String.format("Added: Waterproof Stretch Film (+\u00a5%.2f) \u2013 enter 0 to finish.",
                                PackagingOption.WATERPROOF_FILM.getCost()));
                    break;
                case "5":
                    ps.addOption(PackagingOption.BUBBLE_WRAP);
                    view.displaySuccess(
                        String.format("Added: Bubble Wrap Padding (+\u00a5%.2f) \u2013 enter 0 to finish.",
                                PackagingOption.BUBBLE_WRAP.getCost()));
                    break;
                case "0":
                    configuring = false;
                    break;
                default:
                    view.displayError(
                        "Invalid option. Enter 1–5 to add an item, or 0 to confirm and finish.");
            }
        }
        view.displaySuccess("Packaging confirmed: "
                + waybill.getPackagingService().getSummary());
    }

    // ── Queries ───────────────────────────────────────────────────────────

    public List<Waybill> getUnpaidWaybills() {
        List<Waybill> result = new ArrayList<>();
        for (Waybill w : waybills) {
            if ("UNPAID".equals(w.getStateName())) {
                result.add(w);
            }
        }
        return result;
    }

    public List<Waybill> getAllWaybills()     { return waybills; }
    public Customer      getCurrentCustomer() { return currentCustomer; }

    // ── Private helpers (Extract Method refactoring) ──────────────────────

    /**
     * Session guard reused by every use-case method.
     * Extracted to avoid repeating the same 3-line check everywhere.
     */
    private boolean checkLogin() {
        if (!currentCustomer.isLoggedIn()) {
            view.displayError("Please log in first.");
            return false;
        }
        return true;
    }

    /**
     * UC13: Displays the shipment notice and waits for customer acknowledgement.
     * Extracted so waybill-creation methods stay concise.
     */
    private boolean showAndAcknowledgeNotice() {
        ShipmentNotice notice = new ShipmentNotice();
        view.displayShipmentNotice();
        System.out.print("Type 'agree' to confirm you have read the notice: ");
        String input = scanner.nextLine().trim().toLowerCase();
        if ("agree".equals(input)) {
            notice.acknowledge();
            return true;
        }
        view.displayError(
                "You must acknowledge the shipment notice to create a waybill.");
        return false;
    }

    /** Generates a waybill ID with the given prefix and an auto-incremented counter. */
    private String generateWaybillID(String prefix) {
        return prefix + String.format("%04d", waybillCounter++);
    }

    /** Generates a payment ID. */
    private String generatePaymentID() {
        return "PAY" + String.format("%04d", paymentCounter++);
    }

    /** Finds a waybill in the in-memory list by its ID, or returns null. */
    public Waybill findWaybillById(String waybillID) {
        for (Waybill w : waybills) {
            if (w.getWaybillID().equals(waybillID)) {
                return w;
            }
        }
        return null;
    }
}
