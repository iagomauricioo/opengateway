package br.com.opengateway.core.usecases;

import br.com.opengateway.core.domain.Payment;
import br.com.opengateway.core.domain.PixRequest;
import br.com.opengateway.core.ports.PaymentProvider;
import br.com.opengateway.core.ports.PaymentRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import java.util.UUID;

@ApplicationScoped
public class CreatePixUseCase {

    private final PaymentRepository repository;
    private final Instance<PaymentProvider> providers;

    public CreatePixUseCase(PaymentRepository repository, Instance<PaymentProvider> providers) {
        this.repository = repository;
        this.providers = providers;
    }

    public Payment execute(String providerName, PixRequest request) {
        PaymentProvider provider = providers.stream()
                .filter(p -> p.getProviderName().equalsIgnoreCase(providerName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Provider nao suportado: " + providerName));

        Payment payment = provider.createPix(request);
        payment.setId(UUID.randomUUID());
        
        return repository.save(payment);
    }
}
