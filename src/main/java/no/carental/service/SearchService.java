package no.carental.service;

import no.carental.model.Car;
import no.carental.model.RentalGroup;
import no.carental.model.RentalOffice;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Default implementation of {@link ISearchService}.
 *
 * <p>Follows SRP – this class has one reason to change: search/availability logic.
 * Depends on {@link IPriceCalculator} rather than a concrete type (DIP).
 *
 * @author DAT109 Group
 * @version 1.0
 */
public class SearchService implements ISearchService {

    private final IPriceCalculator priceCalculator;

    /**
     * Constructs a SearchService with the given price calculator.
     *
     * @param priceCalculator the calculator used to compute prices per group
     * @throws NullPointerException if {@code priceCalculator} is {@code null}
     */
    public SearchService(IPriceCalculator priceCalculator) {
        this.priceCalculator = Objects.requireNonNull(priceCalculator,
                "priceCalculator must not be null");
    }

    /**
     * {@inheritDoc}
     *
     * @throws NullPointerException     if {@code pickupOffice} or {@code returnOffice} is {@code null}
     * @throws IllegalArgumentException if {@code numberOfDays} is less than 1
     */
    @Override
    public Map<RentalGroup, Double> search(RentalOffice pickupOffice,
                                           RentalOffice returnOffice,
                                           int numberOfDays) {
        Objects.requireNonNull(pickupOffice, "pickupOffice must not be null");
        Objects.requireNonNull(returnOffice, "returnOffice must not be null");
        if (numberOfDays < 1) {
            throw new IllegalArgumentException("numberOfDays must be >= 1, was: " + numberOfDays);
        }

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