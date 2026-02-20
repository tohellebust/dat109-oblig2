package no.carental.model;

import java.util.Objects;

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
     * @throws NullPointerException     if any argument is {@code null}
     * @throws IllegalArgumentException if any argument is blank
     */
    public Address(String streetAddress, String postalCode, String city) {
        Objects.requireNonNull(streetAddress, "streetAddress must not be null");
        Objects.requireNonNull(postalCode,    "postalCode must not be null");
        Objects.requireNonNull(city,          "city must not be null");
        if (streetAddress.isBlank()) throw new IllegalArgumentException("streetAddress must not be blank");
        if (postalCode.isBlank())    throw new IllegalArgumentException("postalCode must not be blank");
        if (city.isBlank())          throw new IllegalArgumentException("city must not be blank");

        this.streetAddress = streetAddress;
        this.postalCode    = postalCode;
        this.city          = city;
    }

    /** @return the street address */
    public String getStreetAddress() { return streetAddress; }

    /** @return the postal code */
    public String getPostalCode() { return postalCode; }

    /** @return the city */
    public String getCity() { return city; }

    /**
     * @param streetAddress the street address to set
     * @throws NullPointerException     if {@code streetAddress} is {@code null}
     * @throws IllegalArgumentException if {@code streetAddress} is blank
     */
    public void setStreetAddress(String streetAddress) {
        Objects.requireNonNull(streetAddress, "streetAddress must not be null");
        if (streetAddress.isBlank()) throw new IllegalArgumentException("streetAddress must not be blank");
        this.streetAddress = streetAddress;
    }

    /**
     * @param postalCode the postal code to set
     * @throws NullPointerException     if {@code postalCode} is {@code null}
     * @throws IllegalArgumentException if {@code postalCode} is blank
     */
    public void setPostalCode(String postalCode) {
        Objects.requireNonNull(postalCode, "postalCode must not be null");
        if (postalCode.isBlank()) throw new IllegalArgumentException("postalCode must not be blank");
        this.postalCode = postalCode;
    }

    /**
     * @param city the city to set
     * @throws NullPointerException     if {@code city} is {@code null}
     * @throws IllegalArgumentException if {@code city} is blank
     */
    public void setCity(String city) {
        Objects.requireNonNull(city, "city must not be null");
        if (city.isBlank()) throw new IllegalArgumentException("city must not be blank");
        this.city = city;
    }

    @Override
    public String toString() {
        return streetAddress + ", " + postalCode + " " + city;
    }
}