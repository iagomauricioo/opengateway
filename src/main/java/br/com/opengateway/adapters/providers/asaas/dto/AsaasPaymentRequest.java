package br.com.opengateway.adapters.providers.asaas.dto;

import java.math.BigDecimal;

public record AsaasPaymentRequest(
    String customer,
    String billingType,
    BigDecimal value,
    String dueDate,
    String description
) {}
