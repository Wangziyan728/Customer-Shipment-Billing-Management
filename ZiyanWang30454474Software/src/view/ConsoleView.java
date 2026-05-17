package view;

import java.util.List;

import model.Address;
import model.BillingManager;
import model.Customer;
import model.PackagingOption;
import model.PackagingService;
import model.Payment;
import model.Waybill;
import notice.ShipmentNotice;

/**
 * MVC – View Layer
 *
 * ConsoleView is the sole class responsible for producing output to the
 * console. It contains zero business logic; it simply formats and prints data
 * it receives from the Controller.
 *
 * Separating output into ConsoleView means that if the interface is ever
 * changed (e.g. to a web front-end), only this class needs to be replaced – the
 * Model and Controller remain untouched.
 */
public class ConsoleView {

	// ── Welcome / Header ──────────────────────────────────────────────────

	public void displayWelcome() {
		System.out.println("╔══════════════════════════════════════════════╗");
		System.out.println("║    Express Logistics Management System       ║");
		System.out.println("║    Customer Shipment & Billing Module        ║");
		System.out.println("╚══════════════════════════════════════════════╝");
	}

	// ── Menus ─────────────────────────────────────────────────────────────

	public void displayMainMenu() {
		System.out.println("\n─── Main Menu ───────────────────────────────");
		System.out.println("  1. Customer Login");
		System.out.println("  2. Register New Account");
		System.out.println("  3. Admin Login");
		System.out.println("  0. Exit");
		System.out.print("Enter choice: ");
	}

	public void displayCustomerMenu() {
		System.out.println("\n─── Customer Menu ───────────────────────────");
		System.out.println("  1. View My Information");
		System.out.println("  2. Modify My Information");
		System.out.println("  3. Create Standard Shipment Waybill");
		System.out.println("  4. Create Fragile Shipment Waybill");
		System.out.println("  5. Create Heavy Goods Shipment Waybill");
		System.out.println("  6. View / Modify Unpaid Waybills");
		System.out.println("  7. Process Payment");
		System.out.println("  0. Logout");
		System.out.print("Enter choice: ");
	}

	public void displayAdminMenu() {
		System.out.println("\n─── Admin Menu ──────────────────────────────");
		System.out.println("  1. Modify Billing Rules");
		System.out.println("  2. View Current Billing Rules");
		System.out.println("  3. Modify Packaging Prices");
		System.out.println("  0. Logout");
		System.out.print("Enter choice: ");
	}

	public void displayPackagingMenu() {
		System.out.println("\n─── Packaging Options ───────────────────────");
		System.out.printf("  1. Small Cardboard Box  (< 30 cm)   ¥%.2f%n", PackagingOption.SMALL_BOX.getCost());
		System.out.printf("  2. Medium Cardboard Box (30–60 cm)  ¥%.2f%n", PackagingOption.MEDIUM_BOX.getCost());
		System.out.printf("  3. Large Cardboard Box  (> 60 cm)   ¥%.2f%n", PackagingOption.LARGE_BOX.getCost());
		System.out.printf("  4. Waterproof Stretch Film           ¥%.2f%n", PackagingOption.WATERPROOF_FILM.getCost());
		System.out.printf("  5. Bubble Wrap Padding               ¥%.2f%n", PackagingOption.BUBBLE_WRAP.getCost());
		System.out.println("  0. Done (confirm packaging)");
		System.out.print("Select option to add (or 0 to finish): ");
	}

	/** Displays current packaging option prices (for admin use after updating). */
	public void displayPackagingPrices() {
		System.out.println("\n─── Current Packaging Prices ─────────────────");
		System.out.printf("  Small Cardboard Box      : ¥%.2f%n", PackagingOption.SMALL_BOX.getCost());
		System.out.printf("  Medium Cardboard Box     : ¥%.2f%n", PackagingOption.MEDIUM_BOX.getCost());
		System.out.printf("  Large Cardboard Box      : ¥%.2f%n", PackagingOption.LARGE_BOX.getCost());
		System.out.printf("  Waterproof Stretch Film  : ¥%.2f%n", PackagingOption.WATERPROOF_FILM.getCost());
		System.out.printf("  Bubble Wrap Padding      : ¥%.2f%n", PackagingOption.BUBBLE_WRAP.getCost());
		System.out.println("─────────────────────────────────────────────");
	}

	public void displayPaymentMethodMenu() {
		System.out.println("\n─── Select Payment Method ───────────────────");
		System.out.println("  1. Alipay");
		System.out.println("  2. WeChat Pay");
		System.out.println("  3. Bank Transfer");
		System.out.println("  4. Cash on Delivery");
		System.out.print("Enter choice: ");
	}

	// ── Entity display ─────────────────────────────────────────────────────

	public void displayCustomerInfo(Customer customer) {
		System.out.println("\n─── Customer Information ────────────────────");
		System.out.println("  ID         : " + customer.getUserID());
		System.out.println("  Name       : " + customer.getCustomerName());
		System.out.println("  Contact    : " + customer.getContactNumber());
		if (customer.getDeliveryAddress() != null) {
			System.out.println("  Address    : " + customer.getDeliveryAddress().getFullAddress());
		}
		System.out.println("─────────────────────────────────────────────");
	}

	public void displayWaybill(Waybill waybill) {
		System.out.println("\n─── Waybill Summary ─────────────────────────");
		System.out.println("  " + waybill.toString());
		System.out.println("  Packaging  : " + waybill.getPackagingService().getSummary());
		System.out.println("─────────────────────────────────────────────");
	}

