package br.com.opengateway.adapters.providers.abacatepay.dto;

import java.math.BigDecimal;

public record AbacatePayPixData(
    String id,
    long amount,
    AbacatePayPixStatus status,
    String brCode,
    String brCodeBase64
) {
    public BigDecimal getAmountAsDecimal() {
        return BigDecimal.valueOf(amount).divide(BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP);
    }
}
