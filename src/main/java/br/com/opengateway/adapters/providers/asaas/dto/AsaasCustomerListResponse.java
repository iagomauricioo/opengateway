package br.com.opengateway.adapters.providers.asaas.dto;

import java.util.List;

public record AsaasCustomerListResponse(
    List<AsaasCustomerResponse> data
) {}
