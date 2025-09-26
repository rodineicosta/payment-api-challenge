package br.org.fadesp.paymentapi.repository;

import br.org.fadesp.paymentapi.model.entity.Payment;
import br.org.fadesp.paymentapi.model.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Payment entity.
 * Provides data access methods with custom queries for filtering payments.
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    /**
     * Finds all payments that are not logically deleted (not INACTIVE).
     *
     * @return List of active payments.
     */
    @Query("SELECT p FROM Payment p WHERE p.status != 'INACTIVE' ORDER BY p.createdAt DESC")
    List<Payment> findAllActive();

    /**
     * Finds a payment by ID that is not logically deleted (not INACTIVE).
     *
     * @param id Payment ID.
     * @return Optional Payment if found and active.
     */
    @Query("SELECT p FROM Payment p WHERE p.id = :id AND p.status != 'INACTIVE'")
    Optional<Payment> findByIdAndActive(@Param("id") Long id);

    /**
     * Finds payments filtered by debt code.
     *
     * @param debtCode The debt code to filter by.
     * @return List of payments matching the debt code.
     */
    @Query("SELECT p FROM Payment p WHERE p.debtCode = :debtCode AND p.status != 'INACTIVE' ORDER BY p.createdAt DESC")
    List<Payment> findByDebtCode(@Param("debtCode") Integer debtCode);

    /**
     * Finds payments filtered by payer document.
     *
     * @param payerDocument The payer document (CPF/CNPJ) to filter by.
     * @return List of payments matching the payer document.
     */
    @Query("SELECT p FROM Payment p WHERE p.payerDocument = :payerDocument AND p.status != 'INACTIVE' ORDER BY p.createdAt DESC")
    List<Payment> findByPayerDocument(@Param("payerDocument") String payerDocument);

    /**
     * Finds payments filtered by status.
     *
     * @param status The payment status to filter by.
     * @return List of payments matching the status.
     */
    @Query("SELECT p FROM Payment p WHERE p.status = :status ORDER BY p.createdAt DESC")
    List<Payment> findByStatus(@Param("status") PaymentStatus status);

    /**
     * Finds payments filtered by debt code and payer document.
     *
     * @param debtCode      The debt code to filter by.
     * @param payerDocument The payer document to filter by.
     * @return List of payments matching both filters.
     */
    @Query("SELECT p FROM Payment p WHERE p.debtCode = :debtCode AND p.payerDocument = :payerDocument " +
           "AND p.status != 'INACTIVE' ORDER BY p.createdAt DESC")
    List<Payment> findByDebtCodeAndPayerDocument(@Param("debtCode") Integer debtCode,
                                                 @Param("payerDocument") String payerDocument);

    /**
     * Finds payments filtered by debt code and status.
     *
     * @param debtCode The debt code to filter by.
     * @param status   The payment status to filter by.
     * @return List of payments matching both filters.
     */
    @Query("SELECT p FROM Payment p WHERE p.debtCode = :debtCode AND p.status = :status ORDER BY p.createdAt DESC")
    List<Payment> findByDebtCodeAndStatus(@Param("debtCode") Integer debtCode,
                                         @Param("status") PaymentStatus status);

    /**
     * Finds payments filtered by payer document and status.
     *
     * @param payerDocument The payer document to filter by.
     * @param status        The payment status to filter by.
     * @return List of payments matching both filters.
     */
    @Query("SELECT p FROM Payment p WHERE p.payerDocument = :payerDocument AND p.status = :status ORDER BY p.createdAt DESC")
    List<Payment> findByPayerDocumentAndStatus(@Param("payerDocument") String payerDocument,
                                              @Param("status") PaymentStatus status);

    /**
     * Finds payments filtered by all three parameters.
     *
     * @param debtCode      The debt code to filter by.
     * @param payerDocument The payer document to filter by.
     * @param status        The payment status to filter by.
     * @return List of payments matching all filters.
     */
    @Query("SELECT p FROM Payment p WHERE p.debtCode = :debtCode AND p.payerDocument = :payerDocument " +
           "AND p.status = :status ORDER BY p.createdAt DESC")
    List<Payment> findByDebtCodeAndPayerDocumentAndStatus(@Param("debtCode") Integer debtCode,
                                                         @Param("payerDocument") String payerDocument,
                                                         @Param("status") PaymentStatus status);
}