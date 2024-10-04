package cn.iocoder.yudao.module.spider.tools;

import com.github.houbb.opencc4j.util.ZhConverterUtil;
import net.sourceforge.pinyin4j.PinyinHelper;
import net.sourceforge.pinyin4j.format.HanyuPinyinCaseType;
import net.sourceforge.pinyin4j.format.HanyuPinyinOutputFormat;
import net.sourceforge.pinyin4j.format.HanyuPinyinToneType;
import net.sourceforge.pinyin4j.format.HanyuPinyinVCharType;
import net.sourceforge.pinyin4j.format.exception.BadHanyuPinyinOutputFormatCombination;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Entities;
import org.jsoup.select.Elements;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author hy-yfd
 * @date 2024/10/4 17:00
 * 代码说明：采集结果处理部分合集
 * 1。
 */


public class hyResultProcessing {

    public static void main(String[] args) {

        /** 清除html标签内的样式和属性 - 调用示例
         String htmlSource2 = "<p title=\"666\" class=\"fw_dy\">111</p>" +
         "<p class=\"art-img\" style=\"djj\">222</p>" +
         "<p class=\"art-img\" id=\"dyy\">333</p>" +
         "<a dd_name=\"收藏商品\" href=\"lj\">444 </a>" +
         "<h1 class=\"header\"><li class=\"on\">555</li></h1>" +
         "<img class=\"app\" src=\"app.jpg\">";
         Set<String> tagsToClean2 = new HashSet<>(Arrays.asList("p", "a", "h1", "img"));
         // 要删除的属性
         //        Set<String> attributesToRemove = new HashSet<>(Arrays.asList("class", "style", "id", "title", "alt"));
         Set<String> attributesToRemove2 = new HashSet<>(Arrays.asList("class", "style", "id", "alt"));
         // 执行清理
         String cleanedHtml2 = cleanHtml(htmlSource2, tagsToClean2, attributesToRemove2);
         cleanedHtml2 = formatHtml(cleanedHtml2);    // 格式化HTML代码
         System.out.println("清除html标签内的样式和属性:\n" + cleanedHtml2);

         //过滤整个标签 调用示例
         String htmlSource = "<h1>标题</h1><p>这是一个段落。</p><div><p>这个段落也会被清除。</p></div><span>这将被保留。</span>";
         Set<String> tagsToRemove = new HashSet<>(Arrays.asList("div", "span"));
         String cleanedHtml = removeTags(htmlSource, tagsToRemove);
         cleanedHtml = formatHtml(cleanedHtml);    // 格式化HTML代码
         System.out.println("过滤整个标签处理后的 HTML 源码:\n" + cleanedHtml);

         // 清理标签，保留标签里的内容 - 调用示例
         String htmlSource1 = "<h1>标题</h1><p>这是一个段落。</p><div><p>这个段落也会被清除。</p></div><span>这将被保留。</span>";
         Set<String> tagsToRemove1 = new HashSet<>(Arrays.asList("h1", "div"));
         // 执行标签清除但保留内容
         String cleanedHtml1 = removeTagsButKeepContent(htmlSource1, tagsToRemove1);
         cleanedHtml1 = formatHtml(cleanedHtml1);    // 格式化HTML代码
         System.out.println("保留标签里处理后的 HTML 源码:\n" + cleanedHtml1);
         */

        /** 批量替换内容 - 集合参数调用实例代码
         // 原始字符串
         String originalText = "Hello world! This is a test. Please replace test and hello.";
         // 创建一个 Map，存储需要替换的键值对
         Map<String, String> replacements = new HashMap<>();
         replacements.put("Hello", "<<666>>");
         replacements.put("test", "<<666>>");
         replacements.put("hello", "<<666>>");
         String updatedText = replaceText(originalText, replacements);
         System.out.println("处理后的字符串: " + updatedText);
         */

        /** 替换文本 - 单一字段替换，如果需要循环替换，还是需要放在数组中或集合中才方便执行
         String originalText = "Hello, World! Welcome to the World of Java.";
         // 替换规则数组
         String[][] replacements = {
         {"World", "<<666>>"},
         {"Java", "<<666>>"},
         {"Welcome", "<<666>>"}
         };
         // 循环调用多次替换
         String modifiedText = originalText;
         for (String[] replacementPair : replacements) {
         String target = replacementPair[0];        // 要被替换的字符串
         String replacement = replacementPair[1];   // 替换成的字符串

         // 调用 replaceText 方法进行替换
         modifiedText = replaceText(modifiedText, target, replacement);
         }
         // 输出最终替换后的文本
         System.out.println("最终替换后的文本: " + modifiedText);
         */

        /** 简体繁体转换 示例代码
         String traditionalText = "繁體字範例";
         String simplifiedText = "简体字范例";
         // 繁体转简体
         String resultSimplified = convertChinese(traditionalText);
         System.out.println("繁体转简体: " + resultSimplified);
         // 简体转繁体
         String resultTraditional = convertChinese(simplifiedText, true);
         System.out.println("简体转繁体: " + resultTraditional);
         // 创建一个包含繁体中文的输入流（字符串和数据流的转换）
         String traditionalChineseText = "繁體中文";
         InputStream inputStream = new ByteArrayInputStream(traditionalChineseText.getBytes(StandardCharsets.UTF_8));
         // 转换为简体
         String simplifiedTextFromStream = convertChinese(inputStream);
         System.out.println("从输入流转换后的简体文本: " + simplifiedTextFromStream);
         */

        /** 文本转拼音 示例代码
         // 无参数调用，默认首字母大写，无音调，无分隔符。
         String pinyin1 = convertToPinyin("你好");
         System.out.println(pinyin1);  // 输出: NiHao
         // 参数2为 大小写类型，（0：全小写，1：全大写，2：首字母大写）
         String pinyin2 = convertToPinyin("你好", 1);
         System.out.println(pinyin2);  // 输出: NIHAO
         // 参数3为 拼音之间的间隔符
         String pinyin3 = convertToPinyin("你好", 0, ",");
         System.out.println(pinyin3);  // 输出: ni,hao
         // 参数4为 是否输出带音调的拼音（false默认不带，true则带音调，特别注意带音调字符码必须是utf8或者其他支持的字符码）
         String pinyin4 = convertToPinyin("你好", 2, " ", true);
         System.out.println(pinyin4);  // 输出: Nǐ Hǎo
         */


    }


