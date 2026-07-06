package br.com.opengateway.core.domain;

import java.math.BigDecimal;

public record PixRequest(
    BigDecimal amount,
    String description,
    String clientName,
    String clientCpfCnpj
) {}
