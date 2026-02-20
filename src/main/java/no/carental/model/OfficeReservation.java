package no.carental.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * A reservation made in person at a rental office, assisted by a consultant.
 *
 * <p>Applies GRASP Polymorphism: channel-specific identity and the extra
 * {@code consultantName} attribute are encapsulated here rather than
 * polluting the base {@link Reservation} class.
 *
 * @author DAT109 Group
 * @version 1.0
 */
public class OfficeReservation extends Reservation {

    private final String consultantName;

    /**
     * Constructs an OfficeReservation.
     *
     * @param reservationId  unique identifier
     * @param customer       the reserving customer
     * @param pickupOffice   office where the car is picked up
     * @param returnOffice   office where the car is returned
     * @param rentalGroup    desired car category
     * @param pickupDateTime desired date and time for pick-up
     * @param numberOfDays   number of rental days (must be &ge; 1)
     * @param totalPrice     pre-calculated total price in NOK (must be &ge; 0)
     * @param consultantName name of the consultant who handled the reservation
     * @throws NullPointerException     if {@code consultantName} is {@code null}
     * @throws IllegalArgumentException if {@code consultantName} is blank
     */
    public OfficeReservation(String reservationId, Customer customer,
                             RentalOffice pickupOffice, RentalOffice returnOffice,
                             RentalGroup rentalGroup, LocalDateTime pickupDateTime,
                             int numberOfDays, double totalPrice,
                             String consultantName) {
        super(reservationId, customer, pickupOffice, returnOffice,
                rentalGroup, pickupDateTime, numberOfDays, totalPrice);
        Objects.requireNonNull(consultantName, "consultantName must not be null");
        if (consultantName.isBlank()) throw new IllegalArgumentException("consultantName must not be blank");
        this.consultantName = consultantName;
    }

    /**
     * {@inheritDoc}
     *
     * @return {@code "Office"}
     */
    @Override
    public String getChannel() {
        return "Office";
    }

    /**
     * Returns the name of the consultant who handled this reservation.
     *
     * @return consultant name
     */
    public String getConsultantName() {
        return consultantName;
    }
}