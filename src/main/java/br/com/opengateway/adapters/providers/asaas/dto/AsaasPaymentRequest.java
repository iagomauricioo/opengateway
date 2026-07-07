package br.com.opengateway.adapters.providers.asaas.dto;

import java.math.BigDecimal;

public record AsaasPaymentRequest(
    String customer,
    String billingType,
    BigDecimal value,
    String dueDate,
    String description
) {
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String customer;
        private String billingType = "PIX";
        private BigDecimal value;
        private String dueDate;
        private String description;

        public Builder customer(String customer) {
            this.customer = customer;
            return this;
        }

        public Builder billingType(String billingType) {
            this.billingType = billingType;
            return this;
        }

        public Builder value(BigDecimal value) {
            this.value = value;
            return this;
        }

        public Builder dueDate(String dueDate) {
            this.dueDate = dueDate;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public AsaasPaymentRequest build() {
            return new AsaasPaymentRequest(customer, billingType, value, dueDate, description);
        }
    }
}
