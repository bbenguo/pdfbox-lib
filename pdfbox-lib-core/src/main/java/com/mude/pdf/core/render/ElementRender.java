package com.mude.pdf.core.render;

import com.alibaba.fastjson2.JSONObject;
import com.google.zxing.WriterException;
import com.mude.pdf.core.meta.Element;
import lombok.Data;
import org.apache.pdfbox.pdmodel.PDPageContentStream;

import java.io.IOException;
import java.io.Serializable;

public abstract class ElementRender {

    public Result rend(PageRender.PageRenderHandler pageRenderHandler, Constrain constrain, Element element, JSONObject data) throws IOException, WriterException {
        PDPageContentStream stream = pageRenderHandler.getPageStream();
        Result result = new Result();
        result.setKey(element.getKey());
        result.setName(element.getName());
        result.setSuccess(true);

        try {
            if (isGraphicsRender()) {
                stream.saveGraphicsState();
            }
            applyRend(pageRenderHandler, constrain, element, data, result);
        } finally {
            if (isGraphicsRender()) {
                stream.restoreGraphicsState();
            }
        }

        // 添加边框，方便定位问题
        String printRect = System.getProperty("user.print-rect");
        if ("true".equals(printRect)) {
            stream.saveGraphicsState();
            stream.setStrokingColor(0.8f, 0.8f, 0.3f);
            stream.setLineWidth(0.25f);
            stream.addRect(constrain.getOffsetX(), constrain.getOffsetY() - constrain.getH(), constrain.getW(), constrain.getH());
            stream.stroke();
            stream.restoreGraphicsState();
        }
        return result;
    }

    protected boolean isGraphicsRender() {
        return false;
    }

    protected abstract void applyRend(PageRender.PageRenderHandler pageRenderHandler, Constrain constrain, Element element, JSONObject data, Result defaultResult) throws IOException, WriterException;


    @Data
    public static class Result implements Serializable {
        private String key;
        private String name;
        private boolean success;
        private String message;
    }
}
