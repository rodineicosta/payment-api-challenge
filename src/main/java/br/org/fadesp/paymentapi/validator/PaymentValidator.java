package br.org.fadesp.paymentapi.validator;

import br.org.fadesp.paymentapi.exception.BusinessException;
import br.org.fadesp.paymentapi.model.dto.PaymentRequest;
import br.org.fadesp.paymentapi.model.enums.PaymentMethod;
import org.springframework.stereotype.Component;

/**
 * Validator class for payment-related business rules.
 * Contains validation logic for payment requests and business constraints.
 */
@Component
public class PaymentValidator {

    /**
     * Validates a payment request according to business rules.
     *
     * @param request The payment request to validate.
     * @throws BusinessException if validation fails.
     */
    public void validatePaymentRequest(PaymentRequest request) {
        validateDocument(request.getPayerDocument());
        validateCardNumber(request.getPaymentMethod(), request.getCardNumber());
    }

    /**
     * Validates CPF or CNPJ format and check digit.
     *
     * @param document The document to validate.
     * @throws BusinessException if document is invalid.
     */
    private void validateDocument(String document) {
        if (document == null || document.trim().isEmpty()) {
            throw new BusinessException("Payer document (CPF/CNPJ) is required");
        }

        // Remove non-numeric characters.
        String cleanDocument = document.replaceAll("\\D", "");

        if (cleanDocument.length() == 11) {
            validateCPF(cleanDocument);
        } else if (cleanDocument.length() == 14) {
            validateCNPJ(cleanDocument);
        } else {
            throw new BusinessException("Invalid document format. Must be a valid CPF (11 digits) or CNPJ (14 digits)");
        }
    }

    /**
     * Validates CPF check digits.
     *
     * @param cpf The CPF to validate (numbers only).
     * @throws BusinessException if CPF is invalid.
     */
    private void validateCPF(String cpf) {
        // Check for known invalid CPFs (all same digits).
        if (cpf.matches("(\\d)\\1{10}")) {
            throw new BusinessException("Invalid CPF: cannot have all same digits");
        }

        try {
            // Calculate first check digit.
            int sum = 0;
            for (int i = 0; i < 9; i++) {
                sum += Character.getNumericValue(cpf.charAt(i)) * (10 - i);
            }
            int firstDigit = 11 - (sum % 11);
            if (firstDigit >= 10) firstDigit = 0;

            // Calculate second check digit.
            sum = 0;
            for (int i = 0; i < 10; i++) {
                sum += Character.getNumericValue(cpf.charAt(i)) * (11 - i);
            }
            int secondDigit = 11 - (sum % 11);
            if (secondDigit >= 10) secondDigit = 0;

            // Verify check digits.
            if (Character.getNumericValue(cpf.charAt(9)) != firstDigit ||
                Character.getNumericValue(cpf.charAt(10)) != secondDigit) {
                throw new BusinessException("Invalid CPF: check digits do not match");
            }
        } catch (Exception e) {
            throw new BusinessException("Invalid CPF format");
        }
    }

    /**
     * Validates CNPJ check digits.
     *
     * @param cnpj The CNPJ to validate (numbers only).
     * @throws BusinessException if CNPJ is invalid.
     */
    private void validateCNPJ(String cnpj) {
        // Check for known invalid CNPJs (all same digits).
        if (cnpj.matches("(\\d)\\1{13}")) {
            throw new BusinessException("Invalid CNPJ: cannot have all same digits");
        }

        try {
            // Calculate first check digit.
            int sum = 0;
            int[] weights1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
            for (int i = 0; i < 12; i++) {
                sum += Character.getNumericValue(cnpj.charAt(i)) * weights1[i];
            }
            int firstDigit = 11 - (sum % 11);
            if (firstDigit >= 10) firstDigit = 0;

            // Calculate second check digit.
            sum = 0;
            int[] weights2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
            for (int i = 0; i < 13; i++) {
                sum += Character.getNumericValue(cnpj.charAt(i)) * weights2[i];
            }
            int secondDigit = 11 - (sum % 11);
            if (secondDigit >= 10) secondDigit = 0;

            // Verify check digits.
            if (Character.getNumericValue(cnpj.charAt(12)) != firstDigit ||
                Character.getNumericValue(cnpj.charAt(13)) != secondDigit) {
                throw new BusinessException("Invalid CNPJ: check digits do not match");
            }
        } catch (Exception e) {
            throw new BusinessException("Invalid CNPJ format");
        }
    }

    /**
     * Validates card number requirement based on payment method.
     *
     * @param paymentMethod The payment method.
     * @param cardNumber    The card number.
     * @throws BusinessException if card number validation fails.
     */
    private void validateCardNumber(PaymentMethod paymentMethod, String cardNumber) {
        if (paymentMethod == null) {
            throw new BusinessException("Payment method is required");
        }

        if (paymentMethod.requiresCardNumber()) {
            if (cardNumber == null || cardNumber.trim().isEmpty()) {
                throw new BusinessException(
                    String.format("Card number is required for payment method: %s", paymentMethod.getValue())
                );
            }

            // Basic card number validation (remove spaces and check length).
            String cleanCardNumber = cardNumber.replaceAll("\\s", "");
            if (cleanCardNumber.length() < 13 || cleanCardNumber.length() > 19) {
                throw new BusinessException("Invalid card number: must be between 13 and 19 digits");
            }

            // Check if card number contains only digits.
            if (!cleanCardNumber.matches("\\d+")) {
                throw new BusinessException("Invalid card number: must contain only digits");
            }

            // Luhn algorithm validation.
            if (!isValidCardNumberLuhn(cleanCardNumber)) {
                throw new BusinessException("Invalid card number: check digit validation failed");
            }
        } else {
            // Card number should not be provided for non-card payment methods.
            if (cardNumber != null && !cardNumber.trim().isEmpty()) {
                throw new BusinessException(
                    String.format("Card number should not be provided for payment method: %s", paymentMethod.getValue())
                );
            }
        }
    }

    /**
     * Validates card number using Luhn algorithm.
     *
     * @param cardNumber The card number to validate (digits only).
     * @return true if valid according to Luhn algorithm.
     */
    private boolean isValidCardNumberLuhn(String cardNumber) {
        int sum = 0;
        boolean alternate = false;

        for (int i = cardNumber.length() - 1; i >= 0; i--) {
            int digit = Character.getNumericValue(cardNumber.charAt(i));

            if (alternate) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }

            sum += digit;
            alternate = !alternate;
        }

        return (sum % 10) == 0;
    }
}