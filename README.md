# pdfbox-lib

`pdfbox-lib` 是基于 Apache PDFBox 的 Java 模板渲染库。它使用结构化的 `Template`、`Page` 和 `Element` 描述文档，将业务数据填充到文字、图片、二维码、条形码等元素中，输出 PDF，并可继续转换为图片。

模板统一使用毫米（mm）作为尺寸和坐标单位，坐标原点位于页面左上角，X 轴向右，Y 轴向下，适合证书、标签、礼卡、票据和打印材料等固定版式场景。

`pdfbox-lib` 负责模板到 PDF/图片的渲染，不直接选择操作系统打印机。纸张、方向、进纸盒、单双面、内容在大纸张中的放置位置和硬件进度，应由调用方结合 Java Print Service 或打印机厂商 SDK 处理。

## 功能

- 支持多页模板及自定义页面尺寸。
- 支持预览、打印两种渲染模式。
- 支持文字、标签、横线、矩形、图片、SVG、二维码、条形码和复选框元素。
- 支持按元素 `key` 从业务 JSON 中动态取值，并在无值时使用元素默认内容。
- 支持文字对齐、字号、字体样式、行间距、字间距、自动缩放和自动换行。
- 支持本地文件、Classpath 和 HTTP(S) 图片。
- 支持二维码前景色和背景色；从 `1.2.2` 开始，二维码默认白色背景，静区 `MARGIN` 默认为 `1`。
- 支持 PDF 转分页图片，以及将多页图片按列合并。
- 支持自定义字体加载器、内容加载器和渲染过滤策略。

## 模块

| 模块 | 说明 |
| --- | --- |
| `pdfbox-lib-core` | 模板模型、元素渲染、PDF 输出、PDF 转图片等核心能力 |
| `pdfbox-lib-autoconfiguration` | 自动配置扩展预留模块 |
| `pdfbox-lib-example` | 示例预留模块 |

## 环境要求

- JDK 11 或更高版本
- Maven 3.8 或更高版本

## 引入依赖

```xml
<dependency>
    <groupId>io.github.bbenguo</groupId>
    <artifactId>pdfbox-lib-core</artifactId>
    <version>1.2.4</version>
</dependency>
```

如果目标版本尚未发布到 Maven Central，可以先从源码安装到本地仓库：

```bash
git clone https://github.com/bbenguo/pdfbox-lib.git
cd pdfbox-lib
git switch 1.2.4
mvn -pl pdfbox-lib-core -am install
```

## 快速开始

下面的示例创建一张 `85.6 x 54 mm` 的礼卡页面，绘制背景矩形和二维码，并使用业务数据中的 `qrCode` 替换二维码默认内容。

```java
import com.alibaba.fastjson2.JSONObject;
import com.mude.pdf.core.base.Direction;
import com.mude.pdf.core.base.Type;
import com.mude.pdf.core.base.ViewMode;
import com.mude.pdf.core.meta.Element;
import com.mude.pdf.core.meta.Page;
import com.mude.pdf.core.meta.Position;
import com.mude.pdf.core.meta.Template;
import com.mude.pdf.core.render.PdfFileRender;
import com.mude.pdf.core.render.RenderAdvice;

import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class GiftCardExample {

    public static void main(String[] args) throws Exception {
        Element background = element(Type.Element.Rectangle, 0, 0, 85.6f, 54.0f);
        background.setName("背景");
        background.setColor("#123B2A");

        Element qrCode = element(Type.Element.QR_Code, 60.0f, 28.0f, 20.0f, 20.0f);
        qrCode.setName("礼卡二维码");
        qrCode.setKey("qrCode");
        qrCode.setContent("https://example.com");
        qrCode.setColor("#111111");
        qrCode.setBackgroundColor("#FFFFFF");

        Page page = new Page();
        page.setName("礼卡正面");
        page.setDirection(Direction.H);
        page.setWidth(85.6f);
        page.setHeight(54.0f);
        page.setPrintable(true);
        // 列表靠前的元素先绘制，后面的元素覆盖在上方。
        page.setElementList(List.of(background, qrCode));

        Template template = new Template();
        template.setName("礼卡模板");
        template.setCode("gift-card-demo");
        template.setPageList(List.of(page));

        JSONObject data = new JSONObject();
        data.put("qrCode", "https://example.com/cards/202600000000000001");

        try (OutputStream output = Files.newOutputStream(Path.of("gift-card.pdf"))) {
            PdfFileRender.RenderResult result = PdfFileRender.getInstance()
                    .rend(template, data, output, PRINT_ADVICE);
            System.out.println("pages=" + result.getPageCount());
        }
    }

    private static Element element(
            Type.Element type,
            float x,
            float y,
            float width,
            float height
    ) {
        Position position = new Position();
        position.setX(x);
        position.setY(y);

        Element element = new Element();
        element.setType(type);
        element.setPosition(position);
        element.setWidth(width);
        element.setHeight(height);
        element.setOpacity(1.0f);
        element.setPrintable(true);
        return element;
    }

    private static final RenderAdvice PRINT_ADVICE = new RenderAdvice() {
        @Override
        public boolean accept(Page page, int index) {
            return page.isPrintable();
        }

        @Override
        public boolean accept(Element element) {
            return element.isPrintable();
        }

        @Override
        public boolean acceptWaterMark() {
            return false;
        }

        @Override
        public ViewMode getViewMode() {
            return ViewMode.Print;
        }
    };
}
```

