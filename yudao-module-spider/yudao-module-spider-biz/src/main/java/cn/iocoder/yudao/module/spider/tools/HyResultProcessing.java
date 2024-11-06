package cn.iocoder.yudao.module.spider.tools;

import cn.hutool.core.io.file.FileNameUtil;
import cn.iocoder.yudao.module.spider.controller.admin.task.vo.RulePropertiesVO;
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
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpression;
import javax.xml.xpath.XPathFactory;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import java.util.stream.Collectors;

/**
 * @author hy-yfd
 * @date 2024/10/4 17:00
 * 代码说明：采集结果处理部分合集
 * 1。
 */


public class HyResultProcessing {

    public static void main(String[] args) {

        /** 对应采集规则中，获取字段功能
         String input = "<div class=\"fr w300\">\n" +
         "<div class=\"score_box\" id=\"softinfo\" sid=\"83888\">\n" +
         "<div class=\"score_num\">\n" +
         "<span>9.1</span>\n" +
         "</div>\n" +
         "<div class=\"score_star\"><span class=\"app_starBox\"><span class=\"star\"><span id=\"starlevel\" class=\"star5\"></span></span></span></div>\n" +
         "</div>\n" +
         "<div class=\"mood\">\n" +
         "<div id=\"dingandcai\">\n" +
         "<a href=\"javascript:;\" id=\"showding\"><span class=\"dcico\"></span><span class=\"bfk\"><span id=\"ding_1\" style=\"width:0%;\"><em id=\"ding_2\">0%</em></span></span></a>\n" +
         "<a href=\"javascript:;\" id=\"showcai\"><span class=\"dcico\"></span><span class=\"bfk\"><span id=\"cai_1\" style=\"width:0%;\"><em id=\"cai_2\">0%</em></span></span></a>\n" +
         "</div>\n" +
         "</div>\n" +
         "</div>\n" +
         "</div>\n" +
         "</div>\n" +
         "<div class=\"comm_itembox\" id=\"xqjs\">\n" +
         "<div class=\"syDeReTitle\"><h2><em><b></b><big>详</big></em>情介绍</h2></div>\n" +
         "<div class=\"des\">\n" +
         "<strong>小米云服务mac版官方版</strong>\n" +
         "<div class=\"loadMore\"><span><i class=\"Tclose\"></i><i class=\"Topen\"></i></span></div>\n" +
         "</div>\n" +
         "<div class=\"comm_itembox pbt0\" id=\"xzdz\">\n" +
         "<div class=\"syDeReTitle\">\n" +
         "<h2><em><b></b><big>下</big></em>载地址</h2>\n" +
         "<ul class=\"fr tab_toplist tab_head1\">\n" +
         "<li class=\"cur\"><span><i></i>Mac版</span></li>\n" +
         "<li>/<span><i></i>电脑版</span></li>\n" +
         "<li>/<span><i></i>安卓版</span></li>\n" +
         "</ul>\n" +
         "</div>\n" +
         "<div class=\"con_boxinfo\" style=\"position: relative; min-height: 380px;\">\n" +
         "<div class=\"down_kinList tab_body1\">";
         // 匹配条件，将 (*) 替换为实际的正则表达式通配符 .*?
         String matchPattern = "<div class=\"des\">[参数]<div class=\"loadMore\">";
         // 组合格式
         String resultFormat = "[参数1]";
         // 调用方法提取内容并格式化输出
         String result = spiderExtractAndFormat(input, matchPattern, resultFormat);
         // 输出结果
         System.out.println(result);
         */

        /** 循环匹配结果，拼接结果返回
         String input = "<div class=\"comm_itembox\" id=\"xqjs\">\n" +
         "<div class=\"syDeReTitle\"><h2><em><b></b><big>详</big></em>情介绍</h2></div>\n" +
         "<div class=\"des\">\n" +
         "<strong>小米云服务mac版官方版111</strong>\n" +
         "<div class=\"loadMore\"><span><i class=\"Tclose\"></i><i class=\"Topen\"></i></span></div>\n" +
         "</div>\n" +
         "<div class=\"comm_itembox pbt0\" id=\"xzdz\">\n" +
         "<div class=\"syDeReTitle\">"+"<div class=\"comm_itembox\" id=\"xqjs\">\n" +
         "<div class=\"syDeReTitle\"><h2><em><b></b><big>详</big></em>情介绍</h2></div>\n" +
         "<div class=\"des\">\n" +
         "<strong>小米云服务mac版官方版222</strong>\n" +
         "<div class=\"loadMore\"><span><i class=\"Tclose\"></i><i class=\"Topen\"></i></span></div>\n" +
         "</div>\n" +
         "<div class=\"comm_itembox pbt0\" id=\"xzdz\">\n" +
         "<div class=\"syDeReTitle\">";
         // 匹配模式：要从输入中提取的部分
         String matchPattern = "<div class=\"des\">[参数]<div class=\"loadMore\">";
         // 结果格式：输出时的格式
         String resultFormat = "[参数1]";
         // 指定分隔符：多个结果之间的分隔符
         String delimiter = "###";
         // 调用方法，获取结果
         String result = spiderExtractAndFormat(input, matchPattern, resultFormat, delimiter);
         // 输出提取结果
         System.out.println(result);  // 输出为：<strong>小米云服务mac版官方版</strong>
         */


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
         //Set<String> attributesToRemove2 = new HashSet<>(Arrays.asList("class", "style", "id", "alt"));
         Set<String> attributesToRemove2 = new HashSet<>();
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
         String pinyin1 = convertToPinyin("中国欢迎你");
         System.out.println(pinyin1);  // 输出: NiHao
         // 参数2为 大小写类型，（0：全小写，1：全大写，2：首字母大写）
         String pinyin2 = convertToPinyin("中国欢迎你", 1);
         System.out.println(pinyin2);  // 输出: NIHAO
         // 参数3为 拼音之间的间隔符
         String pinyin3 = convertToPinyin("中国欢迎你", 0, ",");
         System.out.println(pinyin3);  // 输出: ni,hao
         // 参数4为 是否输出带音调的拼音（false默认不带，true则带音调，特别注意带音调字符码必须是utf8或者其他支持的字符码）
         String pinyin4 = convertToPinyin("中国欢迎你", 2, " ", true,-1);
         System.out.println(pinyin4);  // 输出: Nǐ Hǎo
         */

        /** 测试字符串，包含 HTML 和普通图片链接
         String htmlSource = "<html><body><img src='https://example.com/image1.jpg'/>"
         + "<p>Some text here</p><img src=\"https://example.com/image2.png\"/></body></html>";

         String normalSource = "Check this out: https://example.com/some-image.png and also https://example.com/photo.jpg";

         // 调用 extractFirstImageUrl 方法，提取图片地址
         String firstImageUrlFromHtml = extractFirstImageUrl(htmlSource);
         System.out.println("从 HTML 中提取的图片地址: " + firstImageUrlFromHtml);

         String firstImageUrlFromText = extractFirstImageUrl(normalSource);
         System.out.println("从普通文本中提取的图片地址: " + firstImageUrlFromText);
         */

        /** 测试字符串，包含 HTML 和普通图片链接
         String htmlSource = "<html><body><img src='https://example.com/image1.jpg'/>"
         + "<p>Some text here</p><img src=\"https://example.com/image2.png\"/></body></html>";
         String normalSource = "Check this out: https://example.com/some-image.png and also https://example.com/photo.jpg";
         // 调用 extractImageUrls 方法，提取所有图片地址
         List<String> allImageUrlsFromHtml = extractImageUrls(htmlSource, true);
         System.out.println("从 HTML 中提取的所有图片地址: " + allImageUrlsFromHtml);
         // 调用 extractImageUrls 方法，提取第一张图片地址
         List<String> firstImageUrlFromText = extractImageUrls(normalSource, false);
         System.out.println("从普通文本中提取的第一张图片地址: " + firstImageUrlFromText);
         */

        /** 给内容增加前缀和后缀
         String source = "Original Content";
         // 添加前后内容
         String prefix = "<<<";
         String suffix = ">>>";
         String result = addContent(source, prefix, suffix);
         // 输出处理后的结果
         System.out.println("添加前后内容后的字符串:");
         System.out.println(result);
         // 示例：没有前缀和后缀
         System.out.println("没有前缀和后缀:");
         System.out.println(addContent(source, null, null));
         */

        /** 随机位置插入内容，默认无参则完全随机插入，第三个参数true则避免插入到HTML标签内以防止混乱
         String htmlSource = "<html><body><p class=\"5555\">Hello World</p><div id=\"777777\">Some content</div></body></html>";
         String contentToInsert = " [INSERTED] ";
         int insertCount = 5;
         // 情况1：不考虑 HTML 标签位置
         String result1 = insertContentRandomly(htmlSource, contentToInsert, insertCount);
         System.out.println("不考虑 HTML 标签插入结果: \n" + result1);
         // 情况2：考虑 HTML 标签，避免插入到标签中间
         String result2 = insertContentRandomly(htmlSource, contentToInsert, insertCount, true);
         System.out.println("考虑 HTML 标签插入结果: \n" + result2);
         */

        /** 计算字符串长度 - 调用实例
         String source = "Hello 你好 World 世界";
         // 计算长度，英文字母占 1，汉字占 2
         int lengthDefault = calculateStringLength(source);
         System.out.println("默认计算方式长度: " + lengthDefault); // 输出: 21
         // 计算长度，将所有字符都占 1 个数量
         int lengthAllOne = calculateStringLength(source, true);
         System.out.println("所有字符占 1 长度: " + lengthAllOne); // 输出: 17
         */

        /** 文章摘要生成
         String article = "今天是一个好日子。天气非常晴朗！很多人出来游玩。大家心情都很好。"
         + "天气预报说未来几天都会是晴天。我们计划去爬山。希望可以看到美丽的风景。";
         // 生成文章摘要
         String summary = summarizeArticle(article, 3, 44); // 限制3个句子，总长度不超过50字符
         System.out.println("摘要内容: " + summary);
         */

        /** 示例调用代码 - 使用list集合返回循环匹配结果
         String input = "商品名称: \"iPhone\", 价格: \"6999\", 库存: \"500\"。商品名称: \"MacBook\", 价格: \"12999\", 库存: \"200\"。";
         String matchPattern = "商品名称: \"[参数]\", 价格: \"[参数]\", 库存: \"[参数]\"";
         String resultFormat = "商品: [参数1]，价格: [参数2]，库存: [参数3]";
         List<String> formattedResults = spiderExtractAndFormatPro(input, matchPattern, resultFormat);
         // 输出结果
         for (String result : formattedResults) {
         System.out.println(result);
         }
         */

        /** 示例调用代码 - 循环匹配多个结果，拼接字符串返回。
         String input = "商品名称: \"iPhone\", 价格: \"6999\", 库存: \"500\"。商品名称: \"MacBook\", 价格: \"12999\", 库存: \"200\"。";
         String matchPattern = "商品名称: \"[参数]\", 价格: \"[参数]\", 库存: \"[参数]\"";
         String resultFormat = "商品: [参数1]，价格: [参数2]，库存: [参数3]";
         String delimiter = "###";  // 指定拼接结果的分隔符

         String formattedResult = spiderExtractAndFormat(input, matchPattern, resultFormat, delimiter);

         // 输出结果
         System.out.println(formattedResult);
         */

        /** 是否提取所有图片地址
         boolean extractAll = true;
         // 结果拼接的分隔符
         String delimiter = " | ";
         // 调用方法，提取并拼接图片 URL
         String result = extractImageUrls(source, extractAll, delimiter);
         // 输出结果
         System.out.println(result);
         */

        /** 示例中文文本
         String chineseText = "中华人民共和国";
         // 大小写类型：0=全小写，1=全大写，2=首字母大写
         int caseType = 0;
         // 拼音之间的分隔符
         String separator = "-";
         // 是否带音调
         boolean withTone = false;
         // 拼音最大长度限制
         int maxLength = 10;
         // 调用方法进行转换
         String pinyinResult = convertToPinyin(chineseText, caseType, separator, withTone, maxLength);
         // 输出结果
         System.out.println(pinyinResult);
         */

        /** 批量替换 改版 - 增加通配符(*)
         String source = "Hello, welcome to China! Today is a sunny day in Beijing. Hello everyone!";
         // 创建 Map 集合，定义替换规则，key 包含通配符 (*)
         Map<String, String> replacements = new HashMap<>();
         replacements.put("Hello", "<<<666>>>");     // 通配符在末尾，替换 Hello 到末尾的所有内容
         //        replacements.put("(*)China", "the world");    // 通配符在开头，替换到 China 的内容
         //        replacements.put("sunny", "rainy");
         //        replacements.put("Beijing", "Shanghai");

         // 调用 replaceText 方法
         String result = replaceText(source, replacements);

         // 输出替换后的字符串
         System.out.println(result);
         */

        /** 示例输入 列表获取内容页URL, 包括获取自定义标签
         String source = """
         <li class="itemli">
         <a href="//www.32r.com/zx/6810.html" target="_blank" class="artic_img"><img src="//img.32r.com/logo/20241016/528b154d1b005995d792f34711ce19c5.jpg"></a>
         <div class="artic_info">
         <p class="artic_name"><a href="//www.32r.com/zx/6810.html" target="_blank">师父武德结局触发条件</a></p>
         <p class="artic_sum">
         师父武德结局怎么触发？师父游戏中拥有着多个不同的结局，其中武德结局是许多玩家想要知道怎么才能触发的，对此本站为玩家们带来师父武德结局触发条件，通过下方帮助即可触发，希望对大家有所帮助！师父武德结局触发条件
         <p>
         <span><label><i class="read"></i>阅读：</label>15次</span>
         <span><label><i class="time"></i>更新时间：</label>2024-10-16</span>
         </p>
         </div>
         </li>
         <li class="itemli">
         <a href="//www.32r.com/zx/6811.html" target="_blank" class="artic_img"><img src="//img.32r.com/logo/20241016/8800fbab541836458e6a89e9064a61a2.jpg"></a>
         <div class="artic_info">
         <p class="artic_name"><a href="//www.32r.com/zx/6811.html" target="_blank">师父连招表</a></p>
         <p class="artic_sum">
         相信许多玩家第一次下载师父游戏不知道人物的常用连招出招有哪些，从而导致游戏体验感极差，看见别的玩家体验非常丝滑，非常羡慕！对此为了帮助新手玩家更好上手，本站为大家提供师父连招表，以下是常用连招出招方法，可以让你更快上手操作！
         <p>
         <span><label><i class="read"></i>阅读：</label>17次</span>
         <span><label><i class="time"></i>更新时间：</label>2024-10-16</span>
         </p>
         </div>
         </li>
         """;

         // 匹配规则
         String rule = "<li class=\"itemli\">(*)<a href=\"[内容地址]\"(*)<p class=\"artic_name\">(*)\">[标签:mc]</a>(*)</li>";

         // 二次处理内容地址
         String addressPrefix = "ht111tps:";

         // 执行处理
         List<Map<String, Map<String, String>>> results = processString(source, rule, addressPrefix);
        // 执行处理
        //Map<String, Map<String, String>> results = processString(source, rule, addressPrefix);

         // 输出结果
         if (results.isEmpty()) {
         System.out.println("无结果");
         } else {
         for (Map<String, Map<String, String>> result : results) {
         for (Map.Entry<String, Map<String, String>> entry : result.entrySet()) {
         System.out.println("内容地址: " + entry.getKey());
         for (Map.Entry<String, String> tagEntry : entry.getValue().entrySet()) {
         System.out.println(tagEntry.getKey() + ": " + tagEntry.getValue());
         }
         System.out.println("-------------------");
         }
         }
         }
         */

        /** 用于测试xpath方式 提取html源码内容 - 依赖第三方 jsoup 库
        String html = "<html><body><div class='content'>Hello, World!</div><div class='content'>Welcome to XPath</div></body></html>";
        String xpath = "//div[@class='content']"; // XPath 表达式
        try {
            String content = getContentByXPath(html, xpath);
            System.out.println("匹配的内容: \n" + content);
        } catch (Exception e) {
            e.printStackTrace();
        }
         */


        // 输出结果
        //if (results.isEmpty()) {
        //    System.out.println("无结果");
        //} else {
        //        for (Map.Entry<String, Map<String, String>> entry : results.entrySet()) {
        //            System.out.println("内容地址: " + entry.getKey());
        //            for (Map.Entry<String, String> tagEntry : entry.getValue().entrySet()) {
        //                System.out.println(tagEntry.getKey() + ": " + tagEntry.getValue());
        //            }
        //            System.out.println("-------------------");
        //        }
        //}

    }





