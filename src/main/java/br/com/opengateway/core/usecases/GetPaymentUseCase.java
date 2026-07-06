package br.com.opengateway.core.usecases;

import br.com.opengateway.core.domain.Payment;
import br.com.opengateway.core.ports.PaymentRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class GetPaymentUseCase {

    private final PaymentRepository repository;

    public GetPaymentUseCase(PaymentRepository repository) {
        this.repository = repository;
    }

    public Optional<Payment> execute(UUID id) {
        return repository.findById(id);
    }
}
