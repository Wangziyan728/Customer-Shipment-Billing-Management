package model;

/**
 * Encapsulates a physical shipping address by decomposing a raw address string
 * into its structured components.
 *
 * Refactoring Applied: Extract Class
 * Before Assignment 2, both Customer and Waybill stored addresses as plain
 * String fields ("deliveryAddress" / "destinationAddress"). This violated the
 * Single Responsibility Principle because formatting, validation, and
 * component access were scattered across multiple classes. Extracting Address
 * into its own class removes this duplication and centralises all
 * address-related logic in one place.
 */
public class Address {

    private String province;
    private String city;
    private String district;
    private String detailedStreet;
    private String postalCode;

    /**
     * Constructs a structured address from its individual components.
     *
     * @param province      province name (e.g. "Guangdong")
     * @param city          city name (e.g. "Shenzhen")
     * @param district      district / county name (e.g. "Nanshan")
     * @param detailedStreet street-level detail (e.g. "123 Tech Road")
     * @param postalCode    five- or six-digit postal code (e.g. "518000")
     */
    public Address(String province, String city, String district,
                   String detailedStreet, String postalCode) {
        this.province = province;
        this.city = city;
        this.district = district;
        this.detailedStreet = detailedStreet;
        this.postalCode = postalCode;
    }

    /**
     * Assembles all components into a human-readable full address string.
     *
     * @return formatted address, e.g. "Guangdong Shenzhen Nanshan 123 Tech Road (518000)"
     */
    public String getFullAddress() {
        return province + " " + city + " " + district + " "
                + detailedStreet + " (" + postalCode + ")";
    }

    // ── Getters ───────────────────────────────────────────────────────────

    public String getProvince()      { return province; }
    public String getCity()          { return city; }
    public String getDistrict()      { return district; }
    public String getDetailedStreet(){ return detailedStreet; }
    public String getPostalCode()    { return postalCode; }

    // ── Setters ───────────────────────────────────────────────────────────

    public void setProvince(String province)           { this.province = province; }
    public void setCity(String city)                   { this.city = city; }
    public void setDistrict(String district)           { this.district = district; }
    public void setDetailedStreet(String detailedStreet){ this.detailedStreet = detailedStreet; }
    public void setPostalCode(String postalCode)       { this.postalCode = postalCode; }

    @Override
    public String toString() {
        return getFullAddress();
    }
}
