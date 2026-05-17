package model.state;

import model.Waybill;

/**
 * Concrete State: PAID
 * Entered after the customer completes payment.
 * A paid waybill cannot be modified or paid again.
 */
public class PaidState implements WaybillState {

    @Override
    public void handle(Waybill waybill) {
        // State lifecycle hook – display responsibility belongs to the View layer.
    }

    @Override
    public String getStateName() {
        return "PAID";
    }

    @Override
    public boolean canModify() {
        return false;
    }

    @Override
    public boolean canPay() {
        return false;
    }
}
