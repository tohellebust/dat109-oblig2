package no.carental.model;

/**
 * Represents the rental category of a car.
 * <ul>
 *   <li>A – Small car</li>
 *   <li>B – Medium car</li>
 *   <li>C – Large car</li>
 *   <li>D – Station wagon</li>
 * </ul>
 *
 * @author DAT109 Group
 * @version 1.0
 */
public enum RentalGroup {

    /** Small car – e.g. VW Polo */
    A("Small car", 399.0),

    /** Medium car – e.g. VW Golf */
    B("Medium car", 599.0),

    /** Large car – e.g. Audi A6 */
    C("Large car", 799.0),

    /** Station wagon – e.g. VW Passat Variant */
    D("Station wagon", 899.0);

    private final String description;
    private final double dailyRate;

    RentalGroup(String description, double dailyRate) {
        this.description = description;
        this.dailyRate = dailyRate;
    }

    /**
     * Returns the human-readable description of the group.
     *
     * @return description string
     */
    public String getDescription() { return description; }

    /**
     * Returns the daily rental rate in NOK for this group.
     *
     * @return daily rate
     */
    public double getDailyRate() { return dailyRate; }
}
