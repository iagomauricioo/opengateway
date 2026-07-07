package br.com.opengateway.adapters.providers.abacatepay.dto;

import java.util.Map;

public record AbacatePayPixRequestData(
    long amount,
    long expiresIn,
    String description,
    Map<String, String> metadata
) {}
