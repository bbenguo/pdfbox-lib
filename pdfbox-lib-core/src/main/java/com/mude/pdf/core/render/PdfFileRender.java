package com.mude.pdf.core.render;

import com.alibaba.fastjson2.JSONObject;
import com.google.zxing.WriterException;
import com.mude.pdf.core.base.Rectangle;
import com.mude.pdf.core.font.FontManager;
import com.mude.pdf.core.meta.Element;
import com.mude.pdf.core.meta.Page;
import com.mude.pdf.core.meta.Template;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDDocumentInformation;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.common.PDRectangle;

import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class PdfFileRender {
    private static final PdfFileRender INSTANCE = new PdfFileRender();

    private PdfFileRender() {
    }

    public static PdfFileRender getInstance() {
        return INSTANCE;
    }


    public RenderResult rend(Template template, JSONObject data, OutputStream stream, RenderAdvice advice) throws IOException, WriterException {
        return rend(template, data, stream, advice, 0.0f, 0.0f, 1.0f);
    }

    public RenderResult rend(Template template, JSONObject data, OutputStream stream, RenderAdvice advice, float offsetX, float offsetY, float ratio) throws IOException, WriterException {
        PDDocument document = new PDDocument();
        PDDocumentInformation information = new PDDocumentInformation();
        information.setAuthor("深圳市穆德科技有限公司");
        information.setCreator("深圳市穆德科技有限公司");
        information.setCreationDate(Calendar.getInstance());
        document.setDocumentInformation(information);
        try {
            return rend(document, template, data, advice, offsetX, offsetY, ratio);
        }
        finally {
            document.save(stream);
            stream.flush();
            document.close();
        }
    }

    public RenderResult rend(PDDocument document, Template template, JSONObject data, RenderAdvice advice, float offsetX, float offsetY, float ratio) throws IOException, WriterException {
        FileRenderHandler handler = new FileRenderHandler(document, new FontManager(document), template.getWaterMark(), advice, ratio);
        List<ElementRender.Result> resultList = new ArrayList<>();
        int index = 0;
        for (Page page : template.getPageList()) {
            if (advice.accept(page, index)) {
                PDPage pdPage = new PDPage(new PDRectangle(Rectangle.getPointsFromMm(page.getWidth()), Rectangle.getPointsFromMm(page.getHeight())));
                document.addPage(pdPage);
                Constrain constrain = new Constrain(Rectangle.getPointsFromMm(offsetX) * ratio, Rectangle.getPointsFromMm(offsetY) * ratio,
                            Rectangle.getPointsFromMm(page.getWidth()) * ratio, Rectangle.getPointsFromMm(page.getHeight()) * ratio);
                List<ElementRender.Result> results = PageRender.getInstance().rend(handler, pdPage, page, data, constrain);
                resultList.addAll(results);
            }
            index += 1;
        }

        RenderResult result = new RenderResult();
        result.setElementResultList(resultList);
        result.setPageCount(document.getNumberOfPages());
        return result;
    }

    public RenderResult rend(Template template, JSONObject data, String targetPath, RenderAdvice advice) throws IOException, WriterException {
        try (BufferedOutputStream outputStream = new BufferedOutputStream(new FileOutputStream(targetPath))) {
            return rend(template, data, outputStream, advice);
        }
    }

    @AllArgsConstructor
    @Data
    public static class FileRenderHandler {
        private PDDocument document;
        private FontManager fontManager;
        private Element waterMark;
        private RenderAdvice advice;
        private float ratio;
    }

    @Data
    public static class RenderResult {
        private int pageCount;
        private List<ElementRender.Result> elementResultList;
    }

}
