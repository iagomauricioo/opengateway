package br.com.opengateway.core.domain.vo;

import br.com.opengateway.core.exceptions.DomainValidationException;

public class CpfCnpj {
    private final String value;

    public CpfCnpj(String value) {
        if (!validate(value)) {
            throw new DomainValidationException("Invalid CPF/CNPJ");
        }
        this.value = value;
    }

    private boolean validate(String val) {
        if (val == null) return false;
        String cleanVal = val.replaceAll("\\D", "");
        return cleanVal.length() == 11 || cleanVal.length() == 14;
    }

    public String getValue() {
        return value;
    }
}