    /***************************************** HTML标签过滤功能 *****************************************/
    /**
     * 清除 HTML 源码中指定标签，但保留标签内的内容
     *
     * @param html 需要处理的 HTML 源码
     * @param tags 需要清除的标签集合
     * @return 处理后的 HTML 源码
     */
    public static String removeTagsButKeepContent(String html, Set<String> tags) {
        Document document = Jsoup.parse(html);
        // 如果没有指定标签，则返回原始 HTML
        if (tags == null || tags.isEmpty()) {
            return html;
        }
        // 清除指定标签但保留其内容
        for (String tag : tags) {
            Elements elements = document.getElementsByTag(tag);
            for (Element element : elements) {
                // 将子元素和文本添加到父元素中，然后移除当前标签
                element.parent().insertChildren(element.siblingIndex(), element.childNodes());
                element.remove(); // 移除标签
            }
        }
        return document.body().html(); // 返回处理后的 HTML 内容
    }

    /**
     * 清除 HTML 源码中指定标签及其内容
     *
     * @param html 需要处理的 HTML 源码
     * @param tags 需要清除的标签集合
     * @return 处理后的 HTML 源码
     */
    public static String removeTags(String html, Set<String> tags) {
        Document document = Jsoup.parse(html);

        // 如果没有指定标签，则返回原始 HTML
        if (tags == null || tags.isEmpty()) {
            return html;
        }

        // 清除指定标签及其内容
        for (String tag : tags) {
            Elements elements = document.getElementsByTag(tag);
            for (Element element : elements) {
                element.remove(); // 移除整个标签及其内容
            }
        }

        return document.body().html(); // 返回处理后的 HTML 内容
    }

