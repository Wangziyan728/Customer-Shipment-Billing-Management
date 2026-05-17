package model;

/**
 * Represents a discount coupon that can be applied to a payment.
 *
 * A coupon stores a discount rate (e.g. 0.9 = 10 % off) and can be used
 * exactly once.  Attempting to reuse a spent coupon throws an exception,
 * preventing double-discount abuse.
 */
public class Coupon {

    private final String couponCode;
    private final double discountRate;   // 0 < discountRate <= 1.0
    private       boolean used;

    /**
     * @param couponCode   unique code customers enter at checkout
     * @param discountRate multiplier applied to the total (e.g. 0.9 for 10 % off)
     * @throws IllegalArgumentException if discountRate is not in (0, 1]
     */
    public Coupon(String couponCode, double discountRate) {
        if (discountRate <= 0 || discountRate > 1.0) {
            throw new IllegalArgumentException(
                    "Discount rate must be in range (0, 1.0], got: " + discountRate);
        }
        this.couponCode   = couponCode;
        this.discountRate = discountRate;
        this.used         = false;
    }

    /**
     * Applies this coupon's discount to the given amount.
     *
     * @param originalAmount the pre-discount total in yuan
     * @return discounted amount
     * @throws IllegalStateException if the coupon has already been used
     */
    public double applyDiscount(double originalAmount) {
        if (used) {
            throw new IllegalStateException(
                    "Coupon '" + couponCode + "' has already been used.");
        }
        return originalAmount * discountRate;
    }

    /** Marks the coupon as spent so it cannot be reused. */
    public void markAsUsed() {
        this.used = true;
    }

    /**
     * Returns a human-readable discount description.
     *
     * @return e.g. "10% off"
     */
    public String getDiscountDescription() {
        int percentOff = (int) Math.round((1.0 - discountRate) * 100);
        return percentOff + "% off";
    }

    // ── Getters ───────────────────────────────────────────────────────────

    public String  getCouponCode()   { return couponCode; }
    public double  getDiscountRate() { return discountRate; }
    public boolean isUsed()          { return used; }
}
