package br.org.fadesp.paymentapi.model.enums;

/**
 * Enum representing the possible status values for a payment.
 * Defines the payment processing lifecycle and valid status transitions.
 */
public enum PaymentStatus {
    /**
     * Payment has been received and is pending processing.
     */
    PENDING_PROCESSING("Pendente de Processamento"),

    /**
     * Payment has been processed successfully.
     */
    PROCESSED_SUCCESS("Processado com Sucesso"),

    /**
     * Payment processing has failed.
     */
    PROCESSED_FAILURE("Processado com Falha"),

    /**
     * Payment has been logically deleted (inactive).
     */
    INACTIVE("Inativo");

    private final String description;

    PaymentStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}