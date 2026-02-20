package no.carental.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents the actual rental agreement created when a customer picks up a car.
 * Captures credit card details, odometer readings and timestamps for both
 * pick-up and return.
 *
 * @author DAT109 Group
 * @version 1.0
 */
public class Rental {

    private final Reservation     reservation;
    private final Car             car;
    private final String          creditCardNumber;
    private final LocalDateTime   actualPickupDateTime;
    private final LocalDateTime   expectedReturnDateTime;
    private final int             startOdometer;

    private LocalDateTime actualReturnDateTime;
    private int           endOdometer;
    private boolean       returned;

    /**
     * Constructs a Rental at the point of car hand-off.
     *
     * @param reservation            the backing reservation
     * @param car                    the specific car being rented
     * @param creditCardNumber       customer's credit card number
     * @param actualPickupDateTime   actual date/time of pick-up
     * @param expectedReturnDateTime expected date/time of return
     * @param startOdometer          odometer reading at pick-up (must be &ge; 0)
     * @throws NullPointerException     if any reference argument is {@code null}
     * @throws IllegalArgumentException if {@code creditCardNumber} is blank or
     *                                  {@code startOdometer} is negative
     */
    public Rental(Reservation reservation, Car car, String creditCardNumber,
                  LocalDateTime actualPickupDateTime,
                  LocalDateTime expectedReturnDateTime,
                  int startOdometer) {
        Objects.requireNonNull(reservation,            "reservation must not be null");
        Objects.requireNonNull(car,                    "car must not be null");
        Objects.requireNonNull(creditCardNumber,       "creditCardNumber must not be null");
        Objects.requireNonNull(actualPickupDateTime,   "actualPickupDateTime must not be null");
        Objects.requireNonNull(expectedReturnDateTime, "expectedReturnDateTime must not be null");
        if (creditCardNumber.isBlank()) throw new IllegalArgumentException("creditCardNumber must not be blank");
        if (startOdometer < 0)         throw new IllegalArgumentException("startOdometer must be >= 0, was: " + startOdometer);

        this.reservation            = reservation;
        this.car                    = car;
        this.creditCardNumber       = creditCardNumber;
        this.actualPickupDateTime   = actualPickupDateTime;
        this.expectedReturnDateTime = expectedReturnDateTime;
        this.startOdometer          = startOdometer;
        this.returned               = false;
    }

    /**
     * Registers the return of the car.
     *
     * @param returnDateTime the actual return date/time
     * @param endOdometer    odometer reading at return (must be &ge; {@code startOdometer})
     * @throws NullPointerException     if {@code returnDateTime} is {@code null}
     * @throws IllegalArgumentException if {@code endOdometer} is less than {@code startOdometer}
     */
    public void registerReturn(LocalDateTime returnDateTime, int endOdometer) {
        Objects.requireNonNull(returnDateTime, "returnDateTime must not be null");
        if (endOdometer < startOdometer) {
            throw new IllegalArgumentException(
                    "endOdometer (" + endOdometer + ") must be >= startOdometer (" + startOdometer + ")");
        }
        this.actualReturnDateTime = returnDateTime;
        this.endOdometer          = endOdometer;
        this.returned             = true;
    }

    /** @return the kilometres driven during this rental, or 0 if not yet returned */
    public int getKilometresDriven() {
        return returned ? endOdometer - startOdometer : 0;
    }

    /** @return the backing reservation */
    public Reservation getReservation() { return reservation; }

    /** @return the rented car */
    public Car getCar() { return car; }

    /** @return masked credit card number for display */
    public String getMaskedCreditCard() {
        if (creditCardNumber.length() > 4) {
            return "**** **** **** " + creditCardNumber.substring(creditCardNumber.length() - 4);
        }
        return "****";
    }

    /** @return the raw credit card number */
    public String getCreditCardNumber() { return creditCardNumber; }

    /** @return actual pick-up date/time */
    public LocalDateTime getActualPickupDateTime() { return actualPickupDateTime; }

    /** @return expected return date/time */
    public LocalDateTime getExpectedReturnDateTime() { return expectedReturnDateTime; }

    /** @return actual return date/time, or {@code null} if not yet returned */
    public LocalDateTime getActualReturnDateTime() { return actualReturnDateTime; }

    /** @return odometer at pick-up */
    public int getStartOdometer() { return startOdometer; }

    /** @return odometer at return, or 0 if not yet returned */
    public int getEndOdometer() { return endOdometer; }

    /** @return {@code true} if the car has been returned */
    public boolean isReturned() { return returned; }

    @Override
    public String toString() {
        return "Rental[" + reservation.getReservationId() + "] – "
                + car.getRegistrationNumber() + " – "
                + (returned ? "Returned" : "Active");
    }
}