    /***************************************** HTML源码区域设置 *****************************************/
    /**
     * 从网页源码中截取从起始标志到结束标志的内容（无通配符时），效率较高
     *
     * @param source         网页源码
     * @param startPattern   起始标志
     * @param endPattern     结束标志
     * @param includeMarkers 是否保留起始和结束标志
     * @return 匹配到的内容，如果没有找到则返回 null
     */
    public static String extractContent(String source, String startPattern, String endPattern, boolean includeMarkers) {
        // 直接查找起始标志和结束标志的位置
        int startIndex = source.indexOf(startPattern);
        if (startIndex != -1) {
            int endIndex = source.indexOf(endPattern, startIndex + startPattern.length());
            if (endIndex != -1) {
                if (includeMarkers) {
                    // 保留标志，返回完整匹配
                    return source.substring(startIndex, endIndex + endPattern.length());
                } else {
                    // 不保留标志，返回中间部分
                    return source.substring(startIndex + startPattern.length(), endIndex);
                }
            }
        }
        return null; // 如果没有匹配到，返回 null
    }

    /***************************************** 列表页获取内容URL集合 *****************************************/
    /**
     * 处理源字符串，根据指定的拆解规则提取内容地址和各个标签值。
     *
     * 功能描述：
     * 根据给定的拆解规则，将源字符串中的特定内容提取出来，并生成一个嵌套的 Map 结构，
     * 该结构中包含内容地址和对应的标签数据，以便于后续的二次处理。
     *
     * 参数说明：
     * @param source        源字符串，包含了待提取的内容。
     * @param rule          拆解规则，定义了内容地址和各个标签的匹配方式。
     *                      规则中使用 [内容地址] 表示内容地址的位置，[标签:XXX] 表示标签的名称和位置，
     *                      (*) 表示任意内容的通配符。
     * @param addressPrefix 地址前缀，用于拼接完整的内容地址。
     * @return List<Map < String, Map < String, String>>> 结果集合
     * - 第一层 Map 中的 key 表示内容地址。
     * - 第二层 Map 的 key 表示标签名称，value 表示标签内容。
     */
    public static Map<String, Map<String, String>> processString(String source, String rule, String addressPrefix, String exclude, String include) {
        // 存储最终的处理结果
        Map<String, Map<String, String>> results = new HashMap<>();

        // 处理规则，将 (*) 替换为正则表达式中表示任意字符的 ".*?"
        String processedRule = rule.replace("(*)", ".*?");

        // 提取出规则中的所有标签（[标签:xxx] 格式），并存储标签名称
        List<String> tagList = new ArrayList<>();
        Matcher tagMatcher = Pattern.compile("\\[标签:(.+?)\\]").matcher(processedRule);
        while (tagMatcher.find()) {
            tagList.add(tagMatcher.group(1)); // 将每个标签的名称添加到列表
        }

        // 将规则中的 [内容地址] 替换为捕获组，用于匹配内容地址
        processedRule = processedRule.replace("[内容地址]", "([^\"]+)");

        // 将规则中的每个 [标签:xxx] 替换为非贪婪的捕获组 (.*?)
        for (String tag : tagList) {
            processedRule = processedRule.replace("[标签:" + tag + "]", "(.*?)");
        }

        // 编译生成的正则表达式，用于匹配源字符串
        Pattern pattern = Pattern.compile(processedRule, Pattern.DOTALL);
        Matcher matcher = pattern.matcher(source);

        // 遍历匹配源字符串中的所有符合条件的部分
        while (matcher.find()) {
            // 存储当前匹配到的内容地址和标签数据
            Map<String, String> tagData = new HashMap<>();

            // 获取内容地址（带前缀），并作为第一层 Map 的 key
            String address = addressPrefix + matcher.group(1);

            // 如果地址包含要排除或没有需包含的字符串，则跳过该地址
            if ((!exclude.isBlank() && address.contains(exclude)) || (!include.isBlank() && !address.contains(include))) {
                continue;
            }

            // 遍历所有标签，获取对应的内容并添加到第二层 Map
            for (int i = 0; i < tagList.size(); i++) {
                String tagName = tagList.get(i);               // 获取标签名称
                String tagValue = matcher.group(i + 2).trim(); // 获取标签内容并去除首尾空格
                tagData.put(tagName, tagValue);                // 将标签名和内容添加到标签 Map
            }

            // 将处理好的地址和标签数据添加到结果集合中
            results.put(address, tagData);
        }

        return results;
    }

