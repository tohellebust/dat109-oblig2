package no.carental.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Invoice issued to the customer upon return of a rental car.
 * The total amount equals the reservation price (already paid or to be charged).
 *
 * @author DAT109 Group
 * @version 1.0
 */
public class Invoice {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final Rental rental;
    private final double totalAmount;
    private final LocalDateTime issueDateTime;

    /**
     * Constructs an Invoice for a completed rental.
     *
     * @param rental        the completed rental
     * @param issueDateTime date and time the invoice is issued
     * @throws NullPointerException if any argument is {@code null}
     */
    public Invoice(Rental rental, LocalDateTime issueDateTime) {
        this.rental        = Objects.requireNonNull(rental,        "rental must not be null");
        this.issueDateTime = Objects.requireNonNull(issueDateTime, "issueDateTime must not be null");
        this.totalAmount   = rental.getReservation().getTotalPrice();
    }

    /** @return the associated rental */
    public Rental getRental() { return rental; }

    /** @return total amount due in NOK */
    public double getTotalAmount() { return totalAmount; }

    /** @return date and time of invoice issuance */
    public LocalDateTime getIssueDateTime() { return issueDateTime; }

    /**
     * Generates a formatted invoice text summary.
     *
     * @return multi-line invoice string
     */
    public String toFormattedString() {
        Reservation res           = rental.getReservation();
        RentalOffice pickupOffice = res.getPickupOffice();
        RentalOffice returnOffice = res.getReturnOffice();

        // Cross-office fee applies when offices have different numbers (value-based comparison).
        boolean crossOffice = pickupOffice.getOfficeNumber() != returnOffice.getOfficeNumber();
        double returnFee    = crossOffice ? Reservation.CROSS_OFFICE_RETURN_FEE : 0.0;

        return  "===== INVOICE ====================================\n"
                + "Customer:    " + res.getCustomer().getFullName() + "\n"
                + "Car:         " + rental.getCar() + "\n"
                + "Credit card: " + rental.getMaskedCreditCard() + "\n"
                + "Pick-up:     " + rental.getActualPickupDateTime().format(FMT)
                + "  @ " + pickupOffice + "\n"
                + "Return:      " + rental.getActualReturnDateTime().format(FMT)
                + "  @ " + returnOffice + "\n"
                + "Km driven:   " + rental.getKilometresDriven() + " km\n"
                + "Days:        " + res.getNumberOfDays() + "\n"
                + "Daily rate:  NOK " + res.getRentalGroup().getDailyRate() + "\n"
                + "Return fee:  NOK " + returnFee + "\n"
                + "--------------------------------------------------\n"
                + "TOTAL:       NOK " + totalAmount + "\n"
                + "Issued:      " + issueDateTime.format(FMT) + "\n"
                + "==================================================";
    }

    @Override
    public String toString() {
        return "Invoice – " + rental.getReservation().getCustomer().getFullName()
                + " – NOK " + totalAmount;
    }
}