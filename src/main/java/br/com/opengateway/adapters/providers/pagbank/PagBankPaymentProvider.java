package br.com.opengateway.adapters.providers.pagbank;

import br.com.opengateway.adapters.providers.pagbank.dto.*;
import br.com.opengateway.core.domain.Payment;
import br.com.opengateway.core.domain.PaymentStatus;
import br.com.opengateway.core.domain.PixRequest;
import br.com.opengateway.core.ports.PaymentProvider;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class PagBankPaymentProvider implements PaymentProvider {

    private final PagBankClient client;
    private final String apiToken;
    private final String providerName = "pagbank";

    public PagBankPaymentProvider(
        @RestClient PagBankClient client,
        @ConfigProperty(name = "providers.pagbank.token") String apiToken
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
        long amountInCents = request.amount().getValue()
                .multiply(BigDecimal.valueOf(100))
                .longValue();

        String email = (request.clientEmail() != null && request.clientEmail().getValue() != null)
                ? request.clientEmail().getValue()
                : null;

        if (email == null) {
            String cleanName = request.clientName().getValue().toLowerCase().replaceAll("[^a-z0-9]", "");
            email = cleanName.isEmpty() ? "cliente@opengateway.com.br" : cleanName + "@opengateway.com.br";
        }

        PagBankCustomer customer = new PagBankCustomer(
                request.clientName().getValue(),
                email,
                request.clientCpfCnpj().getValue()
        );

        PagBankQrCodeRequest qrCodeRequest = new PagBankQrCodeRequest(
                new PagBankAmount(amountInCents),
                OffsetDateTime.now().plusDays(1).toString()
        );

        PagBankOrderRequest orderRequest = PagBankOrderRequest.builder()
                .referenceId(UUID.randomUUID().toString())
                .customer(customer)
                .qrCodes(List.of(qrCodeRequest))
                .build();

        PagBankOrderResponse orderResponse = client.createOrder("Bearer " + apiToken, orderRequest);

        if (orderResponse.qrCodes() == null || orderResponse.qrCodes().isEmpty()) {
            throw new RuntimeException("Erro ao criar pagamento no PagBank: lista de qr_codes vazia na resposta.");
        }

        PagBankQrCodeResponse qrCode = orderResponse.qrCodes().get(0);

        // Find the image URL (rel = PAY or rel = QRCODE.PNG and media = image/png)
        String qrCodeImageUrl = qrCode.links().stream()
                .filter(link -> "image/png".equalsIgnoreCase(link.media())
                             || "QRCODE.PNG".equalsIgnoreCase(link.rel())
                             || "PAY".equalsIgnoreCase(link.rel()))
                .map(PagBankLink::href)
                .findFirst()
                .orElse("");

        return Payment.builder()
                .provider(providerName)
                .status(PaymentStatus.PENDING)
                .amount(request.amount().getValue())
                .description(request.description())
                .externalId(orderResponse.id())
                .qrCodeImage(qrCodeImageUrl)
                .qrCodeText(qrCode.text())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Override
    public Payment getPayment(String externalId) {
        throw new UnsupportedOperationException("Consulta de pagamento por ID externo nao suportada ainda no provedor PagBank.");
    }
}
