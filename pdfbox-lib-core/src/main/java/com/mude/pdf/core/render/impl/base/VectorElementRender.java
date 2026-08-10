package com.mude.pdf.core.render.impl.base;

import com.alibaba.fastjson2.JSONObject;
import com.github.weisj.jsvg.SVGDocument;
import com.github.weisj.jsvg.parser.LoaderContext;
import com.github.weisj.jsvg.parser.SVGLoader;
import com.github.weisj.jsvg.view.FloatSize;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitArray;
import com.google.zxing.common.BitMatrix;
import com.mude.pdf.core.base.Type;
import com.mude.pdf.core.meta.Element;
import com.mude.pdf.core.render.Constrain;
import com.mude.pdf.core.render.ElementRender;
import com.mude.pdf.core.render.ElementRenderManager;
import com.mude.pdf.core.render.PageRender;
import de.rototor.pdfbox.graphics2d.PdfBoxGraphics2D;
import lombok.extern.slf4j.Slf4j;
import org.apache.batik.transcoder.TranscoderException;
import org.apache.batik.transcoder.TranscoderInput;
import org.apache.batik.transcoder.TranscoderOutput;
import org.apache.batik.transcoder.image.PNGTranscoder;
import org.apache.commons.lang3.StringUtils;
import org.apache.pdfbox.pdmodel.graphics.form.PDFormXObject;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.util.Matrix;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@Slf4j
public abstract class VectorElementRender extends ElementRender {

    @Override
    protected void applyRend(PageRender.PageRenderHandler pageRenderHandler, Constrain constrain, Element element, JSONObject data, Result defaultResult) throws IOException, WriterException {
        BitMatrix bitMatrix = rend(constrain.getW(), constrain.getH(), element, data);

        if (bitMatrix == null) {
            log.error("buffered image is null.");
            // 渲染图片失败，使用文本渲染
            TextElementRender render = (TextElementRender) ElementRenderManager.getRender(Type.Element.Text);
            data.put(element.getKey(), getDefaultText(data.getString(element.getKey())));
            render.applyRend(pageRenderHandler, constrain, element, data, defaultResult);
            return;
        }

        String svg = convertToSvg(bitMatrix, element);
        rendSvg(pageRenderHandler, constrain, svg);
//        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
//        MatrixToImageWriter.writeToStream(bitMatrix,"png", byteArrayOutputStream);
//        BufferedImage bufferedImage = ImageIO.read(new ByteArrayInputStream(byteArrayOutputStream.toByteArray()));
//        float ratioX = constrain.getW() / bufferedImage.getWidth();
//        float ratioY = constrain.getH() / bufferedImage.getHeight();
//        float ratio = Math.min(ratioX, ratioY);
//        float width = bufferedImage.getWidth() * ratio;
//        float height = bufferedImage.getHeight() * ratio;
//        float x = constrain.getX() + (constrain.getW() - width) / 2.0f;
//        float y = constrain.getY() - height - (constrain.getH() - height) / 2.0f;
//        PDImageXObject imageXObject = LosslessFactory.createFromImage(pageRenderHandler.getFileRenderHandler().getDocument(), bufferedImage);
//        pageRenderHandler.getPageStream().drawImage(imageXObject, x, y, width, height);
    }

    private String getDefaultText(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        String[] split = value.split("/|\\.");
        if (split.length > 1) {
            return split[split.length - 2];
        }
        return value;
    }

