package com.mude.pdf.core.meta;

import com.mude.pdf.core.base.Type;
import lombok.Data;

import java.io.Serializable;

@Data
public class FontResizeSetting implements Serializable {

    private float min;
    private float max;
    private Type.FitPriority fit;
}
