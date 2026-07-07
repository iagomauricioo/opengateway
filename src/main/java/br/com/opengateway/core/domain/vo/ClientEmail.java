package br.com.opengateway.core.domain.vo;

import br.com.opengateway.core.exceptions.DomainValidationException;

public class ClientEmail {
    private final String value;

    public ClientEmail(String value) {
        if (value != null && !validate(value)) {
            throw new DomainValidationException("Invalid email");
        }
        this.value = value;
    }

    private boolean validate(String email) {
        if (email == null) return false;
        return email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }

    public String getValue() {
        return value;
    }
}
