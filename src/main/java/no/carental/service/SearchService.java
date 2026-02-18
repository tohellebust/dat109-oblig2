package no.carental.service;

import no.carental.model.Car;
import no.carental.model.RentalGroup;
import no.carental.model.RentalOffice;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Responsible solely for searching available cars and presenting results.
 *
 * <p>Follows SRP – this class has one reason to change: search/availability logic.
 *
 * @author DAT109 Group
 * @version 1.0
 */
public class SearchService {

    private final PriceCalculator priceCalculator;

    /**
     * Constructs a SearchService with the given price calculator.
     *
     * @param priceCalculator the calculator used to compute prices per group
     */
    public SearchService(PriceCalculator priceCalculator) {
        this.priceCalculator = priceCalculator;
    }

    /**
     * Searches for available rental groups at the given pick-up office and
     * returns a map of group to total price for the requested period.
     *
     * <p>Only groups with at least one available car are included in the result.
     *
     * @param pickupOffice the desired pick-up office
     * @param returnOffice the desired return office
     * @param numberOfDays number of rental days
     * @return map of available {@link RentalGroup} to total price in NOK
     */
    public Map<RentalGroup, Double> search(RentalOffice pickupOffice,
                                           RentalOffice returnOffice,
                                           int numberOfDays) {
        Map<RentalGroup, Double> result = new LinkedHashMap<>();
        for (RentalGroup group : RentalGroup.values()) {
            List<Car> available = pickupOffice.getAvailableCarsInGroup(group);
            if (!available.isEmpty()) {
                double price = priceCalculator.calculate(
                        group, numberOfDays, pickupOffice, returnOffice);
                result.put(group, price);
            }
        }
        return result;
    }
}
