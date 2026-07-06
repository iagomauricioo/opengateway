package br.com.opengateway.adapters.http.handlers;

import br.com.opengateway.adapters.http.dto.ErrorResponse;
import br.com.opengateway.core.exceptions.DomainValidationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class DomainValidationExceptionMapper implements ExceptionMapper<DomainValidationException> {

    @Override
    public Response toResponse(DomainValidationException exception) {
        return Response.status(Response.Status.BAD_REQUEST)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorResponse(exception.getMessage()))
                .build();
    }
}
