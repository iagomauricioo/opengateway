package br.com.opengateway.adapters.providers.asaas.dto;

public record AsaasPixQrCodeResponse(
    String encodedImage,
    String payload,
    String expirationDate
) {}
