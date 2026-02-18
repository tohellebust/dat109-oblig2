package no.carental.service;

import no.carental.exception.CarNotAvailableException;
import no.carental.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link RentalService}, {@link SearchService} and {@link PriceCalculator}.
 *
 * @author DAT109 Group
 * @version 1.0
 */
class RentalServiceTest {

    private RentalService service;
    private SearchService searchService;
    private RentalOffice bergenOffice;
    private RentalOffice osloOffice;
    private Car golf;
    private Customer customer;

    @BeforeEach
    void setUp() {
        CarRentalCompany company = new CarRentalCompany(
            "NorCar AS", "55000000",
            new Address("Strandgaten 1", "5004", "Bergen")
        );
        PriceCalculator priceCalculator = new PriceCalculator();
        service = new RentalService(company, priceCalculator);
        searchService = new SearchService(priceCalculator);

        bergenOffice = service.addOffice(
            new Address("Strandkaien 3", "5013", "Bergen"), "55111111");
        osloOffice = service.addOffice(
            new Address("Karl Johans gate 10", "0154", "Oslo"), "22222222");

        golf = new Car("EK12345", "VW", "Golf", "Blue",
                       RentalGroup.B, bergenOffice, 15000);
        service.addCar(golf, bergenOffice);

        customer = new Customer("Kari", "Nordmann",
            new Address("Fjordveien 7", "5006", "Bergen"), "90000001");
    }

    // -------------------------------------------------------------------------
    // PriceCalculator tests
    // -------------------------------------------------------------------------

    @Test
    void priceCalculatorSameOfficeNoReturnFee() {
        PriceCalculator calc = new PriceCalculator();
        double price = calc.calculate(RentalGroup.B, 3, bergenOffice, bergenOffice);
        assertEquals(RentalGroup.B.getDailyRate() * 3, price, 0.001);
    }

    @Test
    void priceCalculatorDifferentOfficeAddsReturnFee() {
        PriceCalculator calc = new PriceCalculator();
        double price = calc.calculate(RentalGroup.B, 3, bergenOffice, osloOffice);
        double expected = RentalGroup.B.getDailyRate() * 3 + Reservation.CROSS_OFFICE_RETURN_FEE;
        assertEquals(expected, price, 0.001);
    }

    // -------------------------------------------------------------------------
    // SearchService tests
    // -------------------------------------------------------------------------

    @Test
    void searchFindsAvailableGroup() {
        Map<RentalGroup, Double> result =
            searchService.search(bergenOffice, bergenOffice, 2);
        assertTrue(result.containsKey(RentalGroup.B));
    }

    @Test
    void searchDoesNotIncludeUnavailableGroup() {
        Map<RentalGroup, Double> result =
            searchService.search(bergenOffice, bergenOffice, 2);
        assertFalse(result.containsKey(RentalGroup.D));
    }

    @Test
    void searchPriceCorrectSameOffice() {
        Map<RentalGroup, Double> result =
            searchService.search(bergenOffice, bergenOffice, 3);
        assertEquals(RentalGroup.B.getDailyRate() * 3, result.get(RentalGroup.B), 0.001);
    }

    @Test
    void searchPriceIncludesReturnFeeForDifferentOffice() {
        Map<RentalGroup, Double> result =
            searchService.search(bergenOffice, osloOffice, 3);
        double expected = RentalGroup.B.getDailyRate() * 3 + Reservation.CROSS_OFFICE_RETURN_FEE;
        assertEquals(expected, result.get(RentalGroup.B), 0.001);
    }

    // -------------------------------------------------------------------------
    // Reservation tests
    // -------------------------------------------------------------------------

    @Test
    void makeReservationSucceeds() throws CarNotAvailableException {
        Reservation res = service.makeReservation(
            customer, bergenOffice, bergenOffice, RentalGroup.B,
            LocalDateTime.now().plusDays(1), 2);
        assertNotNull(res);
        assertTrue(res.getReservationId().startsWith("RES-"));
        assertEquals(customer, res.getCustomer());
    }

    @Test
    void makeReservationThrowsWhenGroupUnavailable() {
        assertThrows(CarNotAvailableException.class, () ->
            service.makeReservation(customer, bergenOffice, bergenOffice,
                RentalGroup.D,  // no Group D car exists
                LocalDateTime.now().plusDays(1), 2)
        );
    }

    @Test
    void reservationPriceCalculatedCorrectly() throws CarNotAvailableException {
        Reservation res = service.makeReservation(
            customer, bergenOffice, osloOffice, RentalGroup.B,
            LocalDateTime.now().plusDays(1), 5);
        double expected = RentalGroup.B.getDailyRate() * 5 + Reservation.CROSS_OFFICE_RETURN_FEE;
        assertEquals(expected, res.getTotalPrice(), 0.001);
    }

    // -------------------------------------------------------------------------
    // Rental (pick-up) tests
    // -------------------------------------------------------------------------

