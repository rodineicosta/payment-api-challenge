package br.org.fadesp.paymentapi.controller;

import br.org.fadesp.paymentapi.model.dto.PaymentFilterRequest;
import br.org.fadesp.paymentapi.model.dto.PaymentRequest;
import br.org.fadesp.paymentapi.model.dto.PaymentResponse;
import br.org.fadesp.paymentapi.model.dto.PaymentStatusUpdateRequest;
import br.org.fadesp.paymentapi.model.enums.PaymentStatus;
import br.org.fadesp.paymentapi.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * REST controller for payment operations.
 * Provides endpoints for creating, updating, retrieving, and deleting payments.
 */
@RestController
@RequestMapping("/api/v1/payments")
@CrossOrigin(origins = "*")
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * Constructor with dependency injection.
     *
     * @param paymentService Payment service
     */
    @Autowired
    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /**
     * Creates a new payment.
     *
     * @param request Payment creation request.
     * @return Created payment response.
     */
    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(@Valid @RequestBody PaymentRequest request) {
        PaymentResponse response = paymentService.createPayment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Updates the status of an existing payment.
     *
     * @param paymentId ID of the payment to update.
     * @param request   Status update request.
     * @return Updated payment response.
     */
    @PutMapping("/{paymentId}/status")
    public ResponseEntity<PaymentResponse> updatePaymentStatus(
            @PathVariable Long paymentId,
            @Valid @RequestBody PaymentStatusUpdateRequest request) {

        PaymentResponse response = paymentService.updatePaymentStatus(paymentId, request.getStatus());
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves all payments with optional filtering.
     *
     * @param debtCode      Optional filter by debt code.
     * @param payerDocument Optional filter by payer document (CPF/CNPJ).
     * @param status        Optional filter by payment status.
     * @return List of payment responses.
     */
    @GetMapping
    public ResponseEntity<List<PaymentResponse>> getPayments(
            @RequestParam(required = false) Integer debtCode,
            @RequestParam(required = false) String payerDocument,
            @RequestParam(required = false) PaymentStatus status) {

        PaymentFilterRequest filter = new PaymentFilterRequest(debtCode, payerDocument, status);
        List<PaymentResponse> responses = paymentService.getPayments(filter);

        return ResponseEntity.ok(responses);
    }

    /**
     * Retrieves a specific payment by ID.
     *
     * @param paymentId Payment ID.
     * @return Payment response.
     */
    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentResponse> getPaymentById(@PathVariable Long paymentId) {
        PaymentResponse response = paymentService.getPaymentById(paymentId);
        return ResponseEntity.ok(response);
    }

    /**
     * Performs logical deletion of a payment.
     * Only payments with PENDING_PROCESSING status can be deleted.
     *
     * @param paymentId ID of the payment to delete.
     * @return No content response.
     */
    @DeleteMapping("/{paymentId}")
    public ResponseEntity<Void> deletePayment(@PathVariable Long paymentId) {
        paymentService.deletePayment(paymentId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Health check endpoint.
     *
     * @return Simple health status.
     */
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Payment API is running");
    }
}