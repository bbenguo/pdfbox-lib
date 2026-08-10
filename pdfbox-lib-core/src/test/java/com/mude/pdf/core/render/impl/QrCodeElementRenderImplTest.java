package com.mude.pdf.core.render.impl;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import com.alibaba.fastjson2.JSONObject;
import com.mude.pdf.core.base.Type;
import com.mude.pdf.core.meta.Element;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    @Test
    void centersQrModulesInsideBackground() throws Exception {
        QrCodeElementRenderImpl.QrCodeWriterImpl writer = new QrCodeElementRenderImpl.QrCodeWriterImpl();

        BitMatrix matrix = writer.encode(
                "https://example.com/cards/202600000000000001",
                BarcodeFormat.QR_CODE,
                120,
                120,
                Map.of(EncodeHintType.MARGIN, 1)
        );
        int[] content = matrix.getEnclosingRectangle();
        int left = content[0];
        int top = content[1];
        int right = matrix.getWidth() - content[0] - content[2];
        int bottom = matrix.getHeight() - content[1] - content[3];

        assertTrue(left > 0);
        assertEquals(left, right);
        assertEquals(top, bottom);
    }

    @Test
    void usesQrSettingsFromTemplateElement() throws Exception {
        Element element = new Element();
        element.setKey("qrCode");
        element.setErrorCorrectionLevel(Type.ErrorCorrectionLevel.H);
        element.setMargin(4);
        JSONObject data = JSONObject.of("qrCode", "QR template settings");

        BitMatrix actual = new TestQrCodeElementRender().render(120, element, data);
        BitMatrix expected = new QrCodeElementRenderImpl.QrCodeWriterImpl().encode(
                "QR template settings",
                BarcodeFormat.QR_CODE,
                120,
                120,
                Map.of(
                        EncodeHintType.ERROR_CORRECTION, com.google.zxing.qrcode.decoder.ErrorCorrectionLevel.H,
                        EncodeHintType.CHARACTER_SET, "UTF-8",
                        EncodeHintType.MARGIN, 4
                )
        );

        assertEquals(expected.toString(), actual.toString());
    }

    @Test
    void keepsLegacyQrDefaults() throws Exception {
        Element element = new Element();
        element.setContent("legacy template");

        BitMatrix actual = new TestQrCodeElementRender().render(120, element, new JSONObject());
        BitMatrix expected = new QrCodeElementRenderImpl.QrCodeWriterImpl().encode(
                "legacy template",
                BarcodeFormat.QR_CODE,
                120,
                120,
                Map.of(
                        EncodeHintType.ERROR_CORRECTION, com.google.zxing.qrcode.decoder.ErrorCorrectionLevel.L,
                        EncodeHintType.CHARACTER_SET, "UTF-8",
                        EncodeHintType.MARGIN, 1
                )
        );

        assertEquals(expected.toString(), actual.toString());
    }

    private static class TestQrCodeElementRender extends QrCodeElementRenderImpl {
        BitMatrix render(float size, Element element, JSONObject data) throws Exception {
            return rend(size, size, element, data);
        }
    }
}
