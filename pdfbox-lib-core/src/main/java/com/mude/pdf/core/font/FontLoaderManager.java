package com.mude.pdf.core.font;

import com.mude.pdf.core.util.SettingsUtil;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.io.IOUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

@Slf4j
public class FontLoaderManager {

    private FontLoaderManager() {}

    private static final String FONT_CACHE_DIR = "fonts";

    @Getter
    private static final FontLoaderManager instance = new FontLoaderManager();

    private final BlockingQueue<FontLoader> queue = new LinkedBlockingQueue<>(16);

    private final Map<String, File> fontMap = new HashMap<>();

    private boolean initFlag = false;
    private boolean shutFlag = false;

    public File getFontFile(String fontName) {
        return fontMap.get(fontName);
    }

    public void addLoader(FontLoader loader) {
        if (!initFlag) {
            synchronized (this) {
                if (!initFlag) {
                    init();
                    initFlag = true;
                }
            }
        }
        boolean offer = queue.offer(loader);
        log.info("add loader for font: {}, result:{}", loader.fontKey(), offer);
    }

    protected void applyLoader(FontLoader loader) throws IOException {
        String path = getCacheDirPath() + loader.fileName();
        File file = new File(path);
        if (file.exists()) {
            // 文件已存在
            fontMap.put(loader.fontKey(), file);
            return;
        }
        try (InputStream inputStream = loader.load()) {
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            long copied = IOUtils.copy(inputStream, fileOutputStream);
            log.info("load font:{}, size:{}, file:{}", loader.fileName(), copied, path);
            IOUtils.closeQuietly(fileOutputStream);
            fontMap.put(loader.fontKey(), file);
        }
    }

    public void init() {
        new Thread(() -> {
            while (!shutFlag) {
                try {
                    FontLoader loader = queue.poll(3, TimeUnit.SECONDS);
                    if (loader != null) {
                        applyLoader(loader);
                        loader.finished();
                    }
                } catch (Throwable e) {
                    // do nothing
                    log.error("execute font load failed. ", e);
                }
            }
        }, "font-loader-thread").start();

        File tmpDir = new File(getCacheDirPath());
        boolean mkDirs = tmpDir.mkdirs();
        log.info("make dirs result: {}", mkDirs);
    }

    public void shutdown() {
        shutFlag = true;
        queue.clear();
    }

    public String getCacheDirPath() {
        return SettingsUtil.getCacheDirPath(FONT_CACHE_DIR);
    }
}
