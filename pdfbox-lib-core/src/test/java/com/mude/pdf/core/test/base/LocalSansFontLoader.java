package com.mude.pdf.core.test.base;

import com.mude.pdf.core.font.FontLoader;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

public class LocalSansFontLoader implements FontLoader {
    @Override
    public String fontKey() {
        return "OPPO_Sans-Regular";
    }

    @Override
    public String fileName() {
        return "HarmonyOS_SansSC_Regular.ttf";
    }

    @Override
    public InputStream load() throws IOException {
        String path = "/Users/baibenguo/font/HarmonyOS_SansSC_Regular.ttf";
        return new FileInputStream(path);
    }
}
