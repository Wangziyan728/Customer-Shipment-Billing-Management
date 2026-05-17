package model;

import interfaces.FreightCalculable;
import interfaces.Updatable;
import model.state.UnpaidState;
import model.state.WaybillState;

/**
 * Abstract parent class for all waybill types in the Customer Shipment
 * & Billing Management Subsystem.
 *
 * Inheritance hierarchy:
 *   Waybill  (abstract)
 *     ├── StandardWaybill
 *     ├── FragileWaybill
 *     └── HeavyGoodsWaybill
 *
 * Implements:
 *   FreightCalculable – concrete calculateFreight() in each subclass (polymorphism)
 *   Updatable         – field-level update with state guard
 *
 * Design Pattern: State (Behavioural) – Week 7
 *   Each Waybill holds a WaybillState reference.  Calling transitionState()
 *   delegates lifecycle messages to the state object, eliminating switch-based
 *   state checks throughout the codebase.
 *
 * Refactoring Applied: Extract Method
 *   Waybill creation logic was originally a long procedural block in a single
 *   method.  It has been decomposed into focused private methods in the
 *   controller layer; Waybill itself is now a pure domain object.
 */
public abstract class Waybill implements FreightCalculable, Updatable {

    private final String         waybillID;
    private final String         customerID;
    private       double         weight;
    private final Address        destinationAddress;
    private       WaybillState   currentState;
    private final PackagingService packagingService;

    /**
     * Base constructor validated by all subclasses via super().
     *
     * @param waybillID          unique identifier for this waybill
     * @param customerID         ID of the owning Customer
     * @param weight             package weight in kg (must be > 0)
     * @param destinationAddress destination Address object
     * @throws IllegalArgumentException if weight is not positive
     */
    protected Waybill(String waybillID, String customerID,
                      double weight, Address destinationAddress) {
        if (weight <= 0) {
            throw new IllegalArgumentException(
                    "Weight must be positive, but was: " + weight);
        }
        this.waybillID          = waybillID;
        this.customerID         = customerID;
        this.weight             = weight;
        this.destinationAddress = destinationAddress;
        this.currentState       = new UnpaidState();
        this.packagingService   = new PackagingService();
        // NOTE: calculateFreight() is NOT called here to avoid calling an
        // overridable method before the subclass constructor completes.
        // Use getFreightCost() which calls calculateFreight() on demand.
    }

    // ── FreightCalculable abstract methods ────────────────────────────────

    /**
     * Each subclass must implement its specific freight formula.
     * Polymorphism: a Waybill reference will invoke the correct subclass logic.
     */
    @Override
    public abstract double calculateFreight();

    @Override
    public abstract double getBaseRate();

    // ── Updatable implementation ──────────────────────────────────────────

    /**
     * Supports updating weight and destination address fields while the waybill
     * is UNPAID. The state guard delegates to WaybillState.canModify().
     *
     * Supported fields:
     *   "weight"            – package weight in kg (must be > 0)
     *   "address.province"  – destination province
     *   "address.city"      – destination city
     *   "address.street"    – destination detailed street
     *   "address.postalCode"– destination postal code
     */
    @Override
    public boolean update(String field, String newValue) {
        if (!currentState.canModify()) {
            return false;
        }
        if ("weight".equals(field)) {
            try {
                double newWeight = Double.parseDouble(newValue);
                if (newWeight <= 0) {
                    return false;
                }
                this.weight = newWeight;
                return true;
            } catch (NumberFormatException e) {
                return false;
            }
        }
        if (destinationAddress != null) {
            switch (field) {
                case "address.province":
                    destinationAddress.setProvince(newValue);   return true;
                case "address.city":
                    destinationAddress.setCity(newValue);       return true;
                case "address.street":
                    destinationAddress.setDetailedStreet(newValue); return true;
                case "address.postalCode":
                    destinationAddress.setPostalCode(newValue); return true;
                default:
                    break;
            }
        }
        return false;
    }

    @Override
    public boolean validate() {
        return weight > 0 && destinationAddress != null && customerID != null;
    }

    // ── State pattern methods ─────────────────────────────────────────────

    /**
     * Transitions the waybill to a new state and immediately triggers
     * the state's handle() action.
     *
     * @param newState the target WaybillState
     */
    public void transitionState(WaybillState newState) {
        this.currentState = newState;
        currentState.handle(this);
    }

    /** Prints the current state message without causing a transition. */
    public void displayState() {
        currentState.handle(this);
    }

    // ── Cost helpers ──────────────────────────────────────────────────────

    /**
     * Returns the freight cost by delegating to the subclass implementation.
     * Calling this rather than caching avoids stale values after weight updates.
     */
    public double getFreightCost() {
        return calculateFreight();
    }

    /** Returns freight + packaging costs combined. */
    public double getTotalCost() {
        return getFreightCost() + packagingService.getTotalPackagingCost();
    }

    // ── Getters / Setters ─────────────────────────────────────────────────

    public String          getWaybillID()          { return waybillID; }
    public String          getCustomerID()          { return customerID; }
    public double          getWeight()              { return weight; }
    public Address         getDestinationAddress()  { return destinationAddress; }
    public WaybillState    getCurrentState()        { return currentState; }
    public String          getStateName()           { return currentState.getStateName(); }
    public PackagingService getPackagingService()   { return packagingService; }

    // ── Object override ───────────────────────────────────────────────────

    @Override
    public String toString() {
        return String.format(
            "[%s] ID: %-10s | Customer: %-6s | Weight: %5.2f kg | "
            + "State: %-9s | Freight: ¥%7.2f | Total: ¥%7.2f",
            getClass().getSimpleName(), waybillID, customerID, weight,
            currentState.getStateName(), getFreightCost(), getTotalCost());
    }
}
