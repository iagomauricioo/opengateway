package br.com.opengateway.adapters.repository.postgres;

import br.com.opengateway.core.domain.Payment;
import br.com.opengateway.core.domain.PaymentStatus;
import br.com.opengateway.core.domain.vo.PixPayload;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "payments")
public class PaymentEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String provider;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    private String description;

    @Column(name = "external_id", unique = true)
    private String externalId;

    @Column(name = "pix_payload")
    private String pixPayload;

    @Column(name = "pix_image_base64")
    private String pixImageBase64;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "provider_metadata")
    private Map<String, Object> providerMetadata;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public PaymentEntity() {}

    public static PaymentEntity fromDomain(Payment payment) {
        PaymentEntity entity = new PaymentEntity();
        entity.setId(payment.getId());
        entity.setProvider(payment.getProvider());
        entity.setStatus(payment.getStatus());
        entity.setAmount(payment.getAmount());
        entity.setDescription(payment.getDescription());
        entity.setExternalId(payment.getExternalId());
        entity.setPixPayload(payment.getPixPayload() != null ? payment.getPixPayload().getValue() : null);
        entity.setPixImageBase64(payment.getPixImageBase64());
        entity.setCreatedAt(payment.getCreatedAt() != null ? payment.getCreatedAt() : LocalDateTime.now());
        entity.setUpdatedAt(payment.getUpdatedAt() != null ? payment.getUpdatedAt() : LocalDateTime.now());
        return entity;
    }

    public Payment toDomain() {
        PixPayload payload = (this.pixPayload != null && !this.pixPayload.isBlank())
                ? new PixPayload(this.pixPayload)
                : null;

        return new Payment(
            this.id,
            this.provider,
            this.status,
            this.amount,
            this.description,
            this.externalId,
            payload,
            this.pixImageBase64,
            this.createdAt,
            this.updatedAt
        );
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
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

    public String getPixPayload() {
        return pixPayload;
    }

    public void setPixPayload(String pixPayload) {
        this.pixPayload = pixPayload;
    }

    public String getPixImageBase64() {
        return pixImageBase64;
    }

    public void setPixImageBase64(String pixImageBase64) {
        this.pixImageBase64 = pixImageBase64;
    }

    public Map<String, Object> getProviderMetadata() {
        return providerMetadata;
    }

    public void setProviderMetadata(Map<String, Object> providerMetadata) {
        this.providerMetadata = providerMetadata;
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
