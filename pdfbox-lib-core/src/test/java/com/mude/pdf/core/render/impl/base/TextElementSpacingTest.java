package com.mude.pdf.core.render.impl.base;

import com.mude.pdf.core.meta.Element;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TextElementSpacingTest {

    private final TestTextRender render = new TestTextRender();
    private final PDFont font = new PDType1Font(Standard14Fonts.FontName.HELVETICA);

    @Test
    void appliesConfiguredLineSpacingAndBackwardCompatibleDefault() {
        Element element = new Element();
        assertEquals(18.0f, render.lineHeight(element, 12.0f), 0.001f);

        element.setLineSpacing(2.0f);
        assertEquals(24.0f, render.lineHeight(element, 12.0f), 0.001f);
    }

    @Test
    void includesLetterSpacingInWidthAndRenderRatio() throws IOException {
        Element element = new Element();
        float plainWidth = render.lineWidth(element, font, 12.0f, "ABC", 1.0f);

        element.setLetterSpacing(2.0f);
        assertEquals(plainWidth + 4.0f, render.lineWidth(element, font, 12.0f, "ABC", 1.0f), 0.001f);
        assertEquals(plainWidth + 8.0f, render.lineWidth(element, font, 12.0f, "ABC", 2.0f), 0.001f);
    }

    private static class TestTextRender extends TextElementRender {
        float lineHeight(Element element, float fontSize) {
            return getTextLineHeight(element, fontSize);
        }

        float lineWidth(Element element, PDFont font, float fontSize, String text, float ratio) throws IOException {
            return getTextLineWidth(element, font, fontSize, text, ratio);
        }

        @Override
        protected TextResult getTextResult(Element element, String content, PDFont font, float lineWidth,
                                           float fontSize, float maxHeight, float renderRatio) {
            throw new UnsupportedOperationException();
        }
    }
}
