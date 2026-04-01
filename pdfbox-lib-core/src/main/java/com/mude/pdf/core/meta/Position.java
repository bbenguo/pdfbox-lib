package com.mude.pdf.core.meta;

import lombok.Data;

import java.io.Serializable;

@Data
public class Position implements Serializable {

    /**
     * 坐标, mm
     */
    private float x;
    private float y;
}
