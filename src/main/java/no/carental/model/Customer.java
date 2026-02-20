package no.carental.model;

import java.util.Objects;

/**
 * Represents a private-person customer who can make reservations and rent cars.
 *
 * @author DAT109 Group
 * @version 1.0
 */
public class Customer {

    private String firstName;
    private String lastName;
    private Address address;
    private String phoneNumber;

    /**
     * Constructs a Customer.
     *
     * @param firstName   the customer's first name
     * @param lastName    the customer's last name
     * @param address     the customer's home address
     * @param phoneNumber the customer's phone number
     * @throws NullPointerException     if any argument is {@code null}
     * @throws IllegalArgumentException if {@code firstName}, {@code lastName} or
     *                                  {@code phoneNumber} is blank
     */
    public Customer(String firstName, String lastName,
                    Address address, String phoneNumber) {
        Objects.requireNonNull(firstName,   "firstName must not be null");
        Objects.requireNonNull(lastName,    "lastName must not be null");
        Objects.requireNonNull(address,     "address must not be null");
        Objects.requireNonNull(phoneNumber, "phoneNumber must not be null");
        if (firstName.isBlank())   throw new IllegalArgumentException("firstName must not be blank");
        if (lastName.isBlank())    throw new IllegalArgumentException("lastName must not be blank");
        if (phoneNumber.isBlank()) throw new IllegalArgumentException("phoneNumber must not be blank");

        this.firstName   = firstName;
        this.lastName    = lastName;
        this.address     = address;
        this.phoneNumber = phoneNumber;
    }

    /** @return the first name */
    public String getFirstName() { return firstName; }

    /** @return the last name */
    public String getLastName() { return lastName; }

    /** @return the full name */
    public String getFullName() { return firstName + " " + lastName; }

    /** @return the address */
    public Address getAddress() { return address; }

    /** @return the phone number */
    public String getPhoneNumber() { return phoneNumber; }

    /**
     * @param address the new address
     * @throws NullPointerException if {@code address} is {@code null}
     */
    public void setAddress(Address address) {
        this.address = Objects.requireNonNull(address, "address must not be null");
    }

    /**
     * @param phoneNumber the new phone number
     * @throws NullPointerException     if {@code phoneNumber} is {@code null}
     * @throws IllegalArgumentException if {@code phoneNumber} is blank
     */
    public void setPhoneNumber(String phoneNumber) {
        Objects.requireNonNull(phoneNumber, "phoneNumber must not be null");
        if (phoneNumber.isBlank()) throw new IllegalArgumentException("phoneNumber must not be blank");
        this.phoneNumber = phoneNumber;
    }

    @Override
    public String toString() {
        return getFullName() + " – " + phoneNumber;
    }
}