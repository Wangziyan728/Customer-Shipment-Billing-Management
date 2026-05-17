package model;

/**
 * Concrete waybill for fragile-goods shipments.
 *
 * Freight formula:  (basePricePerKg × weight × 1.3) + fragileSurchargeRate
 * A 30 % rate uplift accounts for the extra care required during transit,
 * and a fixed surcharge covers mandatory protective packaging services.
 *
 * Polymorphism: calculateFreight() provides a distinct formula compared
 * to StandardWaybill and HeavyGoodsWaybill, all overriding the same
 * abstract method in Waybill.
 */
public class FragileWaybill extends Waybill {

    private static final double FRAGILE_RATE_MULTIPLIER = 1.3;

    private final String packagingRequirement;

    /**
     * @param waybillID            unique identifier (e.g. "FRG0001")
     * @param customerID           owning customer ID
     * @param weight               package weight in kg
     * @param destinationAddress   destination Address
     * @param packagingRequirement special handling note (e.g. "THIS SIDE UP")
     */
    public FragileWaybill(String waybillID, String customerID,
                          double weight, Address destinationAddress,
                          String packagingRequirement) {
        super(waybillID, customerID, weight, destinationAddress);
        this.packagingRequirement = packagingRequirement;
    }

    /**
     * Fragile freight = (base rate × weight × 1.3) + fixed fragile surcharge.
     * Both parameters are fetched from the BillingManager singleton,
     * ensuring the most up-to-date rules are always applied.
     */
    @Override
    public double calculateFreight() {
        BillingManager billing = BillingManager.getInstance();
        return billing.getBasePricePerKg() * getWeight() * FRAGILE_RATE_MULTIPLIER
               + billing.getFragileSurchargeRate();
    }

    @Override
    public double getBaseRate() {
        return BillingManager.getInstance().getBasePricePerKg()
               * FRAGILE_RATE_MULTIPLIER;
    }

    public String getPackagingRequirement() { return packagingRequirement; }
}
