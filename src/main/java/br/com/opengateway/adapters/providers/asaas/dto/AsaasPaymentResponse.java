package br.com.opengateway.adapters.providers.asaas.dto;

import java.math.BigDecimal;

public record AsaasPaymentResponse(
    String id,
    BigDecimal value,
    AsaasPaymentStatus status
) {}
