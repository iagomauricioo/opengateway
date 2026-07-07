package br.com.opengateway.core.domain.vo;

import br.com.opengateway.core.exceptions.DomainValidationException;

public class PixPayload {
    private final String value;

    public PixPayload(String value) {
        if (value == null || value.isBlank()) {
            throw new DomainValidationException("PIX payload (copia e cola) must not be null or blank");
        }
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
