package com.mude.pdf.core.font;

import lombok.extern.slf4j.Slf4j;
import org.apache.fontbox.ttf.OTFParser;
import org.apache.fontbox.ttf.OpenTypeFont;
import org.apache.pdfbox.io.RandomAccessReadBufferedFile;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class FontManager {

    private final PDDocument document;

    private final Map<String, PDFont> fontMap = new HashMap<>();


    public FontManager(PDDocument document) {
        this.document = document;
    }

    public PDFont getFont(String fontKey) throws IOException {
        PDFont font = fontMap.get(fontKey);
        if (font != null) {
            return font;
        }
        synchronized (this) {
            font = fontMap.get(fontKey);
            if (font != null) {
                return font;
            }
            init(fontKey);
        }
        return fontMap.get(fontKey);
    }

    private void init(String fontKey) throws IOException {
        File fontFile = FontLoaderManager.getInstance().getFontFile(fontKey);
        if (fontFile == null) {
            log.error("can't find file for font: {}", fontKey);
            return;
        }

        PDFont loadedFont = PDType0Font.load(document, fontFile);
        fontMap.put(fontKey, loadedFont);
    }
}
