package com.mude.pdf.core.render.impl;

import com.alibaba.fastjson2.JSONObject;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.oned.Code128Writer;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.mude.pdf.core.meta.Element;
import com.mude.pdf.core.render.Constrain;
import com.mude.pdf.core.render.impl.base.VectorElementRender;
import org.apache.commons.lang3.StringUtils;
import org.apache.pdfbox.util.Matrix;

import java.util.HashMap;
import java.util.Map;

public class BarCodeElementRenderImpl extends VectorElementRender {
    @Override
    protected BitMatrix rend(float widthInPoints, float heightInPoints, Element element, JSONObject data) throws WriterException {
        String content = data.getString(element.getKey());
        if (StringUtils.isBlank(content)) {
            content = element.getContent();
        }
        final Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.L);
        hints.put(EncodeHintType.CHARACTER_SET, "utf-8");
        hints.put(EncodeHintType.MARGIN, 0);
        int codeWidth = new Code128Writer().encode(content, hints).length * 2;
        return new MultiFormatWriter().encode(content, BarcodeFormat.CODE_128, codeWidth, (int) heightInPoints, hints);
    }

    @Override
    protected Matrix getMatrix(Constrain constrain, float width, float height) {
        float ratioX = constrain.getW() / width;
        float ratioY =  1.0f;
        float w = width * ratioX;
        float h = height * ratioY;
        float x = constrain.getOffsetX() + (constrain.getW() - w) / 2.0f;
        float y = constrain.getOffsetY() - h - (constrain.getH() - h) / 2.0f;
        Matrix matrix = new Matrix();
        matrix.translate(x, y);
        matrix.scale(ratioX, ratioY);
        return matrix;
    }
}
