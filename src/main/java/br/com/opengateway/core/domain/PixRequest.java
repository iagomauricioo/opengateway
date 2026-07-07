package br.com.opengateway.core.domain;

import br.com.opengateway.core.domain.vo.ClientName;
import br.com.opengateway.core.domain.vo.CpfCnpj;
import br.com.opengateway.core.domain.vo.PaymentAmount;
import br.com.opengateway.core.domain.vo.ClientEmail;

public record PixRequest(
    PaymentAmount amount,
    String description,
    ClientName clientName,
    CpfCnpj clientCpfCnpj,
    ClientEmail clientEmail
) {}
