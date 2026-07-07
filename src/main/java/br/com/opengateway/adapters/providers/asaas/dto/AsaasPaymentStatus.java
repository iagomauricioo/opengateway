package br.com.opengateway.adapters.providers.asaas.dto;

import br.com.opengateway.core.domain.PaymentStatus;
import com.fasterxml.jackson.annotation.JsonCreator;

public enum AsaasPaymentStatus {
    PENDING,
    RECEIVED,
    CONFIRMED,
    OVERDUE,
    REFUNDED,
    PARTIALLY_REFUNDED,
    DELETED,
    UNKNOWN;

    @JsonCreator
    public static AsaasPaymentStatus fromString(String value) {
        if (value == null) {
            return UNKNOWN;
        }
        try {
            return valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            return UNKNOWN;
        }
    }

    public PaymentStatus toCanonical() {
        return switch (this) {
            case RECEIVED, CONFIRMED -> PaymentStatus.PAID;
            case REFUNDED, PARTIALLY_REFUNDED -> PaymentStatus.REFUNDED;
            case OVERDUE, DELETED -> PaymentStatus.CANCELLED;
            default -> PaymentStatus.PENDING;
        };
    }
}
