package br.org.fadesp.paymentapi.model.dto;

import br.org.fadesp.paymentapi.model.entity.Payment;
import br.org.fadesp.paymentapi.model.enums.PaymentMethod;
import br.org.fadesp.paymentapi.model.enums.PaymentStatus;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for payment responses.
 * Contains payment information to be returned to clients.
 */
public class PaymentResponse {

    /**
     * Payment unique identifier.
     */
    private Long id;

    /**
     * Code of the debt being paid.
     */
    private Integer debtCode;

    /**
     * CPF or CNPJ of the payer.
     */
    private String payerDocument;

    /**
     * Payment method used.
     */
    private PaymentMethod paymentMethod;

    /**
     * Masked card number (for security reasons).
     */
    private String maskedCardNumber;

    /**
     * Payment amount.
     */
    private BigDecimal amount;

    /**
     * Current payment status.
     */
    private PaymentStatus status;

    /**
     * Payment creation timestamp.
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;

    /**
     * Payment last update timestamp.
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime updatedAt;

    /**
     * Default constructor.
     */
    public PaymentResponse() {}

    /**
     * Constructor that creates a PaymentResponse from a Payment entity.
     *
     * @param payment The payment entity to convert.
     */
    public PaymentResponse(Payment payment) {
        this.id = payment.getId();
        this.debtCode = payment.getDebtCode();
        this.payerDocument = maskDocument(payment.getPayerDocument());
        this.paymentMethod = payment.getPaymentMethod();
        this.maskedCardNumber = maskCardNumber(payment.getCardNumber());
        this.amount = payment.getAmount();
        this.status = payment.getStatus();
        this.createdAt = payment.getCreatedAt();
        this.updatedAt = payment.getUpdatedAt();
    }

    /**
     * Masks a document (CPF/CNPJ) for security purposes.
     *
     * @param document The document to mask.
     * @return Masked document or null if input is null.
     */
    private String maskDocument(String document) {
        if (document == null || document.length() < 6) {
            return document;
        }

        String digits = document.replaceAll("\\D", "");
        if (digits.length() == 11) { // CPF.
            return digits.substring(0, 3) + "***.***-" + digits.substring(9);
        } else if (digits.length() == 14) { // CNPJ.
            return digits.substring(0, 2) + ".***.***/" + digits.substring(8, 12) + "-" + digits.substring(12);
        }

        return document;
    }

    /**
     * Masks a card number for security purposes.
     *
     * @param cardNumber The card number to mask.
     * @return Masked card number or null if input is null.
     */
    private String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) {
            return cardNumber;
        }

        String digits = cardNumber.replaceAll("\\D", "");
        if (digits.length() >= 4) {
            return "**** **** **** " + digits.substring(digits.length() - 4);
        }

        return cardNumber;
    }

    // Getters and Setters.
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public String getMaskedCardNumber() {
        return maskedCardNumber;
    }

    public void setMaskedCardNumber(String maskedCardNumber) {
        this.maskedCardNumber = maskedCardNumber;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}