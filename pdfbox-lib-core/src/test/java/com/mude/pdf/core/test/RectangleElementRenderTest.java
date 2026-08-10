package com.mude.pdf.core.test;

import com.alibaba.fastjson2.JSONObject;
import com.mude.pdf.core.base.Direction;
import com.mude.pdf.core.base.Type;
import com.mude.pdf.core.base.ViewMode;
import com.mude.pdf.core.meta.Element;
import com.mude.pdf.core.meta.Page;
import com.mude.pdf.core.meta.Position;
import com.mude.pdf.core.meta.Template;
import com.mude.pdf.core.render.PdfFileRender;
import com.mude.pdf.core.render.PdfToImageConvertor;
import com.mude.pdf.core.test.base.TestRenderAdvice;
import org.apache.pdfbox.io.RandomAccessReadBuffer;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class RectangleElementRenderTest {

    @Test
    void fillsTheExactElementBounds() throws Exception {
        float pageWidth = 30F;
        float pageHeight = 20F;
        Element rectangle = new Element();
        rectangle.setType(Type.Element.Rectangle);
        rectangle.setName("rectangle");
        rectangle.setPosition(position(5F, 4F));
        rectangle.setWidth(12F);
        rectangle.setHeight(8F);
        rectangle.setColor("#FF0000");
        rectangle.setPrintable(true);

        Page page = new Page();
        page.setName("page");
        page.setDirection(Direction.H);
        page.setWidth(pageWidth);
        page.setHeight(pageHeight);
        page.setPrintable(true);
        page.setElementList(List.of(rectangle));

        Template template = new Template();
        template.setName("rectangle-test");
        template.setCode("rectangle-test");
        template.setPageList(List.of(page));

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PdfFileRender.getInstance().rend(
                template,
                new JSONObject(),
                output,
                new TestRenderAdvice(ViewMode.Print)
        );
        BufferedImage image = new PdfToImageConvertor().convert(
                new RandomAccessReadBuffer(new ByteArrayInputStream(output.toByteArray()))
        ).get(0);

        assertRed(image, pageWidth, pageHeight, 6F, 5F);
        assertRed(image, pageWidth, pageHeight, 16F, 11F);
        assertWhite(image, pageWidth, pageHeight, 4F, 5F);
        assertWhite(image, pageWidth, pageHeight, 18F, 5F);
        assertWhite(image, pageWidth, pageHeight, 6F, 13F);
    }

    private Position position(float x, float y) {
        Position position = new Position();
        position.setX(x);
        position.setY(y);
        return position;
    }

    private void assertRed(BufferedImage image, float pageWidth, float pageHeight, float x, float y) {
        Color color = colorAt(image, pageWidth, pageHeight, x, y);
        assertTrue(color.getRed() > 200 && color.getGreen() < 60 && color.getBlue() < 60);
    }

    private void assertWhite(BufferedImage image, float pageWidth, float pageHeight, float x, float y) {
        Color color = colorAt(image, pageWidth, pageHeight, x, y);
        assertTrue(color.getRed() > 230 && color.getGreen() > 230 && color.getBlue() > 230);
    }

    private Color colorAt(BufferedImage image, float pageWidth, float pageHeight, float x, float y) {
        int pixelX = Math.round(x / pageWidth * image.getWidth());
        int pixelY = Math.round(y / pageHeight * image.getHeight());
        return new Color(image.getRGB(pixelX, pixelY));
    }
}
