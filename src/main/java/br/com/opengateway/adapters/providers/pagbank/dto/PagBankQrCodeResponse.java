package br.com.opengateway.adapters.providers.pagbank.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record PagBankQrCodeResponse(
    String id,
    PagBankAmount amount,
    @JsonProperty("expiration_date") String expirationDate,
    String text,
    List<PagBankLink> links
) {}
