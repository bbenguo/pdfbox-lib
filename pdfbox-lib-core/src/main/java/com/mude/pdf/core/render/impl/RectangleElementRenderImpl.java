package com.mude.pdf.core.render.impl;

import com.alibaba.fastjson2.JSONObject;
import com.mude.pdf.core.meta.Element;
import com.mude.pdf.core.render.Constrain;
import com.mude.pdf.core.render.ElementRender;
import com.mude.pdf.core.render.PageRender;
import com.mude.pdf.core.util.ColorUtil;
import org.apache.pdfbox.pdmodel.PDPageContentStream;

import java.io.IOException;

public class RectangleElementRenderImpl extends ElementRender {
    @Override
    protected void applyRend(
            PageRender.PageRenderHandler pageRenderHandler,
            Constrain constrain,
            Element element,
            JSONObject data,
            Result defaultResult
    ) throws IOException {
        PDPageContentStream contentStream = pageRenderHandler.getPageStream();
        float[] color = ColorUtil.getRgbColorInFloat(element.getColor());
        contentStream.setNonStrokingColor(color[0], color[1], color[2]);
        contentStream.addRect(
                constrain.getOffsetX(),
                constrain.getOffsetY() - constrain.getH(),
                constrain.getW(),
                constrain.getH()
        );
        contentStream.fill();
    }
}
