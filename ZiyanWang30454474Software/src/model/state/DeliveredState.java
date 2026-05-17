package model.state;

import model.Waybill;

/**
 * Concrete State: DELIVERED
 * Terminal state – the package has been received by the recipient.
 * No further operations are permitted on a delivered waybill.
 */
public class DeliveredState implements WaybillState {

    @Override
    public void handle(Waybill waybill) {
        // State lifecycle hook – display responsibility belongs to the View layer.
    }

    @Override
    public String getStateName() {
        return "DELIVERED";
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
