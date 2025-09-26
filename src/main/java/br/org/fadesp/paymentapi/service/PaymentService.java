package br.org.fadesp.paymentapi.service;

import br.org.fadesp.paymentapi.exception.BusinessException;
import br.org.fadesp.paymentapi.exception.ResourceNotFoundException;
import br.org.fadesp.paymentapi.model.dto.PaymentFilterRequest;
import br.org.fadesp.paymentapi.model.dto.PaymentRequest;
import br.org.fadesp.paymentapi.model.dto.PaymentResponse;
import br.org.fadesp.paymentapi.model.entity.Payment;
import br.org.fadesp.paymentapi.model.enums.PaymentStatus;
import br.org.fadesp.paymentapi.repository.PaymentRepository;
import br.org.fadesp.paymentapi.validator.PaymentValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for payment operations.
 * Contains business logic for payment processing, status updates, and filtering.
 */
@Service
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentValidator paymentValidator;

    /**
     * Constructor with dependency injection.
     *
     * @param paymentRepository Payment repository.
     * @param paymentValidator  Payment validator.
     */
    @Autowired
    public PaymentService(PaymentRepository paymentRepository, PaymentValidator paymentValidator) {
        this.paymentRepository = paymentRepository;
        this.paymentValidator = paymentValidator;
    }

    /**
     * Creates a new payment from the provided request.
     * Validates the request and saves the payment with PENDING_PROCESSING status.
     *
     * @param request Payment creation request.
     * @return Created payment response.
     * @throws BusinessException if validation fails.
     */
    public PaymentResponse createPayment(PaymentRequest request) {
        // Validate the payment request.
        paymentValidator.validatePaymentRequest(request);

        // Create payment entity.
        Payment payment = new Payment(
            request.getDebtCode(),
            request.getPayerDocument(),
            request.getPaymentMethod(),
            request.getCardNumber(),
            request.getAmount()
        );

        // Save payment.
        Payment savedPayment = paymentRepository.save(payment);

        return new PaymentResponse(savedPayment);
    }

    /**
     * Updates the status of an existing payment.
     * Validates the status transition according to business rules.
     *
     * @param paymentId ID of the payment to update.
     * @param newStatus New status to set.
     * @return Updated payment response.
     * @throws ResourceNotFoundException if payment is not found.
     * @throws BusinessException         if status transition is invalid.
     */
    public PaymentResponse updatePaymentStatus(Long paymentId, PaymentStatus newStatus) {
        // Find payment.
        Payment payment = paymentRepository.findByIdAndActive(paymentId)
            .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + paymentId));

        // Validate status transition.
        if (!payment.canUpdateStatusTo(newStatus)) {
            throw new BusinessException(
                String.format("Cannot update payment status from %s to %s",
                    payment.getStatus(), newStatus)
            );
        }

        // Update status.
        payment.updateStatus(newStatus);
        Payment updatedPayment = paymentRepository.save(payment);

        return new PaymentResponse(updatedPayment);
    }

    /**
     * Retrieves all payments with optional filtering.
     *
     * @param filter Filter criteria.
     * @return List of payment responses.
     */
    @Transactional(readOnly = true)
    public List<PaymentResponse> getPayments(PaymentFilterRequest filter) {
        List<Payment> payments;

        if (filter == null || !filter.hasFilters()) {
            // No filters - get all active payments.
            payments = paymentRepository.findAllActive();
        } else {
            // Apply filters.
            payments = getFilteredPayments(filter);
        }

        return payments.stream()
            .map(PaymentResponse::new)
            .collect(Collectors.toList());
    }

    /**
     * Retrieves a specific payment by ID.
     *
     * @param paymentId Payment ID.
     * @return Payment response.
     * @throws ResourceNotFoundException if payment is not found.
     */
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(Long paymentId) {
        Payment payment = paymentRepository.findByIdAndActive(paymentId)
            .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + paymentId));

        return new PaymentResponse(payment);
    }

    /**
     * Performs logical deletion of a payment.
     * Only payments with PENDING_PROCESSING status can be deleted.
     *
     * @param paymentId ID of the payment to delete.
     * @throws ResourceNotFoundException if payment is not found.
     * @throws BusinessException         if payment cannot be deleted.
     */
    public void deletePayment(Long paymentId) {
        // Find payment.
        Payment payment = paymentRepository.findByIdAndActive(paymentId)
            .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + paymentId));

        // Check if payment can be deleted.
        if (!payment.canBeDeleted()) {
            throw new BusinessException(
                String.format("Payment with status %s cannot be deleted. Only payments with PENDING_PROCESSING status can be deleted.",
                    payment.getStatus())
            );
        }

        // Perform logical deletion.
        payment.updateStatus(PaymentStatus.INACTIVE);
        paymentRepository.save(payment);
    }

    /**
     * Applies filters to get payments based on provided criteria.
     *
     * @param filter Filter criteria.
     * @return List of filtered payments.
     */
    private List<Payment> getFilteredPayments(PaymentFilterRequest filter) {
        Integer debtCode = filter.getDebtCode();
        String payerDocument = filter.getPayerDocument();
        PaymentStatus status = filter.getStatus();

        // Apply combinations of filters.
        if (debtCode != null && payerDocument != null && status != null) {
            return paymentRepository.findByDebtCodeAndPayerDocumentAndStatus(debtCode, payerDocument, status);
        } else if (debtCode != null && payerDocument != null) {
            return paymentRepository.findByDebtCodeAndPayerDocument(debtCode, payerDocument);
        } else if (debtCode != null && status != null) {
            return paymentRepository.findByDebtCodeAndStatus(debtCode, status);
        } else if (payerDocument != null && status != null) {
            return paymentRepository.findByPayerDocumentAndStatus(payerDocument, status);
        } else if (debtCode != null) {
            return paymentRepository.findByDebtCode(debtCode);
        } else if (payerDocument != null) {
            return paymentRepository.findByPayerDocument(payerDocument);
        } else if (status != null) {
            return paymentRepository.findByStatus(status);
        }

        // Fallback to all active payments.
        return paymentRepository.findAllActive();
    }
}