    @Test
    void registerRentalMarksCarUnavailable() throws CarNotAvailableException {
        Reservation res = service.makeReservation(
            customer, bergenOffice, bergenOffice, RentalGroup.B,
            LocalDateTime.now().plusDays(1), 2);
        service.registerRental(res, "4111111111111111", LocalDateTime.now());
        assertFalse(golf.isAvailable(), "Car must be marked unavailable after rental");
    }

    @Test
    void registerRentalRemovesCarFromOffice() throws CarNotAvailableException {
        Reservation res = service.makeReservation(
            customer, bergenOffice, bergenOffice, RentalGroup.B,
            LocalDateTime.now().plusDays(1), 2);
        service.registerRental(res, "4111111111111111", LocalDateTime.now());
        assertTrue(bergenOffice.getCars().isEmpty(),
            "Car must be removed from office fleet when rented out");
    }

    @Test
    void registerRentalThrowsWhenNoCarAvailable() throws CarNotAvailableException {
        Reservation res = service.makeReservation(
            customer, bergenOffice, bergenOffice, RentalGroup.B,
            LocalDateTime.now().plusDays(1), 2);
        service.registerRental(res, "4111111111111111", LocalDateTime.now());

        // Try to rent again with same car group – none left
        Reservation res2 = null;
        Car golf2 = new Car("XX99999", "VW", "Golf", "Black",
                             RentalGroup.B, bergenOffice, 5000);
        service.addCar(golf2, bergenOffice);
        res2 = service.makeReservation(customer, bergenOffice, bergenOffice,
            RentalGroup.B, LocalDateTime.now().plusDays(1), 1);
        final Reservation finalRes2 = res2;
        bergenOffice.removeCar(golf2); // simulate car gone missing
        golf2.setAvailable(false);
        assertThrows(CarNotAvailableException.class, () ->
            service.registerRental(finalRes2, "4111111111111111", LocalDateTime.now()));
    }

    // -------------------------------------------------------------------------
    // Return tests
    // -------------------------------------------------------------------------

    @Test
    void returnCarMakesCarAvailableAgain() throws CarNotAvailableException {
        Reservation res = service.makeReservation(
            customer, bergenOffice, bergenOffice, RentalGroup.B,
            LocalDateTime.now().plusDays(1), 2);
        Rental rental = service.registerRental(res, "4111111111111111",
            LocalDateTime.now());
        service.returnCar(rental, LocalDateTime.now().plusDays(2), 15300);
        assertTrue(golf.isAvailable(), "Car should be available after return");
    }

    @Test
    void returnCarAddsCarToReturnOffice() throws CarNotAvailableException {
        Reservation res = service.makeReservation(
            customer, bergenOffice, osloOffice, RentalGroup.B,
            LocalDateTime.now().plusDays(1), 3);
        Rental rental = service.registerRental(res, "4111111111111111",
            LocalDateTime.now());
        service.returnCar(rental, LocalDateTime.now().plusDays(3), 15400);
        assertTrue(osloOffice.getCars().contains(golf),
            "Car should be at return office after return");
    }

    @Test
    void returnCarProducesInvoiceWithCorrectAmount() throws CarNotAvailableException {
        Reservation res = service.makeReservation(
            customer, bergenOffice, bergenOffice, RentalGroup.B,
            LocalDateTime.now().plusDays(1), 2);
        Rental rental = service.registerRental(res, "4111111111111111",
            LocalDateTime.now());
        Invoice invoice = service.returnCar(rental, LocalDateTime.now().plusDays(2), 15200);
        double expected = RentalGroup.B.getDailyRate() * 2;
        assertEquals(expected, invoice.getTotalAmount(), 0.001);
    }

    @Test
    void doubleReturnThrowsIllegalState() throws CarNotAvailableException {
        Reservation res = service.makeReservation(
            customer, bergenOffice, bergenOffice, RentalGroup.B,
            LocalDateTime.now().plusDays(1), 2);
        Rental rental = service.registerRental(res, "4111111111111111",
            LocalDateTime.now());
        service.returnCar(rental, LocalDateTime.now().plusDays(2), 15200);
        assertThrows(IllegalStateException.class, () ->
            service.returnCar(rental, LocalDateTime.now().plusDays(3), 15300));
    }

    // -------------------------------------------------------------------------
    // Odometer test
    // -------------------------------------------------------------------------

    @Test
    void kilometresDrivenCalculatedCorrectly() throws CarNotAvailableException {
        Reservation res = service.makeReservation(
            customer, bergenOffice, bergenOffice, RentalGroup.B,
            LocalDateTime.now().plusDays(1), 2);
        Rental rental = service.registerRental(res, "4111111111111111",
            LocalDateTime.now());
        service.returnCar(rental, LocalDateTime.now().plusDays(2), 15350);
        assertEquals(350, rental.getKilometresDriven());
    }
}
