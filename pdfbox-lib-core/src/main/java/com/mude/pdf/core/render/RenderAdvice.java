package com.mude.pdf.core.render;

import com.mude.pdf.core.base.ViewMode;
import com.mude.pdf.core.meta.Element;
import com.mude.pdf.core.meta.Page;

public interface RenderAdvice {

    boolean accept(Page page, int index);

    boolean accept(Element element);

    boolean acceptWaterMark();

    ViewMode getViewMode();

    default boolean useDefaultValue(Element element) {return true;};
}
