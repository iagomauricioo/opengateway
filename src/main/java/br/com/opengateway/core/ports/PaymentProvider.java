package br.com.opengateway.core.ports;

import br.com.opengateway.core.domain.Payment;
import br.com.opengateway.core.domain.PixRequest;

public interface PaymentProvider {
    Payment createPix(PixRequest request);
    Payment getPayment(String externalId);
    String getProviderName();
}
