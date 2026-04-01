package com.mude.pdf.core.render;

import com.alibaba.fastjson2.JSONObject;
import com.google.zxing.WriterException;
import com.mude.pdf.core.base.Rectangle;
import com.mude.pdf.core.base.Type;
import com.mude.pdf.core.content.ContentLoaderHelper;
import com.mude.pdf.core.font.FontManager;
import com.mude.pdf.core.meta.Element;
import com.mude.pdf.core.meta.Page;
import com.mude.pdf.core.util.ColorUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.pdmodel.graphics.state.PDExtendedGraphicsState;
import org.apache.pdfbox.util.Matrix;

import javax.imageio.ImageIO;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class PageRender {

    private PageRender() {
    }

    private static final PageRender INSTANCE = new PageRender();

    public static PageRender getInstance() {
        return INSTANCE;
    }

    public List<ElementRender.Result> rend(PdfFileRender.FileRenderHandler fileRenderHandler, PDPage pdPage, Page pageElement, JSONObject data, Constrain constrain) throws IOException, WriterException {
        try (PDPageContentStream pageStream = new PDPageContentStream(fileRenderHandler.getDocument(), pdPage, PDPageContentStream.AppendMode.APPEND, true, false)) {
            PageRenderHandler pageRenderHandler = new PageRenderHandler(fileRenderHandler, pageStream);
            // 添加元素
            List<ElementRender.Result> resultList = new ArrayList<>();
            RenderAdvice advice = fileRenderHandler.getAdvice();
            if (pageElement.getElementList() != null) {
                for (Element element : pageElement.getElementList()) {
                    if (advice.accept(element)) {
                        ElementRender elementRender = ElementRenderManager.getRender(element.getType());
                        try {
                            float x = constrain.getOffsetX() + Rectangle.getPointsFromMm(element.getPosition().getX()) * fileRenderHandler.getRatio();
                            float y = pdPage.getMediaBox().getUpperRightY() - constrain.getOffsetY()  - Rectangle.getPointsFromMm(element.getPosition().getY()) * pageRenderHandler.getFileRenderHandler().getRatio();
                            float w =  Rectangle.getPointsFromMm(element.getWidth()) * fileRenderHandler.getRatio();
                            float h =  Rectangle.getPointsFromMm(element.getHeight()) * fileRenderHandler.getRatio();
                            ElementRender.Result result = elementRender.rend(pageRenderHandler, new Constrain(x, y, w, h), element, data);
                            resultList.add(result);
                        } catch (Throwable exp) {
                            log.error("render error.", exp);
                            ElementRender.Result error = new ElementRender.Result();
                            error.setSuccess(false);
                            error.setKey(element.getKey());
                            error.setName(element.getName());
                            error.setMessage(String.format("[%s]加载失败， 错误信息：%s", element.getName(), exp.getLocalizedMessage()));
                            resultList.add(error);
                        }
                    }
                }
            }

            // 水印
//            if (advice.acceptWaterMark()) {
//                pageStream.saveGraphicsState();
//                rendWaterMark(fileRenderHandler, pageStream, pageConstrain, data);
//                pageStream.restoreGraphicsState();
//            }
            return resultList;
        }
    }


    private void rendWaterMark(PdfFileRender.FileRenderHandler fileRenderHandler, PDPageContentStream contentStream, Constrain pageConstrain, JSONObject data) throws IOException {
        Element waterMark = fileRenderHandler.getWaterMark();
        if (waterMark == null) {
            return;
        }
        if (waterMark.getType() == Type.Element.Text) {
            rendTextWaterMark(waterMark, contentStream, fileRenderHandler.getFontManager(), pageConstrain);
        }
        else {
            rendImageWaterMark(fileRenderHandler, contentStream, data, pageConstrain);
        }
    }

    private void rendTextWaterMark(Element waterMark, PDPageContentStream contentStream, FontManager fontManager, Constrain pageConstrain) throws IOException {
        PDExtendedGraphicsState graphicsState = new PDExtendedGraphicsState();

        // 透明度
        graphicsState.setNonStrokingAlphaConstant(waterMark.getOpacity());
        graphicsState.setAlphaSourceFlag(true);
        contentStream.setGraphicsStateParameters(graphicsState);

        // 颜色
        final float[] color = ColorUtil.getRgbColorInFloat(waterMark.getColor());
        contentStream.setNonStrokingColor(color[0], color[1], color[2]);
        contentStream.beginText();

        // 字体
        PDFont font = fontManager.getFont(waterMark.getFontName());
        contentStream.setFont(font, waterMark.getFontSize());

        // 获取PDF页面大小
        float pageHeight = pageConstrain.getH();
        float pageWidth = pageConstrain.getW();

        for (int h = 10; h < pageHeight; h = h + 150) {
            for (int w = -10; w < pageWidth; w = w + 150) {
                contentStream.setTextMatrix(Matrix.getRotateInstance(waterMark.getRotate(), w, h));
                contentStream.showText(waterMark.getContent());
            }
        }
        contentStream.endText();
    }

    private void rendImageWaterMark(PdfFileRender.FileRenderHandler fileRenderHandler, PDPageContentStream contentStream, JSONObject data, Constrain pageConstrain) throws IOException {
        // PDF页面宽度
        float pageWidth = pageConstrain.getW();
        // PDF页面高度
        float pageHeight = pageConstrain.getH();

        // 4：每页有4列水印
        int xBegin = (int) (pageWidth / 4);
        // 8：每页有8行水印
        int yBegin = (int) (pageHeight / 8);

        PDExtendedGraphicsState graphicsState = new PDExtendedGraphicsState();
        Element waterMark = fileRenderHandler.getWaterMark();
        // 透明度
        graphicsState.setNonStrokingAlphaConstant(waterMark.getOpacity());
        graphicsState.setAlphaSourceFlag(true);
        contentStream.setGraphicsStateParameters(graphicsState);

        // 加载图片
        try(InputStream loadedStream = ContentLoaderHelper.load(waterMark, data, fileRenderHandler.getAdvice().getViewMode())) {
            BufferedImage bufferedImage = ImageIO.read(loadedStream);
            PDImageXObject imageXObject = LosslessFactory.createFromImage(fileRenderHandler.getDocument(), bufferedImage);
            float width = Rectangle.getPointsFromMm(waterMark.getWidth());
            float height = Rectangle.getPointsFromMm(waterMark.getHeight());
            float paddingLeft = (xBegin - width) / 2.0f;
            float paddingTop = (yBegin - height) / 2.0f;

            for (int yIndex = 0; yIndex < 8; yIndex++) {
                for (int xIndex = 0; xIndex < 4; xIndex++) {
                    float x = (xBegin * xIndex) + paddingLeft;
                    float y =  (yBegin * yIndex) + paddingTop;
                    AffineTransform at = new AffineTransform(height / 2, 0, 0, width / 2, x + width, y);
                    at.rotate(waterMark.getRotate());
                    contentStream.drawImage(imageXObject, new Matrix(at));
                }
                yIndex++;
            }
        }
    }

    @Data
    @AllArgsConstructor
    public static class PageRenderHandler {
        private PdfFileRender.FileRenderHandler fileRenderHandler;
        private PDPageContentStream pageStream;
    }

}
