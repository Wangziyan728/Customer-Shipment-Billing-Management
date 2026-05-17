package interfaces;

/**
 * Interface defining the contract for freight cost calculation.
 * Any class that can calculate freight charges must implement this interface.
 * Supports the Interface Segregation Principle (SOLID) by keeping
 * freight-related methods separate from other concerns.
 */
public interface FreightCalculable {

    /**
     * Calculates the freight cost for this shipment.
     * Each concrete waybill type must provide its own implementation
     * reflecting its specific pricing logic (polymorphism).
     *
     * @return the calculated freight cost in yuan (CNY)
     */
    double calculateFreight();

    /**
     * Returns the base rate per kilogram for this waybill type.
     * Used for freight estimation and billing breakdown display.
     *
     * @return base rate per kg in yuan
     */
    double getBaseRate();
}
