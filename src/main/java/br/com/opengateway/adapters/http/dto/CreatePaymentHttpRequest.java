package br.com.opengateway.adapters.http.dto;

import br.com.opengateway.core.domain.PixRequest;
import br.com.opengateway.core.domain.vo.ClientName;
import br.com.opengateway.core.domain.vo.CpfCnpj;
import br.com.opengateway.core.domain.vo.PaymentAmount;
import br.com.opengateway.core.domain.vo.ClientEmail;
import java.math.BigDecimal;

public record CreatePaymentHttpRequest(
    String provider,
    BigDecimal amount,
    String description,
    String clientName,
    String clientCpfCnpj,
    String clientEmail
) {
    public PixRequest toPixRequest() {
        return new PixRequest(
            new PaymentAmount(amount),
            description,
            new ClientName(clientName),
            new CpfCnpj(clientCpfCnpj),
            new ClientEmail(clientEmail)
        );
    }
}
