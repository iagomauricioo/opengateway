package br.com.opengateway.adapters.providers.pagbank.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PagBankQrCodeRequest(
    PagBankAmount amount,
    @JsonProperty("expiration_date") String expirationDate
) {}
