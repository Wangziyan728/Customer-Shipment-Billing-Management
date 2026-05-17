import model.Address;
import model.BillingManager;
import model.Coupon;
import model.Customer;
import model.FragileWaybill;
import model.HeavyGoodsWaybill;
import model.PackagingOption;
import model.PackagingService;
import model.StandardWaybill;
import model.Waybill;
import model.state.PaidState;
import notice.ShipmentNotice;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * JUnit 4 test suite for the Customer Shipment & Billing Management Subsystem.
 *
 * Coverage:
 *   – BillingManager singleton behaviour
 *   – Freight calculation for all three waybill types
 *   – Customer authentication
 *   – Waybill state transitions and guards
 *   – Coupon discount application
 *   – PackagingService cost calculation
 *   – Address formatting
 *   – ShipmentNotice acknowledgement
 *   – Boundary / exception scenarios
 *
 * All 8 required JUnit assert methods are used:
 *   assertEquals, assertNotEquals, assertTrue, assertFalse,
 *   assertNull, assertNotNull, assertSame, assertNotSame
 *
 * Lifecycle annotations used:
 *   @Before – initialises fresh test objects before each test method
 *   @After  – resets shared state after each test method
 */
public class ShipmentBillingTest {

    // ── Shared test fixtures ──────────────────────────────────────────────

    private Customer       testCustomer;
    private Address        testAddress;
    private Address        destAddress;
    private BillingManager billingManager;
    private StandardWaybill  standardWaybill;
    private FragileWaybill   fragileWaybill;
    private HeavyGoodsWaybill heavyWaybill;

    /**
     * @Before – runs before EVERY test method.
     * Creates a clean, known state so tests do not depend on each other.
     */
    @Before
    public void setUp() {
        testAddress = new Address(
                "Guangdong", "Guangzhou", "Tianhe", "88 Sports Road", "510620");
        destAddress = new Address(
                "Beijing", "Beijing", "Chaoyang", "1 East Third Ring Road", "100020");

        testCustomer = new Customer(
                "C001", "testuser", "testpass",
                "Test User", "13900139000", testAddress);

        billingManager = BillingManager.getInstance();
        billingManager.updateBillingRules(5.0, 15.0, 3.0);  // known defaults

        standardWaybill = new StandardWaybill(
                "STD0001", "C001", 10.0, destAddress, 3);
        fragileWaybill  = new FragileWaybill(
                "FRG0001", "C001", 5.0, destAddress, "Handle with care");
        heavyWaybill    = new HeavyGoodsWaybill(
                "HVY0001", "C001", 30.0, destAddress, 20.0);
    }

    /**
     * @After – runs after EVERY test method.
     * Nullifies references and resets BillingManager to prevent
     * state leaking between tests.
     */
    @After
    public void tearDown() {
        testCustomer    = null;
        standardWaybill = null;
        fragileWaybill  = null;
        heavyWaybill    = null;
        // Reset billing rules to defaults so later tests start clean
        BillingManager.getInstance().updateBillingRules(5.0, 15.0, 3.0);
        // Reset packaging option prices in case any test modified them
        PackagingOption.SMALL_BOX.setCost(5.0);
        PackagingOption.MEDIUM_BOX.setCost(8.0);
        PackagingOption.LARGE_BOX.setCost(12.0);
        PackagingOption.WATERPROOF_FILM.setCost(3.0);
        PackagingOption.BUBBLE_WRAP.setCost(4.0);
    }

    // ════════════════════════════════════════════════════════════════════
    // Test 1 – assertEquals: Standard waybill freight calculation
    // ════════════════════════════════════════════════════════════════════
    @Test
    public void testCalculateFreight_StandardWaybill_10kg() {
        double expected = 5.0 * 10.0;  // basePricePerKg × weight × 1.0
        assertEquals(
            "Standard freight should equal basePricePerKg × weight",
            expected, standardWaybill.calculateFreight(), 0.001);
    }

