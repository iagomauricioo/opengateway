package br.com.opengateway.adapters.http;

import br.com.opengateway.core.domain.Payment;
import br.com.opengateway.core.domain.PixRequest;
import br.com.opengateway.core.usecases.CreatePixUseCase;
import br.com.opengateway.core.usecases.GetPaymentUseCase;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.math.BigDecimal;
import java.time.LocalDateTime;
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
        if (request.provider() == null || request.provider().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("O campo 'provider' e obrigatorio."))
                    .build();
        }
        if (request.amount() == null || request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("O campo 'amount' deve ser maior que zero."))
                    .build();
        }
        if (request.clientName() == null || request.clientName().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("O campo 'clientName' e obrigatorio."))
                    .build();
        }
        if (request.clientCpfCnpj() == null || request.clientCpfCnpj().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("O campo 'clientCpfCnpj' e obrigatorio."))
                    .build();
        }

        PixRequest domainRequest = new PixRequest(
            request.amount(),
            request.description(),
            request.clientName(),
            request.clientCpfCnpj()
        );

        try {
            Payment payment = createPixUseCase.execute(request.provider(), domainRequest);
            return Response.status(Response.Status.CREATED)
                    .entity(PaymentResponse.fromDomain(payment))
                    .build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse(e.getMessage()))
                    .build();
        }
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

    public record CreatePaymentHttpRequest(
        String provider,
        BigDecimal amount,
        String description,
        String clientName,
        String clientCpfCnpj
    ) {}

    public record PaymentResponse(
        UUID id,
        String provider,
        String status,
        BigDecimal amount,
        String description,
        String externalId,
        String qrCodeImage,
        String qrCodeText,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
    ) {
        public static PaymentResponse fromDomain(Payment payment) {
            return new PaymentResponse(
                payment.getId(),
                payment.getProvider(),
                payment.getStatus().name(),
                payment.getAmount(),
                payment.getDescription(),
                payment.getExternalId(),
                payment.getQrCodeImage(),
                payment.getQrCodeText(),
                payment.getCreatedAt(),
                payment.getUpdatedAt()
            );
        }
    }

    public record ErrorResponse(String message) {}
}
