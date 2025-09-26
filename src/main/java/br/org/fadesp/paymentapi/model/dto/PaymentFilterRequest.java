package br.org.fadesp.paymentapi.model.dto;

import br.org.fadesp.paymentapi.model.enums.PaymentStatus;

/**
 * Data Transfer Object for payment search filters.
 * Contains optional filters for searching payments.
 */
public class PaymentFilterRequest {

    /**
     * Filter by debt code.
     */
    private Integer debtCode;

    /**
     * Filter by payer document (CPF/CNPJ).
     */
    private String payerDocument;

    /**
     * Filter by payment status.
     */
    private PaymentStatus status;

    /**
     * Default constructor.
     */
    public PaymentFilterRequest() {}

    /**
     * Constructor with all filters.
     */
    public PaymentFilterRequest(Integer debtCode, String payerDocument, PaymentStatus status) {
        this.debtCode = debtCode;
        this.payerDocument = payerDocument;
        this.status = status;
    }

    /**
     * Checks if any filter is applied.
     *
     * @return true if at least one filter is set, false otherwise.
     */
    public boolean hasFilters() {
        return debtCode != null || payerDocument != null || status != null;
    }

    // Getters and Setters.
    public Integer getDebtCode() {
        return debtCode;
    }

    public void setDebtCode(Integer debtCode) {
        this.debtCode = debtCode;
    }

    public String getPayerDocument() {
        return payerDocument;
    }

    public void setPayerDocument(String payerDocument) {
        this.payerDocument = payerDocument;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }
}