package com.mude.pdf.core.render.impl;

import com.mude.pdf.core.meta.Element;
import com.mude.pdf.core.render.impl.base.TextElementRender;
import org.apache.pdfbox.pdmodel.font.PDFont;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

public class LabelElementRenderImpl extends TextElementRender {

    @Override
    protected TextElementRender.TextResult getTextResult(Element element, String content, PDFont font, float lineWidth,
                                                         float fontSize, float maxHeight, float renderRatio) throws IOException {
        String[] strings = content.split("\n", -1);
        TextElementRender.TextResult result = new TextElementRender.TextResult();
        result.setTexts(List.of(strings));
        result.setFontSize(fontSize);
        return result;
    }
}
