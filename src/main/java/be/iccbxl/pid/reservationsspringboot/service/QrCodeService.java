package be.iccbxl.pid.reservationsspringboot.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import org.springframework.stereotype.Service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

@Service
public class QrCodeService {
    private static final int SIZE = 250;

    /** Transforme un texte (ici, une adresse) en image PNG */
    public byte[] generate(String text) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            BitMatrix matrix = new QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, SIZE, SIZE);
            MatrixToImageWriter.writeToStream(matrix, "PNG", out);

            return out.toByteArray();
        } catch (WriterException | IOException e) {
            throw new IllegalStateException("Génération du QR code impossible", e);
        }
    }
}