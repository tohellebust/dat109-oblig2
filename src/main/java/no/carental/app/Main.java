package no.carental.app;

import no.carental.exception.CarNotAvailableException;
import no.carental.model.*;
import no.carental.service.*;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Entry point demonstrating a full happy-path walk-through of the car rental system:
 * <ol>
 *   <li>Company and offices are set up (admin)</li>
 *   <li>Cars are registered (admin)</li>
 *   <li>Customer searches for available cars</li>
 *   <li>Customer makes an online reservation</li>
 *   <li>Consultant makes an office reservation</li>
 *   <li>Customer picks up the car (rental registered)</li>
 *   <li>Customer returns the car (invoice issued)</li>
 * </ol>
 *
 * <p>All service references are declared as interfaces (DIP) so that
 * {@code Main} depends on abstractions, not concrete implementations.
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

        // ---- 1. Bootstrap concrete objects (composition root) ---------------
        IPriceCalculator priceCalculator = new PriceCalculator();
        RentalService rentalService = new RentalService(
                new CarRentalCompany(
                        "NorCar AS",
                        "55 00 00 00",
                        new Address("Strandgaten 1", "5004", "Bergen")
                ),
                priceCalculator
        );

        // Declare via segregated interfaces – Main depends on abstractions (DIP).
        IAdminService    admin    = rentalService;
        ICustomerService customer = rentalService;
        ISearchService   search   = new SearchService(priceCalculator);

        // ---- 2. Create rental offices ----------------------------------------
        RentalOffice bergenOffice = admin.addOffice(
                new Address("Strandkaien 3", "5013", "Bergen"), "55 11 11 11");
        RentalOffice osloOffice = admin.addOffice(
                new Address("Karl Johans gate 10", "0154", "Oslo"), "22 22 22 22");

        System.out.println("Offices created:");
        System.out.println("  " + bergenOffice);
        System.out.println("  " + osloOffice);

        // ---- 3. Register cars ------------------------------------------------
        Car golf = new Car("EK12345", "VW", "Golf", "Blue",
                RentalGroup.B, bergenOffice, 15000);
        Car polo = new Car("AB98765", "VW", "Polo", "Red",
                RentalGroup.A, bergenOffice, 8000);

        admin.addCar(golf, bergenOffice);
        admin.addCar(polo, bergenOffice);

        System.out.println("\nCars registered at Bergen:");
        bergenOffice.getCars().forEach(c -> System.out.println("  " + c));

        // ---- 4. Search -------------------------------------------------------
        System.out.println("\n--- Customer searches for cars ---");
        Map<RentalGroup, Double> searchResult =
                search.search(bergenOffice, osloOffice, 3);
        searchResult.forEach((group, price) ->
                System.out.printf("  Group %s (%s) – NOK %.2f%n",
                        group.name(), group.getDescription(), price));

        // ---- 5a. Online reservation ------------------------------------------
        Customer kari = new Customer(
                "Kari", "Nordmann",
                new Address("Fjordveien 7", "5006", "Bergen"),
                "90 00 00 01"
        );

        Reservation onlineRes = null;
        try {
            onlineRes = customer.makeOnlineReservation(
                    kari, bergenOffice, osloOffice,
                    RentalGroup.B,
                    LocalDateTime.of(2026, 3, 10, 10, 0),
                    3
            );
            System.out.println("\nOnline reservation created:  " + onlineRes);
        } catch (CarNotAvailableException e) {
            System.out.println("Online reservation failed: " + e.getMessage());
            return;
        }

        // ---- 5b. Office reservation (cancelled to free up the car) -----------
        Car golf2 = new Car("XX11111", "VW", "Golf", "White",
                RentalGroup.B, bergenOffice, 20000);
        admin.addCar(golf2, bergenOffice);

        try {
            OfficeReservation officeRes = customer.makeOfficeReservation(
                    new Customer("Ola", "Nordmann",
                            new Address("Veien 1", "5000", "Bergen"), "90 00 00 02"),
                    bergenOffice, bergenOffice,
                    RentalGroup.B,
                    LocalDateTime.of(2026, 3, 11, 9, 0),
                    2,
                    "Anne Konsulent"
            );
            System.out.println("Office reservation created:  " + officeRes);
            System.out.println("  Consultant: " + officeRes.getConsultantName());

            // Cancel office reservation to demonstrate cancelReservation.
            customer.cancelReservation(officeRes);
            System.out.println("Office reservation cancelled. Confirmed: " + officeRes.isConfirmed());
        } catch (CarNotAvailableException e) {
            System.out.println("Office reservation failed: " + e.getMessage());
        }

        // ---- 6. Rental (pick-up) ---------------------------------------------
        Rental rental = null;
        try {
            rental = customer.registerRental(
                    onlineRes,
                    "4111111111111111",
                    LocalDateTime.of(2026, 3, 10, 10, 15)
            );
            System.out.println("\nRental registered:   " + rental);
        } catch (CarNotAvailableException e) {
            System.out.println("Pick-up failed: " + e.getMessage());
            return;
        }

        // ---- 7. Return + Invoice ---------------------------------------------
        Invoice invoice = customer.returnCar(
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