package br.com.opengateway.adapters.providers.asaas.dto;

public record AsaasCustomerRequest(
    String name,
    String cpfCnpj
) {}
