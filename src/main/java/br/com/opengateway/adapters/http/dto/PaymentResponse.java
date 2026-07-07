package br.com.opengateway.adapters.http.dto;

import br.com.opengateway.core.domain.Payment;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record PaymentResponse(
    UUID id,
    String provider,
    String status,
    BigDecimal amount,
    String description,
    String externalId,
    String pixPayload,
    String pixImageBase64,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static PaymentResponse fromDomain(Payment payment) {
        return new PaymentResponse(
            payment.getId(),
            payment.getProvider(),
            payment.getStatus().name(),
            payment.getAmount(),
            payment.getDescription(),
            payment.getExternalId(),
            payment.getPixPayload() != null ? payment.getPixPayload().getValue() : null,
            payment.getPixImageBase64(),
            payment.getCreatedAt(),
            payment.getUpdatedAt()
        );
    }
}
