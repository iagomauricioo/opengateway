package br.com.opengateway.core.domain.vo;

import br.com.opengateway.core.exceptions.DomainValidationException;
import java.math.BigDecimal;

public class PaymentAmount {
    private final BigDecimal value;

    public PaymentAmount(BigDecimal value) {
        if (!validate(value)) {
            throw new DomainValidationException("Invalid payment amount");
        }
        this.value = value;
    }

    private boolean validate(BigDecimal amount) {
        return amount != null && amount.compareTo(BigDecimal.ZERO) > 0;
    }

    public BigDecimal getValue() {
        return value;
    }
}
