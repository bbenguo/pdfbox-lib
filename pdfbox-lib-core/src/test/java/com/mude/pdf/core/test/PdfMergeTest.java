package com.mude.pdf.core.test;

import com.alibaba.fastjson2.JSONObject;
import com.google.zxing.WriterException;
import com.mude.pdf.core.base.ViewMode;
import com.mude.pdf.core.font.FontLoaderManager;
import com.mude.pdf.core.meta.Template;
import com.mude.pdf.core.render.PdfFileMergeRender;
import com.mude.pdf.core.render.PdfToImageConvertor;
import com.mude.pdf.core.test.base.LocalSansFontLoader;
import com.mude.pdf.core.test.base.LocalSerialFontLoader;
import com.mude.pdf.core.test.base.TestHelper;
import com.mude.pdf.core.test.base.TestRenderAdvice;
import org.apache.pdfbox.io.RandomAccessReadBufferedFile;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

public class PdfMergeTest {

    private final TestHelper testHelper = new TestHelper();

    @BeforeAll
    public static void init() {
        FontLoaderManager.getInstance().addLoader(new LocalSansFontLoader());
        FontLoaderManager.getInstance().addLoader(new LocalSerialFontLoader());
    }

    @Test
    public void mergePdfFileTest() throws IOException, WriterException {
        mergePdfFile(1);
        mergePdfFile(2);
        mergePdfFile(15);
        mergePdfFile(16);
        mergePdfFile(17);
        mergePdfFile(35);
        mergePdfFile(43);
        mergePdfFile(128);
    }
    private void mergePdfFile(final int totalCount) throws IOException, WriterException {
        PdfFileMergeRender.MergeCallback callback = documentItem -> {
            String filePath = testHelper.generateFileName("target/合并PDF." + totalCount + ".", "pdf");
            documentItem.getDocument().save(filePath);
            System.out.println(String.format("finished count:%s, duration:%s", documentItem.getMergedCount(), documentItem.getFinishedAt() - documentItem.getStartedAt()));

            PdfToImageConvertor convertor = new PdfToImageConvertor();
            convertor.convert(new RandomAccessReadBufferedFile(filePath), documentItem.getDocument().getNumberOfPages(), new PdfToImageConvertor.DocumentConvertCallback(){
                @Override
                public OutputStream apply() throws FileNotFoundException {
                    return new FileOutputStream(testHelper.generateFileName("target/合并JPG." + totalCount , "jpg"));
                }
                @Override
                public String getFormat() {
                    return "jpg";
                }
            });
        };

        PdfFileMergeRender.MergeRequest request = new PdfFileMergeRender.MergeRequest();
        request.setColumnCount(4);
        request.setWidthInMm(210.0f);
        request.setHeightInMm(297.0f);

        PdfFileMergeRender mergeRender = new PdfFileMergeRender(request, callback, false);
        Template template = testHelper.makeTestTemplate();
        for (int count = totalCount; count > 0; count--) {
            mergeRender.addFile(template, new JSONObject(), new TestRenderAdvice(ViewMode.Preview), null);
        }

        mergeRender.finish();
    }
}
