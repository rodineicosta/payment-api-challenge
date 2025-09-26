package br.org.fadesp.paymentapi.exception;

/**
 * Exception thrown when a business rule violation occurs.
 * Used for validation errors and business logic constraints.
 */
public class BusinessException extends RuntimeException {

    /**
     * Constructor with message.
     *
     * @param message The exception message.
     */
    public BusinessException(String message) {
        super(message);
    }

    /**
     * Constructor with message and cause.
     *
     * @param message The exception message.
     * @param cause   The underlying cause.
     */
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}