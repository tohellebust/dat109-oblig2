package no.carental.service;

import no.carental.model.RentalGroup;
import no.carental.model.RentalOffice;
import no.carental.model.Reservation;

/**
 * Responsible solely for calculating rental prices.
 *
 * <p>Follows SRP – this class has one reason to change: pricing rules.
 *
 * @author DAT109 Group
 * @version 1.0
 */
public class PriceCalculator {

    /**
     * Calculates the total price for a rental period.
     *
     * <p>Formula: (dailyRate * numberOfDays) + returnFee
     * where returnFee is charged only when pick-up and return offices differ.
     *
     * @param group        the rental group
     * @param numberOfDays number of rental days
     * @param pickupOffice the pick-up office
     * @param returnOffice the return office
     * @return total price in NOK
     */
    public double calculate(RentalGroup group, int numberOfDays,
                            RentalOffice pickupOffice, RentalOffice returnOffice) {
        double base = group.getDailyRate() * numberOfDays;
        double returnFee = (pickupOffice != returnOffice)
                           ? Reservation.CROSS_OFFICE_RETURN_FEE : 0.0;
        return base + returnFee;
    }
}
