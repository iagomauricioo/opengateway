package br.com.opengateway.adapters.providers.asaas;

import br.com.opengateway.adapters.providers.asaas.dto.*;
import br.com.opengateway.core.domain.Payment;
import br.com.opengateway.core.domain.PixRequest;
import br.com.opengateway.core.ports.PaymentProvider;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import java.time.LocalDate;
import java.time.LocalDateTime;

@ApplicationScoped
public class AsaasPaymentProvider implements PaymentProvider {

    private final AsaasClient client;
    private final String apiToken;

    public AsaasPaymentProvider(
        @RestClient AsaasClient client,
        @ConfigProperty(name = "providers.asaas.token") String apiToken
    ) {
        this.client = client;
        this.apiToken = apiToken;
    }

    @Override
    public String getProviderName() {
        return "asaas";
    }

    @Override
    public Payment createPix(PixRequest request) {
        // 1. Get or create customer in Asaas
        String customerId = getOrCreateCustomer(request.clientName().getValue(), request.clientCpfCnpj().getValue());

        // 2. Create payment in Asaas
        AsaasPaymentRequest paymentRequest = AsaasPaymentRequest.builder()
            .customer(customerId)
            .value(request.amount().getValue())
            .dueDate(LocalDate.now().toString())
            .description(request.description())
            .build();
        AsaasPaymentResponse paymentResponse = client.createPayment(apiToken, paymentRequest);

        // 3. Retrieve PIX QR Code details
        AsaasPixQrCodeResponse qrCodeResponse = client.getPixQrCode(apiToken, paymentResponse.id());

        // 4. Map to canonical domain object
        Payment payment = Payment.builder()
            .provider("asaas")
            .status(paymentResponse.status().toCanonical())
            .amount(paymentResponse.value())
            .description(request.description())
            .externalId(paymentResponse.id())
            .qrCodeImage(qrCodeResponse.encodedImage())
            .qrCodeText(qrCodeResponse.payload())
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();

        return payment;
    }

    @Override
    public Payment getPayment(String externalId) {
        AsaasPaymentResponse response = client.getPayment(apiToken, externalId);
        
        Payment payment = Payment.builder()
            .provider("asaas")
            .externalId(response.id())
            .status(response.status().toCanonical())
            .amount(response.value())
            .updatedAt(LocalDateTime.now())
            .build();
        
        return payment;
    }

    private String getOrCreateCustomer(String name, String cpfCnpj) {
        // Look up by CPF/CNPJ
        AsaasCustomerListResponse list = client.getCustomers(apiToken, cpfCnpj);
        if (list.data() != null && !list.data().isEmpty()) {
            return list.data().get(0).id();
        }

        // If not found, create new customer
        AsaasCustomerRequest newCustomerRequest = new AsaasCustomerRequest(name, cpfCnpj);
        AsaasCustomerResponse response = client.createCustomer(apiToken, newCustomerRequest);
        return response.id();
    }
}
