package no.carental.service;

import no.carental.model.RentalGroup;
import no.carental.model.RentalOffice;

/**
 * Strategy contract for rental price calculation.
 *
 * <p>Decouples consumers ({@link RentalService}, {@link SearchService}) from
 * the concrete calculation algorithm, satisfying DIP and enabling substitution
 * or mocking in tests without a third-party framework.
 *
 * @author DAT109 Group
 * @version 1.0
 */
public interface IPriceCalculator {

    /**
     * Calculates the total price for a rental period.
     *
     * @param group        the rental group
     * @param numberOfDays number of rental days (must be &gt; 0)
     * @param pickupOffice the pick-up office
     * @param returnOffice the return office
     * @return total price in NOK
     */
    double calculate(RentalGroup group, int numberOfDays,
                     RentalOffice pickupOffice, RentalOffice returnOffice);
}