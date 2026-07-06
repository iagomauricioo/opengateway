package br.com.opengateway.adapters.providers.asaas;

import br.com.opengateway.adapters.providers.asaas.dto.*;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(configKey = "asaas-api")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface AsaasClient {

    @GET
    @Path("/v3/customers")
    AsaasCustomerListResponse getCustomers(
        @HeaderParam("access_token") String token,
        @QueryParam("cpfCnpj") String cpfCnpj
    );

    @POST
    @Path("/v3/customers")
    AsaasCustomerResponse createCustomer(
        @HeaderParam("access_token") String token,
        AsaasCustomerRequest request
    );

    @POST
    @Path("/v3/payments")
    AsaasPaymentResponse createPayment(
        @HeaderParam("access_token") String token,
        AsaasPaymentRequest request
    );

    @GET
    @Path("/v3/payments/{id}")
    AsaasPaymentResponse getPayment(
        @HeaderParam("access_token") String token,
        @PathParam("id") String paymentId
    );

    @GET
    @Path("/v3/payments/{id}/pixQrCode")
    AsaasPixQrCodeResponse getPixQrCode(
        @HeaderParam("access_token") String token,
        @PathParam("id") String paymentId
    );
}
