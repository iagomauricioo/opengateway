package br.com.opengateway.adapters.providers.pagbank.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record PagBankOrderResponse(
    String id,
    @JsonProperty("reference_id") String referenceId,
    @JsonProperty("qr_codes") List<PagBankQrCodeResponse> qrCodes
) {}
