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
 * <p>Service fields are declared as interfaces (DIP) to verify that the
 * implementation satisfies the contracts, not just the concrete class.
 *
 * @author DAT109 Group
 * @version 1.0
 */
class RentalServiceTest {

    private IAdminService    adminService;
    private ICustomerService customerService;
    private ISearchService   searchService;
    private RentalOffice     bergenOffice;
    private RentalOffice     osloOffice;
    private Car              golf;
    private Customer         customer;

    @BeforeEach
    void setUp() {
        CarRentalCompany company = new CarRentalCompany(
                "NorCar AS", "55000000",
                new Address("Strandgaten 1", "5004", "Bergen")
        );
        IPriceCalculator priceCalculator = new PriceCalculator();
        RentalService service = new RentalService(company, priceCalculator);

        adminService    = service;
        customerService = service;
        searchService   = new SearchService(priceCalculator);

        bergenOffice = adminService.addOffice(
                new Address("Strandkaien 3", "5013", "Bergen"), "55111111");
        osloOffice = adminService.addOffice(
                new Address("Karl Johans gate 10", "0154", "Oslo"), "22222222");

        golf = new Car("EK12345", "VW", "Golf", "Blue",
                RentalGroup.B, bergenOffice, 15000);
        adminService.addCar(golf, bergenOffice);

        customer = new Customer("Kari", "Nordmann",
                new Address("Fjordveien 7", "5006", "Bergen"), "90000001");
    }

    // -------------------------------------------------------------------------
    // PriceCalculator tests
    // -------------------------------------------------------------------------

    @Test
    void priceCalculatorSameOfficeNoReturnFee() {
        IPriceCalculator calc = new PriceCalculator();
        double price = calc.calculate(RentalGroup.B, 3, bergenOffice, bergenOffice);
        assertEquals(RentalGroup.B.getDailyRate() * 3, price, 0.001);
    }

    @Test
    void priceCalculatorDifferentOfficeAddsReturnFee() {
        IPriceCalculator calc = new PriceCalculator();
        double price = calc.calculate(RentalGroup.B, 3, bergenOffice, osloOffice);
        double expected = RentalGroup.B.getDailyRate() * 3 + Reservation.CROSS_OFFICE_RETURN_FEE;
        assertEquals(expected, price, 0.001);
    }

    @Test
    void priceCalculatorRejectsZeroDays() {
        IPriceCalculator calc = new PriceCalculator();
        assertThrows(IllegalArgumentException.class, () ->
                calc.calculate(RentalGroup.B, 0, bergenOffice, bergenOffice));
    }

