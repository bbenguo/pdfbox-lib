package com.mude.pdf.core.render;


import com.alibaba.fastjson2.JSONObject;
import com.google.zxing.WriterException;
import com.mude.pdf.core.base.Rectangle;
import com.mude.pdf.core.font.FontManager;
import com.mude.pdf.core.meta.Page;
import com.mude.pdf.core.meta.Template;
import lombok.Data;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDDocumentInformation;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.common.PDImmutableRectangle;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class PdfFileMergeRender {

    private static final float SCALING = 12.0f;

    private float pageWidth;
    private float pageHeight;
    private int columCount;

    private float pageOffsetX;
    private float pageOffsetY;


    private float currentOffsetX = -1.0f;
    private float currentOffsetY = -1.0f;
    private PDDocument currentDocument;
    private MergeCallback callback;
    private long startedAt;
    private int mergedCount;
    private List<ResultItem<Object>> mergedResultList;

    private PDPage currentPage;
    private boolean multiplyPage;
    private FontManager fontManager;

    public PdfFileMergeRender(MergeRequest request, MergeCallback callback, boolean multiplyPage) {
        this.pageWidth = Rectangle.getPointsFromMm(request.getWidthInMm());
        this.pageHeight =  Rectangle.getPointsFromMm(request.getHeightInMm());
        this.columCount = request.getColumnCount();
        this.callback = callback;
        this.pageOffsetX = Rectangle.getPointsFromMm(request.getOffsetX());
        this.pageOffsetY = Rectangle.getPointsFromMm(request.getOffsetY());
        this.multiplyPage = multiplyPage;

    }


    public void addFile(Template template, JSONObject data, RenderAdvice advice, Object stateData) throws IOException, WriterException {
        List<ElementRender.Result> resultList = new ArrayList<>();
        int index = 0;
        for (Page page : template.getPageList()) {
            if (advice.accept(page, index)) {
                float ratio = Math.min(pageWidth / columCount /  Rectangle.getPointsFromMm(page.getWidth()), 1.0f);
                initPageIfNecessary(Rectangle.getPointsFromMm(page.getHeight()) * ratio);
                Constrain constrain = new Constrain(currentOffsetX, currentOffsetY, Rectangle.getPointsFromMm(page.getWidth()), Rectangle.getPointsFromMm(page.getHeight()));
                PdfFileRender.FileRenderHandler handler = new PdfFileRender.FileRenderHandler(currentDocument, fontManager, template.getWaterMark(), advice, ratio);
                List<ElementRender.Result> results = PageRender.getInstance().rend(handler, currentPage, page, data, constrain);
                resultList.addAll(results);

                ResultItem result = new ResultItem();
                result.setData(stateData);
                result.setResultList(resultList);
                mergedResultList.add(result);

                currentOffsetX += constrain.getW() * ratio;
                if (currentOffsetX >= pageWidth) {
                    currentOffsetX = 0;
                    currentOffsetY += constrain.getH() * ratio;
                }
            }
            index += 1;
        }

        mergedCount += 1;
    }


    public void finish() throws IOException {
         finishCurrentDocument();
    }

    private void initPageIfNecessary(float nextHeight) throws IOException {
        if (currentOffsetY < 0) {
            // 首次初始化
            if (currentDocument == null) {
                initDocument();
                currentOffsetX = pageOffsetX;
                currentOffsetY = pageOffsetY;
                currentPage = new PDPage(new PDImmutableRectangle(pageWidth, pageHeight));
                currentDocument.addPage(currentPage);
                return;
            }
        }

        if (Math.floor(currentOffsetY * 10.0f) + Math.floor(nextHeight * 10.0f) > Math.floor(pageHeight * 10.0f)) {
            finishCurrentDocument();
            if (multiplyPage) {
                currentOffsetX = pageOffsetX;
                currentOffsetY = pageOffsetY;
                currentPage = new PDPage(new PDImmutableRectangle(pageWidth, pageHeight));
                currentDocument.addPage(currentPage);
            }
            else {
                initDocument();
                currentOffsetX = pageOffsetX;
                currentOffsetY = pageOffsetY;
                currentPage = new PDPage(new PDImmutableRectangle(pageWidth, pageHeight));
                currentDocument.addPage(currentPage);
            }
        }
    }

    private void finishCurrentDocument() throws IOException {
        if (mergedCount > 0) {
            MergedDocumentItem item = new MergedDocumentItem();
            item.setDocument(currentDocument);
            item.setStartedAt(startedAt);
            item.setFinishedAt(System.currentTimeMillis());
            item.setMergedCount(mergedCount);
            item.setResultList(mergedResultList);
            callback.documentCompleted(item);
        }

        if (currentDocument != null) {
            currentDocument.close();
            currentDocument = null;
            fontManager = null;
        }
    }

    private void initDocument() {
        currentDocument = new PDDocument();
        PDDocumentInformation information = new PDDocumentInformation();
        information.setAuthor("深圳市穆德科技有限公司");
        information.setCreator("深圳市穆德科技有限公司");
        information.setCreationDate(Calendar.getInstance());
        currentDocument.setDocumentInformation(information);
        mergedCount = 0;
        startedAt = System.currentTimeMillis();
        mergedResultList = new ArrayList<>();
        fontManager = new FontManager(currentDocument);
    }


    @Data
    public static class MergeRequest implements Serializable {
        private float widthInMm;
        private float heightInMm;
        private int columnCount;
        private float offsetX = 0.0f;
        private float offsetY = 0.0f;
    }


    public interface MergeCallback<T> {
        void documentCompleted(MergedDocumentItem<T> documentItem) throws IOException;
    }

    @Data
    public static class  MergedDocumentItem<T> implements Serializable {
        private PDDocument document;
        private long startedAt;
        private long finishedAt;
        private int mergedCount;
        private List<ResultItem<T>> resultList;
    }

    @Data
    public static class ResultItem<T> implements Serializable {
        private T data;
        private List<ElementRender.Result> resultList;
    }
}
