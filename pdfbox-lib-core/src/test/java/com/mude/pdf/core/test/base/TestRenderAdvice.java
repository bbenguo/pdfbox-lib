package com.mude.pdf.core.test.base;

import com.mude.pdf.core.base.ViewMode;
import com.mude.pdf.core.meta.Element;
import com.mude.pdf.core.meta.Page;
import com.mude.pdf.core.render.RenderAdvice;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class TestRenderAdvice implements RenderAdvice {

    private ViewMode viewMode;

    @Override
    public boolean accept(Page page, int index) {
        return viewMode == ViewMode.Preview || page.isPrintable();
    }

    @Override
    public boolean accept(Element element) {
        return viewMode == ViewMode.Preview || element.isPrintable();
    }

    @Override
    public boolean acceptWaterMark() {
        return viewMode == ViewMode.Preview;
    }

    @Override
    public ViewMode getViewMode() {
        return viewMode;
    }
}
