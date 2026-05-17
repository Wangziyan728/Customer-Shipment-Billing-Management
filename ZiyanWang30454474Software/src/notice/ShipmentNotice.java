package notice;

/**
 * Manages the mandatory shipment notice that customers must acknowledge
 * before any waybill can be created.
 *
 * The notice content covers prohibited items, legal liability, and
 * platform terms of service.  A customer must type "agree" in the console
 * to set the acknowledged flag; without acknowledgement the CustomerController
 * refuses to proceed with waybill creation.
 *
 * This class encapsulates both the notice text and the acknowledgement state,
 * keeping the ConsoleView clean and testable.
 */
public class ShipmentNotice {

    private static final String NOTICE_CONTENT =
        "\n╔══════════════════════════════════════════════════════════════╗\n"
        + "║           SHIPMENT NOTICE – PLEASE READ CAREFULLY           ║\n"
        + "╠══════════════════════════════════════════════════════════════╣\n"
        + "║ 1. PROHIBITED ITEMS                                          ║\n"
        + "║    Flammable / explosive substances, toxic or corrosive      ║\n"
        + "║    chemicals, radioactive materials, weapons, narcotics and  ║\n"
        + "║    any items banned under applicable national laws are       ║\n"
        + "║    strictly forbidden.                                       ║\n"
        + "║                                                              ║\n"
        + "║ 2. LEGAL LIABILITY                                           ║\n"
        + "║    Shipping prohibited items may result in criminal          ║\n"
        + "║    prosecution under the Criminal Law of the PRC and         ║\n"
        + "║    relevant postal / customs regulations.                    ║\n"
        + "║                                                              ║\n"
        + "║ 3. PACKAGING RESPONSIBILITY                                  ║\n"
        + "║    You are solely responsible for the adequate packaging     ║\n"
        + "║    of fragile, perishable, or high-value goods.              ║\n"
        + "║                                                              ║\n"
        + "║ 4. DECLARED VALUE                                            ║\n"
        + "║    Ensure your declared value is accurate.  Fraudulent       ║\n"
        + "║    declarations may void insurance cover and incur fines.   ║\n"
        + "║                                                              ║\n"
        + "║ 5. PERSONAL DATA                                             ║\n"
        + "║    Your personal information will only be used for shipment  ║\n"
        + "║    processing in accordance with our Privacy Policy.         ║\n"
        + "╚══════════════════════════════════════════════════════════════╝\n";

    private boolean acknowledged;

    public ShipmentNotice() {
        this.acknowledged = false;
    }

    /** Sets the acknowledged flag to true. */
    public void acknowledge() {
        this.acknowledged = true;
    }

    /**
     * Returns whether the customer has confirmed reading the notice.
     *
     * @return true if acknowledged
     */
    public boolean isAcknowledged() {
        return acknowledged;
    }

    /** Provides access to the static notice text for display or testing. */
    public static String getNoticeContent() {
        return NOTICE_CONTENT;
    }
}
