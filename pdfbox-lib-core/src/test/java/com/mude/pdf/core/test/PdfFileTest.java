package com.mude.pdf.core.test;

import com.mude.pdf.core.base.Rectangle;
import com.mude.pdf.core.test.base.TestHelper;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Date;

public class PdfFileTest {

    private final TestHelper testHelper = new TestHelper();

    @Test
    public void createSimplePdfFileTest() throws IOException {
        PDDocument document = new PDDocument();
        PDPage page = new PDPage(PDRectangle.A4);
        document.addPage(page);
        PDPageContentStream stream = new PDPageContentStream(document, page);
        stream.beginText();
        stream.newLineAtOffset(Rectangle.getPointsFromMm(10), Rectangle.getPointsFromMm(297-5-14));
        stream.setFont(new PDType1Font(Standard14Fonts.FontName.TIMES_ROMAN), 12.0f);
        stream.showText("Hello pdfbox. created at: " + new Date());
        stream.endText();
        stream.close();
        document.save(testHelper.generateFileName("target/simple_pdf", "pdf"));
        document.close();
    }
}
