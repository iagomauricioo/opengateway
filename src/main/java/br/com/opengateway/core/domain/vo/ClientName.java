package br.com.opengateway.core.domain.vo;

public class ClientName {
    private final String value;

    public ClientName(String value) {
        if (!validate(value)) {
            throw new IllegalArgumentException("Invalid name");
        }
        this.value = value;
    }

    private boolean validate(String name) {
        if (name == null) return false;
        return name.matches("[a-zA-ZÀ-ÿ]+( [a-zA-ZÀ-ÿ]+)*");
    }

    public String getValue() {
        return value;
    }
}