`PdfFileRender.RenderResult#getElementResultList()` 会返回每个元素的渲染结果。生产系统应检查其中 `success=false` 的记录并保存错误信息，避免静默生成内容不完整的文件。

## 模板结构

### Template

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `name` | `String` | 模板名称 |
| `code` | `String` | 模板编码 |
| `pageList` | `List<Page>` | 模板页面，按列表顺序输出 |
| `waterMark` | `Element` | 水印预留字段；当前核心渲染流程未启用水印输出 |

### Page

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `name` | `String` | 页面名称 |
| `direction` | `H / V` | 横版或竖版 |
| `type` | `A3 / A4 / B5` | 预定义纸张类型，可选 |
| `width`、`height` | `float` | 页面尺寸，单位 mm |
| `top`、`right`、`bottom`、`left` | `float` | 页边距预留字段，单位 mm；当前不会自动缩小绘图区 |
| `printable` | `boolean` | 是否允许打印策略选中此页 |
| `elementList` | `List<Element>` | 页面元素，按列表顺序逐个绘制 |

页面实际尺寸由 `width` 和 `height` 决定。元素列表靠前的内容位于底层，靠后的内容覆盖在上方。

### Element

| 字段 | 说明 |
| --- | --- |
| `type` | 元素类型，见下方元素类型表 |
| `position.x`、`position.y` | 元素左上角坐标，单位 mm |
| `width`、`height` | 元素尺寸，单位 mm |
| `key` | 从业务 `JSONObject` 中取值的键 |
| `content` | 未取得业务值时使用的默认内容 |
| `name` | 元素名称，用于错误定位 |
| `color` | 前景色，建议使用 `#RRGGBB` |
| `backgroundColor` | 背景色，目前主要用于二维码 |
| `errorCorrectionLevel` | 二维码纠错等级：`L`、`M`、`Q`、`H` |
| `margin` | 二维码静区宽度，单位为二维码模块 |
| `fontName`、`fontSize` | 字体键和字号 |
| `lineSpacing` | 行间距，使用字号倍数表示，默认 `1.5` |
| `letterSpacing` | 字间距，单位 pt，默认 `0`；会参与换行、缩放和对齐计算 |
| `fontStyle` | `Regular`、`Bold`、`Under_Line`、`Italic`，用于组成字体加载键 |
| `alignment` | `Left`、`Center`、`Right` |
| `dynamicFontSize` | 动态字号范围和适配策略 |
| `rotate` | 旋转角度；具体单位以对应渲染器为准 |
| `opacity` | 透明度预留属性，是否生效取决于具体渲染器 |
| `printable` | 是否允许打印策略选中此元素 |

## 元素类型

| 类型 | 用途 | 主要属性 |
| --- | --- | --- |
| `Text` | 动态或默认文字 | `key`、`content`、字体、字号、行间距、字间距、颜色、对齐、动态字号 |
| `Label` | 标签文字 | 与文字元素类似 |
| `Line` | 横线 | 尺寸、颜色、旋转角度 |
| `Rectangle` | 实心矩形 | 位置、尺寸、颜色 |
| `Image` | 位图 | `key` 或 `content`、位置、尺寸 |
| `SVG` | SVG 矢量内容 | `content`、位置、尺寸 |
| `QR_Code` | 二维码 | `key`、`content`、前景色、背景色 |
| `Bar_Code` | 条形码 | `key`、`content`、颜色 |
| `Checkbox` | 复选框 | `key`、位置、尺寸 |

## 动态数据

元素渲染时会优先读取 `data[element.key]`。当值为空时，使用 `element.content`：

```java
element.setKey("orderCode");
element.setContent("000000000000000000");

JSONObject data = new JSONObject();
data.put("orderCode", "261 234 567\n890 123 456");
```

同一份模板可以通过传入不同的业务数据批量生成文件，无需修改模板本身。

## 二维码

```java
Element qrCode = element(Type.Element.QR_Code, 10, 10, 25, 25);
qrCode.setKey("qrCode");
qrCode.setColor("#101010");
qrCode.setBackgroundColor("#F8F2DF");
qrCode.setErrorCorrectionLevel(Type.ErrorCorrectionLevel.M);
qrCode.setMargin(2);
```

