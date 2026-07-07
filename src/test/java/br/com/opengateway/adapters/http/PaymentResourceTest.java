package br.com.opengateway.adapters.http;

import br.com.opengateway.adapters.providers.asaas.AsaasClient;
import br.com.opengateway.adapters.providers.asaas.dto.*;
import br.com.opengateway.adapters.providers.abacatepay.AbacatePayClient;
import br.com.opengateway.adapters.providers.abacatepay.dto.*;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.Collections;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@QuarkusTest
class PaymentResourceTest {

    @InjectMock
    @org.eclipse.microprofile.rest.client.inject.RestClient
    AsaasClient asaasClient;

    @InjectMock
    @org.eclipse.microprofile.rest.client.inject.RestClient
    AbacatePayClient abacatePayClient;

    @Test
    void shouldCreatePixSuccessfully() {
        // Mock Asaas Customer lookup (return empty list, then mock creation)
        when(asaasClient.getCustomers(any(), eq("12345678909")))
                .thenReturn(new AsaasCustomerListResponse(Collections.emptyList()));

        when(asaasClient.createCustomer(any(), any(AsaasCustomerRequest.class)))
                .thenReturn(new AsaasCustomerResponse("cus_123", "Client Name", "12345678909"));

        // Mock Asaas Payment Creation
        when(asaasClient.createPayment(any(), any(AsaasPaymentRequest.class)))
                .thenReturn(new AsaasPaymentResponse("pay_123", BigDecimal.valueOf(150.00), AsaasPaymentStatus.PENDING));

        // Mock Asaas QR Code retrieval
        when(asaasClient.getPixQrCode(any(), eq("pay_123")))
                .thenReturn(new AsaasPixQrCodeResponse("base64_image_data", "payload_copia_e_cola", "2026-12-31"));

        // Perform HTTP Request
        given()
            .contentType(ContentType.JSON)
            .body("""
                {
                  "provider": "asaas",
                  "amount": 150.00,
                  "description": "Pedido #123",
                  "clientName": "Client Name",
                  "clientCpfCnpj": "12345678909"
                }
                """)
        .when()
            .post("/v1/payments/pix")
        .then()
            .statusCode(201)
            .body("success", is(true))
            .body("error", nullValue())
            .body("data.id", notNullValue())
            .body("data.provider", is("asaas"))
            .body("data.status", is("PENDING"))
            .body("data.amount", is(150.0F))
            .body("data.description", is("Pedido #123"))
            .body("data.externalId", is("pay_123"))
            .body("data.qrCodeImage", is("base64_image_data"))
            .body("data.qrCodeText", is("payload_copia_e_cola"));
    }

    @Test
    void shouldReturnBadRequestWhenProviderIsInvalid() {
        given()
            .contentType(ContentType.JSON)
            .body("""
                {
                  "provider": "invalid",
                  "amount": 150.00,
                  "description": "Pedido #123",
                  "clientName": "Client Name",
                  "clientCpfCnpj": "12345678909"
                }
                """)
        .when()
            .post("/v1/payments/pix")
        .then()
            .statusCode(400)
            .body("success", is(false))
            .body("error", is("Provider nao suportado: invalid"))
            .body("data", nullValue());
    }

    @Test
    void shouldCreatePixSuccessfullyWithAbacatePay() {
        AbacatePayPixData data = new AbacatePayPixData(
            "bill_999",
            15000,
            AbacatePayPixStatus.PENDING,
            "payload_copia_e_cola_abacate",
            "base64_image_data_abacate"
        );
        AbacatePayPixResponse apiResponse = new AbacatePayPixResponse(data, true, null);
        when(abacatePayClient.createPix(any(), any())).thenReturn(apiResponse);

        given()
            .contentType(ContentType.JSON)
            .body("""
                {
                  "provider": "abacatepay",
                  "amount": 150.00,
                  "description": "Pedido #123",
                  "clientName": "Client Name",
                  "clientCpfCnpj": "12345678909"
                }
                """)
        .when()
            .post("/v1/payments/pix")
        .then()
            .statusCode(201)
            .body("success", is(true))
            .body("error", nullValue())
            .body("data.id", notNullValue())
            .body("data.provider", is("abacatepay"))
            .body("data.status", is("PENDING"))
            .body("data.amount", is(150))
            .body("data.description", is("Pedido #123"))
            .body("data.externalId", is("bill_999"))
            .body("data.qrCodeImage", is("base64_image_data_abacate"))
            .body("data.qrCodeText", is("payload_copia_e_cola_abacate"));
    }
}
