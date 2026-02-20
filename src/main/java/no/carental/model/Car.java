package no.carental.model;

import java.util.Objects;

/**
 * Represents a rental car with registration details, category, availability and
 * current location.
 *
 * <p>A {@code Car} is always associated with a {@link RentalOffice}. When constructed,
 * the car must subsequently be registered with that office via
 * {@link RentalOffice#addCar(Car)} to keep the office fleet consistent.
 *
 * @author DAT109 Group
 * @version 1.0
 */
public class Car {

    private final String registrationNumber;
    private String brand;
    private String model;
    private String color;
    private RentalGroup rentalGroup;
    private boolean available;
    private RentalOffice currentOffice;
    private int odometer;

    /**
     * Constructs a Car and marks it as available by default.
     *
     * <p>After construction the car must be registered with {@code currentOffice}
     * by calling {@code currentOffice.addCar(this)}.
     *
     * @param registrationNumber unique registration plate
     * @param brand              manufacturer brand (e.g. VW)
     * @param model              model name (e.g. Golf)
     * @param color              colour of the car
     * @param rentalGroup        rental category (A–D)
     * @param currentOffice      the office where the car is initially located
     * @param odometer           initial odometer reading in kilometres (must be &ge; 0)
     * @throws NullPointerException     if any reference argument is {@code null}
     * @throws IllegalArgumentException if {@code odometer} is negative or any string is blank
     */
    public Car(String registrationNumber, String brand, String model,
               String color, RentalGroup rentalGroup,
               RentalOffice currentOffice, int odometer) {
        Objects.requireNonNull(registrationNumber, "registrationNumber must not be null");
        Objects.requireNonNull(brand,              "brand must not be null");
        Objects.requireNonNull(model,              "model must not be null");
        Objects.requireNonNull(color,              "color must not be null");
        Objects.requireNonNull(rentalGroup,        "rentalGroup must not be null");
        Objects.requireNonNull(currentOffice,      "currentOffice must not be null");
        if (registrationNumber.isBlank()) throw new IllegalArgumentException("registrationNumber must not be blank");
        if (brand.isBlank())              throw new IllegalArgumentException("brand must not be blank");
        if (model.isBlank())              throw new IllegalArgumentException("model must not be blank");
        if (odometer < 0)                 throw new IllegalArgumentException("odometer must be >= 0, was: " + odometer);

        this.registrationNumber = registrationNumber;
        this.brand              = brand;
        this.model              = model;
        this.color              = color;
        this.rentalGroup        = rentalGroup;
        this.currentOffice      = currentOffice;
        this.odometer           = odometer;
        this.available          = true;
    }

    /** @return the registration number */
    public String getRegistrationNumber() { return registrationNumber; }

    /** @return the brand */
    public String getBrand() { return brand; }

    /** @return the model */
    public String getModel() { return model; }

    /** @return the colour */
    public String getColor() { return color; }

    /** @return the rental group */
    public RentalGroup getRentalGroup() { return rentalGroup; }

    /** @return {@code true} if the car is currently available for rental */
    public boolean isAvailable() { return available; }

    /**
     * Sets the availability of this car.
     *
     * @param available {@code true} to mark as available
     */
    public void setAvailable(boolean available) { this.available = available; }

    /** @return the office where this car is currently located */
    public RentalOffice getCurrentOffice() { return currentOffice; }

    /**
     * Moves the car to the given office.
     *
     * @param office the new current office
     * @throws NullPointerException if {@code office} is {@code null}
     */
    public void setCurrentOffice(RentalOffice office) {
        this.currentOffice = Objects.requireNonNull(office, "office must not be null");
    }

    /** @return the current odometer reading in km */
    public int getOdometer() { return odometer; }

    /**
     * Updates the odometer reading (e.g. on return).
     *
     * @param odometer new odometer value
     * @throws IllegalArgumentException if {@code odometer} is negative
     */
    public void setOdometer(int odometer) {
        if (odometer < 0) throw new IllegalArgumentException("odometer must be >= 0, was: " + odometer);
        this.odometer = odometer;
    }

    @Override
    public String toString() {
        return brand + " " + model + " (" + registrationNumber + ") – Group "
                + rentalGroup.name() + " – " + (available ? "Available" : "Rented");
    }
}