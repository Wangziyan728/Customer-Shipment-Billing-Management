package model.state;

import model.Waybill;

/**
 * State interface for the State Design Pattern applied to Waybill lifecycle management.
 *
 * Design Pattern: State (Behavioural) - Week 7
 *
 * Each concrete state class encapsulates the behaviour specific to that
 * state, eliminating large if-else/switch blocks inside Waybill and making
 * the state transitions explicit and easy to extend.
 *
 * Waybill lifecycle: UNPAID → PAID → SHIPPED → DELIVERED
 */
public interface WaybillState {

    /**
     * Performs the state-specific action and prints a status message.
     *
     * @param waybill the Waybill context object holding this state
     */
    void handle(Waybill waybill);

    /**
     * Returns the display name of this state.
     *
     * @return state name string, e.g. "UNPAID"
     */
    String getStateName();

    /**
     * Indicates whether a waybill in this state can still be modified.
     * Only UNPAID waybills allow modifications.
     *
     * @return true if modification is permitted
     */
    boolean canModify();

    /**
     * Indicates whether a waybill in this state can be paid.
     * Only UNPAID waybills accept payment.
     *
     * @return true if payment is permitted
     */
    boolean canPay();
}
