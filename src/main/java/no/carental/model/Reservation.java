package no.carental.model;

import java.time.LocalDateTime;

/**
 * Represents a car reservation made by a customer ahead of the actual rental.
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
public class Reservation {

    /** Flat return fee in NOK when the car is returned to a different office. */
    public static final double CROSS_OFFICE_RETURN_FEE = 500.0;

    private final String reservationId;
    private final Customer customer;
    private final RentalOffice pickupOffice;
    private final RentalOffice returnOffice;
    private final RentalGroup rentalGroup;
    private final LocalDateTime pickupDateTime;
    private final int numberOfDays;
    private final double totalPrice;
    private boolean confirmed;

    /**
     * Constructs a Reservation with a pre-calculated total price.
     *
     * <p>Price calculation is delegated to {@link no.carental.service.PriceCalculator}
     * to respect SRP.
     *
     * @param reservationId  unique identifier
     * @param customer       the reserving customer
     * @param pickupOffice   office where the car is picked up
     * @param returnOffice   office where the car is returned
     * @param rentalGroup    desired car category
     * @param pickupDateTime desired date and time for pick-up
     * @param numberOfDays   number of rental days
     * @param totalPrice     pre-calculated total price in NOK
     */
    public Reservation(String reservationId, Customer customer,
                       RentalOffice pickupOffice, RentalOffice returnOffice,
                       RentalGroup rentalGroup, LocalDateTime pickupDateTime,
                       int numberOfDays, double totalPrice) {
        this.reservationId = reservationId;
        this.customer = customer;
        this.pickupOffice = pickupOffice;
        this.returnOffice = returnOffice;
        this.rentalGroup = rentalGroup;
        this.pickupDateTime = pickupDateTime;
        this.numberOfDays = numberOfDays;
        this.totalPrice = totalPrice;
        this.confirmed = true;
    }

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

    /** @param confirmed confirmation state */
    public void setConfirmed(boolean confirmed) { this.confirmed = confirmed; }

    @Override
    public String toString() {
        return "Reservation[" + reservationId + "] – " + customer.getFullName()
               + " – Group " + rentalGroup.name() + " – " + numberOfDays + " day(s)"
               + " – NOK " + totalPrice;
    }
}
