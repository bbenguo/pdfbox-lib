package com.mude.pdf.core.content.impl;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

public class FileContentLoader {

    public InputStream load(String path) throws IOException {
        return new FileInputStream(path);
    }
}
