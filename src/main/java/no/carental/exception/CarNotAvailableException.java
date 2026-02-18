package no.carental.exception;

/**
 * Thrown when a rental cannot be completed because no car of the requested
 * rental group is available at the specified office.
 *
 * @author DAT109 Group
 * @version 1.0
 */
public class CarNotAvailableException extends Exception {

    /**
     * Constructs a CarNotAvailableException with a descriptive message.
     *
     * @param message explanation of the failure
     */
    public CarNotAvailableException(String message) {
        super(message);
    }
}
