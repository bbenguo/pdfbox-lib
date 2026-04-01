package com.mude.pdf.core.render.impl;

import com.alibaba.fastjson2.JSONObject;
import com.google.zxing.WriterException;
import com.mude.pdf.core.meta.Element;
import com.mude.pdf.core.render.Constrain;
import com.mude.pdf.core.render.ElementRender;
import com.mude.pdf.core.render.PageRender;
import com.mude.pdf.core.util.ColorUtil;
import org.apache.pdfbox.pdmodel.PDPageContentStream;

import java.io.IOException;

public class CheckboxElementRenderImpl extends ElementRender {

    private static final float BORDER_RATIO = 0.11f;

    @Override
    protected void applyRend(PageRender.PageRenderHandler pageRenderHandler, Constrain constrain, Element element, JSONObject data, Result defaultResult) throws IOException, WriterException {

        PDPageContentStream contentStream = pageRenderHandler.getPageStream();
        float[] colorItem = ColorUtil.getRgbColorInFloat(element.getColor());
        // 边框
        float boarderWidth = Math.min(constrain.getW(), constrain.getH()) * BORDER_RATIO * pageRenderHandler.getFileRenderHandler().getRatio();
        contentStream.setLineWidth(boarderWidth);
        contentStream.setStrokingColor(colorItem[0], colorItem[1], colorItem[2]);
        float x = constrain.getOffsetX() + boarderWidth / 2.0f;
        float y = constrain.getOffsetY() - boarderWidth / 2.0f;
        float borderWidth = constrain.getW() - boarderWidth;
        float borderHeight = constrain.getH() - boarderWidth;
        contentStream.addRect(x, y - borderHeight, borderWidth, borderHeight);
        contentStream.stroke();

        // 选中
        boolean selected = data.getBooleanValue(element.getKey(), false);
        if (selected) {
            float fillDiff = boarderWidth * 4;
            float w = borderWidth - fillDiff;
            float h = borderWidth - fillDiff;
            x = x + (borderWidth - w) / 2.0f;
            y = y - borderHeight + (borderHeight - h) / 2.0f;
            contentStream.addRect(x, y, w, h);
            contentStream.setNonStrokingColor(colorItem[0], colorItem[1], colorItem[2]);
            contentStream.fill();
        }
    }

}
