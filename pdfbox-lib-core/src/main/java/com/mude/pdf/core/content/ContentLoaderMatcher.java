package com.mude.pdf.core.content;

import com.alibaba.fastjson2.JSONObject;
import com.mude.pdf.core.meta.Element;

public interface ContentLoaderMatcher {

    boolean match(Element element, JSONObject data);
}
