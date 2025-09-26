package br.org.fadesp.paymentapi.model.dto;

import br.org.fadesp.paymentapi.model.enums.PaymentMethod;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;

/**
 * Data Transfer Object for payment creation requests.
 * Contains all required information to create a new payment.
 */
public class PaymentRequest {

    /**
     * Code of the debt being paid.
     */
    @NotNull(message = "Debt code is required")
    @Positive(message = "Debt code must be positive")
    private Integer debtCode;

    /**
     * CPF or CNPJ of the payer.
     */
    @NotBlank(message = "Payer document (CPF/CNPJ) is required")
    private String payerDocument;

    /**
     * Payment method to be used.
     */
    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;

    /**
     * Card number (required only for credit/debit card payments).
     */
    private String cardNumber;

    /**
     * Payment amount.
     */
    @NotNull(message = "Payment amount is required")
    @DecimalMin(value = "0.01", message = "Payment amount must be greater than zero")
    private BigDecimal amount;

    /**
     * Default constructor.
     */
    public PaymentRequest() {}

    /**
     * Constructor with all fields.
     */
    public PaymentRequest(Integer debtCode, String payerDocument, PaymentMethod paymentMethod,
                         String cardNumber, BigDecimal amount) {
        this.debtCode = debtCode;
        this.payerDocument = payerDocument;
        this.paymentMethod = paymentMethod;
        this.cardNumber = cardNumber;
        this.amount = amount;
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

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}