package model.state;

import model.Waybill;

/**
 * Concrete State: SHIPPED
 * Entered after the package has been dispatched by the logistics carrier.
 * No further modifications or payments are possible.
 */
public class ShippedState implements WaybillState {

    @Override
    public void handle(Waybill waybill) {
        // State lifecycle hook – display responsibility belongs to the View layer.
    }

    @Override
    public String getStateName() {
        return "SHIPPED";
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
