package br.com.opengateway.adapters.providers.abacatepay.dto;

import java.util.Map;

public record AbacatePayPixRequest(
    String method,
    AbacatePayPixRequestData data
) {
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String method = "PIX";
        private long amount;
        private long expiresIn = 3600;
        private String description;
        private Map<String, String> metadata;

        public Builder method(String method) {
            this.method = method;
            return this;
        }

        public Builder amount(long amount) {
            this.amount = amount;
            return this;
        }

        public Builder expiresIn(long expiresIn) {
            this.expiresIn = expiresIn;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder metadata(Map<String, String> metadata) {
            this.metadata = metadata;
            return this;
        }

        public AbacatePayPixRequest build() {
            return new AbacatePayPixRequest(
                method,
                new AbacatePayPixRequestData(amount, expiresIn, description, metadata)
            );
        }
    }
}
