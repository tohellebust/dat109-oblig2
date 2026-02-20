package no.carental.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Abstract base class representing a car reservation made by a customer.
 *
 * <p>Concrete subclasses model how the reservation was made:
 * <ul>
 *   <li>{@link OnlineReservation} – made via the web</li>
 *   <li>{@link OfficeReservation} – made through a consultant at a rental office</li>
 * </ul>
 *
 * <p>This design applies GRASP Polymorphism: channel-specific behaviour and data
 * are handled by subclasses rather than conditionals in a single class.
 *
 * <p>The total price is calculated as:
 * <pre>
 *   price = (dailyRate * numberOfDays) + returnFee
 * </pre>
 * where {@code returnFee} is charged only when pick-up and return offices differ.
 *
 * @author DAT109 Group
 * @version 1.0
 */
public abstract class Reservation {

    /** Flat return fee in NOK when the car is returned to a different office. */
    public static final double CROSS_OFFICE_RETURN_FEE = 500.0;

    private final String        reservationId;
    private final Customer      customer;
    private final RentalOffice  pickupOffice;
    private final RentalOffice  returnOffice;
    private final RentalGroup   rentalGroup;
    private final LocalDateTime pickupDateTime;
    private final int           numberOfDays;
    private final double        totalPrice;
    private boolean             confirmed;

    /**
     * Constructs a Reservation with a pre-calculated total price.
     *
     * <p>Called by subclass constructors via {@code super(...)}.
     *
     * @param reservationId  unique identifier
     * @param customer       the reserving customer
     * @param pickupOffice   office where the car is picked up
     * @param returnOffice   office where the car is returned
     * @param rentalGroup    desired car category
     * @param pickupDateTime desired date and time for pick-up
     * @param numberOfDays   number of rental days (must be &ge; 1)
     * @param totalPrice     pre-calculated total price in NOK (must be &ge; 0)
     * @throws NullPointerException     if any reference argument is {@code null}
     * @throws IllegalArgumentException if {@code reservationId} is blank,
     *                                  {@code numberOfDays} &lt; 1, or
     *                                  {@code totalPrice} &lt; 0
     */
    protected Reservation(String reservationId, Customer customer,
                          RentalOffice pickupOffice, RentalOffice returnOffice,
                          RentalGroup rentalGroup, LocalDateTime pickupDateTime,
                          int numberOfDays, double totalPrice) {
        Objects.requireNonNull(reservationId,  "reservationId must not be null");
        Objects.requireNonNull(customer,       "customer must not be null");
        Objects.requireNonNull(pickupOffice,   "pickupOffice must not be null");
        Objects.requireNonNull(returnOffice,   "returnOffice must not be null");
        Objects.requireNonNull(rentalGroup,    "rentalGroup must not be null");
        Objects.requireNonNull(pickupDateTime, "pickupDateTime must not be null");
        if (reservationId.isBlank()) throw new IllegalArgumentException("reservationId must not be blank");
        if (numberOfDays < 1)        throw new IllegalArgumentException("numberOfDays must be >= 1, was: " + numberOfDays);
        if (totalPrice < 0)          throw new IllegalArgumentException("totalPrice must be >= 0, was: " + totalPrice);

        this.reservationId  = reservationId;
        this.customer       = customer;
        this.pickupOffice   = pickupOffice;
        this.returnOffice   = returnOffice;
        this.rentalGroup    = rentalGroup;
        this.pickupDateTime = pickupDateTime;
        this.numberOfDays   = numberOfDays;
        this.totalPrice     = totalPrice;
        this.confirmed      = true;
    }

    /**
     * Returns a human-readable label identifying how this reservation was made.
     *
     * <p>Subclasses must implement this method (GRASP Polymorphism).
     *
     * @return channel description, e.g. {@code "Online"} or {@code "Office"}
     */
    public abstract String getChannel();

    /** @return the unique reservation identifier */
    public String getReservationId() { return reservationId; }

    /** @return the customer */
    public Customer getCustomer() { return customer; }

    /** @return the pickup office */
    public RentalOffice getPickupOffice() { return pickupOffice; }

    /** @return the return office */
    public RentalOffice getReturnOffice() { return returnOffice; }

    /** @return the chosen rental group */
    public RentalGroup getRentalGroup() { return rentalGroup; }

    /** @return the requested pick-up date and time */
    public LocalDateTime getPickupDateTime() { return pickupDateTime; }

    /** @return the number of rental days */
    public int getNumberOfDays() { return numberOfDays; }

    /** @return the total pre-calculated price in NOK */
    public double getTotalPrice() { return totalPrice; }

    /** @return {@code true} if the reservation is confirmed */
    public boolean isConfirmed() { return confirmed; }

    /**
     * Sets the confirmation state of this reservation.
     * Set to {@code false} to cancel the reservation.
     *
     * @param confirmed {@code false} to cancel this reservation
     */
    public void setConfirmed(boolean confirmed) { this.confirmed = confirmed; }

    @Override
    public String toString() {
        return "Reservation[" + reservationId + "] – " + customer.getFullName()
                + " – Group " + rentalGroup.name() + " – " + numberOfDays + " day(s)"
                + " – NOK " + totalPrice + " – " + getChannel();
    }
}