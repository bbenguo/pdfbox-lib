package com.mude.pdf.core.render.impl;

import com.mude.pdf.core.base.Type;
import com.mude.pdf.core.meta.Element;
import com.mude.pdf.core.meta.FontResizeSetting;
import com.mude.pdf.core.render.impl.base.TextElementRender;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.apache.pdfbox.pdmodel.font.PDFont;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

public class TextElementRenderImpl extends TextElementRender {


    @Override
    protected TextElementRender.TextResult getTextResult(Element element, String content, PDFont font, float lineWidth, float fontSize, float maxHeight) throws IOException {
        if (StringUtils.isBlank(content)) {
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
            String[] strings = content.split("\n");
            lines = Arrays.stream(strings).map(str -> {
                LineResult lineResult = new LineResult(fontSize);
                lineResult.append(str);
                return lineResult;
            }).collect(Collectors.toList());
        }
        else {
            float minFontSize = dynamicFontSize.getMin();
            Type.FitPriority fitPriority = dynamicFontSize.getFit();
            currentFontSize = dynamicFontSize.getMax(); // 字号修改为动态调整最大值，从最大值刚开始处理
            if (currentFontSize < minFontSize) {
                currentFontSize = fontSize;
            }
            lines = resizeAndSplitText(content, font, currentFontSize, minFontSize, fitPriority, lineWidth, maxHeight);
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
                    lines = resizeAndSplitText(content, font, fontSize, minFontSize, Type.FitPriority.Newline, lineWidth, maxHeight);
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

    private List<LineResult> resizeAndSplitText(String text, PDFont font, float fontSize, float minFontSize, Type.FitPriority fitPriority, float maxWidth, float maxHeight) throws IOException {
        List<LineResult> lines;
        float totalHeight;
        float maxLineWidth;

        do {
            lines = splitText(text, font, fontSize, maxWidth, fitPriority);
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

    private List<LineResult> splitText(String text, PDFont font, float fontSize, float width, Type.FitPriority fitPriority) throws IOException {
        List<LineResult> result = new ArrayList<>();
        String[] strings = text.split("\n");
        for (String str : strings) {
            if (isResizable(fitPriority)) {
                LineResult lineResult = new LineResult(fontSize);
                lineResult.append(str);
                lineResult.setLineWidth(getTextLineWidth(font, fontSize, str));
                lineResult.setLineHeight(getTextLineHeight(font, fontSize));
                result.add(lineResult);
            }
            else {
                result.addAll(applySplit(str, font, fontSize, width));
            }
        }
        return result;
    }

    private List<LineResult> applySplit(String text, PDFont font, float fontSize, float width) throws IOException {
        int index = 0;
        int step = 1;
        float lineWidth = 0.0f;
        List<LineResult> result = new ArrayList<>();
        LineResult lineResult = new LineResult(fontSize);
        result.add(lineResult);
        while (index < text.length()) {
            String subStr = text.substring(index, index + step);
            float subStrWidth = getTextLineWidth(font, fontSize, subStr);
            if (subStrWidth + lineWidth > width) {
                lineResult = new LineResult(fontSize);
                result.add(lineResult);
                lineWidth = 0.0f;
            }
            lineResult.append(subStr);
            lineWidth += subStrWidth;
            lineResult.setLineWidth(lineWidth);
            lineResult.setLineHeight(getTextLineHeight(font, fontSize));
            index += step;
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