    /***************************************** 正则提取HTML源码 *****************************************/
    /**
     * 提取字符串中的关键内容并按指定格式返回
     *
     * @param input        被处理的原始字符串
     * @param matchPattern 匹配内容条件（正则表达式）
     * @param resultFormat 组合结果的格式
     * @return 处理后的字符串结果
     */
    public static String spiderExtractAndFormat(String input, String matchPattern, String resultFormat) {
        // 用于匹配的正则表达式，将 [参数] 替换为捕获组，并将 (*) 替换为合法的 .*?
        String regex = matchPattern
//                .replace("[参数]", "([^\"]+)")  // 替换 [参数] 为捕获组
                .replace("[参数]", "(.*?)")  // 替换 [参数] 为非贪婪模式的捕获组
                .replace("[地址]", "(.*?)")
                .replace("(*)", ".*?");         // 将通配符替换为 .*?

        // 编译正则表达式
//        Pattern pattern = Pattern.compile(regex);
        Pattern pattern = Pattern.compile(regex, Pattern.DOTALL); // DOTALL 使 '.' 能匹配换行符
        Matcher matcher = pattern.matcher(input);

        // 存储提取到的参数值
        String[] extractedParams = new String[10]; // 假设最多能提取10个参数
        int index = 0;

        // 遍历匹配的内容，提取参数值
//        if (matcher.find()) {
//            for (int i = 1; i <= matcher.groupCount(); i++) {
//                extractedParams[index] = matcher.group(i);  // 捕获组的内容
//                index++;
//            }
//        }

        if (matcher.find()) {
            for (int i = 1; i <= matcher.groupCount(); i++) {
                extractedParams[index] = matcher.group(i).trim();  // 捕获组的内容，去除首尾空白
                index++;
            }
        }
        // 提取格式中的参数占位符个数
        int placeholderCount = countPlaceholders(resultFormat);

        // 遍历替换参数，如果参数不足，填充 "无" 占位符
//        for (int i = 1; i <= placeholderCount; i++) {
//            String replacement = (i <= index) ? extractedParams[i - 1] : "无";  // 若参数不足，用 "无" 填充
//            resultFormat = resultFormat.replace("[参数" + i + "]", replacement);
//        }
        for (int i = 1; i <= placeholderCount; i++) {
            String replacement = (i <= index && extractedParams[i - 1] != null) ? extractedParams[i - 1] : "无";  // 若参数不足，用 "无" 填充
            resultFormat = resultFormat.replace("[参数" + i + "]", replacement);
        }
        return resultFormat;
    }


