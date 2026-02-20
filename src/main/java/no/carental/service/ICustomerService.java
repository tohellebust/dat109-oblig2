package no.carental.service;

import no.carental.exception.CarNotAvailableException;
import no.carental.model.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Customer-facing operations: reservations, rentals and returns.
 *
 * <p>Segregated from administrative operations (ISP) so that customer-facing
 * clients do not depend on methods they do not use.
 *
 * @author DAT109 Group
 * @version 1.0
 */
public interface ICustomerService {

    /**
     * Creates an online reservation for a customer.
     *
     * @param customer       the customer making the reservation
     * @param pickupOffice   the desired pick-up office
     * @param returnOffice   the desired return office
     * @param group          the desired rental group
     * @param pickupDateTime the desired pick-up date and time
     * @param numberOfDays   the desired number of rental days
     * @return the created {@link OnlineReservation}
     * @throws CarNotAvailableException if no car in the requested group is available
     */
    OnlineReservation makeOnlineReservation(Customer customer,
                                            RentalOffice pickupOffice,
                                            RentalOffice returnOffice,
                                            RentalGroup group,
                                            LocalDateTime pickupDateTime,
                                            int numberOfDays) throws CarNotAvailableException;

    /**
     * Creates an office reservation for a customer assisted by a consultant.
     *
     * @param customer       the customer making the reservation
     * @param pickupOffice   the desired pick-up office
     * @param returnOffice   the desired return office
     * @param group          the desired rental group
     * @param pickupDateTime the desired pick-up date and time
     * @param numberOfDays   the desired number of rental days
     * @param consultantName name of the consultant handling the reservation
     * @return the created {@link OfficeReservation}
     * @throws CarNotAvailableException if no car in the requested group is available
     */
    OfficeReservation makeOfficeReservation(Customer customer,
                                            RentalOffice pickupOffice,
                                            RentalOffice returnOffice,
                                            RentalGroup group,
                                            LocalDateTime pickupDateTime,
                                            int numberOfDays,
                                            String consultantName) throws CarNotAvailableException;

    /**
     * Cancels a confirmed reservation.
     *
     * @param reservation the reservation to cancel
     * @throws IllegalStateException if the reservation is already cancelled
     */
    void cancelReservation(Reservation reservation);

    /**
     * Registers the actual rental when the customer picks up the car.
     *
     * @param reservation      the confirmed reservation
     * @param creditCardNumber the customer's credit card number
     * @param actualPickup     actual pick-up date/time
     * @return the created {@link Rental}
     * @throws CarNotAvailableException if no car in the group is available at pick-up time
     */
    Rental registerRental(Reservation reservation,
                          String creditCardNumber,
                          LocalDateTime actualPickup) throws CarNotAvailableException;

    /**
     * Registers the return of a car and issues an invoice.
     *
     * @param rental         the active rental to close
     * @param returnDateTime actual return date/time
     * @param endOdometer    odometer reading at return
     * @return the issued {@link Invoice}
     * @throws IllegalStateException if the rental is already marked as returned
     */
    Invoice returnCar(Rental rental, LocalDateTime returnDateTime, int endOdometer);

    /**
     * Returns all reservations held by the service.
     *
     * @return unmodifiable list of reservations
     */
    List<Reservation> getReservations();

    /**
     * Returns all rentals managed by the service.
     *
     * @return unmodifiable list of rentals
     */
    List<Rental> getRentals();
}