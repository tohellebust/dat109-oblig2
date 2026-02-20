package no.carental.model;

import java.time.LocalDateTime;

/**
 * A reservation made by the customer via the web.
 *
 * <p>Applies GRASP Polymorphism: channel-specific identity is expressed through
 * the class hierarchy rather than a flag or conditional in {@link Reservation}.
 *
 * @author DAT109 Group
 * @version 1.0
 */
public class OnlineReservation extends Reservation {

    /**
     * Constructs an OnlineReservation.
     *
     * @param reservationId  unique identifier
     * @param customer       the reserving customer
     * @param pickupOffice   office where the car is picked up
     * @param returnOffice   office where the car is returned
     * @param rentalGroup    desired car category
     * @param pickupDateTime desired date and time for pick-up
     * @param numberOfDays   number of rental days (must be &ge; 1)
     * @param totalPrice     pre-calculated total price in NOK (must be &ge; 0)
     */
    public OnlineReservation(String reservationId, Customer customer,
                             RentalOffice pickupOffice, RentalOffice returnOffice,
                             RentalGroup rentalGroup, LocalDateTime pickupDateTime,
                             int numberOfDays, double totalPrice) {
        super(reservationId, customer, pickupOffice, returnOffice,
                rentalGroup, pickupDateTime, numberOfDays, totalPrice);
    }

    /**
     * {@inheritDoc}
     *
     * @return {@code "Online"}
     */
    @Override
    public String getChannel() {
        return "Online";
    }
}