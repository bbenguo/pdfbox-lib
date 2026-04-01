package com.mude.pdf.core.meta;

import com.mude.pdf.core.base.Direction;
import com.mude.pdf.core.base.Type;
import lombok.Data;

import java.io.Serializable;
import java.util.List;


@Data
public class Page implements Serializable {

    private String name;

    /**
     * 纸张方向
     */
    private Direction direction;
    /**
     * 纸张类型
     */
    private Type.Page type;

    /**
     * 宽度, mm
     */
    private float width;

    /**
     * 高度, mm
     */
    private float height;

    /**
     * 页边距
     */
    private float top;
    private float right;
    private float bottom;
    private float left;

    private boolean printable;

    private List<Element> elementList;
}
