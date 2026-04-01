package com.mude.pdf.core.render.impl.base;

import com.alibaba.fastjson2.JSONObject;
import com.mude.pdf.core.base.Type;
import com.mude.pdf.core.font.FontUtil;
import com.mude.pdf.core.meta.Element;
import com.mude.pdf.core.render.Constrain;
import com.mude.pdf.core.render.ElementRender;
import com.mude.pdf.core.render.PageRender;
import com.mude.pdf.core.util.ColorUtil;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.xmlgraphics.util.io.ASCII85Constants;

import java.io.IOException;
import java.util.List;

public abstract class TextElementRender extends ElementRender {

    // 1.5倍行距
    private static final float LINE_HEIGHT_RATIO = 1.5f;

    @Override
    protected void applyRend(PageRender.PageRenderHandler pageRenderHandler, Constrain constrain, Element element, JSONObject data, Result defaultResult) throws IOException {
        PDPageContentStream contentStream = pageRenderHandler.getPageStream();
        contentStream.beginText();
        String fontKey = FontUtil.makeFontKey(element.getFontName(), element.getFontStyle());
        PDFont font = pageRenderHandler.getFileRenderHandler().getFontManager().getFont(fontKey);
        String content = getContent(pageRenderHandler, element, data);
        StringBuilder stringBuilder = new StringBuilder(content);
        for (int index = 0, size = stringBuilder.length(); index < size; index++) {
            char charValue = stringBuilder.charAt(index);
            if (!isValidString(String.valueOf(charValue), font)) {
                stringBuilder.setCharAt(index, ' ');
            }
        }
        content = stringBuilder.toString();

        float fontSize = element.getFontSize() * pageRenderHandler.getFileRenderHandler().getRatio();
        TextResult textResult = getTextResult(element, content, font, constrain.getW(), fontSize, constrain.getH());
        float lineHeight = getTextLineHeight(font, textResult.getFontSize());
        float startY = constrain.getOffsetY() - constrain.getH() / 2.0f + lineHeight * textResult.getTexts().size() / 2.0f - lineHeight * LINE_HEIGHT_RATIO / 2.0f;
        contentStream.setFont(font, textResult.getFontSize());
        float[] color = ColorUtil.getRgbColorInFloat(element.getColor());
        contentStream.setNonStrokingColor(color[0], color[1], color[2]);

        int index = 0;
        float xLeading = 0.0f;
        for (String text : textResult.getTexts()) {
            if (index == 0) {
                xLeading =  getStartX(font, textResult.getFontSize(), text, element.getAlignment(), constrain.getW());
                float startX = constrain.getOffsetX() + xLeading;
                contentStream.newLineAtOffset(startX, startY);
            }
            else {
                float tmpXLeading = getStartX(font, textResult.getFontSize(), text, element.getAlignment(), constrain.getW());
                float diff =  tmpXLeading - xLeading;
                xLeading = tmpXLeading;
                contentStream.newLineAtOffset(diff, -lineHeight);
            }
            contentStream.showText(text);
            index += 1;
        }
        contentStream.endText();
    }

    protected String getContent(PageRender.PageRenderHandler pageRenderHandler, Element element, JSONObject data) {
        String key = element.getKey();
        String value = data.getString(key);
        if (StringUtils.isNotBlank(value)) {
            return value;
        }
        String content = null;
        if (pageRenderHandler.getFileRenderHandler().getAdvice().useDefaultValue(element)) {
            content = element.getContent();
        }

        if (StringUtils.isBlank(content)) {
            content = "";
        }
        return content;
    }

    private boolean isValidString(String value, PDFont font) {
        if ("\n".equals(value)) {
            return true;
        }
        try {
            font.encode(value);
            return true;
        } catch (Throwable e) {
            return false;
        }
    }

    private float getStartX(PDFont font, float fontSize, String text, Type.Align align, float width) throws IOException {
        float textWidth = fontSize * font.getStringWidth(text) / 1000.0f;
        float diff = width - textWidth;
        if (align == Type.Align.Right) {
            return diff;
        }
        else if (align == Type.Align.Center) {
            return diff / 2.0f;
        }
        //  Type.Align.Left
        return 0.0f;
    }

    protected float getTextLineHeight(PDFont font, float fontSize) {
        return fontSize * font.getFontDescriptor().getCapHeight() / 1000.0f * LINE_HEIGHT_RATIO;
    }
    protected float getTextLineWidth(PDFont font, float fontSize, String text) throws IOException {
        return fontSize * font.getStringWidth(text) / 1000.0f;
    }

    protected abstract TextResult getTextResult(Element element, String content, PDFont font, float lineWidth, float fontSize, float maxHeight) throws IOException;


    @Setter
    @Getter
    public static class TextResult {
        List<String> texts;
        float fontSize;
    }

}
