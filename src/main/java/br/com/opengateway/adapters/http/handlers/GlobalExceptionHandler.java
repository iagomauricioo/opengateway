package br.com.opengateway.adapters.http.handlers;

import br.com.opengateway.adapters.http.dto.ErrorResponse;
import br.com.opengateway.core.exceptions.DomainValidationException;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;
import jakarta.ws.rs.core.Response;

public class GlobalExceptionHandler {

    @ServerExceptionMapper
    public Response handleDomainValidationException(DomainValidationException ex) {
        return Response.status(Response.Status.BAD_REQUEST)
                .entity(new ErrorResponse(ex.getMessage()))
                .build();
    }

    @ServerExceptionMapper
    public Response handleIllegalArgumentException(IllegalArgumentException ex) {
        return Response.status(Response.Status.BAD_REQUEST)
                .entity(new ErrorResponse(ex.getMessage()))
                .build();
    }
}
