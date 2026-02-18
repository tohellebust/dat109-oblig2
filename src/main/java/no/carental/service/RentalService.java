package no.carental.service;

import no.carental.exception.CarNotAvailableException;
import no.carental.model.*;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Central service (GRASP Controller) that coordinates rental operations.
 *
 * <p>Responsibility: orchestrate reservation, rental pick-up and return.
 * Price calculation is delegated to {@link PriceCalculator} and
 * search is delegated to {@link SearchService} (SRP).
 *
 * @author DAT109 Group
 * @version 1.0
 */
public class RentalService {

    private final CarRentalCompany company;
    private final PriceCalculator priceCalculator;
    private final List<Reservation> reservations = new ArrayList<>();
    private final List<Rental> rentals = new ArrayList<>();
    private int reservationCounter = 1;

    /**
     * Constructs a RentalService for the given company.
     *
     * @param company         the car rental company this service manages
     * @param priceCalculator the price calculator to use for reservations
     */
    public RentalService(CarRentalCompany company, PriceCalculator priceCalculator) {
        this.company = company;
        this.priceCalculator = priceCalculator;
    }

    // -------------------------------------------------------------------------
    // Admin operations
    // -------------------------------------------------------------------------

    /**
     * Registers a new rental office with the company.
     *
     * @param address     the office address
     * @param phoneNumber the office phone number
     * @return the created {@link RentalOffice}
     */
    public RentalOffice addOffice(Address address, String phoneNumber) {
        return company.createOffice(address, phoneNumber);
    }

    /**
     * Registers a car at a specific office.
     *
     * @param car    the car to register
     * @param office the office where the car is initially located
     */
    public void addCar(Car car, RentalOffice office) {
        office.addCar(car);
    }

    // -------------------------------------------------------------------------
    // Reservation
    // -------------------------------------------------------------------------

    /**
     * Creates a reservation for a customer.
     *
     * @param customer       the customer making the reservation
     * @param pickupOffice   the desired pick-up office
     * @param returnOffice   the desired return office
     * @param group          the desired rental group
     * @param pickupDateTime the desired pick-up date and time
     * @param numberOfDays   the desired number of rental days
     * @return the created {@link Reservation}
     * @throws CarNotAvailableException if no car in the requested group is available
     */
    public Reservation makeReservation(Customer customer,
                                       RentalOffice pickupOffice,
                                       RentalOffice returnOffice,
                                       RentalGroup group,
                                       LocalDateTime pickupDateTime,
                                       int numberOfDays) throws CarNotAvailableException {
        if (pickupOffice.getAvailableCarsInGroup(group).isEmpty()) {
            throw new CarNotAvailableException(
                "No cars of group " + group + " available at " + pickupOffice);
        }
        String id = "RES-" + String.format("%04d", reservationCounter++);
        double price = priceCalculator.calculate(group, numberOfDays, pickupOffice, returnOffice);
        Reservation reservation = new Reservation(id, customer, pickupOffice,
                                                  returnOffice, group,
                                                  pickupDateTime, numberOfDays, price);
        reservations.add(reservation);
        return reservation;
    }

    // -------------------------------------------------------------------------
    // Rental (pick-up)
    // -------------------------------------------------------------------------

    /**
     * Registers the actual rental when the customer picks up the car.
     * The first available car of the reserved group is assigned.
     *
     * @param reservation      the confirmed reservation
     * @param creditCardNumber the customer's credit card number
     * @param actualPickup     actual pick-up date/time
     * @return the created {@link Rental}
     * @throws CarNotAvailableException if no car in the group is available at pick-up time
     */
    public Rental registerRental(Reservation reservation,
                                 String creditCardNumber,
                                 LocalDateTime actualPickup) throws CarNotAvailableException {
        RentalOffice pickupOffice = reservation.getPickupOffice();
        List<Car> available = pickupOffice.getAvailableCarsInGroup(reservation.getRentalGroup());
        if (available.isEmpty()) {
            throw new CarNotAvailableException(
                "No car available at pick-up time for reservation " + reservation.getReservationId());
        }

        Car car = available.get(0);
        car.setAvailable(false);
        pickupOffice.removeCar(car);

        LocalDateTime expectedReturn = actualPickup.plusDays(reservation.getNumberOfDays());

        Rental rental = new Rental(reservation, car, creditCardNumber,
                                   actualPickup, expectedReturn, car.getOdometer());
        rentals.add(rental);
        return rental;
    }

    // -------------------------------------------------------------------------
    // Return
    // -------------------------------------------------------------------------

    /**
     * Registers the return of a car and issues an invoice.
     *
     * @param rental         the active rental to close
     * @param returnDateTime actual return date/time
     * @param endOdometer    odometer reading at return
     * @return the issued {@link Invoice}
     * @throws IllegalStateException if the rental is already marked as returned
     */
    public Invoice returnCar(Rental rental, LocalDateTime returnDateTime, int endOdometer) {
        if (rental.isReturned()) {
            throw new IllegalStateException("Rental already returned: " + rental);
        }

        rental.registerReturn(returnDateTime, endOdometer);

        Car car = rental.getCar();
        car.setOdometer(endOdometer);
        car.setAvailable(true);

        RentalOffice returnOffice = rental.getReservation().getReturnOffice();
        returnOffice.addCar(car);
        car.setCurrentOffice(returnOffice);

        return new Invoice(rental, returnDateTime);
    }

    // -------------------------------------------------------------------------
    // Queries
    // -------------------------------------------------------------------------

    /**
     * Returns all reservations held by the service.
     *
     * @return unmodifiable list of reservations
     */
    public List<Reservation> getReservations() {
        return Collections.unmodifiableList(reservations);
    }

    /**
     * Returns all rentals managed by the service.
     *
     * @return unmodifiable list of rentals
     */
    public List<Rental> getRentals() {
        return Collections.unmodifiableList(rentals);
    }

    /**
     * Returns the company managed by this service.
     *
     * @return the {@link CarRentalCompany}
     */
    public CarRentalCompany getCompany() {
        return company;
    }
}
