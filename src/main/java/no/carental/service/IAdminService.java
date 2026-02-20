package no.carental.service;

import no.carental.model.Address;
import no.carental.model.Car;
import no.carental.model.CarRentalCompany;
import no.carental.model.RentalOffice;

/**
 * Administrative operations for managing the company's offices and fleet.
 *
 * <p>Segregated from customer-facing operations (ISP) so that administrative
 * clients do not depend on methods they do not use.
 *
 * @author DAT109 Group
 * @version 1.0
 */
public interface IAdminService {

    /**
     * Registers a new rental office with the company.
     *
     * @param address     the office address
     * @param phoneNumber the office phone number
     * @return the created {@link RentalOffice}
     */
    RentalOffice addOffice(Address address, String phoneNumber);

    /**
     * Registers a car at a specific office.
     *
     * @param car    the car to register
     * @param office the office where the car is initially located
     */
    void addCar(Car car, RentalOffice office);

    /**
     * Returns the company managed by this service.
     *
     * @return the {@link CarRentalCompany}
     */
    CarRentalCompany getCompany();
}