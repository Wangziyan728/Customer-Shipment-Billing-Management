import java.util.List;
import java.util.Scanner;

import controller.AdminController;
import controller.CustomerController;
import model.Address;
import model.Admin;
import model.BillingManager;
import model.Coupon;
import model.Customer;
import model.CustomerRegistry;
import model.PackagingOption;
import model.Payment;
import model.Waybill;
import view.ConsoleView;

/**
 * Application entry point.
 *
 * MVC – Controller + View wiring. Main instantiates the Model objects, injects
 * them into Controllers along with a shared ConsoleView, then drives the
 * top-level menu loop.
 *
 * A CustomerRegistry holds all registered customer accounts in memory. One demo
 * account (john / pass123) is seeded at startup so the system can be used
 * immediately without registering first.
 *
 * Note: This is a command-line, in-memory application. No database or GUI
 * components are used.
 */
public class Main {

	private static final Scanner scanner = new Scanner(System.in);
	private static final ConsoleView view = new ConsoleView();

	public static void main(String[] args) {
		view.displayWelcome();

		// ── In-memory customer registry ──────────────────────────────────
		CustomerRegistry registry = new CustomerRegistry();

		// Seed one demo customer so the system is usable out-of-the-box
		Address demoAddress = new Address("Guangdong", "Shenzhen", "Nanshan", "123 Tech Road", "518000");
		registry.register("john", "pass123", "John Wang", "13800138000", demoAddress);

		// ── Admin (single hard-coded account) ────────────────────────────
		Admin admin = new Admin("A001", "admin", "admin123", "SENIOR");
		AdminController adminCtrl = new AdminController(admin, view);

		// ── Main loop ─────────────────────────────────────────────────────
		boolean running = true;
		while (running) {
			view.displayMainMenu();
			String choice = scanner.nextLine().trim();
			switch (choice) {
			case "1":
				handleCustomerLogin(registry);
				break;
			case "2":
				handleCustomerRegistration(registry);
				break;
			case "3":
				if (handleAdminLogin(adminCtrl)) {
					adminMenu(adminCtrl);
				}
				break;
			case "0":
				running = false;
				view.displayMessage("Thank you for using Express Logistics Management System. Goodbye!");
				break;
			default:
				view.displayError("Invalid choice. Please enter 0, 1, 2, or 3.");
			}
		}
		scanner.close();
	}

	// ── Customer login ────────────────────────────────────────────────────

	private static void handleCustomerLogin(CustomerRegistry registry) {
		System.out.print("Username: ");
		String username = scanner.nextLine().trim();
		System.out.print("Password: ");
		String password = scanner.nextLine().trim();

		Customer customer = registry.findByUsername(username);
		if (customer == null) {
			view.displayError("Username not found. Please register first.");
			return;
		}

		CustomerController ctrl = new CustomerController(customer, view, scanner);
		if (ctrl.login(username, password)) {
			view.displaySuccess("Login successful! Welcome, " + customer.getCustomerName() + ".");
			customerMenu(ctrl);
		} else {
			view.displayError("Incorrect password.");
		}
	}

	// ── Customer registration ─────────────────────────────────────────────

	private static void handleCustomerRegistration(CustomerRegistry registry) {
		System.out.println("\n─── Register New Account ────────────────────");

		System.out.print("Choose a username: ");
		String username = scanner.nextLine().trim();
		if (username.isEmpty()) {
			view.displayError("Username cannot be empty.");
			return;
		}

		System.out.print("Choose a password: ");
		String password = scanner.nextLine().trim();
		if (password.isEmpty()) {
			view.displayError("Password cannot be empty.");
			return;
		}

		System.out.print("Your full name: ");
		String name = scanner.nextLine().trim();

		System.out.print("Contact number: ");
		String contact = scanner.nextLine().trim();

		System.out.println("Enter your default delivery address:");
		Address address = promptAddress();

		boolean success = registry.register(username, password, name, contact, address);
		if (success) {
			view.displaySuccess("Account registered successfully! You may now log in with username: " + username);
		} else {
			view.displayError("Username '" + username + "' is already taken. Please choose another.");
		}
	}