    /**
     * 删除 HTML 源码中指定标签的属性，保留内容
     *
     * @param html       需要处理的 HTML 源码
     * @param tags       需要处理的标签集合
     * @param attributes 需要删除的属性集合
     * @return 处理后的 HTML 源码
     */
    public static String cleanHtml(String html, Set<String> tags, Set<String> attributes) {
        Document document = Jsoup.parse(html);
        // 如果没有指定标签，则处理所有标签
        if (tags == null || tags.isEmpty()) {
            tags = new HashSet<>(List.of("a", "tr", "td", "p", "div", "span", "b", "strong", "h1", "h2", "h3", "h4", "h5", "h6", "li", "ul", "dd", "dt", "img"));
        }
        // 处理指定标签
        for (String tag : tags) {
            Elements elements = document.getElementsByTag(tag);
            for (Element element : elements) {
                cleanElement(element, attributes);
            }
        }
        return document.body().html(); // 返回处理后的 HTML 内容
    }

    /**
     * 递归清理元素的属性
     *
     * @param element    需要清理的元素
     * @param attributes 需要删除的属性集合
     */
    private static void cleanElement(Element element, Set<String> attributes) {
        // 如果标签是 img，保留 src 属性
        if ("img".equals(element.tagName()) && attributes != null && !attributes.isEmpty()) {
            attributes.remove("src"); // 保留 src 属性，其他属性删除
        }
        // 删除指定属性
        if (attributes == null || attributes.isEmpty()) {
            element.clearAttributes(); // 删除所有属性
        } else {
            for (String attribute : attributes) {
                element.removeAttr(attribute); // 删除指定属性
            }
        }
        // 递归清理子元素
        for (Element child : element.children()) {
            cleanElement(child, attributes);
        }
    }

    /***************************************** 格式化HTML代码功能 *****************************************/
    /**
     * 格式化 HTML 字符串的方法
     *
     * @param html 要格式化的 HTML 字符串
     * @return 格式化后的 HTML 字符串
     */
    public static String formatHtml(String html) {
        // 1. 使用 Jsoup 解析 HTML 字符串，生成一个 Document 对象，Document 代表整个 HTML 文档结构
        Document document = Jsoup.parse(html);
        // 2. 创建一个 OutputSettings 对象来配置输出格式选项
        Document.OutputSettings settings = new Document.OutputSettings();
        // 3. 设置是否启用格式化输出（pretty print），启用后会对 HTML 进行排版格式化
        settings.prettyPrint(true);  // 启用格式化输出
        // 4. 设置缩进量为 4 个空格（在格式化输出时，每层结构之间的缩进量）
        settings.indentAmount(4);    // 缩进 4 个空格
        // 5. 设置 HTML 实体转义模式，使用基础转义模式（即将特殊字符转换为 HTML 实体，如 & 转换为 &amp;）
        settings.escapeMode(Entities.EscapeMode.base);
        // 6. 将上述的输出设置应用到 Document 对象中，这样在输出 HTML 时会根据这些设置进行格式化
        document.outputSettings(settings);
        // 7. 返回格式化后的 HTML 字符串，使用 outerHtml 方法获取 Document 的完整 HTML 输出
        return document.outerHtml();
    }

    /***************************************** 替换指定文本功能 *****************************************/
    /**
     * 替换文本中的所有匹配字符串
     * Ps：（可循环调用替换，原始替换字段还是需要放在集中或者数组中才方便调用）
     *
     * @param originalText 原始文本
     * @param target       查找的字符串（要被替换的内容）
     * @param replacement  替换成的字符串
     * @return 返回替换后的文本
     */
    public static String replaceText(String originalText, String target, String replacement) {
        // 使用 String.replaceAll() 来替换所有匹配的字符串
        return originalText.replaceAll(target, replacement);
    }

