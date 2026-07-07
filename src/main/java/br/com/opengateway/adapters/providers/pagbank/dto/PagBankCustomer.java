package br.com.opengateway.adapters.providers.pagbank.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PagBankCustomer(
    String name,
    String email,
    @JsonProperty("tax_id") String taxId
) {}
