package com.mude.pdf.core.render;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.io.RandomAccessRead;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.OptionalInt;

public class PdfToImageConvertor {

    private static final float SCALING = 8.0f;

    private float scaling;

    public PdfToImageConvertor() {
        this(SCALING);
    }

    public PdfToImageConvertor(float scaling) {
        this.scaling = scaling;
    }

    public void convert(RandomAccessRead accessRead, PageConvertCallback pageConvertCallback) throws IOException {
        try (PDDocument doc = Loader.loadPDF(accessRead)) {
            convert(doc, pageConvertCallback);
        }
    }

    public List<BufferedImage> convert(RandomAccessRead accessRead) throws IOException {
        final List<BufferedImage> images = new ArrayList<>();
        try (PDDocument doc = Loader.loadPDF(accessRead)) {
            convert(doc, new PageConvertCallback() {
                @Override
                public OutputStream apply(int index, int total) throws FileNotFoundException {
                    return new ByteArrayOutputStream();
                }

                @Override
                public String getFormat(int index, int total) {
                    return "jpg";
                }

                @Override
                public void finished(int index, int total, BufferedImage img) {
                    images.add(img);
                }
            });
        }
        return images;
    }

    public void convert(RandomAccessRead accessRead, int column, DocumentConvertCallback callback) throws IOException {
        try (PDDocument doc = Loader.loadPDF(accessRead)) {
            convert(doc, column, callback);
        }
    }

    public void convert(PDDocument doc, PageConvertCallback pageConvertCallback) throws IOException {
        PDFRenderer renderer = new PDFRenderer(doc);
        BufferedImage bufferedImage;
        for (int index = 0, size = doc.getNumberOfPages(); index < size; index++) {
            bufferedImage = renderer.renderImage(index, SCALING);
            try (OutputStream outputStream = pageConvertCallback.apply(index, size)) {
                ImageIO.write(bufferedImage, pageConvertCallback.getFormat(index, size), outputStream);
                pageConvertCallback.finished(index, size, bufferedImage);
            }
        }
    }

    public void convert(PDDocument doc, int columnCount, DocumentConvertCallback callback) throws IOException {
        PDFRenderer renderer = new PDFRenderer(doc);
        renderer.setSubsamplingAllowed(true);
        List<BufferedImage> imageList = new ArrayList<>();
        for (int index = 0, size = doc.getNumberOfPages(); index < size; index++) {
            BufferedImage bufferedImage = renderer.renderImage(index, SCALING);
            imageList.add(bufferedImage);
        }

        List<List<BufferedImage>> rows = new ArrayList<>();
        for (int index = 0, size = imageList.size(); index < size; index += columnCount) {
            int toIndex = Math.min(index + columnCount, size);
            rows.add(imageList.subList(index, toIndex));
        }

        int width = rows.stream().map(items -> items.stream().mapToInt(BufferedImage::getWidth)
                .sum()).max(Comparator.comparingInt(Integer::intValue)).get();
        int height = rows.stream().map(items -> items.stream().mapToInt(BufferedImage::getHeight)
                .max()).mapToInt(OptionalInt::getAsInt).sum();

        BufferedImage destImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = destImage.createGraphics();
        int x, y = 0;
        List<Constrain> lineItems = new ArrayList<>();
        for (List<BufferedImage> row : rows) {
            x = 0;
            int lastHeight = 0;
            for (BufferedImage image : row) {
                graphics.drawImage(image, x, y, null);
                lineItems.add(new Constrain(x, y,image.getWidth(), image.getHeight()));
                if (image.getHeight() > lastHeight) {
                    lastHeight = image.getHeight();
                }
                x += image.getWidth();
            }
            y += lastHeight;
        }

        // 划线
        for (Constrain constrain : lineItems) {
            graphics.setColor(Color.LIGHT_GRAY);
            graphics.drawRect((int)constrain.getOffsetX(), (int)constrain.getOffsetY(), (int)constrain.getW(), (int)constrain.getH());
        }
        graphics.dispose();

        try (OutputStream outputStream = callback.apply()) {
            ImageIO.write(destImage, callback.getFormat(), outputStream);
            callback.finished(destImage);
        }
    }

    public interface PageConvertCallback {
        OutputStream apply(int index, int total) throws FileNotFoundException;

        String getFormat(int index, int total);

        default void finished(int index, int total, BufferedImage img) {};
    }

    public interface DocumentConvertCallback {
        OutputStream apply() throws FileNotFoundException;

        String getFormat();

        default void finished(BufferedImage img) {}
    }
}