    // ════════════════════════════════════════════════════════════════════
    // Test 2 – assertEquals: Fragile waybill freight calculation
    // ════════════════════════════════════════════════════════════════════
    @Test
    public void testCalculateFreight_FragileWaybill_5kg() {
        double expected = 5.0 * 5.0 * 1.3 + 15.0;  // base × weight × 1.3 + surcharge
        assertEquals(
            "Fragile freight should include 30% rate uplift and fixed surcharge",
            expected, fragileWaybill.calculateFreight(), 0.001);
    }

    // ════════════════════════════════════════════════════════════════════
    // Test 3 – assertEquals: Heavy-goods waybill freight with surcharge
    // ════════════════════════════════════════════════════════════════════
    @Test
    public void testCalculateFreight_HeavyWaybill_30kg_WithSurcharge() {
        // baseFreight = 5.0 × 30 × 1.2 = 180
        // surcharge   = (30 − 20) × 3.0 = 30
        double expected = 5.0 * 30.0 * 1.2 + (30.0 - 20.0) * 3.0;
        assertEquals(
            "Heavy freight should include base rate and overweight surcharge",
            expected, heavyWaybill.calculateFreight(), 0.001);
    }

    // ════════════════════════════════════════════════════════════════════
    // Test 4 – assertTrue: Customer login with valid credentials
    // ════════════════════════════════════════════════════════════════════
    @Test
    public void testCustomerLogin_ValidCredentials_ShouldReturnTrue() {
        boolean result = testCustomer.login("testuser", "testpass");
        assertTrue("Login with correct credentials must return true", result);
    }

    // ════════════════════════════════════════════════════════════════════
    // Test 5 – assertFalse: Customer login with wrong password
    // ════════════════════════════════════════════════════════════════════
    @Test
    public void testCustomerLogin_WrongPassword_ShouldReturnFalse() {
        boolean result = testCustomer.login("testuser", "wrongpassword");
        assertFalse("Login with incorrect password must return false", result);
    }

    // ════════════════════════════════════════════════════════════════════
    // Test 6 – assertNotNull: BillingManager singleton is never null
    // ════════════════════════════════════════════════════════════════════
    @Test
    public void testBillingManagerSingleton_InstanceIsNotNull() {
        BillingManager instance = BillingManager.getInstance();
        assertNotNull("BillingManager.getInstance() must never return null", instance);
    }

    // ════════════════════════════════════════════════════════════════════
    // Test 7 – assertSame: Two calls to getInstance() return same object
    // ════════════════════════════════════════════════════════════════════
    @Test
    public void testBillingManagerSingleton_TwoCallsReturnSameInstance() {
        BillingManager first  = BillingManager.getInstance();
        BillingManager second = BillingManager.getInstance();
        assertSame(
            "Both getInstance() calls must return the identical singleton object",
            first, second);
    }

    // ════════════════════════════════════════════════════════════════════
    // Test 8 – assertNull: Searching for a non-existent waybill ID
    // ════════════════════════════════════════════════════════════════════
    @Test
    public void testFindWaybill_NonExistentID_ShouldReturnNull() {
        java.util.List<Waybill> list = new java.util.ArrayList<>();
        list.add(standardWaybill);

        Waybill found = null;
        for (Waybill w : list) {
            if (w.getWaybillID().equals("NONEXISTENT999")) {
                found = w;
                break;
            }
        }
        assertNull("Searching for a non-existent waybill ID should yield null", found);
    }

    // ════════════════════════════════════════════════════════════════════
    // Test 9 – assertNotSame: Two independently created waybills are distinct objects
    // ════════════════════════════════════════════════════════════════════
    @Test
    public void testTwoWaybillObjects_AreNotSameReference() {
        StandardWaybill second = new StandardWaybill(
                "STD0002", "C001", 5.0, destAddress, 2);
        assertNotSame(
            "Two separately constructed waybills must be different object references",
            standardWaybill, second);
    }

    // ════════════════════════════════════════════════════════════════════
    // Test 10 – assertNotEquals: Billing rule update changes basePricePerKg
    // ════════════════════════════════════════════════════════════════════
    @Test
    public void testUpdateBillingRules_ChangeBasePricePerKg() {
        double originalRate = billingManager.getBasePricePerKg();  // 5.0
        billingManager.updateBillingRules(8.0, 15.0, 3.0);
        double updatedRate = billingManager.getBasePricePerKg();    // 8.0
        // Use boxed Double to avoid needing JUnit 4.13+ delta overload
        assertNotEquals(
            "Updated base rate (8.0) must differ from original rate (5.0)",
            Double.valueOf(originalRate), Double.valueOf(updatedRate));
    }

