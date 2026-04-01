package com.mude.pdf.core.content;

import com.alibaba.fastjson2.JSONObject;
import com.mude.pdf.core.base.ViewMode;
import com.mude.pdf.core.content.impl.ClasspathResourceContentLoader;
import com.mude.pdf.core.content.impl.FileContentLoader;
import com.mude.pdf.core.content.impl.HttpContentLoader;
import com.mude.pdf.core.meta.Element;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collection;

public class ContentLoaderHelper {

    private static final Collection<LoaderPairItem> LOADER_PAIR_ITEMS = new ArrayList<>();

    public static InputStream load(final Element element, final JSONObject data, ViewMode mode) throws IOException {

        LoaderPairItem loaderPairItem = LOADER_PAIR_ITEMS.stream().filter(item -> item.getMatcher().match(element, data)).findFirst().orElse(null);
        if (loaderPairItem != null) {
            return loaderPairItem.getLoader().load(element, data, mode);
        }

        String content = data.getString(element.getKey());
        if (StringUtils.isBlank(content)) {
            content = element.getContent();
        }
        if (content.startsWith("file:")) {
            return new FileContentLoader().load(content.substring(5));
        }

        if (content.startsWith("http://") || content.startsWith("https://")) {
            return new HttpContentLoader().load(content);
        }

        if (content.startsWith("classpath:")) {
            return new ClasspathResourceContentLoader().load(content.substring(10));
        }

        return InputStream.nullInputStream();
    }

    public static void addContentLoader(ContentLoaderMatcher matcher, ContentLoader loader) {
        LOADER_PAIR_ITEMS.add(new LoaderPairItem(matcher, loader));
    }

    @AllArgsConstructor
    @Data
    public static class LoaderPairItem {
        private ContentLoaderMatcher matcher;
        private ContentLoader loader;
    }
}