    /**
     * 从输入字符串中根据匹配模式提取参数，并根据结果格式进行格式化
     *
     * @param input        输入字符串
     * @param matchPattern 匹配模式（可以使用 [参数] 占位符，(*) 用于匹配任意字符）
     * @param resultFormat 结果格式（使用 [参数1], [参数2] 等占位符）
     * @param delimiter    用于拼接多个结果的分隔符
     * @return 格式化后的字符串，多个结果用指定分隔符拼接
     */
    public static String spiderExtractAndFormat(String input, String matchPattern, String resultFormat, String delimiter) {
        // 构建正则表达式：将 [参数] 替换为捕获组，并将 (*) 替换为 .*? 通配符
        String regex = matchPattern
                .replace("[参数]", "(.*?)")  // 捕获组 (.*?) 非贪婪匹配任意字符，包括换行符
                .replace("(*)", ".*?");     // 将 (*) 替换为 .*? 以匹配任意字符

        // 编译正则表达式，DOTALL 使 '.' 可以匹配换行符
        Pattern pattern = Pattern.compile(regex, Pattern.DOTALL);
        Matcher matcher = pattern.matcher(input);

        // 存储所有匹配结果
        List<String> results = new ArrayList<>();

        // 循环匹配输入中的所有符合条件的部分
        while (matcher.find()) {
            // 存储当前匹配的参数
            List<String> extractedParams = new ArrayList<>();
            for (int i = 1; i <= matcher.groupCount(); i++) {
                extractedParams.add(matcher.group(i).trim());  // 去掉前后空格
            }

            // 提取格式中的参数占位符个数
            int placeholderCount = countPlaceholders(resultFormat);

            // 复制原始的结果格式模板
            String formattedResult = resultFormat;

            // 替换占位符 [参数1], [参数2], ... ，不足的参数用 "无" 填充
            for (int i = 1; i <= placeholderCount; i++) {
                String replacement = (i <= extractedParams.size()) ? extractedParams.get(i - 1) : "无";
                formattedResult = formattedResult.replace("[参数" + i + "]", replacement);
            }

            // 将格式化后的结果添加到结果集合中
            results.add(formattedResult);
        }

        // 如果没有匹配到结果，返回 "无"
        if (results.isEmpty()) {
            return "无";
        }

        // 使用指定的分隔符拼接所有结果并返回
        return String.join(delimiter, results);
    }

