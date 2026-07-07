package br.com.opengateway.adapters.providers.abacatepay;

import br.com.opengateway.adapters.providers.abacatepay.dto.AbacatePayPixRequest;
import br.com.opengateway.adapters.providers.abacatepay.dto.AbacatePayPixResponse;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(configKey = "abacatepay-api")
@Path("/v2")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface AbacatePayClient {

    @POST
    @Path("/transparents/create")
    AbacatePayPixResponse createPix(
        @HeaderParam("Authorization") String authorization,
        AbacatePayPixRequest request
    );
}