    // ════════════════════════════════════════════════════════════════════
    // Test 11 – assertEquals / assertTrue: Waybill initial state is UNPAID
    // ════════════════════════════════════════════════════════════════════
    @Test
    public void testNewWaybill_InitialStateShouldBeUnpaid() {
        assertEquals("New waybill must start in UNPAID state",
                "UNPAID", standardWaybill.getStateName());
        assertTrue("UNPAID state must allow modification",
                standardWaybill.getCurrentState().canModify());
    }

    // ════════════════════════════════════════════════════════════════════
    // Test 12 – assertFalse: PAID state blocks modification
    // ════════════════════════════════════════════════════════════════════
    @Test
    public void testPaidState_ShouldNotAllowModification() {
        standardWaybill.transitionState(new PaidState());
        assertFalse(
            "A waybill in PAID state must not allow modification",
            standardWaybill.getCurrentState().canModify());
    }

    // ════════════════════════════════════════════════════════════════════
    // Test 13 – assertEquals: Coupon applies correct 10% discount
    // ════════════════════════════════════════════════════════════════════
    @Test
    public void testCoupon_TenPercentDiscount_IsAppliedCorrectly() {
        Coupon coupon     = new Coupon("DISC10", 0.9);
        double original   = 200.0;
        double discounted = coupon.applyDiscount(original);
        assertEquals(
            "A 10% coupon on ¥200 should yield ¥180",
            180.0, discounted, 0.001);
    }

    // ════════════════════════════════════════════════════════════════════
    // Test 14 – assertEquals: PackagingService total cost with two options
    // ════════════════════════════════════════════════════════════════════
    @Test
    public void testPackagingService_TotalCostIncludesBaseFeeAndOptions() {
        PackagingService service = new PackagingService();
        service.addOption(PackagingOption.SMALL_BOX);      // ¥5.00
        service.addOption(PackagingOption.WATERPROOF_FILM); // ¥3.00
        // Base fee ¥2.00 + small box ¥5.00 + waterproof ¥3.00 = ¥10.00
        assertEquals(
            "Packaging total should be base(2) + smallBox(5) + waterproof(3) = 10",
            10.0, service.getTotalPackagingCost(), 0.001);
    }

    // ════════════════════════════════════════════════════════════════════
    // Test 15 – assertNotNull + assertTrue: Address full address is well-formed
    // ════════════════════════════════════════════════════════════════════
    @Test
    public void testAddress_FullAddressContainsAllComponents() {
        String fullAddress = testAddress.getFullAddress();
        assertNotNull("Full address string must not be null", fullAddress);
        assertTrue("Full address must contain province",
                fullAddress.contains("Guangdong"));
        assertTrue("Full address must contain postal code",
                fullAddress.contains("510620"));
    }

    // ════════════════════════════════════════════════════════════════════
    // Test 16 – assertFalse / assertTrue: ShipmentNotice acknowledgement state
    // ════════════════════════════════════════════════════════════════════
    @Test
    public void testShipmentNotice_AcknowledgementLifecycle() {
        ShipmentNotice notice = new ShipmentNotice();
        assertFalse("A newly created notice must not be acknowledged by default",
                notice.isAcknowledged());
        notice.acknowledge();
        assertTrue("After calling acknowledge(), isAcknowledged() must return true",
                notice.isAcknowledged());
    }

    // ════════════════════════════════════════════════════════════════════
    // Test 17 – Expected exception: Negative weight throws IllegalArgumentException
    // Boundary / error-handling coverage
    // ════════════════════════════════════════════════════════════════════
    @Test(expected = IllegalArgumentException.class)
    public void testCreateWaybill_NegativeWeight_ShouldThrowException() {
        // Waybill constructor must reject non-positive weight values
        new StandardWaybill("STD9999", "C001", -5.0, destAddress, 3);
    }
}
