package br.com.opengateway.adapters.providers.abacatepay.dto;

public record AbacatePayPixResponse(
    AbacatePayPixData data,
    Object success,
    String error
) {}
