package com.mude.pdf.core.font;

import java.io.IOException;
import java.io.InputStream;

public interface FontLoader {

    String fontKey();

    String fileName();

    InputStream load() throws IOException;

    default void finished() {}
}