	// ── Admin login ───────────────────────────────────────────────────────

	private static boolean handleAdminLogin(AdminController ctrl) {
		System.out.print("Admin username: ");
		String username = scanner.nextLine().trim();
		System.out.print("Admin password: ");
		String password = scanner.nextLine().trim();
		if (ctrl.login(username, password)) {
			view.displaySuccess("Admin login successful!");
			return true;
		}
		view.displayError("Invalid admin credentials.");
		return false;
	}

	// ── Customer menu loop ────────────────────────────────────────────────

	private static void customerMenu(CustomerController ctrl) {
		boolean inMenu = true;
		while (inMenu) {
			view.displayCustomerMenu();
			String choice = scanner.nextLine().trim();
			switch (choice) {
			case "1":
				ctrl.viewCustomerInfo();
				break;
			case "2":
				handleModifyCustomerInfo(ctrl);
				break;
			case "3":
				handleCreateStandard(ctrl);
				break;
			case "4":
				handleCreateFragile(ctrl);
				break;
			case "5":
				handleCreateHeavy(ctrl);
				break;
			case "6":
				handleModifyUnpaidWaybill(ctrl);
				break;
			case "7":
				handlePayment(ctrl);
				break;
			case "0":
				ctrl.logout();
				inMenu = false;
				break;
			default:
				view.displayError("Invalid choice.");
			}
		}
	}

	// ── Admin menu loop ───────────────────────────────────────────────────

	private static void adminMenu(AdminController ctrl) {
		boolean inMenu = true;
		while (inMenu) {
			view.displayAdminMenu();
			String choice = scanner.nextLine().trim();
			switch (choice) {
			case "1":
				handleModifyBillingRules(ctrl);
				break;
			case "2":
				ctrl.viewBillingRules();
				break;
			case "3":
				handleModifyPackagingPrices(ctrl);
				break;
			case "0":
				ctrl.logout();
				inMenu = false;
				break;
			default:
				view.displayError("Invalid choice.");
			}
		}
	}

	// ── Modify customer info (form style) ──────────────────────────────

	private static void handleModifyCustomerInfo(CustomerController ctrl) {
		Customer c = ctrl.getCurrentCustomer();
		Address a = c.getDeliveryAddress();

		System.out.println("\n─── Modify Your Information ─────────────────");
		System.out.println("  (Press Enter to keep the current value)");
		System.out.println();

		System.out.printf("  Full name      [current: %-20s]: ", c.getCustomerName());
		String name = scanner.nextLine().trim();

		System.out.printf("  Contact No.    [current: %-20s]: ", c.getContactNumber());
		String contact = scanner.nextLine().trim();

		System.out.println("  ── Delivery Address ────────────────────────");
		System.out.printf("  Province       [current: %-20s]: ", a != null ? a.getProvince() : "");
		String province = scanner.nextLine().trim();

		System.out.printf("  City           [current: %-20s]: ", a != null ? a.getCity() : "");
		String city = scanner.nextLine().trim();

		System.out.printf("  Street         [current: %-20s]: ", a != null ? a.getDetailedStreet() : "");
		String street = scanner.nextLine().trim();

		System.out.printf("  Postal code    [current: %-20s]: ", a != null ? a.getPostalCode() : "");
		String postal = scanner.nextLine().trim();

		System.out.println();
		System.out.print("  Confirm changes? (y / n): ");
		if (!"y".equals(scanner.nextLine().trim().toLowerCase())) {
			view.displayMessage("Edit cancelled. No changes applied.");
			return;
		}

		boolean anyChange = false;
		if (!name.isEmpty()) {
			ctrl.modifyCustomerInfo("customerName", name);
			anyChange = true;
		}
		if (!contact.isEmpty()) {
			ctrl.modifyCustomerInfo("contactNumber", contact);
			anyChange = true;
		}
		if (!province.isEmpty()) {
			ctrl.modifyCustomerInfo("address.province", province);
			anyChange = true;
		}
		if (!city.isEmpty()) {
			ctrl.modifyCustomerInfo("address.city", city);
			anyChange = true;
		}
		if (!street.isEmpty()) {
			ctrl.modifyCustomerInfo("address.street", street);
			anyChange = true;
		}
		if (!postal.isEmpty()) {
			ctrl.modifyCustomerInfo("address.postalCode", postal);
			anyChange = true;
		}

		if (!anyChange)
			view.displayMessage("No fields changed.");
	}

