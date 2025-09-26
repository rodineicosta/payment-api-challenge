package br.org.fadesp.paymentapi.model.enums;

/**
 * Enum representing the available payment methods.
 * Defines which payment methods are accepted by the system.
 */
public enum PaymentMethod {
    /**
     * Bank slip payment method.
     */
    BOLETO("boleto"),

    /**
     * PIX payment method.
     */
    PIX("pix"),

    /**
     * Credit card payment method.
     */
    CARTAO_CREDITO("cartao_credito"),

    /**
     * Debit card payment method.
     */
    CARTAO_DEBITO("cartao_debito");

    private final String value;

    PaymentMethod(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    /**
     * Checks if the payment method requires a card number.
     *
     * @return true if card number is required, false otherwise.
     */
    public boolean requiresCardNumber() {
        return this == CARTAO_CREDITO || this == CARTAO_DEBITO;
    }
}