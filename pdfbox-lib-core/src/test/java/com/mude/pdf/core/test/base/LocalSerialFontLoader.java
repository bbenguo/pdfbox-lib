package com.mude.pdf.core.test.base;

import com.mude.pdf.core.font.FontLoader;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

public class LocalSerialFontLoader implements FontLoader {
    @Override
    public String fontKey() {
        return "Source_Serial-Regular";
    }

    @Override
    public String fileName() {
        return "SourceHanSerifSC-Regular.ttf";
    }

    @Override
    public InputStream load() throws IOException {
        String path = "/Users/baibenguo/font/SourceHanSerifSC-Regular.ttf";
        return new FileInputStream(path);
    }
}
