package com.mude.pdf.core.render.impl;

import com.alibaba.fastjson2.JSONObject;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.mude.pdf.core.meta.Element;
import com.mude.pdf.core.render.Constrain;
import com.mude.pdf.core.render.PageRender;
import com.mude.pdf.core.render.impl.base.VectorElementRender;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

public class SvgElementRenderImpl extends VectorElementRender {

    @Override
    protected void applyRend(PageRender.PageRenderHandler pageRenderHandler, Constrain constrain, Element element, JSONObject data, Result defaultResult) throws IOException, WriterException {
        String content = element.getContent();
        String svgContent = content;
        if (content.startsWith("data:image/svg+xml")) {
            String[] items = content.split(",");
            svgContent = URLDecoder.decode(items[1], StandardCharsets.UTF_8);
        }

        rendSvg(pageRenderHandler, constrain, svgContent);
    }

    @Override
    protected BitMatrix rend(float widthInPoints, float heightInPoints, Element element, JSONObject data) throws WriterException {
        return null;
    }
}
