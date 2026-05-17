package model;

/**
 * Singleton class responsible for managing the global billing rules of the
 * Express Logistics Management System.
 *
 * Design Pattern: Singleton (Creational) – Week 6
 *
 * Rationale: There must be exactly one set of pricing rules active in the
 * system at any given time.  Allowing multiple BillingManager instances would
 * cause inconsistent freight calculations across different waybill types.
 * The Singleton pattern guarantees a single, globally accessible instance.
 *
 * Implementation uses double-checked locking with a volatile field to ensure
 * thread safety without the overhead of synchronising every call to
 * getInstance().
 */
public class BillingManager {

    // volatile ensures changes are visible across all threads immediately
    private static volatile BillingManager instance;

    private double basePricePerKg;
    private double fragileSurchargeRate;
    private double heavyGoodsPerKgSurcharge;

    /**
     * Private constructor prevents external instantiation, enforcing the
     * Singleton constraint.  Default billing values are set here.
     */
    private BillingManager() {
        this.basePricePerKg          = 5.0;
        this.fragileSurchargeRate    = 15.0;
        this.heavyGoodsPerKgSurcharge = 3.0;
    }

    /**
     * Returns the single instance of BillingManager.
     * Uses double-checked locking so that synchronisation only occurs during
     * the first creation, not on every subsequent call.
     *
     * @return the global BillingManager instance
     */
    public static BillingManager getInstance() {
        if (instance == null) {
            synchronized (BillingManager.class) {
                if (instance == null) {
                    instance = new BillingManager();
                }
            }
        }
        return instance;
    }

    /**
     * Updates all billing parameters in a single atomic call.
     * Only an authenticated Admin may invoke this via AdminController.
     *
     * @param basePricePerKg          new base rate per kilogram (must be > 0)
     * @param fragileSurchargeRate    fixed surcharge for fragile shipments
     * @param heavyGoodsPerKgSurcharge extra charge per kg over the heavy-goods threshold
     */
    public void updateBillingRules(double basePricePerKg,
                                   double fragileSurchargeRate,
                                   double heavyGoodsPerKgSurcharge) {
        this.basePricePerKg          = basePricePerKg;
        this.fragileSurchargeRate    = fragileSurchargeRate;
        this.heavyGoodsPerKgSurcharge = heavyGoodsPerKgSurcharge;
    }

    /**
     * Provides a quick freight estimate without creating a real waybill.
     * Used by UC9 – Estimate Shipment Freight.
     *
     * @param waybillType "standard", "fragile", or "heavy" (case-insensitive)
     * @param weight      package weight in kilograms
     * @return estimated freight cost in yuan
     */
    public double calculateEstimatedFreight(String waybillType, double weight) {
        if (weight <= 0) {
            throw new IllegalArgumentException("Weight must be positive: " + weight);
        }
        switch (waybillType.toLowerCase()) {
            case "standard":
                return basePricePerKg * weight;
            case "fragile":
                return basePricePerKg * weight * 1.3 + fragileSurchargeRate;
            case "heavy":
                return basePricePerKg * weight * 1.2;
            default:
                return basePricePerKg * weight;
        }
    }

    // ── Getters ───────────────────────────────────────────────────────────

    public double getBasePricePerKg()          { return basePricePerKg; }
    public double getFragileSurchargeRate()    { return fragileSurchargeRate; }
    public double getHeavyGoodsPerKgSurcharge(){ return heavyGoodsPerKgSurcharge; }
}
