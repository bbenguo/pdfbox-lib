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

    public static final float DEFAULT_LINE_SPACING = 1.5f;
    public static final float DEFAULT_LETTER_SPACING = 0.0f;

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
        float renderRatio = pageRenderHandler.getFileRenderHandler().getRatio();
        TextResult textResult = getTextResult(element, content, font, constrain.getW(), fontSize, constrain.getH(), renderRatio);
        float lineHeight = getTextLineHeight(element, textResult.getFontSize());
        float totalHeight = lineHeight * textResult.getTexts().size();
        float ascent = font.getFontDescriptor().getAscent() / 1000.0f * textResult.getFontSize();
        float descent = font.getFontDescriptor().getDescent() / 1000.0f * textResult.getFontSize();
        float glyphHeight = ascent - descent;
        float firstLineTop = constrain.getOffsetY() - (constrain.getH() - totalHeight) / 2.0f;
        float startY = firstLineTop - (lineHeight - glyphHeight) / 2.0f - ascent;
        contentStream.setFont(font, textResult.getFontSize());
        contentStream.setCharacterSpacing(getLetterSpacing(element, renderRatio));
        float[] color = ColorUtil.getRgbColorInFloat(element.getColor());
        contentStream.setNonStrokingColor(color[0], color[1], color[2]);

        int index = 0;
        float xLeading = 0.0f;
        for (String text : textResult.getTexts()) {
            if (index == 0) {
                xLeading = getStartX(element, font, textResult.getFontSize(), text, element.getAlignment(), constrain.getW(), renderRatio);
                float startX = constrain.getOffsetX() + xLeading;
                contentStream.newLineAtOffset(startX, startY);
            }
            else {
                float tmpXLeading = getStartX(element, font, textResult.getFontSize(), text, element.getAlignment(), constrain.getW(), renderRatio);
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

    private float getStartX(Element element, PDFont font, float fontSize, String text, Type.Align align, float width, float renderRatio) throws IOException {
        float textWidth = getTextLineWidth(element, font, fontSize, text, renderRatio);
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

    protected float getTextLineHeight(Element element, float fontSize) {
        return fontSize * getLineSpacing(element);
    }

    protected float getTextLineWidth(Element element, PDFont font, float fontSize, String text, float renderRatio) throws IOException {
        float glyphWidth = fontSize * font.getStringWidth(text) / 1000.0f;
        return glyphWidth + Math.max(0, text.codePointCount(0, text.length()) - 1) * getLetterSpacing(element, renderRatio);
    }

    protected float getLineSpacing(Element element) {
        Float value = element.getLineSpacing();
        return value == null || !Float.isFinite(value) || value <= 0 ? DEFAULT_LINE_SPACING : value;
    }

    protected float getLetterSpacing(Element element, float renderRatio) {
        Float value = element.getLetterSpacing();
        float spacing = value == null || !Float.isFinite(value) ? DEFAULT_LETTER_SPACING : value;
        return spacing * renderRatio;
    }

    protected abstract TextResult getTextResult(Element element, String content, PDFont font, float lineWidth,
                                                float fontSize, float maxHeight, float renderRatio) throws IOException;


    @Setter
    @Getter
    public static class TextResult {
        List<String> texts;
        float fontSize;
    }

}
