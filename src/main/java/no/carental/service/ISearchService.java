package no.carental.service;

import no.carental.model.RentalGroup;
import no.carental.model.RentalOffice;

import java.util.Map;

/**
 * Contract for searching available rental cars and their prices.
 *
 * <p>Separating search from the customer and admin services keeps each
 * interface focused on a single concern (ISP, SRP).
 *
 * @author DAT109 Group
 * @version 1.0
 */
public interface ISearchService {

    /**
     * Searches for available rental groups at the given pick-up office and
     * returns a map of group to total price for the requested period.
     *
     * <p>Only groups with at least one available car are included in the result.
     *
     * @param pickupOffice the desired pick-up office
     * @param returnOffice the desired return office
     * @param numberOfDays number of rental days (must be &gt; 0)
     * @return map of available {@link RentalGroup} to total price in NOK
     */
    Map<RentalGroup, Double> search(RentalOffice pickupOffice,
                                    RentalOffice returnOffice,
                                    int numberOfDays);
}