package br.com.opengateway.adapters.http.handlers;

import br.com.opengateway.adapters.http.dto.ApiResponse;
import br.com.opengateway.core.exceptions.DomainValidationException;
import br.com.opengateway.core.exceptions.PaymentNotFoundException;
import br.com.opengateway.core.exceptions.ProviderIntegrationException;
import org.jboss.resteasy.reactive.ClientWebApplicationException;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;
import jakarta.ws.rs.core.Response;

public class GlobalExceptionHandler {

    @ServerExceptionMapper
    public Response handleDomainValidationException(DomainValidationException ex) {
        return Response.status(Response.Status.BAD_REQUEST)
                .entity(ApiResponse.failure(ex.getMessage()))
                .build();
    }

    @ServerExceptionMapper
    public Response handleIllegalArgumentException(IllegalArgumentException ex) {
        return Response.status(Response.Status.BAD_REQUEST)
                .entity(ApiResponse.failure(ex.getMessage()))
                .build();
    }

    @ServerExceptionMapper
    public Response handlePaymentNotFoundException(PaymentNotFoundException ex) {
        return Response.status(Response.Status.NOT_FOUND)
                .entity(ApiResponse.failure(ex.getMessage()))
                .build();
    }

    @ServerExceptionMapper
    public Response handleProviderIntegrationException(ProviderIntegrationException ex) {
        return Response.status(Response.Status.BAD_GATEWAY)
                .entity(ApiResponse.failure(ex.getMessage()))
                .build();
    }

    @ServerExceptionMapper
    public Response handleClientWebApplicationException(ClientWebApplicationException ex) {
        try {
            String errorResponse = ex.getResponse().readEntity(String.class);
            return Response.status(ex.getResponse().getStatus())
                    .entity(ApiResponse.failure("Erro da API do Provedor: " + errorResponse))
                    .build();
        } catch (Exception e) {
            return Response.status(ex.getResponse().getStatus())
                    .entity(ApiResponse.failure("Erro na comunicacao com o provedor: " + ex.getMessage()))
                    .build();
        }
    }
}
