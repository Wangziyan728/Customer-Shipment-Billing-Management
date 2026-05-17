package model.state;

import model.Waybill;

/**
 * Concrete State: UNPAID
 * The initial state of every newly created waybill.
 * In this state the waybill may be modified and payment is allowed.
 */
public class UnpaidState implements WaybillState {

    @Override
    public void handle(Waybill waybill) {
        // State lifecycle hook – display responsibility belongs to the View layer.
    }

    @Override
    public String getStateName() {
        return "UNPAID";
    }

    @Override
    public boolean canModify() {
        return true;
    }

    @Override
    public boolean canPay() {
        return true;
    }
}
