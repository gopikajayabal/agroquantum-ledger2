package com.agroquantumledger.qr;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;

/**
 * Generates a scannable QR code for every product batch. The QR encodes a public
 * verification URL (e.g. /product/trace/{productCode}) so any customer's phone
 * camera can open the product's full journey and blockchain authenticity status.
 */
@Service
public class QrCodeService {

    private static final Logger log = LoggerFactory.getLogger(QrCodeService.class);

    @Value("${app.qr.output-dir}")
    private String outputDir;

    @Value("${app.base-url}")
    private String baseUrl;

    /**
     * Generates a QR code image for the given product code and returns the relative
     * file path where it was saved (under the app's upload directory).
     */
    public String generateProductQr(String productCode) {
        String verifyUrl = baseUrl + "/product/trace/" + productCode;
        String fileName = "qr_" + productCode + ".png";

        try {
            Path dir = Path.of(outputDir);
            Files.createDirectories(dir);
            Path filePath = dir.resolve(fileName);

            Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
            hints.put(EncodeHintType.MARGIN, 2);

            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(verifyUrl, BarcodeFormat.QR_CODE, 350, 350, hints);
            MatrixToImageWriter.writeToPath(matrix, "PNG", filePath);

            log.info("Generated QR code for product {} -> {}", productCode, filePath);
            return outputDir + fileName;
        } catch (WriterException | IOException e) {
            log.error("QR code generation failed for product {}", productCode, e);
            throw new IllegalStateException("Failed to generate QR code", e);
        }
    }
}
