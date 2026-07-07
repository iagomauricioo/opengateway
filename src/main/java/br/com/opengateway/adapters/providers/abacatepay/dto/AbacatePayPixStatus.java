package br.com.opengateway.adapters.providers.abacatepay.dto;

import br.com.opengateway.core.domain.PaymentStatus;
import com.fasterxml.jackson.annotation.JsonCreator;

public enum AbacatePayPixStatus {
    PENDING,
    PAID,
    EXPIRED,
    REFUNDED,
    UNKNOWN;

    @JsonCreator
    public static AbacatePayPixStatus fromString(String value) {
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
            case PAID -> PaymentStatus.PAID;
            case EXPIRED -> PaymentStatus.CANCELLED;
            case REFUNDED -> PaymentStatus.REFUNDED;
            default -> PaymentStatus.PENDING;
        };
    }
}
