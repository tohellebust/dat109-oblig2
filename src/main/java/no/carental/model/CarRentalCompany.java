package no.carental.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * The top-level entity representing the car rental company.
 * Owns all rental offices and acts as the system root.
 *
 * @author DAT109 Group
 * @version 1.0
 */
public class CarRentalCompany {

    private String name;
    private String phoneNumber;
    private Address address;
    private final List<RentalOffice> offices;
    private int nextOfficeNumber = 1;

    /**
     * Constructs a CarRentalCompany.
     *
     * @param name        company name
     * @param phoneNumber company phone number
     * @param address     registered company address
     * @throws NullPointerException     if any argument is {@code null}
     * @throws IllegalArgumentException if {@code name} or {@code phoneNumber} is blank
     */
    public CarRentalCompany(String name, String phoneNumber, Address address) {
        Objects.requireNonNull(name,        "name must not be null");
        Objects.requireNonNull(phoneNumber, "phoneNumber must not be null");
        Objects.requireNonNull(address,     "address must not be null");
        if (name.isBlank())        throw new IllegalArgumentException("name must not be blank");
        if (phoneNumber.isBlank()) throw new IllegalArgumentException("phoneNumber must not be blank");

        this.name        = name;
        this.phoneNumber = phoneNumber;
        this.address     = address;
        this.offices     = new ArrayList<>();
    }

    /** @return the company name */
    public String getName() { return name; }

    /** @return the phone number */
    public String getPhoneNumber() { return phoneNumber; }

    /** @return the registered address */
    public Address getAddress() { return address; }

    /**
     * Returns an unmodifiable view of all rental offices.
     *
     * @return list of offices
     */
    public List<RentalOffice> getOffices() { return Collections.unmodifiableList(offices); }

    /**
     * Creates and registers a new rental office with a sequentially assigned number.
     *
     * @param address     office address
     * @param phoneNumber office phone number
     * @return the newly created {@link RentalOffice}
     * @throws NullPointerException     if any argument is {@code null}
     * @throws IllegalArgumentException if {@code phoneNumber} is blank
     */
    public RentalOffice createOffice(Address address, String phoneNumber) {
        Objects.requireNonNull(address,     "address must not be null");
        Objects.requireNonNull(phoneNumber, "phoneNumber must not be null");
        if (phoneNumber.isBlank()) throw new IllegalArgumentException("phoneNumber must not be blank");

        RentalOffice office = new RentalOffice(nextOfficeNumber++, address, phoneNumber);
        offices.add(office);
        return office;
    }

    /**
     * Finds a rental office by its office number.
     *
     * @param officeNumber the number to search for
     * @return the matching office, or {@code null} if not found
     */
    public RentalOffice findOffice(int officeNumber) {
        for (RentalOffice office : offices) {
            if (office.getOfficeNumber() == officeNumber) {
                return office;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return name + " – " + offices.size() + " office(s)";
    }
}