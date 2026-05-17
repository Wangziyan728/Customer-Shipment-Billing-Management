package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages the packaging options selected for a single waybill.
 *
 * Every waybill includes a BASE_PACKAGING_FEE as the minimum charge for
 * standard handling.  Customers may then add extra PackagingOption items
 * (boxes, waterproof film, etc.) whose costs are accumulated on top.
 *
 * This class has a single, clear responsibility: packaging cost calculation.
 * Keeping it separate from Waybill follows the Single Responsibility Principle.
 */
public class PackagingService {

    /** Minimum packaging fee applied to every waybill regardless of extras. */
    private static final double BASE_PACKAGING_FEE = 2.0;

    private final List<PackagingOption> selectedOptions;

    public PackagingService() {
        this.selectedOptions = new ArrayList<>();
    }

    /**
     * Adds a packaging option if it has not already been selected.
     *
     * @param option the PackagingOption to add
     */
    public void addOption(PackagingOption option) {
        if (!selectedOptions.contains(option)) {
            selectedOptions.add(option);
        }
    }

    /**
     * Removes a previously selected packaging option.
     *
     * @param option the PackagingOption to remove
     */
    public void removeOption(PackagingOption option) {
        selectedOptions.remove(option);
    }

    /**
     * Clears all selected packaging options (keeps the base fee).
     * Used when a customer wants to fully reconfigure packaging on an existing waybill.
     */
    public void clearOptions() {
        selectedOptions.clear();
    }

    /**
     * Computes the total packaging cost: base fee + all selected option costs.
     *
     * @return total packaging cost in yuan
     */
    public double getTotalPackagingCost() {
        double total = BASE_PACKAGING_FEE;
        for (PackagingOption option : selectedOptions) {
            total += option.getCost();
        }
        return total;
    }

    /**
     * Returns a human-readable summary of selected packaging and total cost.
     */
    public String getSummary() {
        if (selectedOptions.isEmpty()) {
            return "Basic packaging only (¥" + BASE_PACKAGING_FEE + ")";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Basic (¥").append(BASE_PACKAGING_FEE).append(")");
        for (PackagingOption option : selectedOptions) {
            sb.append(" + ").append(option.getDescription())
              .append(" (¥").append(String.format("%.2f", option.getCost())).append(")");
        }
        sb.append("  →  Total: ¥").append(String.format("%.2f", getTotalPackagingCost()));
        return sb.toString();
    }

    // ── Getters ───────────────────────────────────────────────────────────

    public List<PackagingOption> getSelectedOptions() { return selectedOptions; }
    public double                getBasePackagingFee(){ return BASE_PACKAGING_FEE; }
}
