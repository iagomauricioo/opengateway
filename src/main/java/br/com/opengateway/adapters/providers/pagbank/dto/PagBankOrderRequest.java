package br.com.opengateway.adapters.providers.pagbank.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record PagBankOrderRequest(
    @JsonProperty("reference_id") String referenceId,
    PagBankCustomer customer,
    @JsonProperty("qr_codes") List<PagBankQrCodeRequest> qrCodes
) {
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String referenceId;
        private PagBankCustomer customer;
        private List<PagBankQrCodeRequest> qrCodes;

        public Builder referenceId(String referenceId) {
            this.referenceId = referenceId;
            return this;
        }

        public Builder customer(PagBankCustomer customer) {
            this.customer = customer;
            return this;
        }

        public Builder qrCodes(List<PagBankQrCodeRequest> qrCodes) {
            this.qrCodes = qrCodes;
            return this;
        }

        public PagBankOrderRequest build() {
            return new PagBankOrderRequest(referenceId, customer, qrCodes);
        }
    }
}
