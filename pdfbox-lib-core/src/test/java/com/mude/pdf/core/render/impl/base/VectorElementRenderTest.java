package com.mude.pdf.core.render.impl.base;

import com.alibaba.fastjson2.JSONObject;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.mude.pdf.core.base.Type;
import com.mude.pdf.core.meta.Element;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class VectorElementRenderTest {

    private final TestVectorElementRender render = new TestVectorElementRender();

    @Test
    void rendersConfiguredQrCodeBackgroundBeforeModules() {
        Element element = qrCodeElement();
        element.setColor("#112233");
        element.setBackgroundColor("#F4E8C1");

        String svg = render.toSvg(matrix(), element);

        assertTrue(svg.contains("<rect width=\"100%\" height=\"100%\" fill=\"#F4E8C1\"/>"));
        assertTrue(svg.indexOf("<rect") < svg.indexOf("<path"));
        assertTrue(svg.contains("fill=\"#112233\""));
    }

    @Test
    void defaultsLegacyQrCodeBackgroundToWhite() {
        String svg = render.toSvg(matrix(), qrCodeElement());

        assertTrue(svg.contains("<rect width=\"100%\" height=\"100%\" fill=\"#FFFFFF\"/>"));
        assertTrue(svg.contains("fill=\"#000000\""));
    }

    @Test
    void rejectsInvalidQrCodeColors() {
        Element element = qrCodeElement();
        element.setColor("not-a-color");
        element.setBackgroundColor("\"/><script>");

        String svg = render.toSvg(matrix(), element);

        assertTrue(svg.contains("fill=\"#FFFFFF\""));
        assertTrue(svg.contains("fill=\"#000000\""));
    }

    private Element qrCodeElement() {
        Element element = new Element();
        element.setType(Type.Element.QR_Code);
        return element;
    }

    private BitMatrix matrix() {
        BitMatrix matrix = new BitMatrix(3, 3);
        matrix.set(1, 1);
        return matrix;
    }

    private static class TestVectorElementRender extends VectorElementRender {
        String toSvg(BitMatrix matrix, Element element) {
            return convertToSvg(matrix, element);
        }

        @Override
        protected BitMatrix rend(float widthInPoints, float heightInPoints, Element element, JSONObject data)
                throws WriterException {
            return null;
        }
    }
}
