package com.mude.pdf.core.base;

import lombok.Getter;

public interface Type {


    /**
     * 纸张类型
     **/
    enum Page {
        A3(297, 420),
        A4(210, 297),
        B5(176, 250);
        @Getter
        private final float width;
        @Getter
        private final float height;

        Page(float width, float height) {
            this.width = width;
            this.height = height;
        }
    }

    /**
     * 元素类型
     */
    enum Element {Label, Line, Rectangle, Text, QR_Code, Bar_Code, Image, SVG, Checkbox, Water_Mark}

    /**
     * 对齐方式
     */
    enum Align {Left, Center, Right}

    /**
     * 样式
     */
    enum Style {Regular, Bold, Under_Line, Italic}

    /**
     * 缩放模式
     */
    enum ResizeMode {Ratio, Width, Height, Width_Height}

    enum FitPriority {
        /** 换行优先 **/
        Newline,
        vertical,
        /** 缩放优先 **/
        Resize,
        horizontal
    }

    /**
     * 二维码纠错等级。
     */
    enum ErrorCorrectionLevel {L, M, Q, H}
}
