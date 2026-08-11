package com.mude.pdf.core.render.impl;

import com.mude.pdf.core.base.Type;
import com.mude.pdf.core.meta.Element;
import com.mude.pdf.core.meta.FontResizeSetting;
import com.mude.pdf.core.render.impl.base.TextElementRender;
import lombok.Data;
import org.apache.pdfbox.pdmodel.font.PDFont;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

public class TextElementRenderImpl extends TextElementRender {


    @Override
    protected TextElementRender.TextResult getTextResult(Element element, String content, PDFont font, float lineWidth,
                                                         float fontSize, float maxHeight, float renderRatio) throws IOException {
        if (content == null || content.isEmpty()) {
            TextElementRender.TextResult result = new TextElementRender.TextResult();
            result.setTexts(Collections.emptyList());
            result.setFontSize(fontSize);
            return result;
        }

        List<LineResult> lines;
        float currentFontSize = fontSize;
        FontResizeSetting dynamicFontSize = element.getDynamicFontSize();
        if (dynamicFontSize == null) {
            // 没有设置缩放，按默认绘制
            String[] strings = content.split("\n", -1);
            lines = Arrays.stream(strings).map(str -> {
                LineResult lineResult = new LineResult(fontSize);
                lineResult.append(str);
                return lineResult;
            }).collect(Collectors.toList());
        }
        else {
            float minFontSize = dynamicFontSize.getMin() * renderRatio;
            Type.FitPriority fitPriority = dynamicFontSize.getFit();
            currentFontSize = dynamicFontSize.getMax() * renderRatio;
            if (currentFontSize < minFontSize) {
                currentFontSize = fontSize;
            }
            lines = resizeAndSplitText(element, content, font, currentFontSize, minFontSize, fitPriority, lineWidth, maxHeight, renderRatio);
            if (!lines.isEmpty()) {
                currentFontSize = lines.get(0).getFontSize();
            }

            if (currentFontSize <= minFontSize) {
                // 已达到最小字号
                LineResult maxWideLine = lines.stream().max(Comparator.comparingDouble(LineResult::getLineWidth)).orElse(null);
                if (maxWideLine == null) {
                    maxWideLine = new LineResult(fontSize);
                }
                float maxLineWidth = maxWideLine.getLineWidth();
                float totalHeight = (float) lines.stream().mapToDouble(LineResult::getLineHeight).sum();
                if (isResizable(fitPriority) && (maxLineWidth > lineWidth || totalHeight > maxHeight)) {
                    // 缩放优先下，在给定的空间内仍无法显示所有字符，强制切换为换行优先进行一次排版
                    lines = resizeAndSplitText(element, content, font,
                            dynamicFontSize.getMax() * renderRatio, minFontSize,
                            Type.FitPriority.Newline, lineWidth, maxHeight, renderRatio);
                    if (!lines.isEmpty()) {
                        currentFontSize = lines.get(0).getFontSize();
                    }
                }
            }
        }

        TextElementRender.TextResult result = new TextElementRender.TextResult();
        result.setTexts(lines.stream().map(item -> item.getTextBuilder().toString()).collect(Collectors.toList()));
        result.setFontSize(currentFontSize);
        return result;
    }

    private List<LineResult> resizeAndSplitText(Element element, String text, PDFont font, float fontSize, float minFontSize,
                                                Type.FitPriority fitPriority, float maxWidth, float maxHeight,
                                                float renderRatio) throws IOException {
        List<LineResult> lines;
        float totalHeight;
        float maxLineWidth;

        do {
            lines = splitText(element, text, font, fontSize, maxWidth, fitPriority, renderRatio);
            LineResult maxWideLine = lines.stream().max(Comparator.comparingDouble(LineResult::getLineWidth)).orElse(null);
            if (maxWideLine == null) {
                maxWideLine = new LineResult(fontSize);
            }
            maxLineWidth = maxWideLine.getLineWidth();
            totalHeight = (float) lines.stream().mapToDouble(LineResult::getLineHeight).sum();
            fontSize -= 0.5f;

        } while (fontSize >= minFontSize && (totalHeight > maxHeight || maxLineWidth > maxWidth));
        return lines;
    }

    private List<LineResult> splitText(Element element, String text, PDFont font, float fontSize, float width,
                                       Type.FitPriority fitPriority, float renderRatio) throws IOException {
        List<LineResult> result = new ArrayList<>();
        String[] strings = text.split("\n", -1);
        for (String str : strings) {
            if (isResizable(fitPriority)) {
                LineResult lineResult = new LineResult(fontSize);
                lineResult.append(str);
                lineResult.setLineWidth(getTextLineWidth(element, font, fontSize, str, renderRatio));
                lineResult.setLineHeight(getTextLineHeight(element, fontSize));
                result.add(lineResult);
            }
            else {
                result.addAll(applySplit(element, str, font, fontSize, width, renderRatio));
            }
        }
        return result;
    }

    private List<LineResult> applySplit(Element element, String text, PDFont font, float fontSize, float width,
                                        float renderRatio) throws IOException {
        int index = 0;
        float lineWidth = 0.0f;
        List<LineResult> result = new ArrayList<>();
        LineResult lineResult = new LineResult(fontSize);
        lineResult.setLineHeight(getTextLineHeight(element, fontSize));
        result.add(lineResult);
        while (index < text.length()) {
            int nextIndex = text.offsetByCodePoints(index, 1);
            String subStr = text.substring(index, nextIndex);
            float characterWidth = getTextLineWidth(element, font, fontSize, subStr, renderRatio);
            float spacing = lineResult.getTextBuilder().length() == 0 ? 0.0f : getLetterSpacing(element, renderRatio);
            if (characterWidth + spacing + lineWidth > width && lineResult.getTextBuilder().length() > 0) {
                lineResult = new LineResult(fontSize);
                result.add(lineResult);
                lineWidth = 0.0f;
                spacing = 0.0f;
            }
            lineResult.append(subStr);
            lineWidth += characterWidth + spacing;
            lineResult.setLineWidth(lineWidth);
            lineResult.setLineHeight(getTextLineHeight(element, fontSize));
            index = nextIndex;
        }

        return result;
    }

    private boolean isResizable(Type.FitPriority fitPriority) {
        return Type.FitPriority.Resize == fitPriority
                || Type.FitPriority.horizontal == fitPriority;
    }

    @Data
    private class LineResult {
        private LineResult(float fontSize) {
            this.fontSize = fontSize;
        }
        private StringBuilder textBuilder = new StringBuilder();
        private float lineWidth = 0.0f;
        private float lineHeight = 0.0f;
        private float fontSize;

        private void append(String text) {
            textBuilder.append(text);
        }
    }

}
