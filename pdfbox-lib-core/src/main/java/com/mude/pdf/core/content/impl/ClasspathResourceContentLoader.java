package com.mude.pdf.core.content.impl;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;

public class ClasspathResourceContentLoader {
    public InputStream load(String path) throws IOException {
        URL resource = this.getClass().getClassLoader().getResource(path);
        return resource.openStream();
    }
}
