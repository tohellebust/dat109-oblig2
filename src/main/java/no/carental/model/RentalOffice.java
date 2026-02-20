package no.carental.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents a physical rental office that holds cars, handles pickups and returns.
 *
 * <p>Offices are numbered sequentially by the {@link no.carental.service.RentalService}.
 *
 * @author DAT109 Group
 * @version 1.0
 */
public class RentalOffice {

    private final int    officeNumber;
    private Address      address;
    private String       phoneNumber;
    private final List<Car> cars;

    /**
     * Constructs a RentalOffice.
     *
     * @param officeNumber sequential office identifier (must be &ge; 1)
     * @param address      the office address
     * @param phoneNumber  the office phone number
     * @throws NullPointerException     if {@code address} or {@code phoneNumber} is {@code null}
     * @throws IllegalArgumentException if {@code officeNumber} &lt; 1 or {@code phoneNumber} is blank
     */
    public RentalOffice(int officeNumber, Address address, String phoneNumber) {
        Objects.requireNonNull(address,     "address must not be null");
        Objects.requireNonNull(phoneNumber, "phoneNumber must not be null");
        if (officeNumber < 1)      throw new IllegalArgumentException("officeNumber must be >= 1, was: " + officeNumber);
        if (phoneNumber.isBlank()) throw new IllegalArgumentException("phoneNumber must not be blank");

        this.officeNumber = officeNumber;
        this.address      = address;
        this.phoneNumber  = phoneNumber;
        this.cars         = new ArrayList<>();
    }

    /** @return the unique office number */
    public int getOfficeNumber() { return officeNumber; }

    /** @return the address */
    public Address getAddress() { return address; }

    /** @return the phone number */
    public String getPhoneNumber() { return phoneNumber; }

    /**
     * Returns an unmodifiable view of all cars registered at this office.
     *
     * @return list of cars
     */
    public List<Car> getCars() { return Collections.unmodifiableList(cars); }

    /**
     * Adds a car to this office's fleet.
     *
     * @param car the car to register
     * @throws NullPointerException if {@code car} is {@code null}
     */
    public void addCar(Car car) {
        cars.add(Objects.requireNonNull(car, "car must not be null"));
    }

    /**
     * Removes a car from this office (e.g. when it is driven to another).
     *
     * @param car the car to remove
     * @throws NullPointerException if {@code car} is {@code null}
     */
    public void removeCar(Car car) {
        cars.remove(Objects.requireNonNull(car, "car must not be null"));
    }

    /**
     * Returns all available cars in the given rental group currently at this office.
     *
     * @param group the desired rental group
     * @return list of available cars matching the group
     * @throws NullPointerException if {@code group} is {@code null}
     */
    public List<Car> getAvailableCarsInGroup(RentalGroup group) {
        Objects.requireNonNull(group, "group must not be null");
        List<Car> result = new ArrayList<>();
        for (Car car : cars) {
            if (car.isAvailable() && car.getRentalGroup() == group) {
                result.add(car);
            }
        }
        return result;
    }

    /**
     * @param address new address
     * @throws NullPointerException if {@code address} is {@code null}
     */
    public void setAddress(Address address) {
        this.address = Objects.requireNonNull(address, "address must not be null");
    }

    /**
     * @param phoneNumber new phone number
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
        return "Office #" + officeNumber + " – " + address.getCity();
    }
}