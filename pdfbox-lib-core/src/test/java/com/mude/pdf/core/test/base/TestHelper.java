package com.mude.pdf.core.test.base;

import com.mude.pdf.core.base.Direction;
import com.mude.pdf.core.base.Type;
import com.mude.pdf.core.meta.*;
import com.mude.pdf.core.util.ColorUtil;
import org.apache.commons.lang3.RandomUtils;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static com.mude.pdf.core.base.Type.Style.Regular;

public class TestHelper {

    public Template makeTestTemplate() {
        return makeTemplate(makeDetail());
    }

    public Template makeTemplate(Page... pages) {
        Template template = new Template();
        template.setName("测试模板");
        template.setCode("test-template-code");
        template.setPageList(Arrays.asList(pages));
        Element waterMark = makeElement("3-1", "classpath:sign.png", Type.Element.Image, 0, 25, 25);
        waterMark.setRotate(45.0f / 180  * 3.14f);
        waterMark.setOpacity(0.07f);
        waterMark.setColor("#303030");
        waterMark.setFontSize(8);
        template.setWaterMark(waterMark);
        return template;
    }

    public Page makeIndex(String backgroundUrl, int index) {
        Page page = new Page();
        page.setLeft(0);
        page.setTop(0);
        page.setRight(0);
        page.setBottom(0);
        page.setDirection(Direction.H);
        page.setType(Type.Page.A4);
        page.setWidth(Type.Page.A4.getWidth());
        page.setHeight(Type.Page.A4.getHeight());
        page.setName("封面");
        page.setPrintable(true);

        Element background = new Element();
        background.setContent(backgroundUrl);
        background.setType(Type.Element.Image);
        background.setPrintable(false);
        Position position = new Position();
        position.setX(0);
        position.setY(0);
        background.setPosition(position);
        background.setWidth(Type.Page.A4.getWidth());
        background.setHeight(Type.Page.A4.getHeight());
        float width = 80;
        float height = 100;
        List<Element> elements = Arrays.asList(
                background,
                makeElement("2", "底图地址", Type.Element.Label, index++, width, height),
                makeElement("2", backgroundUrl, Type.Element.Text, index++, width, height)
        );
        page.setElementList(elements);
        return page;
    }

