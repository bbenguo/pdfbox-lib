package com.mude.pdf.core.content;


import com.alibaba.fastjson2.JSONObject;
import com.mude.pdf.core.base.ViewMode;
import com.mude.pdf.core.meta.Element;

import java.io.IOException;
import java.io.InputStream;

public interface ContentLoader {

    InputStream load(Element element, JSONObject data, ViewMode mode) throws IOException;
}
