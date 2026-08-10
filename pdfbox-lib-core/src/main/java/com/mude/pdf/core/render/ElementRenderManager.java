package com.mude.pdf.core.render;

import com.mude.pdf.core.base.Type;
import com.mude.pdf.core.render.impl.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ElementRenderManager {

    private ElementRenderManager() {}

    private static final Map<Type.Element, ElementRender> RENDER_MAP = new ConcurrentHashMap<>();

    static {
        RENDER_MAP.put(Type.Element.Text, new TextElementRenderImpl());
        RENDER_MAP.put(Type.Element.Label, new LabelElementRenderImpl());
        RENDER_MAP.put(Type.Element.QR_Code, new QrCodeElementRenderImpl());
        RENDER_MAP.put(Type.Element.Bar_Code, new BarCodeElementRenderImpl());
        RENDER_MAP.put(Type.Element.Line, new LineElementRenderImpl());
        RENDER_MAP.put(Type.Element.Rectangle, new RectangleElementRenderImpl());
        RENDER_MAP.put(Type.Element.Image, new ImageElementRenderImpl());
        RENDER_MAP.put(Type.Element.SVG, new SvgElementRenderImpl());
        RENDER_MAP.put(Type.Element.Checkbox, new CheckboxElementRenderImpl());
    }

    public static ElementRender getRender(Type.Element elementType) {
        ElementRender render = RENDER_MAP.get(elementType);
        if (render != null) {
            return render;
        }
        throw new RuntimeException("un-supported element type: " + elementType);
    }
}
