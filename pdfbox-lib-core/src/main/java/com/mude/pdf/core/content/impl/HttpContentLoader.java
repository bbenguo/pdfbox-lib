package com.mude.pdf.core.content.impl;

import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.stream.Collectors;

public class HttpContentLoader {

    public InputStream load(String url) throws IOException {
        URI uri = URI.create(url);
        // 可能会有非法字符，先进行编码再发起请求
        String[] paths = uri.getPath().split("/");
        String path = Arrays.stream(paths).map(item -> URLEncoder.encode(item, StandardCharsets.UTF_8)).collect(Collectors.joining("/"));
        url = uri.getScheme() + "://" + uri.getHost() + (path.isEmpty() ? "" : "/" + path) + (StringUtils.isBlank(uri.getQuery()) ? "" : "?" + uri.getQuery());
        return new URL(url).openStream();
    }
}
