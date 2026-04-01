package com.mude.pdf.core.test;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.oned.Code128Writer;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.mude.pdf.core.base.Rectangle;
import com.mude.pdf.core.test.base.TestHelper;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class ZxingTest {

    private final TestHelper testHelper = new TestHelper();

    @Test
    public void qrCodeToImageFileTest() throws WriterException, IOException {
        BitMatrix qrCodeMatrix = createQrCodeMatrix("Test QR Code.", 300, 300);
        MatrixToImageWriter.writeToPath(qrCodeMatrix, "jpg", Path.of(testHelper.generateFileName("target/qr_img", "jpg")));
    }

    @Test
    public void qrCodeToPdfTest() throws WriterException, IOException {
        BitMatrix qrCodeMatrix = createQrCodeMatrix("Test QR Code.", 300, 300);
        writeToPdf(qrCodeMatrix, "target/qr_pdf_1");

        qrCodeMatrix = createQrCodeMatrix("Test QR Code.", 100, 100);
        writeToPdf(qrCodeMatrix, "target/qr_pdf_2");
    }

    @Test
    public void barCodeToImageTest() throws WriterException, IOException {
        BitMatrix qrCodeMatrix = createBarCodeMatrix("ABC123456789", 200, 100);
        MatrixToImageWriter.writeToPath(qrCodeMatrix, "jpg", Path.of(testHelper.generateFileName("target/bar_img", "jpg")));
    }

    @Test
    public void barCodeToPdfTest() throws WriterException, IOException {
        BitMatrix qrCodeMatrix = createBarCodeMatrix("ABC123456789", 200, 50);
        writeToPdf(qrCodeMatrix, "target/bar_pdf");
    }




    public void writeToPdf(BitMatrix bitMatrix, String target)  throws WriterException, IOException {
        PDDocument document = new PDDocument();
        PDPage page = new PDPage(PDRectangle.A4);
        document.addPage(page);
        PDPageContentStream stream = new PDPageContentStream(document, page);
        BufferedImage bufferedImage = MatrixToImageWriter.toBufferedImage(bitMatrix);
        PDImageXObject imageXObject = LosslessFactory.createFromImage(document, bufferedImage);
        stream.drawImage(imageXObject, Rectangle.getPointsFromMm(10), Rectangle.getPointsFromMm(297-5)-bitMatrix.getHeight(), bitMatrix.getWidth(), bitMatrix.getHeight());
        stream.close();
        document.save(testHelper.generateFileName(target, "pdf"));
        document.close();
    }

    public BitMatrix createQrCodeMatrix(String content, int width, int height) throws WriterException {
        String contents = content + " Created at: " + new Date();
        final Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
        hints.put(EncodeHintType.CHARACTER_SET, "utf-8");
        return new QRCodeWriter().encode(contents, BarcodeFormat.QR_CODE, width, height, hints);
    }

    public BitMatrix createBarCodeMatrix(String content, int width, int height) throws WriterException {
        return new Code128Writer().encode(content, BarcodeFormat.CODE_128, width, height);
    }
}