- `color` 是二维码模块颜色，默认 `#000000`。
- `backgroundColor` 是完整二维码画布背景色，默认 `#FFFFFF`。
- 支持 `#RGB`、`#RRGGBB` 和 `#RRGGBBAA` 格式；非法颜色会回退为默认黑白色。
- 从 `1.2.2` 开始，ZXing `EncodeHintType.MARGIN` 默认为 `1`。
- `errorCorrectionLevel` 和 `margin` 可在模板元素中配置；旧模板缺少字段时分别使用 `L` 和 `1`。
- 为保证扫码稳定性，前景色和背景色应保持足够对比度，不建议使用透明背景或低对比度配色。

## 图片来源

图片元素的动态值或默认内容支持以下格式：

```text
file:/data/images/card.png
classpath:images/card.png
https://example.com/images/card.png
```

可以通过 `ContentLoaderHelper.addContentLoader(...)` 注册自定义匹配器和加载器，例如从对象存储、数据库或受鉴权的内部接口读取内容。

网络图片由渲染进程主动访问。业务系统应自行设置网络出口、超时、地址白名单和文件大小限制，避免服务端请求伪造及超大文件占用内存。

## 字体

文字渲染前必须通过 `FontLoaderManager` 注册模板中使用的字体键：

```java
FontLoaderManager.getInstance().addLoader(new FontLoader() {
    @Override
    public String fontKey() {
        return "SourceHanSerifSC-Regular";
    }

    @Override
    public String fileName() {
        return "SourceHanSerifSC-Regular.ttf";
    }

    @Override
    public InputStream load() {
        return getClass().getClassLoader()
                .getResourceAsStream("fonts/SourceHanSerifSC-Regular.ttf");
    }
});
```

渲染器会用 `fontName + "-" + fontStyle` 生成字体加载键。比如 `fontName=SourceHanSerifSC` 且样式为 `Regular` 时，对应的 `FontLoader#fontKey()` 应为 `SourceHanSerifSC-Regular`。字体加载在后台线程执行，应用应在启动阶段提前注册，并在开始处理渲染任务前确认字体已经加载完成。默认字体缓存目录为 `${user.home}/tmp/fonts/`，可通过 `SettingsUtil.setSystemCacheDirName(...)` 修改根目录名称。

## PDF 转图片

```java
import org.apache.pdfbox.io.RandomAccessReadBufferedFile;

PdfToImageConvertor convertor = new PdfToImageConvertor();
List<BufferedImage> images = convertor.convert(
        new RandomAccessReadBufferedFile("gift-card.pdf")
);
```

也可以实现 `PageConvertCallback`，将每一页直接写入指定输出流，避免在内存中长期保存全部页面图片。

## 发送到打印机

模板生成的 PDF 页面保持模板原始尺寸。需要把礼卡打印到 A4 左上角时，调用方应使用目标打印机和纸张生成 `PageFormat`，再使用 `PDFPrintable` 的原始尺寸、非居中模式：

```java
PDFPrintable printable = new PDFPrintable(
        document,
        Scaling.ACTUAL_SIZE,
        false,
        0,
        false
);
```

最后一个参数 `center=false` 表示从 `PageFormat` 的可打印区域左上角绘制。打印机硬件边距、纸张方向和介质规格仍以驱动返回的数据为准；不要为了贴近物理纸边而绕过驱动声明的可打印区域。

## 渲染策略

`RenderAdvice` 用于控制：

- 当前页面是否参与渲染。
- 当前元素是否参与渲染。
- 当前为 `Preview` 还是 `Print` 模式。
- 元素无业务数据时是否允许使用默认值。

`RenderAdvice` 仍保留 `acceptWaterMark()` 接口，但当前核心渲染流程没有启用水印输出。

业务系统可以利用它隐藏仅用于编辑定位的元素，或区分预览稿与正式打印稿。

## 调试

开启元素边界框后，可以快速检查模板坐标和尺寸：

```java
System.setProperty("user.print-rect", "true");
```

该选项只建议用于开发和模板调试，不应开启在正式打印文件中。

## 构建与测试

```bash
mvn test
```

只测试核心模块：

```bash
mvn -pl pdfbox-lib-core -am test
```

安装到本地 Maven 仓库：

```bash
mvn -pl pdfbox-lib-core -am install
```

## 版本说明

### 1.2.4

- 文字与标签元素支持配置行间距，使用字号倍数表示，默认值为 `1.5`。
- 文字与标签元素支持配置字间距，单位为 pt，默认值为 `0`。
- 字间距统一参与文本测量、自动换行、动态缩放和对齐计算，使编辑器预览与最终 PDF 排版保持一致。
- Maven 模块版本统一升级为 `1.2.4`。

### 1.2.3

- 修复二维码有效模块在背景区域内上下、左右不居中的问题。
- 二维码矩阵严格使用完整模块倍数输出，保证四周静区宽度一致。
- 二维码纠错等级支持模板配置，默认值保持为 `L`。
- 二维码静区宽度支持模板配置，默认值保持为 `1`。

### 1.2.2

- 二维码支持背景色。
- 二维码默认使用白色背景、黑色前景。
- 二维码静区 `MARGIN` 默认调整为 `1`。
- 增加二维码颜色校验及对应测试。

## License

Apache License 2.0。