    /**
     * 从输入字符串中提取匹配内容，并根据给定格式进行格式化
     *
     * @param input        输入字符串
     * @param matchPattern 匹配模式（[参数] 表示待提取的部分，(*) 用于匹配任意字符）
     * @param resultFormat 结果格式模板，使用 [参数1], [参数2] 作为占位符
     * @return 格式化后的结果列表
     */
    public static List<String> spiderExtractAndFormatPro(String input, String matchPattern, String resultFormat) {
        // 将 [参数] 替换为捕获组 (.*?)，将 (*) 替换为非贪婪匹配 .*?
        String regex = matchPattern
                .replace("[参数]", "(.*?)")  // 捕获任意字符，不贪婪匹配
                .replace("(*)", ".*?");      // 替换 (*) 为 .*?（匹配任意字符，非贪婪）

        // 编译正则表达式
        Pattern pattern = Pattern.compile(regex, Pattern.DOTALL);
        Matcher matcher = pattern.matcher(input);

        // 用于存储所有匹配结果
        List<String> results = new ArrayList<>();

        // 持续匹配输入字符串中的所有符合条件的部分
        while (matcher.find()) {
            // 存储当前匹配的参数值
            List<String> extractedParams = new ArrayList<>();
            for (int i = 1; i <= matcher.groupCount(); i++) {
                extractedParams.add(matcher.group(i).trim());  // 提取捕获的内容并去除多余空格
            }

            // 统计格式模板中的参数占位符数量
            int placeholderCount = countPlaceholders(resultFormat);

            // 复制格式化模板
            String formattedResult = resultFormat;

            // 替换模板中的占位符 [参数1], [参数2]...，如果参数不足则用 "无" 填充
            for (int i = 1; i <= placeholderCount; i++) {
                // 获取对应的参数，若参数不足，则用 "无" 填充
                String replacement = (i <= extractedParams.size()) ? extractedParams.get(i - 1) : "无";
                formattedResult = formattedResult.replace("[参数" + i + "]", replacement);
            }

            // 将格式化后的结果添加到结果列表
            results.add(formattedResult);
        }

        // 返回所有匹配结果，若没有匹配则返回空列表
        return results;
    }

