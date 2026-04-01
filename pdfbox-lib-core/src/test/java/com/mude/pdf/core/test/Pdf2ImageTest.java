package com.mude.pdf.core.test;

import com.alibaba.fastjson2.JSONObject;
import com.google.zxing.WriterException;
import com.mude.pdf.core.base.ViewMode;
import com.mude.pdf.core.font.FontLoaderManager;
import com.mude.pdf.core.meta.Template;
import com.mude.pdf.core.render.PdfFileRender;
import com.mude.pdf.core.render.PdfToImageConvertor;
import com.mude.pdf.core.test.base.LocalSansFontLoader;
import com.mude.pdf.core.test.base.LocalSerialFontLoader;
import com.mude.pdf.core.test.base.TestHelper;
import com.mude.pdf.core.test.base.TestRenderAdvice;
import org.apache.pdfbox.io.RandomAccessReadBuffer;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.*;

public class Pdf2ImageTest {

    private final TestHelper testHelper = new TestHelper();

    @BeforeAll
    public static void init() {
        System.setProperty("user.print-rect", "true");
        FontLoaderManager.getInstance().addLoader(new LocalSansFontLoader());
        FontLoaderManager.getInstance().addLoader(new LocalSerialFontLoader());
    }


    @Test
    public void convertTestPdfToImageConvert() throws IOException, WriterException {
        Template template = testHelper.makeTestTemplate();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PdfFileRender.getInstance().rend(template, new JSONObject(), outputStream, new TestRenderAdvice(ViewMode.Preview));
        PdfToImageConvertor convertor = new PdfToImageConvertor();
        convertor.convert(new RandomAccessReadBuffer(new ByteArrayInputStream(outputStream.toByteArray())), new PdfToImageConvertor.PageConvertCallback(){
            @Override
            public OutputStream apply(int index, int total) throws FileNotFoundException {
                return new FileOutputStream(testHelper.generateFileName("target/预览JPG_", "jpg"));
            }
            @Override
            public String getFormat(int index, int total) {
                return "jpg";
            }
        });
    }

    @Test
    public void convertMultiPagesToImage() throws IOException, WriterException {
        Template template = testHelper.makeTemplate(testHelper.makeDetail(), testHelper.makeDetail(), testHelper.makeDetail());
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PdfFileRender.getInstance().rend(template, new JSONObject(), outputStream, new TestRenderAdvice(ViewMode.Preview));
        PdfToImageConvertor convertor = new PdfToImageConvertor();
        convertor.convert(new RandomAccessReadBuffer(new ByteArrayInputStream(outputStream.toByteArray())), new PdfToImageConvertor.PageConvertCallback(){
            @Override
            public OutputStream apply(int index, int total) throws FileNotFoundException {
                return new FileOutputStream(testHelper.generateFileName("target/预览JPG_" + index, "jpg"));
            }
            @Override
            public String getFormat(int index, int total) {
                return "jpg";
            }
        });
    }

    @Test
    public void mergeMultiPagesToImage() throws IOException, WriterException {
        Template template = testHelper.makeTemplate(testHelper.makeDetail(), testHelper.makeDetail(), testHelper.makeDetail());
//        Template template = testHelper.makeTemplate(testHelper.makeDetail());
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PdfFileRender.getInstance().rend(template, new JSONObject(), outputStream, new TestRenderAdvice(ViewMode.Preview));
        PdfToImageConvertor convertor = new PdfToImageConvertor();
        convertor.convert(new RandomAccessReadBuffer(new ByteArrayInputStream(outputStream.toByteArray())), 5, new PdfToImageConvertor.DocumentConvertCallback(){
            @Override
            public OutputStream apply() throws FileNotFoundException {
                return new FileOutputStream(testHelper.generateFileName("target/预览JPG_", "jpg"));
            }
            @Override
            public String getFormat() {
                return "jpg";
            }
        });
    }
}
