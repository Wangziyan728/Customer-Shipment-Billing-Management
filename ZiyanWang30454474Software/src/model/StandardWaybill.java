package model;

/**
 * Concrete waybill for standard ground/air shipments.
 *
 * Freight formula:  basePricePerKg × weight × 1.0
 * No surcharges apply.  Estimated delivery days are tracked for reference.
 *
 * Polymorphism: calculateFreight() overrides Waybill.calculateFreight().
 * Calling calculateFreight() on a Waybill reference pointing to a
 * StandardWaybill object will execute this method, not the abstract one.
 */
public class StandardWaybill extends Waybill {

    private static final double RATE_MULTIPLIER = 1.0;

    private final int estimatedDeliveryDays;

    /**
     * @param waybillID            unique identifier (e.g. "STD0001")
     * @param customerID           owning customer ID
     * @param weight               package weight in kg
     * @param destinationAddress   destination Address
     * @param estimatedDeliveryDays expected days until delivery
     */
    public StandardWaybill(String waybillID, String customerID,
                           double weight, Address destinationAddress,
                           int estimatedDeliveryDays) {
        super(waybillID, customerID, weight, destinationAddress);
        this.estimatedDeliveryDays = estimatedDeliveryDays;
    }

    /**
     * Standard freight = base rate × weight (no surcharge).
     * Retrieves the global rate from the BillingManager singleton.
     */
    @Override
    public double calculateFreight() {
        return BillingManager.getInstance().getBasePricePerKg()
               * getWeight() * RATE_MULTIPLIER;
    }

    @Override
    public double getBaseRate() {
        return BillingManager.getInstance().getBasePricePerKg() * RATE_MULTIPLIER;
    }

    public int getEstimatedDeliveryDays() { return estimatedDeliveryDays; }
}