    @Test
    void priceCalculatorRejectsNullGroup() {
        IPriceCalculator calc = new PriceCalculator();
        assertThrows(NullPointerException.class, () ->
                calc.calculate(null, 1, bergenOffice, bergenOffice));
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

    @Test
    void searchRejectsNullPickupOffice() {
        assertThrows(NullPointerException.class, () ->
                searchService.search(null, osloOffice, 2));
    }

    // -------------------------------------------------------------------------
    // Polymorphism tests
    // -------------------------------------------------------------------------

    @Test
    void onlineReservationReturnsCorrectChannel() throws CarNotAvailableException {
        Reservation res = customerService.makeOnlineReservation(
                customer, bergenOffice, bergenOffice, RentalGroup.B,
                LocalDateTime.now().plusDays(1), 2);
        assertEquals("Online", res.getChannel());
        assertInstanceOf(OnlineReservation.class, res);
    }

    @Test
    void officeReservationReturnsCorrectChannel() throws CarNotAvailableException {
        Reservation res = customerService.makeOfficeReservation(
                customer, bergenOffice, bergenOffice, RentalGroup.B,
                LocalDateTime.now().plusDays(1), 2, "Anne Konsulent");
        assertEquals("Office", res.getChannel());
        assertInstanceOf(OfficeReservation.class, res);
    }

    @Test
    void officeReservationStoresConsultantName() throws CarNotAvailableException {
        OfficeReservation res = customerService.makeOfficeReservation(
                customer, bergenOffice, bergenOffice, RentalGroup.B,
                LocalDateTime.now().plusDays(1), 2, "Anne Konsulent");
        assertEquals("Anne Konsulent", res.getConsultantName());
    }

    @Test
    void reservationsAreSubstitutableForBaseType() throws CarNotAvailableException {
        // LSP: both subtypes must work wherever Reservation is expected.
        Reservation online = customerService.makeOnlineReservation(
                customer, bergenOffice, bergenOffice, RentalGroup.B,
                LocalDateTime.now().plusDays(1), 1);

        Car golf2 = new Car("XX99999", "VW", "Golf", "Black",
                RentalGroup.B, bergenOffice, 5000);
        adminService.addCar(golf2, bergenOffice);

        Reservation office = customerService.makeOfficeReservation(
                customer, bergenOffice, bergenOffice, RentalGroup.B,
                LocalDateTime.now().plusDays(2), 1, "Ola Konsulent");

        // Both should be registered without error.
        assertNotNull(online.getReservationId());
        assertNotNull(office.getReservationId());
    }

    // -------------------------------------------------------------------------
    // Reservation tests
    // -------------------------------------------------------------------------

    @Test
    void makeOnlineReservationSucceeds() throws CarNotAvailableException {
        Reservation res = customerService.makeOnlineReservation(
                customer, bergenOffice, bergenOffice, RentalGroup.B,
                LocalDateTime.now().plusDays(1), 2);
        assertNotNull(res);
        assertTrue(res.getReservationId().startsWith("RES-"));
        assertEquals(customer, res.getCustomer());
    }

    @Test
    void makeReservationThrowsWhenGroupUnavailable() {
        assertThrows(CarNotAvailableException.class, () ->
                customerService.makeOnlineReservation(
                        customer, bergenOffice, bergenOffice, RentalGroup.D,
                        LocalDateTime.now().plusDays(1), 2)
        );
    }

    @Test
    void reservationPriceCalculatedCorrectly() throws CarNotAvailableException {
        Reservation res = customerService.makeOnlineReservation(
                customer, bergenOffice, osloOffice, RentalGroup.B,
                LocalDateTime.now().plusDays(1), 5);
        double expected = RentalGroup.B.getDailyRate() * 5 + Reservation.CROSS_OFFICE_RETURN_FEE;
        assertEquals(expected, res.getTotalPrice(), 0.001);
    }

    @Test
    void makeReservationRejectsNullCustomer() {
        assertThrows(NullPointerException.class, () ->
                customerService.makeOnlineReservation(
                        null, bergenOffice, bergenOffice,
                        RentalGroup.B, LocalDateTime.now().plusDays(1), 2));
    }

    // -------------------------------------------------------------------------
    // cancelReservation tests
    // -------------------------------------------------------------------------

    @Test
    void cancelReservationSetsConfirmedFalse() throws CarNotAvailableException {
        Reservation res = customerService.makeOnlineReservation(
                customer, bergenOffice, bergenOffice, RentalGroup.B,
                LocalDateTime.now().plusDays(1), 2);
        assertTrue(res.isConfirmed());
        customerService.cancelReservation(res);
        assertFalse(res.isConfirmed());
    }

    @Test
    void doubleCancelThrowsIllegalState() throws CarNotAvailableException {
        Reservation res = customerService.makeOnlineReservation(
                customer, bergenOffice, bergenOffice, RentalGroup.B,
                LocalDateTime.now().plusDays(1), 2);
        customerService.cancelReservation(res);
        assertThrows(IllegalStateException.class, () ->
                customerService.cancelReservation(res));
    }

    // -------------------------------------------------------------------------
    // Rental (pick-up) tests
    // -------------------------------------------------------------------------

    @Test
    void registerRentalMarksCarUnavailable() throws CarNotAvailableException {
        Reservation res = customerService.makeOnlineReservation(
                customer, bergenOffice, bergenOffice, RentalGroup.B,
                LocalDateTime.now().plusDays(1), 2);
        customerService.registerRental(res, "4111111111111111", LocalDateTime.now());
        assertFalse(golf.isAvailable(), "Car must be marked unavailable after rental");
    }

    @Test
    void registerRentalRemovesCarFromOffice() throws CarNotAvailableException {
        Reservation res = customerService.makeOnlineReservation(
                customer, bergenOffice, bergenOffice, RentalGroup.B,
                LocalDateTime.now().plusDays(1), 2);
        customerService.registerRental(res, "4111111111111111", LocalDateTime.now());
        assertTrue(bergenOffice.getCars().isEmpty(),
                "Car must be removed from office fleet when rented out");
    }

    @Test
    void registerRentalThrowsWhenCarBecomesUnavailableAfterReservation()
            throws CarNotAvailableException {
        Reservation res = customerService.makeOnlineReservation(
                customer, bergenOffice, bergenOffice, RentalGroup.B,
                LocalDateTime.now().plusDays(1), 2);

        // Simulate car being removed from fleet between reservation and pick-up.
        golf.setAvailable(false);
        bergenOffice.removeCar(golf);

        assertThrows(CarNotAvailableException.class, () ->
                customerService.registerRental(res, "4111111111111111", LocalDateTime.now()));
    }

    // -------------------------------------------------------------------------
    // Return tests
    // -------------------------------------------------------------------------

    @Test
    void returnCarMakesCarAvailableAgain() throws CarNotAvailableException {
        Reservation res = customerService.makeOnlineReservation(
                customer, bergenOffice, bergenOffice, RentalGroup.B,
                LocalDateTime.now().plusDays(1), 2);
        Rental rental = customerService.registerRental(
                res, "4111111111111111", LocalDateTime.now());
        customerService.returnCar(rental, LocalDateTime.now().plusDays(2), 15300);
        assertTrue(golf.isAvailable(), "Car should be available after return");
    }

    @Test
    void returnCarAddsCarToReturnOffice() throws CarNotAvailableException {
        Reservation res = customerService.makeOnlineReservation(
                customer, bergenOffice, osloOffice, RentalGroup.B,
                LocalDateTime.now().plusDays(1), 3);
        Rental rental = customerService.registerRental(
                res, "4111111111111111", LocalDateTime.now());
        customerService.returnCar(rental, LocalDateTime.now().plusDays(3), 15400);
        assertTrue(osloOffice.getCars().contains(golf),
                "Car should be at return office after return");
    }

    @Test
    void returnCarProducesInvoiceWithCorrectAmount() throws CarNotAvailableException {
        Reservation res = customerService.makeOnlineReservation(
                customer, bergenOffice, bergenOffice, RentalGroup.B,
                LocalDateTime.now().plusDays(1), 2);
        Rental rental = customerService.registerRental(
                res, "4111111111111111", LocalDateTime.now());
        Invoice invoice = customerService.returnCar(
                rental, LocalDateTime.now().plusDays(2), 15200);
        double expected = RentalGroup.B.getDailyRate() * 2;
        assertEquals(expected, invoice.getTotalAmount(), 0.001);
    }

    @Test
    void doubleReturnThrowsIllegalState() throws CarNotAvailableException {
        Reservation res = customerService.makeOnlineReservation(
                customer, bergenOffice, bergenOffice, RentalGroup.B,
                LocalDateTime.now().plusDays(1), 2);
        Rental rental = customerService.registerRental(
                res, "4111111111111111", LocalDateTime.now());
        customerService.returnCar(rental, LocalDateTime.now().plusDays(2), 15200);
        assertThrows(IllegalStateException.class, () ->
                customerService.returnCar(rental, LocalDateTime.now().plusDays(3), 15300));
    }

    @Test
    void returnCarRejectsOdometerBelowStart() throws CarNotAvailableException {
        Reservation res = customerService.makeOnlineReservation(
                customer, bergenOffice, bergenOffice, RentalGroup.B,
                LocalDateTime.now().plusDays(1), 2);
        Rental rental = customerService.registerRental(
                res, "4111111111111111", LocalDateTime.now());
        assertThrows(IllegalArgumentException.class, () ->
                customerService.returnCar(rental, LocalDateTime.now().plusDays(2), 1000));
    }

    // -------------------------------------------------------------------------
    // Odometer test
    // -------------------------------------------------------------------------

    @Test
    void kilometresDrivenCalculatedCorrectly() throws CarNotAvailableException {
        Reservation res = customerService.makeOnlineReservation(
                customer, bergenOffice, bergenOffice, RentalGroup.B,
                LocalDateTime.now().plusDays(1), 2);
        Rental rental = customerService.registerRental(
                res, "4111111111111111", LocalDateTime.now());
        customerService.returnCar(rental, LocalDateTime.now().plusDays(2), 15350);
        assertEquals(350, rental.getKilometresDriven());
    }
}