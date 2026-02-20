package no.carental.service;

import no.carental.exception.CarNotAvailableException;
import no.carental.model.*;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Central service (GRASP Controller) that coordinates rental operations.
 *
 * <p>Implements {@link IAdminService} and {@link ICustomerService}, keeping the
 * two sets of responsibilities accessible via segregated interfaces (ISP) while
 * sharing infrastructure such as the reservation list and price calculator.
 * Price calculation is further delegated to {@link IPriceCalculator} (DIP, SRP).
 *
 * @author DAT109 Group
 * @version 1.0
 */
public class RentalService implements IAdminService, ICustomerService {

    private final CarRentalCompany   company;
    private final IPriceCalculator   priceCalculator;
    private final List<Reservation>  reservations = new ArrayList<>();
    private final List<Rental>       rentals      = new ArrayList<>();
    private int reservationCounter = 1;

    /**
     * Constructs a RentalService for the given company.
     *
     * @param company         the car rental company this service manages
     * @param priceCalculator the price calculator to use for reservations
     * @throws NullPointerException if any argument is {@code null}
     */
    public RentalService(CarRentalCompany company, IPriceCalculator priceCalculator) {
        this.company         = Objects.requireNonNull(company,         "company must not be null");
        this.priceCalculator = Objects.requireNonNull(priceCalculator, "priceCalculator must not be null");
    }

    // -------------------------------------------------------------------------
    // IAdminService
    // -------------------------------------------------------------------------

    /**
     * {@inheritDoc}
     *
     * @throws NullPointerException if any argument is {@code null}
     */
    @Override
    public RentalOffice addOffice(Address address, String phoneNumber) {
        Objects.requireNonNull(address,     "address must not be null");
        Objects.requireNonNull(phoneNumber, "phoneNumber must not be null");
        return company.createOffice(address, phoneNumber);
    }

    /**
     * {@inheritDoc}
     *
     * @throws NullPointerException if any argument is {@code null}
     */
    @Override
    public void addCar(Car car, RentalOffice office) {
        Objects.requireNonNull(car,    "car must not be null");
        Objects.requireNonNull(office, "office must not be null");
        office.addCar(car);
    }

    /** {@inheritDoc} */
    @Override
    public CarRentalCompany getCompany() {
        return company;
    }

    // -------------------------------------------------------------------------
    // ICustomerService – reservations
    // -------------------------------------------------------------------------

    /**
     * {@inheritDoc}
     *
     * @throws NullPointerException     if any argument is {@code null}
     * @throws IllegalArgumentException if {@code numberOfDays} is less than 1
     */
    @Override
    public OnlineReservation makeOnlineReservation(Customer customer,
                                                   RentalOffice pickupOffice,
                                                   RentalOffice returnOffice,
                                                   RentalGroup group,
                                                   LocalDateTime pickupDateTime,
                                                   int numberOfDays)
            throws CarNotAvailableException {
        validateReservationArgs(customer, pickupOffice, returnOffice, group, pickupDateTime, numberOfDays);

        String id    = nextReservationId();
        double price = priceCalculator.calculate(group, numberOfDays, pickupOffice, returnOffice);
        OnlineReservation reservation = new OnlineReservation(
                id, customer, pickupOffice, returnOffice, group, pickupDateTime, numberOfDays, price);
        reservations.add(reservation);
        return reservation;
    }

    /**
     * {@inheritDoc}
     *
     * @throws NullPointerException     if any argument is {@code null}
     * @throws IllegalArgumentException if {@code numberOfDays} is less than 1 or
     *                                  {@code consultantName} is blank
     */
    @Override
    public OfficeReservation makeOfficeReservation(Customer customer,
                                                   RentalOffice pickupOffice,
                                                   RentalOffice returnOffice,
                                                   RentalGroup group,
                                                   LocalDateTime pickupDateTime,
                                                   int numberOfDays,
                                                   String consultantName)
            throws CarNotAvailableException {
        validateReservationArgs(customer, pickupOffice, returnOffice, group, pickupDateTime, numberOfDays);
        Objects.requireNonNull(consultantName, "consultantName must not be null");

        String id    = nextReservationId();
        double price = priceCalculator.calculate(group, numberOfDays, pickupOffice, returnOffice);
        OfficeReservation reservation = new OfficeReservation(
                id, customer, pickupOffice, returnOffice, group, pickupDateTime, numberOfDays, price,
                consultantName);
        reservations.add(reservation);
        return reservation;
    }