	// ── Waybill creation helpers ──────────────────────────────────────────

	private static void handleCreateStandard(CustomerController ctrl) {
		Address dest = promptAddress();
		System.out.print("Package weight (kg): ");
		double weight = parseDouble(scanner.nextLine().trim(), -1);
		if (weight > 0)
			ctrl.createStandardWaybill(weight, dest, 3); // system default: 3 days
		else
			view.displayError("Invalid weight.");
	}

	private static void handleCreateFragile(CustomerController ctrl) {
		Address dest = promptAddress();
		System.out.print("Package weight (kg): ");
		double weight = parseDouble(scanner.nextLine().trim(), -1);
		System.out.print("Special packaging requirement: ");
		String req = scanner.nextLine().trim();
		if (weight > 0)
			ctrl.createFragileWaybill(weight, dest, req);
		else
			view.displayError("Invalid weight.");
	}

	private static void handleCreateHeavy(CustomerController ctrl) {
		Address dest = promptAddress();
		System.out.print("Package weight (kg): ");
		double weight = parseDouble(scanner.nextLine().trim(), -1);
		if (weight > 0)
			ctrl.createHeavyGoodsWaybill(weight, dest, 20.0); // system default threshold: 20 kg
		else
			view.displayError("Invalid weight.");
	}

	private static void handlePayment(CustomerController ctrl) {
		List<Waybill> unpaid = ctrl.getUnpaidWaybills();
		view.displayWaybillList(unpaid);
		if (unpaid.isEmpty())
			return;

		// ── Step 1: select waybill by number ────────────────────────────
		System.out.print("Select waybill number to pay (1-" + unpaid.size() + "): ");
		int idx = parseIntSafe(scanner.nextLine().trim(), 0) - 1;
		if (idx < 0 || idx >= unpaid.size()) {
			view.displayError("Invalid selection.");
			return;
		}
		Waybill selected = unpaid.get(idx);
		String wid = selected.getWaybillID();

		// Show full waybill detail before payment
		view.displayWaybill(selected);

		// ── Step 2: choose payment method ───────────────────────────────
		view.displayPaymentMethodMenu();
		String methodChoice = scanner.nextLine().trim();
		Payment.PaymentMethod method;
		switch (methodChoice) {
		case "1":
			method = Payment.PaymentMethod.ALIPAY;
			break;
		case "2":
			method = Payment.PaymentMethod.WECHAT_PAY;
			break;
		case "3":
			method = Payment.PaymentMethod.BANK_TRANSFER;
			break;
		default:
			method = Payment.PaymentMethod.CASH;
			break;
		}

		// ── Step 3: select coupon from built-in list ────────────────────
		System.out.println("\n─── Select Coupon (optional) ───────────────────");
		System.out.println("  0. No coupon");
		System.out.println("  1. DISC10  – 10% off  (×0.90)");
		System.out.println("  2. DISC20  – 20% off  (×0.80)");
		System.out.print("Enter choice: ");
		Coupon coupon = null;
		switch (scanner.nextLine().trim()) {
		case "1":
			coupon = new Coupon("DISC10", 0.90);
			view.displayMessage("Coupon DISC10 applied: 10% off.");
			break;
		case "2":
			coupon = new Coupon("DISC20", 0.80);
			view.displayMessage("Coupon DISC20 applied: 20% off.");
			break;
		default:
			view.displayMessage("No coupon selected.");
		}

		ctrl.processPayment(wid, method, coupon);
	}

