package br.com.opengateway.core.domain;

import br.com.opengateway.core.domain.vo.PixPayload;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class Payment {
    private UUID id;
    private String provider;
    private PaymentStatus status;
    private BigDecimal amount;
    private String description;
    private String externalId;
    private PixPayload pixPayload;
    private String pixImageBase64;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Payment() {}

    public Payment(UUID id, String provider, PaymentStatus status, BigDecimal amount, String description,
                   String externalId, PixPayload pixPayload, String pixImageBase64, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.provider = provider;
        this.status = status;
        this.amount = amount;
        this.description = description;
        this.externalId = externalId;
        this.pixPayload = pixPayload;
        this.pixImageBase64 = pixImageBase64;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Builder builder() {
        return new Builder();
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getExternalId() {
        return externalId;
    }

    public void setExternalId(String externalId) {
        this.externalId = externalId;
    }

    public PixPayload getPixPayload() {
        return pixPayload;
    }

    public void setPixPayload(PixPayload pixPayload) {
        this.pixPayload = pixPayload;
    }

    public String getPixImageBase64() {
        return pixImageBase64;
    }

    public void setPixImageBase64(String pixImageBase64) {
        this.pixImageBase64 = pixImageBase64;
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

    public void pay() {
        this.status = PaymentStatus.PAID;
        this.updatedAt = LocalDateTime.now();
    }

    public void cancel() {
        this.status = PaymentStatus.CANCELLED;
        this.updatedAt = LocalDateTime.now();
    }

    public static class Builder {
        private UUID id;
        private String provider;
        private PaymentStatus status;
        private BigDecimal amount;
        private String description;
        private String externalId;
        private PixPayload pixPayload;
        private String pixImageBase64;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder provider(String provider) {
            this.provider = provider;
            return this;
        }

        public Builder status(PaymentStatus status) {
            this.status = status;
            return this;
        }

        public Builder amount(BigDecimal amount) {
            this.amount = amount;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder externalId(String externalId) {
            this.externalId = externalId;
            return this;
        }

        public Builder pixPayload(PixPayload pixPayload) {
            this.pixPayload = pixPayload;
            return this;
        }

        public Builder pixImageBase64(String pixImageBase64) {
            this.pixImageBase64 = pixImageBase64;
            return this;
        }

        public Builder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder updatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public Payment build() {
            return new Payment(id, provider, status, amount, description, externalId, pixPayload, pixImageBase64, createdAt, updatedAt);
        }
    }
}
