package br.com.opengateway.core.ports;

import br.com.opengateway.core.domain.Payment;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository {
    Payment save(Payment payment);
    Optional<Payment> findById(UUID id);
    Optional<Payment> findByExternalId(String externalId);
}
