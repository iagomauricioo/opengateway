package br.com.opengateway.adapters.qrcode;

import br.com.opengateway.core.ports.QrCodeGenerator;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import jakarta.enterprise.context.ApplicationScoped;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Map;

/**
 * ZXing-based implementation of {@link QrCodeGenerator}.
 * Generates a 300x300 PNG QR Code image encoded as base64.
 */
@ApplicationScoped
public class ZxingQrCodeGenerator implements QrCodeGenerator {

    private static final int WIDTH = 300;
    private static final int HEIGHT = 300;

    @Override
    public String generateBase64(String payload) {
        if (payload == null || payload.isBlank()) {
            throw new IllegalArgumentException("PIX payload must not be null or blank");
        }

        try {
            QRCodeWriter writer = new QRCodeWriter();
            Map<EncodeHintType, Object> hints = Map.of(
                EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M,
                EncodeHintType.MARGIN, 1
            );

            BitMatrix bitMatrix = writer.encode(payload, BarcodeFormat.QR_CODE, WIDTH, HEIGHT, hints);

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);

            return Base64.getEncoder().encodeToString(outputStream.toByteArray());
        } catch (WriterException | IOException e) {
            throw new RuntimeException("Failed to generate QR Code image from payload", e);
        }
    }
}
