package com.mude.pdf.core.test;

import com.alibaba.fastjson2.JSONObject;
import com.google.zxing.WriterException;
import com.mude.pdf.core.base.ViewMode;
import com.mude.pdf.core.font.FontLoaderManager;
import com.mude.pdf.core.meta.Template;
import com.mude.pdf.core.render.ElementRender;
import com.mude.pdf.core.render.PdfFileRender;
import com.mude.pdf.core.test.base.LocalSansFontLoader;
import com.mude.pdf.core.test.base.LocalSerialFontLoader;
import com.mude.pdf.core.test.base.TestHelper;
import com.mude.pdf.core.test.base.TestRenderAdvice;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

public class ElementElementRenderTest {

    private final TestHelper testHelper = new TestHelper();

    @BeforeAll
    public static void init() {
        System.setProperty("user.print-rect", "true");
        FontLoaderManager.getInstance().addLoader(new LocalSansFontLoader());
        FontLoaderManager.getInstance().addLoader(new LocalSerialFontLoader());
    }

    @Test
    public void elementTest() throws IOException, WriterException {
        Template template = testHelper.makeTestTemplate();
        String filePath = testHelper.generateFileName("target/预览PDF_", "pdf");
        FileOutputStream fileOutputStream = new FileOutputStream(filePath);
        PdfFileRender.RenderResult result = PdfFileRender.getInstance().rend(template, new JSONObject(), fileOutputStream, new TestRenderAdvice(ViewMode.Preview), 0.0f, 0.0f, 1.0f);
        fileOutputStream.close();

        System.out.println(result.getElementResultList().stream().filter(item -> !item.isSuccess()).collect(Collectors.toList()));
        filePath = testHelper.generateFileName("target/打印PDF_", "pdf");
        fileOutputStream = new FileOutputStream(filePath);
        result = PdfFileRender.getInstance().rend(template, new JSONObject(), fileOutputStream, new TestRenderAdvice(ViewMode.Preview), 0.0f, 0.0f, 0.5f);
        fileOutputStream.close();
        System.out.println(result.getElementResultList().stream().filter(item -> !item.isSuccess()).collect(Collectors.toList()));
    }
}
