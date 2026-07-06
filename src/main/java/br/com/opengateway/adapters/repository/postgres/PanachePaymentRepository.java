package br.com.opengateway.adapters.repository.postgres;

import br.com.opengateway.core.domain.Payment;
import br.com.opengateway.core.ports.PaymentRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class PanachePaymentRepository implements PaymentRepository {

    private final PostgresPaymentRepository repository;

    public PanachePaymentRepository(PostgresPaymentRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public Payment save(Payment payment) {
        PaymentEntity entity = PaymentEntity.fromDomain(payment);
        if (repository.findByIdOptional(payment.getId()).isPresent()) {
            entity = repository.getEntityManager().merge(entity);
        } else {
            repository.persist(entity);
        }
        return entity.toDomain();
    }

    @Override
    public Optional<Payment> findById(UUID id) {
        return repository.findByIdOptional(id).map(PaymentEntity::toDomain);
    }

    @Override
    public Optional<Payment> findByExternalId(String externalId) {
        return repository.find("externalId", externalId).firstResultOptional().map(PaymentEntity::toDomain);
    }
}
