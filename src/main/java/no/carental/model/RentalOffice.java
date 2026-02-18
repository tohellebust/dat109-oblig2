package no.carental.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a physical rental office that holds cars, handles pickups and returns.
 *
 * <p>Offices are numbered sequentially by the {@link no.carental.service.RentalService}.
 *
 * @author DAT109 Group
 * @version 1.0
 */
public class RentalOffice {

    private final int officeNumber;
    private Address address;
    private String phoneNumber;
    private final List<Car> cars;

    /**
     * Constructs a RentalOffice.
     *
     * @param officeNumber sequential office identifier
     * @param address      the office address
     * @param phoneNumber  the office phone number
     */
    public RentalOffice(int officeNumber, Address address, String phoneNumber) {
        this.officeNumber = officeNumber;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.cars = new ArrayList<>();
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
     */
    public void addCar(Car car) { cars.add(car); }

    /**
     * Removes a car from this office (e.g. when it is driven to another).
     *
     * @param car the car to remove
     */
    public void removeCar(Car car) { cars.remove(car); }

    /**
     * Returns all available cars in the given rental group currently at this office.
     *
     * @param group the desired rental group
     * @return list of available cars matching the group
     */
    public List<Car> getAvailableCarsInGroup(RentalGroup group) {
        List<Car> result = new ArrayList<>();
        for (Car car : cars) {
            if (car.isAvailable() && car.getRentalGroup() == group) {
                result.add(car);
            }
        }
        return result;
    }

    /** @param address new address */
    public void setAddress(Address address) { this.address = address; }

    /** @param phoneNumber new phone number */
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    @Override
    public String toString() {
        return "Office #" + officeNumber + " – " + address.getCity();
    }
}
