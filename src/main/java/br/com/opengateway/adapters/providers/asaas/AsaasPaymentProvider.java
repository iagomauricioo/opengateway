package br.com.opengateway.adapters.providers.asaas;

import br.com.opengateway.adapters.providers.asaas.dto.*;
import br.com.opengateway.core.domain.Payment;
import br.com.opengateway.core.domain.PaymentStatus;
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
        AsaasPaymentRequest paymentRequest = new AsaasPaymentRequest(
            customerId,
            "PIX",
            request.amount().getValue(),
            LocalDate.now().toString(), // PIX needs a due date, using today
            request.description()
        );
        AsaasPaymentResponse paymentResponse = client.createPayment(apiToken, paymentRequest);

        // 3. Retrieve PIX QR Code details
        AsaasPixQrCodeResponse qrCodeResponse = client.getPixQrCode(apiToken, paymentResponse.id());

        // 4. Map to canonical domain object
        Payment payment = new Payment();
        payment.setProvider("asaas");
        payment.setStatus(mapStatus(paymentResponse.status()));
        payment.setAmount(paymentResponse.value());
        payment.setDescription(request.description());
        payment.setExternalId(paymentResponse.id());
        payment.setQrCodeImage(qrCodeResponse.encodedImage());
        payment.setQrCodeText(qrCodeResponse.payload());
        payment.setCreatedAt(LocalDateTime.now());
        payment.setUpdatedAt(LocalDateTime.now());

        return payment;
    }

    @Override
    public Payment getPayment(String externalId) {
        AsaasPaymentResponse response = client.getPayment(apiToken, externalId);
        
        Payment payment = new Payment();
        payment.setProvider("asaas");
        payment.setExternalId(response.id());
        payment.setStatus(mapStatus(response.status()));
        payment.setAmount(response.value());
        payment.setUpdatedAt(LocalDateTime.now());
        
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

    private PaymentStatus mapStatus(String asaasStatus) {
        if (asaasStatus == null) {
            return PaymentStatus.PENDING;
        }
        return switch (asaasStatus.toUpperCase()) {
            case "RECEIVED", "CONFIRMED" -> PaymentStatus.PAID;
            case "REFUNDED", "PARTIALLY_REFUNDED" -> PaymentStatus.REFUNDED;
            case "OVERDUE", "DELETED" -> PaymentStatus.CANCELLED;
            default -> PaymentStatus.PENDING;
        };
    }
}
