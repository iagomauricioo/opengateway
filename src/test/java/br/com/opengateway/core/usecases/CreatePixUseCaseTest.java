package br.com.opengateway.core.usecases;

import br.com.opengateway.core.domain.Payment;
import br.com.opengateway.core.domain.PaymentStatus;
import br.com.opengateway.core.domain.PixRequest;
import br.com.opengateway.core.ports.PaymentProvider;
import br.com.opengateway.core.ports.PaymentRepository;
import br.com.opengateway.core.ports.QrCodeGenerator;
import jakarta.enterprise.inject.Instance;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import br.com.opengateway.core.domain.vo.ClientName;
import br.com.opengateway.core.domain.vo.CpfCnpj;
import br.com.opengateway.core.domain.vo.PaymentAmount;
import br.com.opengateway.core.domain.vo.ClientEmail;
import br.com.opengateway.core.domain.vo.PixPayload;
import java.math.BigDecimal;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CreatePixUseCaseTest {

    private PaymentRepository repository;
    private PaymentProvider provider;
    private Instance<PaymentProvider> providers;
    private QrCodeGenerator qrCodeGenerator;
    private CreatePixUseCase useCase;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        repository = mock(PaymentRepository.class);
        provider = mock(PaymentProvider.class);
        providers = mock(Instance.class);
        qrCodeGenerator = mock(QrCodeGenerator.class);

        when(provider.getProviderName()).thenReturn("asaas");
        when(providers.stream()).thenReturn(Stream.of(provider));
        when(qrCodeGenerator.generateBase64(any())).thenReturn("generated_base64_image");

        useCase = new CreatePixUseCase(repository, providers, qrCodeGenerator);
    }

    @Test
    void shouldCreatePixSuccessfully() {
        PixRequest request = new PixRequest(
            new PaymentAmount(BigDecimal.valueOf(100.00)),
            "Test Pix",
            new ClientName("Client Name"),
            new CpfCnpj("12345678909"),
            new ClientEmail(null)
        );

        Payment mockPayment = new Payment();
        mockPayment.setProvider("asaas");
        mockPayment.setAmount(BigDecimal.valueOf(100.00));
        mockPayment.setStatus(PaymentStatus.PENDING);
        mockPayment.setDescription("Test Pix");
        mockPayment.setExternalId("pay_123");
        mockPayment.setPixPayload(new PixPayload("00020126360014BR.GOV.BCB.PIX"));

        when(provider.createPix(request)).thenReturn(mockPayment);
        when(repository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Payment result = useCase.execute("asaas", request);

        assertNotNull(result);
        assertEquals("asaas", result.getProvider());
        assertEquals(BigDecimal.valueOf(100.00), result.getAmount());
        assertEquals(PaymentStatus.PENDING, result.getStatus());
        assertNotNull(result.getId()); // Use case must populate UUID ID
        assertEquals("00020126360014BR.GOV.BCB.PIX", result.getPixPayload().getValue());
        assertEquals("generated_base64_image", result.getPixImageBase64());

        verify(provider).createPix(request);
        verify(qrCodeGenerator).generateBase64("00020126360014BR.GOV.BCB.PIX");
        verify(repository).save(result);
    }

    @Test
    void shouldThrowExceptionWhenProviderNotSupported() {
        PixRequest request = new PixRequest(
            new PaymentAmount(BigDecimal.valueOf(100.00)),
            "Test Pix",
            new ClientName("Client Name"),
            new CpfCnpj("12345678909"),
            new ClientEmail(null)
        );

        assertThrows(IllegalArgumentException.class, () -> {
            useCase.execute("invalid_provider", request);
        });

        verifyNoInteractions(repository);
    }
}
