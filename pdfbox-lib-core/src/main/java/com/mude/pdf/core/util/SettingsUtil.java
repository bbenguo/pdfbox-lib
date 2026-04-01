package com.mude.pdf.core.util;

import java.io.File;

public class SettingsUtil {

    private static String CACHE_DIR_NAME = "tmp";

    public static String getSystemCacheDir() {
        return System.getProperty("user.home") + File.separator + CACHE_DIR_NAME + File.separator;
    }

    public static String getCacheDirPath(String dir) {
        return getSystemCacheDir() +  dir + File.separator;
    }

    public static void setSystemCacheDirName(String value) {
        CACHE_DIR_NAME = value;
    }
}
