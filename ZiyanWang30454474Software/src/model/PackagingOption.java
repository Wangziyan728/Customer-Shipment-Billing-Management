package model;

/**
 * Enumeration of available packaging materials offered to customers
 * when creating a waybill.
 *
 * Each constant carries a human-readable description and a cost in yuan.
 * Using an enum instead of a set of integer constants ensures type safety and
 * makes it impossible to pass an invalid packaging option.
 */
public enum PackagingOption {

    SMALL_BOX    ("Small Cardboard Box (< 30cm)",   5.0),
    MEDIUM_BOX   ("Medium Cardboard Box (30–60cm)", 8.0),
    LARGE_BOX    ("Large Cardboard Box (> 60cm)",  12.0),
    WATERPROOF_FILM("Waterproof Stretch Film",       3.0),
    BUBBLE_WRAP  ("Bubble Wrap Padding",             4.0);

    private final String description;
    private double cost;

    PackagingOption(String description, double cost) {
        this.description = description;
        this.cost        = cost;
    }

    public String getDescription() { return description; }
    public double getCost()        { return cost; }

    /** Allows admin to update the price of this packaging option. */
    public void setCost(double cost) {
        if (cost >= 0) this.cost = cost;
    }

    /** Returns a display-friendly string for console menus. */
    @Override
    public String toString() {
        return description + " (¥" + String.format("%.2f", cost) + ")";
    }
}
