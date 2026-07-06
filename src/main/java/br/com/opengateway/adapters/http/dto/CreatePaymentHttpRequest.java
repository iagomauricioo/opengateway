package br.com.opengateway.adapters.http.dto;

import java.math.BigDecimal;

public record CreatePaymentHttpRequest(
    String provider,
    BigDecimal amount,
    String description,
    String clientName,
    String clientCpfCnpj
) {}
