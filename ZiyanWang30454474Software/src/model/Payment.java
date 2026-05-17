package model;

/**
 * Records a payment transaction for a waybill.
 *
 * A Payment captures the chosen PaymentMethod, the final amount (after any
 * coupon discount), and the completion status.  Displaying a payment
 * confirmation screen (showing the full waybill details before the customer
 * confirms) is handled by the View layer; this class only stores the data.
 *
 * Responsibility boundary: Payment is a pure data-holder for financial
 * records.  Business rules (e.g. only UNPAID waybills can be paid) are
 * enforced by CustomerController, keeping this class simple and testable.
 */
public class Payment {

    /** Supported payment channels. */
    public enum PaymentMethod {
        ALIPAY       ("Alipay"),
        WECHAT_PAY   ("WeChat Pay"),
        BANK_TRANSFER("Bank Transfer"),
        CASH         ("Cash on Delivery");

        private final String displayName;

        PaymentMethod(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() { return displayName; }
    }

    private final String        paymentID;
    private final String        waybillID;
    private       double        amount;        // may be reduced by coupon
    private final PaymentMethod paymentMethod;
    private       boolean       completed;
    private       Coupon        coupon;        // null if no coupon applied

    /**
     * @param paymentID     unique payment reference (e.g. "PAY0001")
     * @param waybillID     the waybill being paid
     * @param amount        initial amount before any coupon discount
     * @param paymentMethod chosen payment channel
     */
    public Payment(String paymentID, String waybillID,
                   double amount, PaymentMethod paymentMethod) {
        this.paymentID     = paymentID;
        this.waybillID     = waybillID;
        this.amount        = amount;
        this.paymentMethod = paymentMethod;
        this.completed     = false;
        this.coupon        = null;
    }

    /**
     * Applies a coupon discount to the current amount.
     * The coupon is marked as used immediately to prevent reuse.
     *
     * @param coupon a valid, unused Coupon
     */
    public void applyCoupon(Coupon coupon) {
        if (coupon != null && !coupon.isUsed()) {
            this.amount = coupon.applyDiscount(this.amount);
            coupon.markAsUsed();
            this.coupon = coupon;
        }
    }

    /**
     * Finalises the payment.  Returns false if the amount is zero or negative.
     *
     * @return true if payment was successfully processed
     */
    public boolean processPayment() {
        if (amount <= 0) {
            return false;
        }
        this.completed = true;
        return true;
    }

    // ── Getters ───────────────────────────────────────────────────────────

    public String        getPaymentID()     { return paymentID; }
    public String        getWaybillID()     { return waybillID; }
    public double        getAmount()        { return amount; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public boolean       isCompleted()      { return completed; }
    public Coupon        getCoupon()        { return coupon; }
}