    /***************************************** 批量替换文本功能 *****************************************/
    /**
     * 循环替换文本中的内容
     *
     * @param source       需要被处理的字符串
     * @param replacements 一个Map集合，key是查找的内容，value是需要替换成的内容
     * @return 处理后的字符串
     */
    public static String replaceText(String source, Map<String, String> replacements) {
        // 遍历 Map 集合中的每一对 key-value 进行替换
        for (Map.Entry<String, String> entry : replacements.entrySet()) {
            String key = entry.getKey();       // 查找的内容
            String value = entry.getValue();   // 替换成的内容
            // 使用 replaceAll，支持全局替换
            source = source.replaceAll(key, value);
        }
        return source;  // 返回处理后的字符串
    }

    /***************************************** 简繁体转换功能 *****************************************/
    /**
     * 汉字繁体简体转换
     *
     * @param text          需要转换的文本
     * @param toTraditional 是否转换为繁体，默认 false（繁体转简体），传 true 则简体转繁体
     * @return 转换后的文本
     */
    public static String convertChinese(String text, boolean toTraditional) {
        if (toTraditional) {
            // 简体转繁体
            return ZhConverterUtil.toTraditional(text);
        } else {
            // 繁体转简体
            return ZhConverterUtil.toSimple(text);
        }
    }

    /**
     * 如果不传递参数，则默认繁体转简体
     *
     * @param text 需要转换的文本
     * @return 转换后的文本
     */
    public static String convertChinese(String text) {
        // 默认繁体转简体
        return convertChinese(text, false);
    }

