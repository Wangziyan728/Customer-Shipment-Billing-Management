package model;

/**
 * Concrete waybill for heavy-goods shipments (typically > 20 kg).
 *
 * Freight formula:
 *   baseFreight = basePricePerKg × weight × 1.2
 *   surcharge   = max(0, weight − weightThreshold) × heavyGoodsPerKgSurcharge
 *   total       = baseFreight + surcharge
 *
 * The weightThreshold is set per waybill to accommodate different
 * heavy-goods categories (e.g. furniture vs. machinery).
 *
 * Polymorphism: calculateFreight() uses subclass-specific fields
 * (weightThreshold) that are unavailable in the parent Waybill, demonstrating
 * that each subclass enriches the inherited behaviour with its own data.
 */
public class HeavyGoodsWaybill extends Waybill {

    private static final double HEAVY_RATE_MULTIPLIER = 1.2;

    private final double weightThreshold;

    /**
     * @param waybillID          unique identifier (e.g. "HVY0001")
     * @param customerID         owning customer ID
     * @param weight             package weight in kg
     * @param destinationAddress destination Address
     * @param weightThreshold    kg above which the per-kg surcharge applies
     */
    public HeavyGoodsWaybill(String waybillID, String customerID,
                              double weight, Address destinationAddress,
                              double weightThreshold) {
        super(waybillID, customerID, weight, destinationAddress);
        this.weightThreshold = weightThreshold;
    }

    /**
     * Heavy-goods freight = (base × weight × 1.2)
     *                       + overweight surcharge if weight > threshold.
     *
     * weightThreshold is fully initialised before this method is called
     * because calculateFreight() is invoked on demand via getFreightCost(),
     * not from the super constructor.
     */
    @Override
    public double calculateFreight() {
        BillingManager billing = BillingManager.getInstance();
        double baseFreight = billing.getBasePricePerKg()
                             * getWeight() * HEAVY_RATE_MULTIPLIER;
        double surcharge = 0.0;
        if (getWeight() > weightThreshold) {
            surcharge = (getWeight() - weightThreshold)
                        * billing.getHeavyGoodsPerKgSurcharge();
        }
        return baseFreight + surcharge;
    }

    @Override
    public double getBaseRate() {
        return BillingManager.getInstance().getBasePricePerKg()
               * HEAVY_RATE_MULTIPLIER;
    }

    public double getWeightThreshold() { return weightThreshold; }
}
