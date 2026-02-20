package no.carental.service;

import no.carental.model.RentalGroup;
import no.carental.model.RentalOffice;
import no.carental.model.Reservation;

import java.util.Objects;

/**
 * Default implementation of {@link IPriceCalculator}.
 *
 * <p>Follows SRP – this class has one reason to change: pricing rules.
 *
 * @author DAT109 Group
 * @version 1.0
 */
public class PriceCalculator implements IPriceCalculator {

    /**
     * Calculates the total price for a rental period.
     *
     * <p>Formula: {@code (dailyRate * numberOfDays) + returnFee}
     * where {@code returnFee} is charged only when pick-up and return offices differ.
     *
     * @param group        the rental group
     * @param numberOfDays number of rental days (must be &gt; 0)
     * @param pickupOffice the pick-up office
     * @param returnOffice the return office
     * @return total price in NOK
     * @throws NullPointerException     if any argument is {@code null}
     * @throws IllegalArgumentException if {@code numberOfDays} is less than 1
     */
    @Override
    public double calculate(RentalGroup group, int numberOfDays,
                            RentalOffice pickupOffice, RentalOffice returnOffice) {
        Objects.requireNonNull(group,        "group must not be null");
        Objects.requireNonNull(pickupOffice, "pickupOffice must not be null");
        Objects.requireNonNull(returnOffice, "returnOffice must not be null");
        if (numberOfDays < 1) {
            throw new IllegalArgumentException("numberOfDays must be >= 1, was: " + numberOfDays);
        }

        double base      = group.getDailyRate() * numberOfDays;
        double returnFee = (pickupOffice.getOfficeNumber() != returnOffice.getOfficeNumber())
                ? Reservation.CROSS_OFFICE_RETURN_FEE : 0.0;
        return base + returnFee;
    }
}