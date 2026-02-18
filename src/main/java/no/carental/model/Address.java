package no.carental.model;

/**
 * Represents a postal address used by customers, rental offices, and the company.
 *
 * @author DAT109 Group
 * @version 1.0
 */
public class Address {

    private String streetAddress;
    private String postalCode;
    private String city;

    /**
     * Constructs an Address.
     *
     * @param streetAddress the street address
     * @param postalCode    the postal code
     * @param city          the city
     */
    public Address(String streetAddress, String postalCode, String city) {
        this.streetAddress = streetAddress;
        this.postalCode = postalCode;
        this.city = city;
    }

    /** @return the street address */
    public String getStreetAddress() { return streetAddress; }

    /** @return the postal code */
    public String getPostalCode() { return postalCode; }

    /** @return the city */
    public String getCity() { return city; }

    /** @param streetAddress the street address to set */
    public void setStreetAddress(String streetAddress) { this.streetAddress = streetAddress; }

    /** @param postalCode the postal code to set */
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }

    /** @param city the city to set */
    public void setCity(String city) { this.city = city; }

    @Override
    public String toString() {
        return streetAddress + ", " + postalCode + " " + city;
    }
}
