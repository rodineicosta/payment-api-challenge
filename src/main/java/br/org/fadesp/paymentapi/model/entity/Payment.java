package br.org.fadesp.paymentapi.model.entity;

import br.org.fadesp.paymentapi.model.enums.PaymentMethod;
import br.org.fadesp.paymentapi.model.enums.PaymentStatus;

import javax.persistence.*;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity representing a payment in the system.
 * Stores all payment information including debtor details, payment method, and processing status.
 */
@Entity
@Table(name = "payments")
public class Payment {

    /**
     * Unique identifier for the payment.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Code of the debt being paid.
     */
    @Column(name = "debt_code", nullable = false)
    @NotNull(message = "Debt code is required")
    @Positive(message = "Debt code must be positive")
    private Integer debtCode;

    /**
     * CPF or CNPJ of the payer.
     */
    @Column(name = "payer_document", nullable = false)
    @NotNull(message = "Payer document (CPF/CNPJ) is required")
    private String payerDocument;

    /**
     * Payment method used for this payment.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false)
    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;

    /**
     * Card number (only required for credit/debit card payments).
     */
    @Column(name = "card_number")
    private String cardNumber;

    /**
     * Amount of the payment.
     */
    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    @NotNull(message = "Payment amount is required")
    @DecimalMin(value = "0.01", message = "Payment amount must be greater than zero")
    private BigDecimal amount;

    /**
     * Current status of the payment.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PaymentStatus status;

    /**
     * Timestamp when the payment was created.
     */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /**
     * Timestamp when the payment was last updated.
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Default constructor.
     */
    public Payment() {
        this.status = PaymentStatus.PENDING_PROCESSING;
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Constructor with required fields.
     */
    public Payment(Integer debtCode, String payerDocument, PaymentMethod paymentMethod,
                   String cardNumber, BigDecimal amount) {
        this();
        this.debtCode = debtCode;
        this.payerDocument = payerDocument;
        this.paymentMethod = paymentMethod;
        this.cardNumber = cardNumber;
        this.amount = amount;
    }

    /**
     * Updates the payment status and sets the updated timestamp.
     *
     * @param newStatus The new status to set.
     */
    public void updateStatus(PaymentStatus newStatus) {
        this.status = newStatus;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Checks if the payment can be updated to a new status based on business rules.
     *
     * @param newStatus The desired new status.
     * @return true if the status change is valid, false otherwise.
     */
    public boolean canUpdateStatusTo(PaymentStatus newStatus) {
        switch (this.status) {
            case PENDING_PROCESSING:
                return newStatus == PaymentStatus.PROCESSED_SUCCESS ||
                       newStatus == PaymentStatus.PROCESSED_FAILURE ||
                       newStatus == PaymentStatus.INACTIVE;
            case PROCESSED_SUCCESS:
                return false; // Cannot change from success.
            case PROCESSED_FAILURE:
                return newStatus == PaymentStatus.PENDING_PROCESSING;
            case INACTIVE:
                return false; // Cannot change from inactive.
            default:
                return false;
        }
    }

    /**
     * Checks if the payment can be logically deleted.
     * Only payments with PENDING_PROCESSING status can be deleted.
     *
     * @return true if payment can be deleted, false otherwise.
     */
    public boolean canBeDeleted() {
        return this.status == PaymentStatus.PENDING_PROCESSING;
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