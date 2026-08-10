package com.mude.pdf.core.render.impl;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class QrCodeElementRenderImplTest {

    @Test
    void defaultsMarginToOne() throws Exception {
        QrCodeElementRenderImpl.QrCodeWriterImpl writer = new QrCodeElementRenderImpl.QrCodeWriterImpl();

        BitMatrix defaultMatrix = writer.encode("QR margin test", BarcodeFormat.QR_CODE, 120, 120);
        BitMatrix marginOneMatrix = writer.encode(
                "QR margin test",
                BarcodeFormat.QR_CODE,
                120,
                120,
                Map.of(EncodeHintType.MARGIN, 1)
        );

        assertEquals(marginOneMatrix.toString(), defaultMatrix.toString());
    }
}