	// ── Address input helper ──────────────────────────────────────────────

	// ── Admin: modify billing rules (form style) ──────────────────────────

	private static void handleModifyBillingRules(AdminController ctrl) {
		System.out.println(
				"\n\u2500\u2500\u2500 Modify Billing Rules \u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500");
		view.displayBillingRules(BillingManager.getInstance());
		System.out.println("  (Press Enter to keep the current value)");
		System.out.println();

		BillingManager bm = BillingManager.getInstance();
		System.out.printf("  Base price per kg          [current: \u00a5%.2f]: ", bm.getBasePricePerKg());
		String s1 = scanner.nextLine().trim();

		System.out.printf("  Fragile fixed surcharge    [current: \u00a5%.2f]: ", bm.getFragileSurchargeRate());
		String s2 = scanner.nextLine().trim();

		System.out.printf("  Heavy-goods surcharge/kg   [current: \u00a5%.2f]: ", bm.getHeavyGoodsPerKgSurcharge());
		String s3 = scanner.nextLine().trim();

		double base = s1.isEmpty() ? bm.getBasePricePerKg() : parseDouble(s1, -1);
		double fragile = s2.isEmpty() ? bm.getFragileSurchargeRate() : parseDouble(s2, -1);
		double heavy = s3.isEmpty() ? bm.getHeavyGoodsPerKgSurcharge() : parseDouble(s3, -1);

		ctrl.modifyBillingRules(base, fragile, heavy);
	}

	// ── Admin: modify packaging prices (form style) ────────────────────────

	private static void handleModifyPackagingPrices(AdminController ctrl) {
		System.out.println(
				"\n\u2500\u2500\u2500 Modify Packaging Prices \u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500");
		view.displayPackagingPrices();
		System.out.println("  (Press Enter to keep the current price)");
		System.out.println();

		System.out.printf("  Small Cardboard Box      [current: \u00a5%.2f]: ", PackagingOption.SMALL_BOX.getCost());
		String s1 = scanner.nextLine().trim();

		System.out.printf("  Medium Cardboard Box     [current: \u00a5%.2f]: ", PackagingOption.MEDIUM_BOX.getCost());
		String s2 = scanner.nextLine().trim();

		System.out.printf("  Large Cardboard Box      [current: \u00a5%.2f]: ", PackagingOption.LARGE_BOX.getCost());
		String s3 = scanner.nextLine().trim();

		System.out.printf("  Waterproof Stretch Film  [current: \u00a5%.2f]: ",
				PackagingOption.WATERPROOF_FILM.getCost());
		String s4 = scanner.nextLine().trim();

		System.out.printf("  Bubble Wrap Padding      [current: \u00a5%.2f]: ", PackagingOption.BUBBLE_WRAP.getCost());
		String s5 = scanner.nextLine().trim();

		double p1 = s1.isEmpty() ? PackagingOption.SMALL_BOX.getCost() : parseDouble(s1, -1);
		double p2 = s2.isEmpty() ? PackagingOption.MEDIUM_BOX.getCost() : parseDouble(s2, -1);
		double p3 = s3.isEmpty() ? PackagingOption.LARGE_BOX.getCost() : parseDouble(s3, -1);
		double p4 = s4.isEmpty() ? PackagingOption.WATERPROOF_FILM.getCost() : parseDouble(s4, -1);
		double p5 = s5.isEmpty() ? PackagingOption.BUBBLE_WRAP.getCost() : parseDouble(s5, -1);

		ctrl.modifyPackagingPrices(p1, p2, p3, p4, p5);
	}

	// ── Customer: view/modify unpaid waybill (form style) ────────────────────

