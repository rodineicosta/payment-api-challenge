package br.org.fadesp.paymentapi.model.dto;

import br.org.fadesp.paymentapi.model.enums.PaymentStatus;

import javax.validation.constraints.NotNull;

/**
 * Data Transfer Object for payment status update requests.
 * Contains the new status to be applied to a payment.
 */
public class PaymentStatusUpdateRequest {

    /**
     * The new status to be applied to the payment.
     */
    @NotNull(message = "Status is required")
    private PaymentStatus status;

    /**
     * Default constructor.
     */
    public PaymentStatusUpdateRequest() {}

    /**
     * Constructor with status.
     *
     * @param status The new payment status.
     */
    public PaymentStatusUpdateRequest(PaymentStatus status) {
        this.status = status;
    }

    // Getters and Setters.
    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }
}