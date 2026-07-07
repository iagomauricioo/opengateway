package br.com.opengateway.adapters.http;

import br.com.opengateway.adapters.http.dto.*;
import br.com.opengateway.core.domain.Payment;
import br.com.opengateway.core.domain.PixRequest;
import br.com.opengateway.core.domain.vo.ClientName;
import br.com.opengateway.core.domain.vo.CpfCnpj;
import br.com.opengateway.core.domain.vo.PaymentAmount;
import br.com.opengateway.core.usecases.CreatePixUseCase;
import br.com.opengateway.core.usecases.GetPaymentUseCase;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.UUID;

@Path("/v1/payments")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PaymentResource {

    private final CreatePixUseCase createPixUseCase;
    private final GetPaymentUseCase getPaymentUseCase;

    public PaymentResource(CreatePixUseCase createPixUseCase, GetPaymentUseCase getPaymentUseCase) {
        this.createPixUseCase = createPixUseCase;
        this.getPaymentUseCase = getPaymentUseCase;
    }

    @POST
    @Path("/pix")
    public Response createPix(CreatePaymentHttpRequest request) {
        // Value Objects perform self-validation. If any fails, DomainValidationException
        // or IllegalArgumentException is caught globally by GlobalExceptionHandler.
        PixRequest domainRequest = new PixRequest(
            new PaymentAmount(request.amount()),
            request.description(),
            new ClientName(request.clientName()),
            new CpfCnpj(request.clientCpfCnpj())
        );

        Payment payment = createPixUseCase.execute(request.provider(), domainRequest);
        return Response.status(Response.Status.CREATED)
                .entity(PaymentResponse.fromDomain(payment))
                .build();
    }

    @GET
    @Path("/{id}")
    public Response getPayment(@PathParam("id") UUID id) {
        return getPaymentUseCase.execute(id)
                .map(payment -> Response.ok(PaymentResponse.fromDomain(payment)).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND)
                        .entity(new ErrorResponse("Pagamento nao encontrado com o ID fornecido."))
                        .build());
    }
}