    /**
     * {@inheritDoc}
     *
     * @throws NullPointerException  if {@code reservation} is {@code null}
     * @throws IllegalStateException if the reservation is already cancelled
     */
    @Override
    public void cancelReservation(Reservation reservation) {
        Objects.requireNonNull(reservation, "reservation must not be null");
        if (!reservation.isConfirmed()) {
            throw new IllegalStateException(
                    "Reservation already cancelled: " + reservation.getReservationId());
        }
        reservation.setConfirmed(false);
    }

    // -------------------------------------------------------------------------
    // ICustomerService – rental (pick-up)
    // -------------------------------------------------------------------------

    /**
     * {@inheritDoc}
     *
     * @throws NullPointerException if any argument is {@code null}
     */
    @Override
    public Rental registerRental(Reservation reservation,
                                 String creditCardNumber,
                                 LocalDateTime actualPickup) throws CarNotAvailableException {
        Objects.requireNonNull(reservation,      "reservation must not be null");
        Objects.requireNonNull(creditCardNumber, "creditCardNumber must not be null");
        Objects.requireNonNull(actualPickup,     "actualPickup must not be null");

        RentalOffice pickupOffice = reservation.getPickupOffice();
        List<Car> available = pickupOffice.getAvailableCarsInGroup(reservation.getRentalGroup());
        if (available.isEmpty()) {
            throw new CarNotAvailableException(
                    "No car available at pick-up time for reservation "
                            + reservation.getReservationId());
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
    // ICustomerService – return
    // -------------------------------------------------------------------------

    /**
     * {@inheritDoc}
     *
     * @throws NullPointerException  if {@code rental} or {@code returnDateTime} is {@code null}
     * @throws IllegalStateException if the rental is already marked as returned
     */
    @Override
    public Invoice returnCar(Rental rental, LocalDateTime returnDateTime, int endOdometer) {
        Objects.requireNonNull(rental,         "rental must not be null");
        Objects.requireNonNull(returnDateTime, "returnDateTime must not be null");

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
    // ICustomerService – queries
    // -------------------------------------------------------------------------

    /** {@inheritDoc} */
    @Override
    public List<Reservation> getReservations() {
        return Collections.unmodifiableList(reservations);
    }

    /** {@inheritDoc} */
    @Override
    public List<Rental> getRentals() {
        return Collections.unmodifiableList(rentals);
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    /**
     * Validates arguments common to both reservation factory methods and checks
     * availability.
     *
     * @throws CarNotAvailableException if no car in the requested group is available
     */
    private void validateReservationArgs(Customer customer,
                                         RentalOffice pickupOffice,
                                         RentalOffice returnOffice,
                                         RentalGroup group,
                                         LocalDateTime pickupDateTime,
                                         int numberOfDays) throws CarNotAvailableException {
        Objects.requireNonNull(customer,       "customer must not be null");
        Objects.requireNonNull(pickupOffice,   "pickupOffice must not be null");
        Objects.requireNonNull(returnOffice,   "returnOffice must not be null");
        Objects.requireNonNull(group,          "group must not be null");
        Objects.requireNonNull(pickupDateTime, "pickupDateTime must not be null");
        if (numberOfDays < 1) {
            throw new IllegalArgumentException("numberOfDays must be >= 1, was: " + numberOfDays);
        }
        if (pickupOffice.getAvailableCarsInGroup(group).isEmpty()) {
            throw new CarNotAvailableException(
                    "No cars of group " + group + " available at " + pickupOffice);
        }
    }

    /** Generates the next sequential reservation identifier. */
    private String nextReservationId() {
        return "RES-" + String.format("%04d", reservationCounter++);
    }
}