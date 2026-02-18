package no.carental.app;

import no.carental.exception.CarNotAvailableException;
import no.carental.model.*;
import no.carental.service.PriceCalculator;
import no.carental.service.RentalService;
import no.carental.service.SearchService;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Entry point demonstrating a full happy-path walk-through of the car rental system:
 * <ol>
 *   <li>Company and offices are set up (admin)</li>
 *   <li>Cars are registered (admin)</li>
 *   <li>Customer searches for available cars</li>
 *   <li>Customer makes a reservation</li>
 *   <li>Customer picks up the car (rental registered)</li>
 *   <li>Customer returns the car (invoice issued)</li>
 * </ol>
 *
 * @author DAT109 Group
 * @version 1.0
 */
public class Main {

    /**
     * Application entry point.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {

        // ---- 1. Setup company -----------------------------------------------
        CarRentalCompany company = new CarRentalCompany(
            "NorCar AS",
            "55 00 00 00",
            new Address("Strandgaten 1", "5004", "Bergen")
        );

        RentalService service = new RentalService(company, new PriceCalculator());
        SearchService searchService = new SearchService(new PriceCalculator());

        // ---- 2. Create rental offices ----------------------------------------
        RentalOffice bergenOffice = service.addOffice(
            new Address("Strandkaien 3", "5013", "Bergen"), "55 11 11 11");
        RentalOffice osloOffice = service.addOffice(
            new Address("Karl Johans gate 10", "0154", "Oslo"), "22 22 22 22");

        System.out.println("Offices created:");
        System.out.println("  " + bergenOffice);
        System.out.println("  " + osloOffice);

        // ---- 3. Register cars -------------------------------------------------
        Car golf = new Car("EK12345", "VW", "Golf", "Blue",
                           RentalGroup.B, bergenOffice, 15000);
        Car polo = new Car("AB98765", "VW", "Polo", "Red",
                           RentalGroup.A, bergenOffice, 8000);

        service.addCar(golf, bergenOffice);
        service.addCar(polo, bergenOffice);

        System.out.println("\nCars registered at Bergen:");
        bergenOffice.getCars().forEach(c -> System.out.println("  " + c));

        // ---- 4. Customer search ----------------------------------------------
        System.out.println("\n--- Customer searches for cars ---");
        Map<RentalGroup, Double> searchResult =
            searchService.search(bergenOffice, osloOffice, 3);

        searchResult.forEach((group, price) ->
            System.out.printf("  Group %s (%s) – NOK %.2f%n",
                              group.name(), group.getDescription(), price));

        // ---- 5. Reservation --------------------------------------------------
        Customer customer = new Customer(
            "Kari", "Nordmann",
            new Address("Fjordveien 7", "5006", "Bergen"),
            "90 00 00 01"
        );

        Reservation reservation = null;
        try {
            reservation = service.makeReservation(
                customer, bergenOffice, osloOffice,
                RentalGroup.B,
                LocalDateTime.of(2026, 3, 10, 10, 0),
                3
            );
            System.out.println("\nReservation created: " + reservation);
        } catch (CarNotAvailableException e) {
            System.out.println("Reservation failed: " + e.getMessage());
            return;
        }

        // ---- 6. Rental (pick-up) ---------------------------------------------
        Rental rental = null;
        try {
            rental = service.registerRental(
                reservation,
                "4111111111111111",
                LocalDateTime.of(2026, 3, 10, 10, 15)
            );
            System.out.println("Rental registered:   " + rental);
        } catch (CarNotAvailableException e) {
            System.out.println("Pick-up failed: " + e.getMessage());
            return;
        }

        // ---- 7. Return + Invoice ---------------------------------------------
        Invoice invoice = service.returnCar(
            rental,
            LocalDateTime.of(2026, 3, 13, 9, 45),
            15350
        );

        System.out.println("\n" + invoice.toFormattedString());
        System.out.println("\nCar is now available at Oslo: "
            + osloOffice.getCars().stream()
                                  .findFirst()
                                  .map(Car::toString)
                                  .orElse("none"));
    }
}
