package com.mude.pdf.core.render.impl;

import com.alibaba.fastjson2.JSONObject;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.Writer;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.google.zxing.qrcode.encoder.ByteMatrix;
import com.google.zxing.qrcode.encoder.Encoder;
import com.google.zxing.qrcode.encoder.QRCode;
import com.mude.pdf.core.meta.Element;
import com.mude.pdf.core.base.Type;
import com.mude.pdf.core.render.impl.base.VectorElementRender;
import org.apache.commons.lang3.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class QrCodeElementRenderImpl extends VectorElementRender {

    private static final Type.ErrorCorrectionLevel DEFAULT_ERROR_CORRECTION_LEVEL = Type.ErrorCorrectionLevel.L;
    private static final int DEFAULT_MARGIN = 1;

    @Override
    protected BitMatrix rend(float widthInPoints, float heightInPoints, Element element, JSONObject data) throws WriterException {
        String contents = data.getString(element.getKey());
        if (StringUtils.isBlank(contents)) {
            contents = element.getContent();
        }
        final Map<EncodeHintType, Object> hints = new HashMap<>();
        Type.ErrorCorrectionLevel configuredLevel = element.getErrorCorrectionLevel() == null
                ? DEFAULT_ERROR_CORRECTION_LEVEL
                : element.getErrorCorrectionLevel();
        int configuredMargin = element.getMargin() == null ? DEFAULT_MARGIN : element.getMargin();
        if (configuredMargin < 0 || configuredMargin > 16) {
            throw new IllegalArgumentException("QR code margin must be between 0 and 16");
        }
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.valueOf(configuredLevel.name()));
        hints.put(EncodeHintType.CHARACTER_SET, StandardCharsets.UTF_8.name());
        hints.put(EncodeHintType.MARGIN, configuredMargin);
        int size = (int) Math.min(widthInPoints, heightInPoints);
        return new QrCodeWriterImpl().encode(contents, BarcodeFormat.QR_CODE, size, size, hints);
    }


    public static class QrCodeWriterImpl implements Writer {

        private static final int QUIET_ZONE_SIZE = DEFAULT_MARGIN;

        @Override
        public BitMatrix encode(String contents, BarcodeFormat format, int width, int height) throws WriterException {
            return encode(contents, format, width, height, null);
        }

        public BitMatrix encode(String contents,
                                BarcodeFormat format,
                                int width,
                                int height,
                                Map<EncodeHintType, ?> hints) throws WriterException {

            if (contents.isEmpty()) {
                throw new IllegalArgumentException("Found empty contents");
            }

            if (format != BarcodeFormat.QR_CODE) {
                throw new IllegalArgumentException("Can only encode QR_CODE, but got " + format);
            }

            if (width < 0 || height < 0) {
                throw new IllegalArgumentException("Requested dimensions are too small: " + width + 'x' +
                        height);
            }

            ErrorCorrectionLevel errorCorrectionLevel = ErrorCorrectionLevel.L;
            int quietZone = QUIET_ZONE_SIZE;
            if (hints != null) {
                if (hints.containsKey(EncodeHintType.ERROR_CORRECTION)) {
                    errorCorrectionLevel = ErrorCorrectionLevel.valueOf(hints.get(EncodeHintType.ERROR_CORRECTION).toString());
                }
                if (hints.containsKey(EncodeHintType.MARGIN)) {
                    quietZone = Integer.parseInt(hints.get(EncodeHintType.MARGIN).toString());
                }
            }
            //没有涉及到宽高，仅仅和内容相关，那么我们的内容变成二维码就是这里
            QRCode code = Encoder.encode(contents, errorCorrectionLevel, hints);
            //和宽高、以及刚刚生成的二维码相关，其中还有一个quietZone参数。
            return renderResult(code, width, height, quietZone);
        }

        /**
         * 对 zxing 的 QRCodeWriter 进行扩展, 解决白边过多的问题
         * <p/>
         *
         * @param code
         * @param width
         * @param height
         * @param quietZone 取值 [0, 4]
         * @return
         */
        private BitMatrix renderResult(QRCode code, int width, int height, int quietZone) {
            ByteMatrix matrix = code.getMatrix();
            if (matrix == null) {
                throw new IllegalStateException();
            }

            // xxx 二维码宽高相等, 即 qrWidth == qrHeight
            int inputWidth = matrix.getWidth();
            int inputHeight = matrix.getHeight();
            int qrWidth = inputWidth + (quietZone * 2);
            int qrHeight = inputHeight + (quietZone * 2);

            // 输出尺寸只保留完整模块倍数，避免无法整除的余量集中在右侧和下侧。
            int multiple = Math.max(1, Math.min(width / qrWidth, height / qrHeight));
            int outputWidth = qrWidth * multiple;
            int outputHeight = qrHeight * multiple;
            int leftPadding = quietZone * multiple;
            int topPadding = quietZone * multiple;

            BitMatrix output = new BitMatrix(outputWidth, outputHeight);

            for (int inputY = 0, outputY = topPadding; inputY < inputHeight; inputY++, outputY += multiple) {
                // Write the contents of this row of the barcode
                for (int inputX = 0, outputX = leftPadding; inputX < inputWidth; inputX++, outputX += multiple) {
                    if (matrix.get(inputX, inputY) == 1) {
                        output.setRegion(outputX, outputY, multiple, multiple);
                    }
                }
            }

            return output;
        }
    }
}