	/**
	 * Displays a full cost breakdown table after packaging is confirmed or after
	 * modifying an unpaid waybill.
	 */
	public void displayWaybillCostSummary(Waybill waybill) {
		PackagingService ps = waybill.getPackagingService();
		System.out.println(
				"\n\u256c\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2556");
		System.out.println("\u2551          SHIPMENT COST SUMMARY               \u2551");
		System.out.println(
				"\u2560\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2563");
		System.out.printf("║  Waybill ID   : %-28s║%n", waybill.getWaybillID());
		System.out.printf("║  Type         : %-28s║%n", truncate(waybill.getClass().getSimpleName(), 28));
		System.out.printf("║  Weight       : %-28s║%n", String.format("%.2f kg", waybill.getWeight()));
		if (waybill.getDestinationAddress() != null) {
			Address a = waybill.getDestinationAddress();
			System.out.printf("║  Destination  : %-28s║%n", truncate(a.getProvince() + " " + a.getCity(), 28));
			System.out.printf("║  Street       : %-28s║%n", truncate(a.getDetailedStreet(), 28));
			System.out.printf("║  Postal Code  : %-28s║%n", a.getPostalCode());
		}
		System.out.println(
				"\u2560\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2563");
		System.out.printf("\u2551  Freight cost : %-28s\u2551%n",
				String.format("\u00a5%.2f", waybill.getFreightCost()));
		System.out.printf("\u2551  Packaging    : %-28s\u2551%n",
				String.format("\u00a5%.2f", ps.getTotalPackagingCost()));
		System.out.printf("\u2551    Base fee   : %-28s\u2551%n",
				String.format("\u00a5%.2f", ps.getBasePackagingFee()));
		for (PackagingOption opt : ps.getSelectedOptions()) {
			System.out.printf("\u2551    %-42s\u2551%n",
					truncate("+ " + opt.getDescription() + "  \u00a5" + String.format("%.2f", opt.getCost()), 42));
		}
		System.out.println(
				"\u2560\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2563");
		System.out.printf("\u2551  TOTAL        : %-28s\u2551%n", String.format("\u00a5%.2f", waybill.getTotalCost()));
		System.out.println(
				"\u255a\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u255d");
	}

	public void displayWaybillList(List<Waybill> waybills) {
		if (waybills.isEmpty()) {
			displayMessage("No waybills found.");
			return;
		}
		System.out.println("\n─── Waybill List ────────────────────────────");
		for (int i = 0; i < waybills.size(); i++) {
			System.out.println("  [" + (i + 1) + "] " + waybills.get(i).toString());
		}
		System.out.println("─────────────────────────────────────────────");
	}

	public void displayBillingRules(BillingManager billing) {
		System.out.println("\n─── Current Billing Rules ───────────────────");
		System.out.printf("  Base price per kg            : ¥%.2f%n", billing.getBasePricePerKg());
		System.out.printf("  Fragile fixed surcharge      : ¥%.2f%n", billing.getFragileSurchargeRate());
		System.out.printf("  Heavy-goods surcharge per kg : ¥%.2f%n", billing.getHeavyGoodsPerKgSurcharge());
		System.out.println("─────────────────────────────────────────────");
	}

	public void displayPaymentConfirmation(Waybill waybill, Payment payment) {
		System.out.println("\n╔══════════════════════════════════════════════╗");
		System.out.println("║           PAYMENT CONFIRMATION               ║");
		System.out.println("╠══════════════════════════════════════════════╣");
		System.out.printf("║  Waybill ID   : %-28s║%n", waybill.getWaybillID());
		System.out.printf("║  Destination  : %-28s║%n", truncate(waybill.getDestinationAddress().getFullAddress(), 28));
		System.out.printf("║  Weight       : %-28s║%n", String.format("%.2f kg", waybill.getWeight()));
		System.out.printf("║  Freight cost : %-28s║%n", String.format("¥%.2f", waybill.getFreightCost()));
		System.out.printf("║  Packaging    : %-28s║%n",
				String.format("¥%.2f", waybill.getPackagingService().getTotalPackagingCost()));
		if (payment.getCoupon() != null) {
			System.out.printf("║  Coupon      : %-28s║%n", payment.getCoupon().getDiscountDescription());
		}
		System.out.printf("║  TOTAL DUE    : %-28s║%n", String.format("¥%.2f", payment.getAmount()));
		System.out.printf("║  Method       : %-28s║%n", payment.getPaymentMethod().getDisplayName());
		System.out.println("╚══════════════════════════════════════════════╝");
	}

	// ── Notification helpers ──────────────────────────────────────────────

	public void displayMessage(String msg) {
		System.out.println("[INFO]    " + msg);
	}

	public void displayError(String msg) {
		System.out.println("[ERROR]   " + msg);
	}

	public void displaySuccess(String msg) {
		System.out.println("[SUCCESS] " + msg);
	}

	/**
	 * MVC – routes the mandatory shipment notice through the View layer. Replaces
	 * the direct System.out call that was previously in
	 * ShipmentNotice.displayNotice().
	 */
	public void displayShipmentNotice() {
		System.out.println(ShipmentNotice.getNoticeContent());
	}

	// ── Private utility ───────────────────────────────────────────────────

	private String truncate(String s, int maxLen) {
		return s.length() <= maxLen ? s : s.substring(0, maxLen - 2) + "..";
	}
}