    /**
     * 使用 InputStream 读取文本进行汉字繁体简体转换
     *
     * @param inputStream   输入流
     * @param toTraditional 是否转换为繁体，默认 false（繁体转简体），传 true 则简体转繁体
     * @return 转换后的文本
     */
    public static String convertChinese(InputStream inputStream, boolean toTraditional) {
        if (inputStream == null) {
            return "";  // 输入为空时返回空字符串
        }
        StringBuilder textBuilder = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                textBuilder.append(line);
            }
        } catch (IOException e) {
            e.printStackTrace();  // 捕获异常并打印
        }

        return convertChinese(textBuilder.toString(), toTraditional);
    }

    /**
     * 如果不传递参数，则默认繁体转简体，并使用 InputStream
     *
     * @param inputStream 输入流
     * @return 转换后的文本
     */
    public static String convertChinese(InputStream inputStream) {
        return convertChinese(inputStream, false);  // 默认繁体转简体
    }


    /***************************************** 文本 转 拼音功能 *****************************************/
    /**
     * 将汉字转换为拼音
     *
     * @param chineseText 需要转换的中文文本
     * @param caseType    大小写类型（0：全小写，1：全大写，2：首字母大写）
     * @param separator   拼音之间的间隔符
     * @param withTone    是否输出带音调的拼音
     * @return 转换后的拼音
     */
    public static String convertToPinyin(String chineseText, int caseType, String separator, boolean withTone) {
        if (chineseText == null || chineseText.isEmpty()) {
            return "";
        }

        HanyuPinyinOutputFormat format = new HanyuPinyinOutputFormat();

        // 设置大小写类型
        switch (caseType) {
            case 1:
                format.setCaseType(HanyuPinyinCaseType.UPPERCASE); // 全大写
                break;
            case 2:
                format.setCaseType(HanyuPinyinCaseType.LOWERCASE); // 首字母大写后手动处理
                break;
            default:
                format.setCaseType(HanyuPinyinCaseType.LOWERCASE); // 默认全小写
        }

        // 设置是否带音调
        format.setToneType(withTone ? HanyuPinyinToneType.WITH_TONE_MARK : HanyuPinyinToneType.WITHOUT_TONE);

        // 设置 ü
        format.setVCharType(HanyuPinyinVCharType.WITH_U_UNICODE);

        StringBuilder pinyinBuilder = new StringBuilder();

        for (char c : chineseText.toCharArray()) {
            // 如果是中文字符，进行拼音转换
            try {
                if (Character.toString(c).matches("[\\u4E00-\\u9FA5]")) {
                    String[] pinyinArray = PinyinHelper.toHanyuPinyinStringArray(c, format);
                    if (pinyinArray != null) {
                        String pinyin = pinyinArray[0];

                        // 首字母大写处理
                        if (caseType == 2) {
                            pinyin = pinyin.substring(0, 1).toUpperCase() + pinyin.substring(1);
                        }

                        pinyinBuilder.append(pinyin).append(separator);
                    }
                } else {
                    pinyinBuilder.append(c); // 非汉字字符原样保留
                }
            } catch (BadHanyuPinyinOutputFormatCombination e) {
                e.printStackTrace();
            }
        }

        // 移除最后一个多余的分隔符
        if (pinyinBuilder.length() > 0 && !separator.isEmpty()) {
            pinyinBuilder.setLength(pinyinBuilder.length() - separator.length());
        }

        return pinyinBuilder.toString();
    }

    // 重载方法1：只传递文本，默认首字母大写、无音调、无分隔符
    public static String convertToPinyin(String chineseText) {
        return convertToPinyin(chineseText, 2, "", false); // 默认首字母大写，无音调，无分隔符
    }

    // 重载方法2：传递文本和大小写类型，默认无音调、无分隔符
    public static String convertToPinyin(String chineseText, int caseType) {
        return convertToPinyin(chineseText, caseType, "", false); // 默认无音调，无分隔符
    }

    // 重载方法3：传递文本、大小写类型、分隔符，默认无音调
    public static String convertToPinyin(String chineseText, int caseType, String separator) {
        return convertToPinyin(chineseText, caseType, separator, false); // 默认无音调
    }

    /***************************************** 提取图片 *****************************************/

    /**
     * 提取指定内容（循环提取图片集）
     *
     * @param source       需要被处理的字符串
     * @param startPattern 起始标志
     * @param endPattern   结束标志
     * @return 提取出的内容集合
     */
    public static List<String> extractContentPro(String source, String startPattern, String endPattern) {
        List<String> results = new ArrayList<>();

        // 构建正则表达式，处理起始和结束标志中的模糊匹配
        String startRegex = buildRegex(startPattern);
        String endRegex = buildRegex(endPattern);

        // 编译正则表达式
        Pattern startPatternCompiled = Pattern.compile(startRegex, Pattern.DOTALL);
        Pattern endPatternCompiled = Pattern.compile(endRegex, Pattern.DOTALL);

        // 查找从起始标志到结束标志的部分
        Matcher startMatcher = startPatternCompiled.matcher(source);
        while (startMatcher.find()) {
            int startIndex = startMatcher.end(); // 获取起始匹配的结束位置

            // 从起始位置后的部分开始匹配结束标志
            Matcher endMatcher = endPatternCompiled.matcher(source);
            if (endMatcher.find(startIndex)) {
                int endIndex = endMatcher.start();
                // 提取并保存中间部分
                results.add(source.substring(startIndex, endIndex).trim());
            }
        }
        return results; // 返回提取结果集合
    }

    /**
     * 根据输入的模式构建正则表达式，如果包含(*)，则表示模糊匹配，(*)表示匹配任意字符
     *
     * @param pattern 输入的模式字符串
     * @return 对应的正则表达式字符串
     */
    private static String buildRegex(String pattern) {
        // 将 (*) 替换为匹配任意字符的正则表达式 .*
        return pattern.replace("(*)", ".*?");
    }
}