    public Page makeDetail() {
        Page page = new Page();
        page.setLeft(0);
        page.setTop(0);
        page.setRight(0);
        page.setBottom(0);
        page.setDirection(Direction.V);
        page.setType(Type.Page.A4);
        page.setWidth(Type.Page.A4.getWidth());
        page.setHeight(Type.Page.A4.getHeight());
        page.setName("证书详情");
        page.setPrintable(true);


        int index = 0;
        float width = Type.Page.A4.getWidth() / 2.0f - 10;
        float height = 25;
        List<Element> elements = Arrays.asList(
                makeElement("2", "普通文本", Type.Element.Label, index++, width, height)
                , makeElement("2-1", "普通单行文本012345@cc", Type.Element.Text, index++, width, height)
                , makeElement("2", "多行文本（自动换行）", Type.Element.Label, index++, width, height)
                , makeElement("2-1", "多行文本多行文本多行文本多行文本多行文本多行文本多1234多行文本多行文本多行文本多行文本多行文本多行文本多123456多行文本多行文本多行文本多行文本多行文本多行文本多34234多行文本多行文本多行文本多行文本多行文本多行文本多", Type.Element.Text, index++, width, height)
                , makeElement("2", "长文本（手动换行）", Type.Element.Label, index++, width, height)
                , makeElement("2-1", "多行文本多行文本\n多行文本多行文本多行文本多行文本\n多行文本多行文本多行文本多\n行文本多行文本多行文本多行文本多", Type.Element.Text, index++, width, height)
                , makeElement("3", "二维码", Type.Element.Label, index++, width, height)
                , makeElement("3-1", "http://www.chinajeweler.com/search.shtml?c=CHJ5248139&v=15115581", Type.Element.QR_Code, index++, width, height)
                , makeElement("3", "条形码", Type.Element.Label, index++, width, height)
                , makeElement("3-1", "S-SFR0589", Type.Element.Bar_Code, index++, width, height)
                , makeElement("3", "横线", Type.Element.Label, index++, width, height)
                , makeElement("3-1", "Line", Type.Element.Line, index++, width, height)
                , makeElement("3", "签名（本地图片）", Type.Element.Label, index++, width, height)
                , makeElement("3-1", "classpath:sign.png", Type.Element.Image, index++, width, height)
                , makeElement("3", "网络图片", Type.Element.Label, index++, width, height)
                , makeElement("3-1", "https://nimg.ws.126.net/?url=http%3A%2F%2Fcms-bucket.ws.126.net%2F2024%2F1217%2F6d41cd9cp00somavh001qc000fd0099c.png&thumbnail=660x2147483647&quality=80&type=jpg", Type.Element.Image, index++, width, height)
                , makeElement("3", "网络图片地址", Type.Element.Label, index++, width, height)
                , makeElement("3-1", "https://nimg.ws.126.net/?url=http%3A%2F%2Fcms-bucket.ws.126.net%2F2024%2F1217%2F6d41cd9cp00somavh001qc000fd0099c.png&thumbnail=660x2147483647&quality=80&type=jpg", Type.Element.Text, index++, width, height)
                , makeElement("3", "SVG矢量图形", Type.Element.Label, index++, width, height)
//                , makeElement("3-1", "data:image/svg+xml;charset=utf-8,%3C%3Fxml%20version%3D%221.0%22%20encoding%3D%22UTF-8%22%3F%3E%0A%3Csvg%20width%3D%22100%22%20height%3D%22100%22%20viewBox%3D%220%200%20100%20100%22%20xmlns%3D%22http%3A%2F%2Fwww.w3.org%2F2000%2Fsvg%22%3E%0A%20%20%3Ccircle%20cx%3D%2250%22%20cy%3D%2250%22%20r%3D%2248%22%20fill%3D%22none%22%20stroke%3D%22%23d32f2f%22%20stroke-width%3D%224%22%2F%3E%0A%20%20%3Cpolygon%20points%3D%2250%2C25%2053%2C35%2065%2C35%2056%2C42%2059%2C52%2050%2C45%2041%2C52%2044%2C42%2035%2C35%2047%2C35%22%20fill%3D%22%23d32f2f%22%2F%3E%0A%20%20%3Ctext%20x%3D%2250%22%20y%3D%2266%22%20font-size%3D%228%22%20fill%3D%22%23d32f2f%22%20text-anchor%3D%22middle%22%3Exx%E5%85%AC%E5%8F%B8%E5%8D%B0%E7%AB%A0(%E7%A4%BA%E4%BE%8B)%3C%2Ftext%3E%0A%3C%2Fsvg%3E",
//                        Type.Element.SVG, index++, width, height)
                , makeElement("3-1", "data:image/svg+xml;charset=utf-8,%3C%3Fxml%20version%3D%221.0%22%20encoding%3D%22UTF-8%22%3F%3E%0A%3Csvg%20width%3D%22100%22%20height%3D%22100%22%20viewBox%3D%220%200%20100%20100%22%20xmlns%3D%22http%3A%2F%2Fwww.w3.org%2F2000%2Fsvg%22%3E%0A%20%20%3Ccircle%20cx%3D%2250%22%20cy%3D%2250%22%20r%3D%2248%22%20fill%3D%22none%22%20stroke%3D%22%23d32f2f%22%20stroke-width%3D%224%22%2F%3E%0A%20%20%3Cpath%20id%3D%22arcPath%22%20d%3D%22M%2015%2050%20A%2035%2035%200%200%201%2085%2050%22%20fill%3D%22none%22%2F%3E%0A%20%20%3Ctext%20font-size%3D%227%22%20fill%3D%22%23d32f2f%22%20text-anchor%3D%22middle%22%3E%0A%20%20%20%20%3CtextPath%20href%3D%22%23arcPath%22%20startOffset%3D%2250%25%22%3E%E5%9B%BD%E5%AE%B6%E7%8F%A0%E5%AE%9D%E7%8E%89%E7%9F%B3%E9%A6%96%E9%A5%B0%E6%A3%80%E9%AA%8C%E9%9B%86%E5%9B%A2%E6%9C%89%E9%99%90%E5%85%AC%E5%8F%B8%3C%2FtextPath%3E%0A%20%20%3C%2Ftext%3E%0A%20%20%3Cpolygon%20points%3D%2250%2C30%2055%2C45%2070%2C45%2058%2C55%2063%2C70%2050%2C60%2037%2C70%2042%2C55%2030%2C45%2045%2C45%22%20fill%3D%22%23d32f2f%22%2F%3E%0A%20%20%3Ctext%20x%3D%2250%22%20y%3D%2278%22%20font-size%3D%229%22%20fill%3D%22%23d32f2f%22%20text-anchor%3D%22middle%22%3E%E6%A3%80%E9%AA%8C%E6%A3%80%E6%B5%8B%E4%B8%93%E7%94%A8%E7%AB%A0%3C%2Ftext%3E%0A%20%20%3Ctext%20x%3D%2250%22%20y%3D%2288%22%20font-size%3D%227%22%20fill%3D%22%23d32f2f%22%20text-anchor%3D%22middle%22%3E(%E6%A0%B7%E7%AB%A0)%3C%2Ftext%3E%0A%3C%2Fsvg%3E",
                        Type.Element.SVG, index++, width, height)
                , makeElement("3", "Checkbox", Type.Element.Label, index++, width, height)
                , makeElement("3-1", "", Type.Element.Checkbox, index++, width, height)

        );
        page.setElementList(elements);
        return page;
    }