    protected String convertToSvg(BitMatrix bitMatrix, Element element) {

        StringBuilder sbPath = new StringBuilder();
        int width = bitMatrix.getWidth();
        int height = bitMatrix.getHeight();
        BitArray row = new BitArray(width);
        for(int y = 0; y < height; ++y) {
            row = bitMatrix.getRow(y, row);
            for(int x = 0; x < width; ++x) {
                if (row.get(x)) {
                    sbPath.append(" M"+x+","+y+"h1v1h-1z");
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        String color = normalizeColor(element.getColor(), "#000000");
        String defaultBackgroundColor = element.getType() == Type.Element.QR_Code ? "#FFFFFF" : null;
        String backgroundColor = normalizeColor(element.getBackgroundColor(), defaultBackgroundColor);
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<svg xmlns=\"http://www.w3.org/2000/svg\" version=\"1.1\" viewBox=\"0 0 ").append(width).append(" ").append(height).append("\" stroke=\"none\">\n");
        if (StringUtils.isNotBlank(backgroundColor)) {
            sb.append("<rect width=\"100%\" height=\"100%\" fill=\"").append(backgroundColor).append("\"/>\n");
        }
        sb.append("<path class=\"black\"  d=\"").append(sbPath).append("\" fill=\"").append(color).append("\"/>\n");
        sb.append("</svg>\n");
        return sb.toString();
    }

    private String normalizeColor(String color, String fallback) {
        if (StringUtils.isBlank(color)) {
            return fallback;
        }
        return color.matches("^#(?:[0-9a-fA-F]{3}|[0-9a-fA-F]{6}|[0-9a-fA-F]{8})$") ? color : fallback;
    }

    protected void rendSvg(PageRender.PageRenderHandler pageRenderHandler, Constrain constrain, String svgContent) throws IOException {
        ByteArrayInputStream svgInputStream = new ByteArrayInputStream(svgContent.getBytes(StandardCharsets.UTF_8));
        SVGLoader loader = new SVGLoader();
        SVGDocument svgDocument = loader.load(svgInputStream, null, LoaderContext.createDefault());
        FloatSize size = svgDocument.size();
        PdfBoxGraphics2D graphics = new PdfBoxGraphics2D(pageRenderHandler.getFileRenderHandler().getDocument(), (int) size.getWidth(), (int) size.getHeight());
        try {
            svgDocument.render(null, graphics);
        } catch (Exception e) {
            log.error("render svg failed. ", e);
        } finally {
            graphics.dispose();
        }
        PDFormXObject xFormObject = graphics.getXFormObject();
        Matrix matrix = getMatrix(constrain, xFormObject.getBBox().getWidth(), xFormObject.getBBox().getHeight());
        pageRenderHandler.getPageStream().transform(matrix);
        pageRenderHandler.getPageStream().drawForm(xFormObject);

//        PNGTranscoder transcoder = new PNGTranscoder();
//        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
//        try {
//            transcoder.transcode(new TranscoderInput(svgInputStream),  new TranscoderOutput(outputStream));
//        } catch (TranscoderException e) {
//            throw new RuntimeException(e);
//        }
//        outputStream.flush();
//        outputStream.close();
//        svgInputStream.close();
//
//        InputStream is = new ByteArrayInputStream(outputStream.toByteArray());
//        BufferedImage bim = ImageIO.read(is);
//        PDImageXObject imageXObject = LosslessFactory.createFromImage(pageRenderHandler.getFileRenderHandler().getDocument(), bim);
//        Matrix matrix = getMatrix(constrain, imageXObject.getWidth(), imageXObject.getHeight());
//        pageRenderHandler.getPageStream().drawImage(imageXObject, constrain.getX(), constrain.getY());

    }

    protected Matrix getMatrix(Constrain constrain, float width, float height) {
        float ratioX = constrain.getW() / width;
        float ratioY = constrain.getH() / height;
        float ratio = Math.min(ratioX, ratioY);
        float w = width * ratio;
        float h = height * ratio;
        float x = constrain.getOffsetX() + (constrain.getW() - w) / 2.0f;
        float y = constrain.getOffsetY() - h - (constrain.getH() - h) / 2.0f;
        Matrix matrix = new Matrix();
        matrix.translate(x, y);
        matrix.scale(ratio, ratio);
        return matrix;
    }

    @Override
    protected boolean isGraphicsRender() {
        return true;
    }


    protected abstract BitMatrix rend(float widthInPoints, float heightInPoints, Element element, JSONObject data) throws WriterException;
}
