package com.mude.pdf.core.test;


import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONWriter;
import com.mude.pdf.core.meta.Template;
import com.mude.pdf.core.test.base.TestHelper;
import org.junit.jupiter.api.Test;


public class TemplateOnJsonTest {

    private final TestHelper testHelper = new TestHelper();

    @Test
    public void convertToJson() {
        Template template = testHelper.makeTestTemplate();
        System.out.println(JSON.toJSONString(template, JSONWriter.Feature.PrettyFormat));
    }

    @Test
    public void convertToObject() {
        Template template = testHelper.makeTestTemplate();
        String jsonValue = JSON.toJSONString(template, JSONWriter.Feature.PrettyFormat);

        Template templateFromJson = JSON.parseObject(jsonValue, Template.class);
        System.out.println(templateFromJson);
    }

}
