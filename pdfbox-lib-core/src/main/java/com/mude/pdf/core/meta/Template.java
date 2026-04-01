package com.mude.pdf.core.meta;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class Template implements Serializable {

    private String name;
    private String code;

    private List<Page> pageList;

    /**
     * 水印
     */
    private Element waterMark;
}
