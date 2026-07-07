package br.com.opengateway.core.ports;

/**
 * Port responsible for generating QR Code images from PIX payloads (EMV "copia e cola").
 * The implementation lives in the adapters layer and must not leak into provider adapters.
 */
public interface QrCodeGenerator {

    /**
     * Generates a base64-encoded PNG image of the QR Code for the given PIX payload.
     *
     * @param payload the EMV payload string ("copia e cola")
     * @return base64-encoded PNG image (without data URI prefix)
     */
    String generateBase64(String payload);
}
