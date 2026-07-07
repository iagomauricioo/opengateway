package br.com.opengateway.adapters.providers.pagbank;

import br.com.opengateway.adapters.providers.pagbank.dto.PagBankOrderRequest;
import br.com.opengateway.adapters.providers.pagbank.dto.PagBankOrderResponse;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(configKey = "pagbank-api")
@Path("")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface PagBankClient {

    @POST
    @Path("/orders")
    PagBankOrderResponse createOrder(
        @HeaderParam("Authorization") String authorization,
        PagBankOrderRequest request
    );
}