    /**
     * 统计结果格式中参数占位符的个数
     *
     * @param resultFormat 结果格式的模板，可能包含 [参数1]、[参数2] 等占位符
     * @return 返回占位符的数量
     */
    private static int countPlaceholders(String resultFormat) {
        // 使用正则表达式匹配 [参数数字] 形式的占位符
        Matcher matcher = Pattern.compile("\\[参数\\d+\\]").matcher(resultFormat);
        int count = 0;
        // 统计找到的占位符数量
        while (matcher.find()) {
            count++;
        }
        return count;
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

        if (attributes == null || attributes.isEmpty()) {
            attributes = new HashSet<>(List.of(
                    "style", "class", "id", "width", "height", "alt",
                    "title", "align", "valign", "border", "cellpadding", "cellspacing",
                    "bgcolor", "background", "color", "face", "size"));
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

            // 将通配符 (*) 替换为合法的正则表达式 .*?
            String regexKey = key.replace("(*)", ".*?");

            // 使用 replaceAll，支持正则表达式的全局替换
            source = source.replaceAll(regexKey, value);
        }
        return source;  // 返回处理后的字符串


//        // 遍历 Map 集合中的每一对 key-value 进行替换
//        for (Map.Entry<String, String> entry : replacements.entrySet()) {
//            String key = entry.getKey();       // 查找的内容
//            String value = entry.getValue();   // 替换成的内容
//
//            // 将通配符 (*) 转换为合法的正则表达式
//            // 如果 (*) 在前面，表示匹配开头到此处的内容；如果在末尾，表示匹配此处到末尾的内容
//            String regexKey = key
//                    .replace("(*)", ".*?")     // 将 (*) 替换为 .*? 非贪婪匹配
//                    .replaceAll("^\\(\\\\.\\*\\?\\)", ".*?")   // 处理 (*) 开头的情况，匹配从头开始
//                    .replaceAll("\\(\\*\\?\\)$", ".*?");       // 处理 (*) 结尾的情况，匹配到结尾
//
//            // 使用 replaceAll，支持正则表达式的全局替换
//            source = source.replaceAll(regexKey, value);
//        }
//        return source;  // 返回处理后的字符串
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

    /***************************************** 文本 转 拼音带限制长度 *****************************************/
    /**
     * 将汉字转换为拼音
     *
     * @param chineseText 需要转换的中文文本
     * @param caseType    大小写类型（0：全小写，1：全大写，2：首字母大写）
     * @param separator   拼音之间的间隔符
     * @param withTone    是否输出带音调的拼音
     * @param maxLength   拼音的最大长度限制，如果值小于等于0 则不限制长度
     * @return 转换后的拼音（如果长度超过 maxLength，则进行截取）
     */
    public static String convertToPinyin(String chineseText, int caseType, String separator, boolean withTone, int maxLength) {
        if (chineseText == null || chineseText.isEmpty()) {
            return "";
        }

        // 设置拼音格式化输出的参数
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

        // 设置 ü 的显示
        format.setVCharType(HanyuPinyinVCharType.WITH_U_UNICODE);

        StringBuilder pinyinBuilder = new StringBuilder();

        // 遍历输入的每个字符
        for (char c : chineseText.toCharArray()) {
            try {
                // 如果是中文字符，进行拼音转换
                if (Character.toString(c).matches("[\\u4E00-\\u9FA5]")) {
                    String[] pinyinArray = PinyinHelper.toHanyuPinyinStringArray(c, format);
                    if (pinyinArray != null) {
                        String pinyin = pinyinArray[0];

                        // 首字母大写处理
                        if (caseType == 2) {
                            pinyin = pinyin.substring(0, 1).toUpperCase() + pinyin.substring(1);
                        }

                        // 拼接拼音
                        pinyinBuilder.append(pinyin).append(separator);

                        // 如果 maxLength 大于 0 且已达到长度限制，则停止拼接
                        if (maxLength > 0 && pinyinBuilder.length() >= maxLength) {
                            break;
                        }
                    }
                } else {
                    // 非汉字字符原样保留
                    pinyinBuilder.append(c);

                    // 如果 maxLength 大于 0 且已达到长度限制，则停止拼接
                    if (maxLength > 0 && pinyinBuilder.length() >= maxLength) {
                        break;
                    }
                }
            } catch (BadHanyuPinyinOutputFormatCombination e) {
                e.printStackTrace();
            }
        }

        // 移除最后一个多余的分隔符
        if (pinyinBuilder.length() > 0 && !separator.isEmpty()) {
            pinyinBuilder.setLength(pinyinBuilder.length() - separator.length());
        }

        // 如果 maxLength 大于 0，且拼音长度超过最大长度限制，则进行截取
        if (maxLength > 0 && pinyinBuilder.length() > maxLength) {
            return pinyinBuilder.substring(0, maxLength);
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

    /***************************************** 提取第一张图片 *****************************************/
    /**
     * 从输入的字符串中提取第一张图片的 URL
     *
     * @param source 输入的字符串（可能是 HTML 源码或普通文本）
     * @return 提取到的图片 URL，如果没有找到则返回空字符串
     */
    public static String extractFirstImageUrl(String source) {
        // 优先尝试从 <img> 标签中提取图片地址
        String imgTagRegex = "<img\\s+[^>]*src=['\"]([^'\"]+)['\"][^>]*>";
        Pattern imgTagPattern = Pattern.compile(imgTagRegex, Pattern.CASE_INSENSITIVE);
        Matcher imgTagMatcher = imgTagPattern.matcher(source);

        if (imgTagMatcher.find()) {
            // 如果找到了 <img> 标签的 src 属性，返回第一个图片地址
            return imgTagMatcher.group(1);
        }

        // 如果没有找到 <img> 标签中的图片，则尝试匹配常见的图片 URL
        String urlRegex = "(https?:\\/\\/.+?\\.(?:png|jpg|jpeg|gif|bmp|webp))";
        Pattern urlPattern = Pattern.compile(urlRegex, Pattern.CASE_INSENSITIVE);
        Matcher urlMatcher = urlPattern.matcher(source);

        if (urlMatcher.find()) {
            // 返回找到的第一个图片 URL
            return urlMatcher.group(1);
        }

        // 如果没有找到任何图片 URL，返回空字符串
        return "";
    }

    /***************************************** 提取全部图片并拼接 *****************************************/
    /**
     * 从输入的字符串中提取图片 URL，并将结果使用指定的分隔符拼接为一个字符串
     *
     * @param source     输入的字符串（可能是 HTML 源码或普通文本）
     * @param extractAll 是否提取所有图片地址，true 表示提取全部，false 表示仅提取第一个
     * @param delimiter  拼接多个结果的分隔符
     * @return 提取到的图片 URL 字符串，多个图片地址使用指定分隔符拼接，如果没有找到则返回空字符串
     */
    public static String extractImageUrls(String source, boolean extractAll, String delimiter) {
        List<String> imageUrls = new ArrayList<>();

        // 优先尝试从 <img> 标签中提取图片地址
        String imgTagRegex = "<img\\s+[^>]*src=['\"]([^'\"]+)['\"][^>]*>";
        Pattern imgTagPattern = Pattern.compile(imgTagRegex, Pattern.CASE_INSENSITIVE);
        Matcher imgTagMatcher = imgTagPattern.matcher(source);

        // 提取 <img> 标签中的图片地址
        while (imgTagMatcher.find()) {
            imageUrls.add(imgTagMatcher.group(1));
            // 如果不提取所有图片地址，找到第一个就返回
            if (!extractAll) {
                return String.join(delimiter, imageUrls);
            }
        }

        // 如果没有找到 <img> 标签中的图片，则尝试匹配常见的图片 URL
        if (imageUrls.isEmpty()) {
            String urlRegex = "(https?:\\/\\/.+?\\.(?:png|jpg|jpeg|gif|bmp|webp))";
            Pattern urlPattern = Pattern.compile(urlRegex, Pattern.CASE_INSENSITIVE);
            Matcher urlMatcher = urlPattern.matcher(source);

            // 提取图片 URL
            while (urlMatcher.find()) {
                imageUrls.add(urlMatcher.group(1));
                // 如果不提取所有图片地址，找到第一个就返回
                if (!extractAll) {
                    return String.join(delimiter, imageUrls);
                }
            }
        }

        // 如果找到多个结果，则用分隔符拼接
        return String.join(delimiter, imageUrls);
    }

    /***************************************** 提取图片到集合 *****************************************/
    /**
     * 从输入的字符串中提取图片 URL
     *
     * @param source     输入的字符串（可能是 HTML 源码或普通文本）
     * @param extractAll 是否提取所有图片地址，true 表示提取全部，false 表示仅提取第一个
     * @return 提取到的图片 URL 列表，如果没有找到则返回空的列表
     */
    public static List<String> extractImageUrls(String source, boolean extractAll) {
        List<String> imageUrls = new ArrayList<>();
        // 优先尝试从 <img> 标签中提取图片地址
        String imgTagRegex = "<img\\s+[^>]*src=['\"]([^'\"]+)['\"][^>]*>";
        Pattern imgTagPattern = Pattern.compile(imgTagRegex, Pattern.CASE_INSENSITIVE);
        Matcher imgTagMatcher = imgTagPattern.matcher(source);
        // 提取 <img> 标签中的图片地址
        while (imgTagMatcher.find()) {
            imageUrls.add(imgTagMatcher.group(1));
            // 如果不提取所有图片地址，找到第一个就返回
            if (!extractAll) {
                return imageUrls;
            }
        }
        // 如果没有找到 <img> 标签中的图片，则尝试匹配常见的图片 URL
        if (imageUrls.isEmpty()) {
            String urlRegex = "(https?:\\/\\/.+?\\.(?:png|jpg|jpeg|gif|bmp|webp))";
            Pattern urlPattern = Pattern.compile(urlRegex, Pattern.CASE_INSENSITIVE);
            Matcher urlMatcher = urlPattern.matcher(source);

            // 提取图片 URL
            while (urlMatcher.find()) {
                imageUrls.add(urlMatcher.group(1));
                // 如果不提取所有图片地址，找到第一个就返回
                if (!extractAll) {
                    return imageUrls;
                }
            }
        }
        // 返回找到的所有图片地址，或空列表
        return imageUrls;
    }

    /***************************************** 字符串加前后缀 *****************************************/
    /**
     * 给字符串的前后添加内容
     *
     * @param source 原始字符串
     * @param prefix 起始添加的内容
     * @param suffix 结尾添加的内容
     * @return 添加前后内容后的字符串
     */
    public static String addContent(String source, String prefix, String suffix) {
        if (source == null) {
            source = ""; // 如果源字符串为null，则将其视为空字符串
        }
        if (prefix == null) {
            prefix = ""; // 如果起始添加内容为null，设置为空字符串
        }
        if (suffix == null) {
            suffix = ""; // 如果结尾添加内容为null，设置为空字符串
        }
        return prefix + source + suffix;
    }


    /***************************************** 随机位置插入文本 *****************************************/
    /**
     * 随机在 HTML 源码中插入指定内容
     *
     * @param htmlSource      原始 HTML 源码
     * @param contentToInsert 需要插入的内容
     * @param insertCount     插入次数
     * @param avoidTags       是否避免插入到 HTML 标签中，默认为 false
     * @return 处理后的字符串
     */
    public static String insertContentRandomly(String htmlSource, String contentToInsert, int insertCount, boolean... avoidTags) {
        boolean avoidTagsMode = (avoidTags.length > 0) ? avoidTags[0] : false;
        StringBuilder result = new StringBuilder(htmlSource);
        Random random = new Random();

        String[] strings = contentToInsert.split("\n");

        if (!avoidTagsMode) {
            // 简单模式：不考虑标签，随意插入
            for (int i = 0; i < insertCount; i++) {
                int randomString = random.nextInt(strings.length);
                int randomPosition = random.nextInt(result.length());
                result.insert(randomPosition, strings[randomString]);
            }
        } else {
            // 考虑标签模式：不会插入到标签内部
            List<Integer> validPositions = getValidInsertionPositions(htmlSource);

            for (int i = 0; i < insertCount && !validPositions.isEmpty(); i++) {
                int randomString = random.nextInt(strings.length);
                int randomIndex = random.nextInt(validPositions.size());
                int insertPosition = validPositions.get(randomIndex);
                result.insert(insertPosition, strings[randomString]);

                // 每次插入后，更新合法插入位置
                validPositions = updateValidPositionsAfterInsert(validPositions, insertPosition, strings[randomString].length());
            }
        }

        return result.toString();
    }

    public static String insertContentRandomly(String htmlSource, List<String> contentToInsert, int insertCount, boolean... avoidTags) {
        if (contentToInsert.isEmpty()) {
            return htmlSource;
        }
        boolean avoidTagsMode = (avoidTags.length > 0) ? avoidTags[0] : false;
        StringBuilder result = new StringBuilder(htmlSource);
        Random random = new Random();

        if (!avoidTagsMode) {
            // 简单模式：不考虑标签，随意插入
            for (int i = 0; i < insertCount; i++) {
                int randomString = random.nextInt(contentToInsert.size());
                int randomPosition = random.nextInt(result.length());
                result.insert(randomPosition, contentToInsert.get(randomString));
            }
        } else {
            // 考虑标签模式：不会插入到标签内部
            List<Integer> validPositions = getValidInsertionPositions(htmlSource);

            for (int i = 0; i < insertCount && !validPositions.isEmpty(); i++) {
                int randomString = random.nextInt(contentToInsert.size());
                int randomIndex = random.nextInt(validPositions.size());
                int insertPosition = validPositions.get(randomIndex);
                result.insert(insertPosition, contentToInsert.get(randomString));

                // 每次插入后，更新合法插入位置
                validPositions = updateValidPositionsAfterInsert(validPositions, insertPosition, contentToInsert.get(randomString).length());
            }
        }

        return result.toString();
    }

    /**
     * 获取所有合法插入的索引位置，确保不在 HTML 标签中
     *
     * @param htmlSource 原始 HTML 源码
     * @return 合法插入位置的列表
     */
    private static List<Integer> getValidInsertionPositions(String htmlSource) {
        List<Integer> positions = new ArrayList<>();
        Pattern tagPattern = Pattern.compile("<[^>]+>"); // 匹配 HTML 标签的正则表达式
        Matcher matcher = tagPattern.matcher(htmlSource);

        int lastEnd = 0;
        while (matcher.find()) {
            // 标签外部的部分可以插入内容
            for (int i = lastEnd; i < matcher.start(); i++) {
                positions.add(i);
            }
            lastEnd = matcher.end();
        }

        // 最后可能还有剩余的合法位置在最后一个标签之后
        for (int i = lastEnd; i < htmlSource.length(); i++) {
            positions.add(i);
        }

        return positions;
    }

    /**
     * 更新插入内容后，调整合法位置索引
     *
     * @param positions      当前合法插入位置的列表
     * @param insertPosition 插入的索引位置
     * @param insertLength   插入内容的长度
     * @return 更新后的合法插入位置列表
     */
    private static List<Integer> updateValidPositionsAfterInsert(List<Integer> positions, int insertPosition, int insertLength) {
        List<Integer> updatedPositions = new ArrayList<>();

        for (int pos : positions) {
            if (pos < insertPosition) {
                updatedPositions.add(pos);
            } else {
                updatedPositions.add(pos + insertLength); // 插入后的索引位置需要调整
            }
        }

        return updatedPositions;
    }


    /***************************************** 计算文本长度 *****************************************/
    /**
     * 计算字符串长度
     *
     * @param source        原始字符串
     * @param treatAllAsOne 可选参数，默认为 false。如果为 true，则所有字符（包括汉字）都占 1 个数量。
     * @return 字符串的长度
     */
    public static int calculateStringLength(String source, boolean... treatAllAsOne) {
        boolean treatAsOne = (treatAllAsOne.length > 0) ? treatAllAsOne[0] : false;
        if (source == null || source.isEmpty()) {
            return 0;
        }
        int length = 0;
        for (int i = 0; i < source.length(); i++) {
            char c = source.charAt(i);
            if (treatAsOne) {
                // 如果 treatAllAsOne 为 true，每个字符都计算为 1
                length += 1;
            } else {
                // 汉字（范围为 0x4E00 到 0x9FFF）占 2 个字符，否则占 1 个字符
                if (isChineseCharacter(c)) {
                    length += 2;
                } else {
                    length += 1;
                }
            }
        }
        return length;
    }

    /**
     * 判断是否为中文汉字字符
     *
     * @param c 字符
     * @return 如果是汉字返回 true，否则返回 false
     */
    private static boolean isChineseCharacter(char c) {
        return c >= 0x4E00 && c <= 0x9FFF;
    }


    /***************************************** 文章内容摘要 *****************************************/
    /**
     * 摘要函数，生成给定文章的摘要，限制句子数量和摘要总长度
     *
     * @param article      需要摘要的文章内容
     * @param numSentences 需要返回的句子数量
     * @param maxLength    生成摘要的最大字符数
     * @return 文章的摘要内容，受句子数量和最大字符数的限制
     */
    public static String summarizeArticle(String article, int numSentences, int maxLength) {
        // 将文章分割成句子
        String[] sentences = article.split("(?<=。|！|？)");

        // 计算每个句子的得分（基于简单词频）
        Map<String, Double> sentenceScores = scoreSentences(sentences);

        // 根据得分对句子进行排序，选择最重要的句子
        List<String> topSentences = sentenceScores.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(numSentences)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        // 根据 maxLength 参数限制生成的摘要
        StringBuilder summary = new StringBuilder();
        for (String sentence : topSentences) {
            // 如果添加当前句子后，摘要的总长度超过了限制，则停止
            if (summary.length() + sentence.length() > maxLength) {
                break;
            }
            // 添加句子到摘要，并在句子之间添加空格
            if (summary.length() > 0) {
                summary.append(" ");
            }
            summary.append(sentence);
        }

        // 返回生成的摘要，如果内容长度超过限制，会返回被限制的摘要
        return summary.toString();
    }

    /**
     * 给每个句子评分，基于词频的简单方法
     *
     * @param sentences 需要评分的句子数组
     * @return 句子及其对应得分的映射
     */
    public static Map<String, Double> scoreSentences(String[] sentences) {
        Map<String, Double> sentenceScores = new HashMap<>();
        Map<String, Integer> wordFrequencies = getWordFrequencies(sentences);

        // 计算每个句子的得分
        for (String sentence : sentences) {
            double score = 0.0;
            // 分割句子为单词，注意可能的标点符号
            String[] words = sentence.replaceAll("[^\\w]", " ").split("\\s+");
            for (String word : words) {
                // 忽略空字符串和常见词
                if (!word.isEmpty() && !isCommonWord(word)) {
                    score += wordFrequencies.getOrDefault(word, 0);
                }
            }
            sentenceScores.put(sentence, score);
        }

        return sentenceScores;
    }

    /**
     * 计算词频，返回每个词的出现次数
     *
     * @param sentences 需要计算词频的句子数组
     * @return 词及其出现次数的映射
     */
    public static Map<String, Integer> getWordFrequencies(String[] sentences) {
        Map<String, Integer> wordFrequencies = new HashMap<>();
        for (String sentence : sentences) {
            // 分割句子为单词，注意可能的标点符号
            String[] words = sentence.replaceAll("[^\\w]", " ").split("\\s+");
            for (String word : words) {
                if (!word.isEmpty() && !isCommonWord(word)) {
                    wordFrequencies.put(word, wordFrequencies.getOrDefault(word, 0) + 1);
                }
            }
        }
        return wordFrequencies;
    }

    /**
     * 判断一个词是否为常见词
     *
     * @param word 需要判断的词
     * @return true 如果是常见词，false 否则
     */
    private static boolean isCommonWord(String word) {
        // 定义常见词的集合
        Set<String> commonWords = new HashSet<>(Arrays.asList("的", "是", "在", "和", "有", "了", "这", "个", "我", "他", "她", "它"));
        return commonWords.contains(word);
    }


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


    public static String getRandomString(String str, Integer randomLength) {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < randomLength; i++) {
            int number = random.nextInt(str.length());
            sb.append(str.charAt(number));
        }
        return sb.toString();
    }

    public static String getRandomNumber(Integer min, Integer max) {
        Random random = new Random();
        return String.valueOf(random.nextInt(max - min + 1) + min);
    }

    // 按传入的时间格式返回当前系统时间
    public static String getTime(String timeFormat) {
        SimpleDateFormat sdf = new SimpleDateFormat(timeFormat);
        return sdf.format(new Date());
    }

    //根据传入的参数设返回当前时间的9位的时间戳或者13位的时间戳
    public static String getTimeStamp(Integer timeStamp) {
        if (timeStamp == 0) {
            return String.valueOf(System.currentTimeMillis() / 1000);
        } else {
            return String.valueOf(System.currentTimeMillis());
        }
    }

    public static String getRandomInfo(String content) {
        if (content.isBlank()) {
            return "";
        }
        String[] strings = content.split("\n");
        Random random = new Random();
        int randomString = random.nextInt(strings.length);
        return strings[randomString];
    }


    /**
     * 根据输入字符串转换其中的时间格式为当前日期，支持严格模式和非严格模式
     *
     * @param source     输入的字符串
     * @param strictMode 是否启用严格模式，默认为 false，严格模式下只转换 [] 包裹的时间格式
     * @return 转换后的字符串
     */
    public static String convertDateTimeFormat(String source, boolean strictMode) {
        // 获取当前日期时间
        LocalDateTime now = LocalDateTime.now();

        // 定义匹配时间格式的正则表达式，匹配 yyyy, MM, dd, HH, mm, ss
        String timePattern = "(yyyy|MM|dd|HH|mm|ss)";

        // 如果是严格模式，时间格式需要被 [] 包裹
        if (strictMode) {
            timePattern = "\\[(yyyy|MM|dd|HH|mm|ss)]";
        }

        // 创建正则表达式匹配
        Pattern pattern = Pattern.compile(timePattern);
        Matcher matcher = pattern.matcher(source);

        // 用于存储处理后的结果
        StringBuilder result = new StringBuilder();

        // 用于保存被替换的部分防止重新处理
        while (matcher.find()) {
            String matchedFormat = matcher.group(1); // 提取匹配到的时间格式

            // 根据匹配的时间格式，使用当前日期进行格式化
            String replacement = formatDate(now, matchedFormat);

            // 将匹配到的时间格式替换为相应的日期
            matcher.appendReplacement(result, replacement);
        }

        // 添加剩余的部分
        matcher.appendTail(result);

        return result.toString();
    }

    /**
     * 根据输入的时间格式格式化当前日期时间
     *
     * @param now         当前日期时间
     * @param formatToken 时间格式，如 yyyy, MM, dd, HH, mm, ss
     * @return 格式化后的时间字符串
     */
    private static String formatDate(LocalDateTime now, String formatToken) {
        DateTimeFormatter formatter;

        // 根据匹配的格式进行日期格式化
        switch (formatToken) {
            case "yyyy":
                formatter = DateTimeFormatter.ofPattern("yyyy");
                break;
            case "MM":
                formatter = DateTimeFormatter.ofPattern("MM");
                break;
            case "dd":
                formatter = DateTimeFormatter.ofPattern("dd");
                break;
            case "HH":
                formatter = DateTimeFormatter.ofPattern("HH");
                break;
            case "mm":
                formatter = DateTimeFormatter.ofPattern("mm");
                break;
            case "ss":
                formatter = DateTimeFormatter.ofPattern("ss");
                break;
            default:
                return formatToken;  // 其他不支持的格式保持原样
        }

        return now.format(formatter);
    }

    public static String convertExtName(String name, String dir) {
        String extName = FileNameUtil.extName(name);
        return dir.replace("[文件类型]", extName);
    }
}