    public Element makeElement(String key, String defaultPrompt, Type.Element type, int index, float width, float height) {
        Element element = new Element();
        element.setKey(key);
        element.setName(key);
        Position position = new Position();
        position.setX(10 + index % 2 * width);
        position.setY(10 + index / 2 * height);
        element.setPosition(position);
        element.setWidth(width);
        element.setHeight(height);
        if (type == Type.Element.Line) {
            element.setHeight(0.25f);
            position.setY(position.getY() + height / 2);
        }
        else if (type == Type.Element.Checkbox) {
            float checkboxSize = Math.min(width, height) / 4.0f;
            element.setWidth(checkboxSize);
            element.setHeight(checkboxSize);
            position.setX(position.getX() + (width - checkboxSize) / 2.0f);
            position.setY(position.getY() + (height - checkboxSize) / 2.0f);
        }
        element.setFontName(index % 3 == 0 ? "OPPO_Sans" : "Source_Serial");
        element.setFontStyle(List.of(Regular));
        element.setFontSize(18);
        element.setContent(defaultPrompt);
        element.setType(type);
        FontResizeSetting resizeSetting = new FontResizeSetting();
        resizeSetting.setMin(2);
        resizeSetting.setFit(Type .FitPriority.Resize);
        resizeSetting.setMax(22);
        element.setDynamicFontSize(resizeSetting);
        element.setPrintable(true);
        element.setAlignment(type == Type.Element.Label ? Type.Align.Right : Type.Align.Left);
        element.setColor(ColorUtil.getColor(RandomUtils.secure().randomFloat(0.1f, 0.5f), RandomUtils.secure().randomFloat(0.1f, 0.5f), RandomUtils.secure().randomFloat(0.25f, 0.6f)));
        return element;
    }

    public String generateFileName(String prefix, String typeName) {
        SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmmss_" + RandomUtils.secure().randomLong());
        return String.format("%s.%s.%s", prefix, format.format(new Date()), typeName);
    }
}
