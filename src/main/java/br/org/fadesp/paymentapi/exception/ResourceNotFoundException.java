package br.org.fadesp.paymentapi.exception;

/**
 * Exception thrown when a requested resource is not found.
 * Typically results in HTTP 404 responses.
 */
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Constructor with message.
     *
     * @param message The exception message.
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }

    /**
     * Constructor with message and cause.
     *
     * @param message The exception message.
     * @param cause   The underlying cause.
     */
    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}