package br.com.opengateway.adapters.providers.abacatepay;

import br.com.opengateway.adapters.providers.abacatepay.dto.*;
import br.com.opengateway.core.domain.Payment;
import br.com.opengateway.core.domain.PixRequest;
import br.com.opengateway.core.domain.vo.PixPayload;
import br.com.opengateway.core.ports.PaymentProvider;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@ApplicationScoped
public class AbacatePayPaymentProvider implements PaymentProvider {

    private final AbacatePayClient client;
    private final String apiToken;
    private final String providerName = "abacatepay";

    public AbacatePayPaymentProvider(
        @RestClient AbacatePayClient client,
        @ConfigProperty(name = "providers.abacatepay.token") String apiToken
    ) {
        this.client = client;
        this.apiToken = apiToken;
    }

    @Override
    public String getProviderName() {
        return providerName;
    }

    @Override
    public Payment createPix(PixRequest request) {
        // Convert BigDecimal to cents (long)
        long amountInCents = request.amount().getValue()
                .multiply(BigDecimal.valueOf(100))
                .longValue();

        AbacatePayPixRequest apiRequest = AbacatePayPixRequest.builder()
                .amount(amountInCents)
                .expiresIn(3600) // Default 1 hour
                .description(request.description())
                .metadata(Map.of("clientName", request.clientName().getValue(),
                                 "clientCpfCnpj", request.clientCpfCnpj().getValue()))
                .build();

        AbacatePayPixResponse apiResponse = client.createPix("Bearer " + apiToken, apiRequest);

        if (apiResponse.error() != null) {
            throw new RuntimeException("Error creating payment on Abacate Pay: " + apiResponse.error());
        }

        AbacatePayPixData data = apiResponse.data();

        return Payment.builder()
                .provider(providerName)
                .status(data.status().toCanonical())
                .amount(data.getAmountAsDecimal())
                .description(request.description())
                .externalId(data.id())
                .pixPayload(new PixPayload(data.brCode()))
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Override
    public Payment getPayment(String externalId) {
        throw new UnsupportedOperationException("Abacate Pay does not support direct query by external ID for pixQrCode.");
    }
}
