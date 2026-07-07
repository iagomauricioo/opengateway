package br.com.opengateway.core.usecases;

import br.com.opengateway.core.domain.Payment;
import br.com.opengateway.core.domain.PixRequest;
import br.com.opengateway.core.ports.PaymentProvider;
import br.com.opengateway.core.ports.PaymentRepository;
import br.com.opengateway.core.ports.QrCodeGenerator;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;

import java.util.UUID;

@ApplicationScoped
public class CreatePixUseCase {

    private final PaymentRepository repository;
    private final Instance<PaymentProvider> providers;
    private final QrCodeGenerator qrCodeGenerator;

    public CreatePixUseCase(PaymentRepository repository, Instance<PaymentProvider> providers, QrCodeGenerator qrCodeGenerator) {
        this.repository = repository;
        this.providers = providers;
        this.qrCodeGenerator = qrCodeGenerator;
    }

    public Payment execute(String providerName, PixRequest request) {
        PaymentProvider provider = providers.stream()
                .filter(p -> p.getProviderName().equalsIgnoreCase(providerName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported provider: " + providerName));

        Payment payment = provider.createPix(request);
        payment.setId(UUID.randomUUID());

        String imageBase64 = qrCodeGenerator.generateBase64(payment.getPixPayload().getValue());
        payment.setPixImageBase64(imageBase64);

        return repository.save(payment);
    }
}
