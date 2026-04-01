package com.mude.pdf.core.render.impl;

import com.alibaba.fastjson2.JSONObject;
import com.google.zxing.WriterException;
import com.mude.pdf.core.content.ContentLoaderHelper;
import com.mude.pdf.core.meta.Element;
import com.mude.pdf.core.render.Constrain;
import com.mude.pdf.core.render.ElementRender;
import com.mude.pdf.core.render.PageRender;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

public class ImageElementRenderImpl extends ElementRender {

    @Override
    protected void applyRend(PageRender.PageRenderHandler pageRenderHandler, Constrain constrain, Element element, JSONObject data, Result defaultResult) throws IOException, WriterException {
        try (InputStream loadedStream = ContentLoaderHelper.load(element, data, pageRenderHandler.getFileRenderHandler().getAdvice().getViewMode())) {
            if (loadedStream == null) {
                defaultResult.setSuccess(false);
                defaultResult.setMessage(String.format("[%s]加载失败", element.getName()));
            }
            else if (loadedStream.available() > 0) {
                BufferedImage bufferedImage = ImageIO.read(loadedStream);
                float ratioX = constrain.getW() / bufferedImage.getWidth();
                float ratioY = constrain.getH() / bufferedImage.getHeight();
                float ratio = Math.min(ratioX, ratioY);
                float width = bufferedImage.getWidth() * ratio;
                float height = bufferedImage.getHeight() * ratio;
                float x = constrain.getOffsetX() + (constrain.getW() - width) / 2.0f;
                float y = constrain.getOffsetY() - height - (constrain.getH() - height) / 2.0f;
                PDImageXObject imageXObject = LosslessFactory.createFromImage(pageRenderHandler.getFileRenderHandler().getDocument(), bufferedImage);
                pageRenderHandler.getPageStream().drawImage(imageXObject, x, y, width, height);
            }
        }
    }

    @Override
    protected boolean isGraphicsRender() {
        return true;
    }

}
