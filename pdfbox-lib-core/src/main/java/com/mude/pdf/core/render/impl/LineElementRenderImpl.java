package com.mude.pdf.core.render.impl;

import com.alibaba.fastjson2.JSONObject;
import com.google.zxing.WriterException;
import com.mude.pdf.core.base.Direction;
import com.mude.pdf.core.base.Rectangle;
import com.mude.pdf.core.meta.Element;
import com.mude.pdf.core.render.Constrain;
import com.mude.pdf.core.render.ElementRender;
import com.mude.pdf.core.render.PageRender;
import com.mude.pdf.core.util.ColorUtil;
import org.apache.pdfbox.pdmodel.PDPageContentStream;

import java.io.IOException;

public class LineElementRenderImpl extends ElementRender {
    @Override
    protected void applyRend(PageRender.PageRenderHandler pageRenderHandler, Constrain constrain, Element element, JSONObject data, Result defaultResult) throws IOException, WriterException {
        PDPageContentStream contentStream = pageRenderHandler.getPageStream();
        float length = Rectangle.getPointsFromMm(element.getWidth()) * pageRenderHandler.getFileRenderHandler().getRatio();
        double rotate = element.getRotate() / 180.0f * Math.PI;

        contentStream.setLineWidth(Rectangle.getPointsFromMm(element.getHeight()));

        double startX = constrain.getOffsetX() + length / 2.0f * (1.0f - Math.cos(rotate));
        double startY = constrain.getOffsetY() + length / 2.0f * Math.sin(rotate); // PDF坐标原点在左下角，Y轴向上移动需要用加法
        contentStream.moveTo((float) startX, (float) startY);

        double endX = constrain.getOffsetX() + length / 2.0f * (1.0f + Math.cos(rotate));
        double endY = constrain.getOffsetY() - length / 2.0f * Math.sin(rotate); // PDF坐标原点在左下角，Y轴向上移动需要用减法
        contentStream.lineTo((float) endX, (float) endY);

        float[] color = ColorUtil.getRgbColorInFloat(element.getColor());
        contentStream.setStrokingColor(color[0], color[1], color[2]);
        contentStream.stroke();
    }
}
