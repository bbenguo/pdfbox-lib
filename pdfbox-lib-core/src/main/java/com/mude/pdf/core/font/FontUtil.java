package com.mude.pdf.core.font;

import com.mude.pdf.core.base.Type;

import java.util.Collection;

public class FontUtil {

    private static final String SEPARATOR = "-";

    public static String makeFontKey(String fontName, Collection<Type.Style> styleCollection) {
        StringBuilder builder = new StringBuilder(fontName);
        if (styleCollection == null || styleCollection.isEmpty()) {
            builder.append(SEPARATOR).append(Type.Style.Regular);
        }
        else {
            styleCollection.forEach(value -> {
                    builder.append(SEPARATOR).append(value);
            });
        }

        return builder.toString();
    }
}
