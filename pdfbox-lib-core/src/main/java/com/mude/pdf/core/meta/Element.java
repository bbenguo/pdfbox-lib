package com.mude.pdf.core.meta;

import com.mude.pdf.core.base.Direction;
import com.mude.pdf.core.base.Type;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class Element implements Serializable {

    /**
     * 类型
     */
    private Type.Element type;

    /**
     * 坐标
     */
    private Position position;

    /**
     * 尺寸, mm
     */
    private float width;
    private float height;

    /**
     * 旋转角度
     */
    private float rotate;

    /**
     * 可见度
     */
    private float opacity;

    /**
     * 样式
     */
    private Type.Align alignment;

    private int fontSize;
    /**
     * 行间距，使用字号的倍数表示。未设置时默认为 1.5。
     */
    private Float lineSpacing;
    /**
     * 字间距，单位为 pt。未设置时默认为 0。
     */
    private Float letterSpacing;
    private String fontName;
    private List<Type.Style> fontStyle;
    private FontResizeSetting dynamicFontSize;

    private String content;

    private String key;
    private String name;

    private String color;
    private String backgroundColor;

    /**
     * 二维码纠错等级和静区宽度（模块数）。
     */
    private Type.ErrorCorrectionLevel errorCorrectionLevel;
    private Integer margin;


    private boolean printable;

    private Direction direction;



}
