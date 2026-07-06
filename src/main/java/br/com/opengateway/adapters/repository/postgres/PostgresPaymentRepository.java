package br.com.opengateway.adapters.repository.postgres;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.UUID;

@ApplicationScoped
public class PostgresPaymentRepository implements PanacheRepositoryBase<PaymentEntity, UUID> {
}
