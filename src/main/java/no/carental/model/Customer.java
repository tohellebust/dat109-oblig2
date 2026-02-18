package no.carental.model;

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
     */
    public Customer(String firstName, String lastName,
                    Address address, String phoneNumber) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.address = address;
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

    /** @param address the new address */
    public void setAddress(Address address) { this.address = address; }

    /** @param phoneNumber the new phone number */
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    @Override
    public String toString() {
        return getFullName() + " – " + phoneNumber;
    }
}