	private static void handleModifyUnpaidWaybill(CustomerController ctrl) {
		List<Waybill> unpaid = ctrl.getUnpaidWaybills();
		if (unpaid.isEmpty()) {
			view.displayMessage("No unpaid waybills found.");
			return;
		}

		// Step 1: show numbered list and let customer choose
		view.displayWaybillList(unpaid);
		System.out.print("Select waybill number to modify (1-" + unpaid.size() + "): ");
		int idx = parseIntSafe(scanner.nextLine().trim(), 0) - 1;
		if (idx < 0 || idx >= unpaid.size()) {
			view.displayError("Invalid selection.");
			return;
		}
		Waybill w = unpaid.get(idx);

		// Show full current details before the edit form
		view.displayWaybillCostSummary(w);

		// Step 2: form with current values pre-filled
		System.out.println("\n\u2500\u2500\u2500 Modify Waybill: " + w.getWaybillID()
				+ " \u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500");
		System.out.println("  (Press Enter to keep the current value)");
		System.out.println();

		Address dest = w.getDestinationAddress();

		System.out.printf("  Weight (kg)      [current: %.2f]: ", w.getWeight());
		String weightStr = scanner.nextLine().trim();

		System.out.println(
				"  \u2500\u2500 Destination Address \u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500");
		System.out.printf("  Province         [current: %-15s]: ", dest != null ? dest.getProvince() : "");
		String province = scanner.nextLine().trim();

		System.out.printf("  City             [current: %-15s]: ", dest != null ? dest.getCity() : "");
		String city = scanner.nextLine().trim();

		System.out.printf("  Detailed street  [current: %-15s]: ", dest != null ? dest.getDetailedStreet() : "");
		String street = scanner.nextLine().trim();

		System.out.printf("  Postal code      [current: %-15s]: ", dest != null ? dest.getPostalCode() : "");
		String postal = scanner.nextLine().trim();

		// Step 3: ask about packaging reconfiguration (AFTER filling fields)
		System.out.println();
		System.out.print("  Reconfigure packaging? (y / n): ");
		boolean reconfigPkg = "y".equals(scanner.nextLine().trim().toLowerCase());

		// Step 4: apply field changes
		boolean anyChange = false;
		if (!weightStr.isEmpty())
			anyChange |= ctrl.modifyUnpaidWaybill(w.getWaybillID(), "weight", weightStr);
		if (!province.isEmpty())
			anyChange |= ctrl.modifyUnpaidWaybill(w.getWaybillID(), "address.province", province);
		if (!city.isEmpty())
			anyChange |= ctrl.modifyUnpaidWaybill(w.getWaybillID(), "address.city", city);
		if (!street.isEmpty())
			anyChange |= ctrl.modifyUnpaidWaybill(w.getWaybillID(), "address.street", street);
		if (!postal.isEmpty())
			anyChange |= ctrl.modifyUnpaidWaybill(w.getWaybillID(), "address.postalCode", postal);

		// Step 5: reconfigure packaging if requested (show prices first)
		if (reconfigPkg) {
			view.displayPackagingPrices();
			w.getPackagingService().clearOptions();
			ctrl.configurePackaging(w);
			anyChange = true;
		}

		// Step 6: show final cost summary table
		if (!anyChange) {
			view.displayMessage("No fields changed.");
		} else {
			view.displayWaybillCostSummary(w);
		}
	}

	// ── Address input helper ──────────────────────────────────────────────

	private static Address promptAddress() {
		System.out.print("Province: ");
		String province = scanner.nextLine().trim();
		System.out.print("City: ");
		String city = scanner.nextLine().trim();
		System.out.print("Detailed street: ");
		String street = scanner.nextLine().trim();
		System.out.print("Postal code: ");
		String postal = scanner.nextLine().trim();
		return new Address(province, city, "", street, postal);
	}

	// ── Parsing utilities ─────────────────────────────────────────────────

	private static double parseDouble(String s, double fallback) {
		try {
			return Double.parseDouble(s);
		} catch (NumberFormatException e) {
			return fallback;
		}
	}

	private static int parseIntSafe(String s, int fallback) {
		try {
			return Integer.parseInt(s);
		} catch (NumberFormatException e) {
			return fallback;
		}
	}
}
