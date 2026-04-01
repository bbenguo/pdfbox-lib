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
    private String fontName;
    private List<Type.Style> fontStyle;
    private FontResizeSetting dynamicFontSize;

    private String content;

    private String key;
    private String name;

    private String color;
    private String backgroundColor;


    private boolean printable;

    private Direction direction;



}
