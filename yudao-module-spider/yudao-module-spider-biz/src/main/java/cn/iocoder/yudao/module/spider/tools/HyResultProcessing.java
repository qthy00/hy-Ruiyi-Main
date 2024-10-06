package cn.iocoder.yudao.module.spider.tools;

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

import java.io.*;
import java.nio.charset.StandardCharsets;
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

        /** 对应采集规则中，获取字段功能*/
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
                 "<strong>小米云服务mac版官方版</strong>是一款专门提供给苹果电脑用户的云文件同步助手工具。该软件能够帮助用户把自己小米手机存在云盘的内容批量下载到本地，或者是批量将电脑中的文件传输到小米云端去，然后也可以在手机上看到由你在mac端上传的文件。而且该工具的体积十分小巧，界面更是传承自小米的简约风格，功能使用，大家直接下载安装登录就可以开始使用，可以轻松管理用户在手机端备份传值小米云盘的所有文件。不管大家的文件、压缩包、图片、短信、手机号码，还是便签等各种数据都可以通过它来进行管理。而且这个小米云服务最大的有点就是十分安全，拥有多种加密技术，可以很好的保护用户的资料安全，下载上传完全不在话下，多端自由同步，更是可以在您的mac电脑上定位自己的小米设备，是不是非常棒的样子呢。如果大家在小米云服务助手mac版更改了同步设置，其他手机、平板设备一样会同步该功能，有需要的用户不要错过哦，赶紧来下载体验吧。<br />\n" +
                 "<img src=\"//img.32r.com/uppic/220429/2022042915502947.jpg\" alt=\"\" /> \n" +
                 "<h3>\n" +
                 "\t小米云服务是什么\n" +
                 "</h3>\n" +
                 "小米云服务是小米集团推出的个人数据存储服务。您的照片、视频、通讯录、短信、便签等重要个人数据将被安全地存储至云端，并保持实时更新，可随时随地实现多设备共享。小米云服务内置在小米品牌手机、平板、电视、IoT等设备中，同时提供Windows及Mac的电脑端版本和网页版，方便跨设备使用。云服务首次开启时，每人将享受 5GB 的免费云空间，后续可按需升级。\n" +
                 "<h3>\n" +
                 "\t小米云服务mac版官方版特色\n" +
                 "</h3>\n" +
                 "1、全面的个人数据云存储<br />\n" +
                 "为您同步备份联系人、通话记录、短信、便签、照片、WiFi、应用等各种数据，再也不用担心数据丢失<br />\n" +
                 "2、轻松迁移数据至新手机<br />\n" +
                 "手机数据迁移变得前所未有的简单，只需登录您的账户，顷刻间，短信、联系人、通话记录、便签等个人数据即自动出现在新手机上<br />\n" +
                 "3、随时随地管理，强大又简单<br />\n" +
                 "在任何电脑上登录 i.mi.com ，您都可以随时管理自己的个人数据，数据只要一个地方修改，所有设备自动同步。您甚至可以脱离手机，在网页上发送短信、编写便签，或者定位手机位置。一切是如此自然，而又如此非凡。<br />\n" +
                 "4、将美景轻松分享给朋友<br />\n" +
                 "不论是去旅游还是搞聚会，如何相互分享大家拍摄的照片？<br />\n" +
                 "创建一个云相册共享给大家，每个人都可以把自己的照片放到相册中，交换美景从未如此简单！\n" +
                 "<h3>\n" +
                 "\t软件功能\n" +
                 "</h3>\n" +
                 "1、云输入<br />\n" +
                 "电脑运行了小米云服务助手之后，任何地方复制的文字都会自动发动到手机剪贴板。<br />\n" +
                 "2、云盘<br />\n" +
                 "除了手机上的数据之外，还能上传各种类型的文件到云盘，电脑与手机均可随时下载使用。<br />\n" +
                 "3、个人数据随时管理<br />\n" +
                 "电脑运行了小米云服务助手后，可随时查看或修改手机云服务的个人数据，包括相册、便签、短信、通讯录，数据只要一个地方修改，所有设备自动同步。<br />\n" +
                 "4、远程控制<br />\n" +
                 "电脑运行了小米云服务助手后，可以在客户端中进行发短信、编写便签、定位手机登操作。\n" +
                 "<h3>\n" +
                 "\t小米云服务mac版官方版使用教程\n" +
                 "</h3>\n" +
                 "1、用户安装之后，直接通过小米账号登录软件，登录之后可以开启本地云盘保存文件位置；<br />\n" +
                 "<img src=\"//img.32r.com/uppic/220429/202204291603107979.jpg\" alt=\"\" /><br />\n" +
                 "2、设置完成之后我们就可以看到我们此前小米手机上的照片和其他一些文件了；<br />\n" +
                 "<img src=\"//img.32r.com/uppic/220429/202204291603145474.jpg\" alt=\"\" /><br />\n" +
                 "3、点击左下角的设置就可以设置文件的保存位置和备份需求了。<br />\n" +
                 "<img src=\"//img.32r.com/uppic/220429/202204291603164554.jpg\" alt=\"\" /> \n" +
                 "<h3>\n" +
                 "\t常见问题\n" +
                 "</h3>\n" +
                 "<strong>登录时遇到问题怎么办？</strong><br />\n" +
                 "如果在登录小米云服务时遇到问题，请尝试以下操作：<br />\n" +
                 "1、键入密码时，请确保未启用 Caps Lock 键（密码区分大小写）。<br />\n" +
                 "2、确保已经注册小米帐号，若未注册请先注册小米帐号。<br />\n" +
                 "3、如果您忘记了密码，可以通过手机短信登录，或通过点击忘记密码重置密码。<br />\n" +
                 "<strong>帐号被终止服务怎么办？</strong><br />\n" +
                 "只有以下情况，小米云服务帐号服务才会被终止：<br />\n" +
                 "1、帐号不活跃达一年及以上情况<br />\n" +
                 "根据小米云服务用户协议，不活跃达一年的云服务帐号，将面临被终止服务风险。不活跃帐号达一年：即用户在连续的一年里都未使用过小米云服务。<br />\n" +
                 "2、用户主动选择放弃使用云服务<br />\n" +
                 "若您的帐号不活跃将近一年，我们会向您的设备、绑定的帐号邮箱发送帐号冻结通知。若您在有效日期内激活帐号，您的帐号依然可以正常使用云服务功能。同时您也可以选择不再使用云服务，关闭服务前您务必保存好云端的存储数据，数据一旦清除皆不可恢复。</div>\n" +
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
                 "<div class=\"down_kinList tab_body1\">\n" +
                 "<div class=\"fl dw_addressList deta_cont_item\">\n" +
                 "<div class=\"dw_name\"><span>小米云服务mac版 v2.6.2官方版</span></div>\n" +
                 "<div class=\"w300 gsxzdz\">\n" +
                 "<dl class=\"pt_dwload\">\n" +
                 "<dt>本地下载通道：</dt>\n" +
                 "<dd><a href=\"https://api.32r.com/down/83888/1\" target=\"_blank\" rel=\"nofollow\"><i></i>浙江电信下载</a></dd>\n" +
                 "<dd><a href=\"https://api.32r.com/down/83888/2\" target=\"_blank\" rel=\"nofollow\"><i></i>北京联通下载</a></dd>\n" +
                 "<dd><a href=\"https://api.32r.com/down/83888/10\" target=\"_blank\" rel=\"nofollow\"><i></i>江苏电信下载</a></dd>\n" +
                 "<dd><a href=\"https://api.32r.com/down/83888/4\" target=\"_blank\" rel=\"nofollow\"><i></i>广东电信下载</a></dd>\n" +
                 "</dl>\n" +
                 "</div>\n" +
                 "</div>\n" +
                 "<div class=\"fl dw_addressList deta_cont_item\" style=\"display: none\">\n" +
                 "<div class=\"dw_name\"><a href=\"https://www.32r.com/soft/11891.html\">小米云服务PC客户端 v2.6.2官方版</a></div>\n" +
                 "<div class=\"w300\">\n" +
                 "<dl class=\"pt_dwload\">\n" +
                 "<dt>本地下载通道：</dt>\n" +
                 "<dd><a href=\"https://api.32r.com/down/11891/1\" target=\"_blank\" rel=\"nofollow\"><i></i>浙江电信下载</a></dd>\n" +
                 "<dd><a href=\"https://api.32r.com/down/11891/2\" target=\"_blank\" rel=\"nofollow\"><i></i>北京联通下载</a></dd>\n" +
                 "<dd><a href=\"https://api.32r.com/down/11891/10\" target=\"_blank\" rel=\"nofollow\"><i></i>江苏电信下载</a></dd>\n" +
                 "<dd><a href=\"https://api.32r.com/down/11891/4\" target=\"_blank\" rel=\"nofollow\"><i></i>广东电信下载</a></dd>\n" +
                 "</dl>";
         // 匹配条件，将 (*) 替换为实际的正则表达式通配符 .*?
         String matchPattern = "<div class=\"des\">[参数]<div class=\"loadMore\">";
         // 组合格式
         String resultFormat = "[参数1]";
         // 调用方法提取内容并格式化输出
         String result = spiderExtractAndFormat(input, matchPattern, resultFormat);
         // 输出结果
         System.out.println(result);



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

        /** 示例输入字符串，包含 img 标签和图片链接*/
        String source = "<html><body><img src=\"https://example.com/image1.jpg\" />"
                + "<img src=\"https://example.com/image2.png\" />"
                + "<a href=\"https://example.com/image3.jpg\">Image 3</a>"
                + "https://example.com/image4.webp</body></html>";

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
     * 从输入字符串中提取匹配的内容并按指定格式进行格式化后返回拼接结果
     *
     * @param input        输入的原始字符串，包含需要匹配和提取的内容
     * @param matchPattern 用于匹配的模式字符串，使用 [参数] 表示捕获组，使用 (*) 作为通配符
     * @param resultFormat 格式化结果的模板，使用 [参数1]、[参数2] 等作为占位符
     * @param delimiter    多个结果拼接时的分隔符
     * @return 返回按指定格式格式化并用分隔符拼接的结果字符串
     */
    public static String spiderExtractAndFormat(String input, String matchPattern, String resultFormat, String delimiter) {
        // 将 [参数] 替换为捕获组 ([^\"]+)，将 (*) 替换为合法的 .*? (非贪婪匹配任意字符)
        String regex = matchPattern
                .replace("[参数]", "([^\"]+)")  // 替换 [参数] 为捕获组，捕获非双引号的任何内容
                .replace("(*)", ".*?");         // 将通配符 (*) 替换为非贪婪匹配 .*?

        // 编译正则表达式
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(input);

        // 用于存储所有格式化后的结果
        List<String> results = new ArrayList<>();

        // 循环匹配输入字符串中的所有符合条件的内容
        while (matcher.find()) {
            // 用于存储当前匹配到的各个参数值
            List<String> extractedParams = new ArrayList<>();
            for (int i = 1; i <= matcher.groupCount(); i++) {
                // 添加捕获组的内容到参数列表中
                extractedParams.add(matcher.group(i));
            }

            // 统计格式模板中参数占位符的个数
            int placeholderCount = countPlaceholders(resultFormat);

            // 复制原始的格式化模板
            String formattedResult = resultFormat;

            // 按照占位符顺序替换参数，若参数不足，则用 "无" 填充
            for (int i = 1; i <= placeholderCount; i++) {
                // 获取第 i 个参数，若参数不足则填充 "无"
                String replacement = (i <= extractedParams.size()) ? extractedParams.get(i - 1) : "无";
                // 替换格式中的 [参数i] 占位符
                formattedResult = formattedResult.replace("[参数" + i + "]", replacement);
            }

            // 将格式化后的结果添加到结果集合中
            results.add(formattedResult);
        }

        // 使用指定的分隔符拼接所有格式化后的结果
        return String.join(delimiter, results);
    }


    public static List<String> spiderExtractAndFormatPro(String input, String matchPattern, String resultFormat) {
        // 用于匹配的正则表达式，将 [参数] 替换为捕获组，并将 (*) 替换为合法的 .*?
        String regex = matchPattern
                .replace("[参数]", "([^\"]+)")  // 替换 [参数] 为捕获组
                .replace("(*)", ".*?");         // 将通配符替换为 .*?

        // 编译正则表达式
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(input);

        List<String> results = new ArrayList<>();

        // 持续匹配输入中的所有符合条件的部分
        while (matcher.find()) {
            // 存储当前匹配的参数值
            List<String> extractedParams = new ArrayList<>();
            for (int i = 1; i <= matcher.groupCount(); i++) {
                extractedParams.add(matcher.group(i));  // 捕获组的内容
            }

            // 提取格式中的参数占位符个数
            int placeholderCount = countPlaceholders(resultFormat);

            // 复制原始的 resultFormat
            String formattedResult = resultFormat;

            // 遍历替换参数，如果参数不足，填充 "无" 占位符
            for (int i = 1; i <= placeholderCount; i++) {
                String replacement = (i <= extractedParams.size()) ? extractedParams.get(i - 1) : "无";  // 若参数不足，用 "无" 填充
                formattedResult = formattedResult.replace("[参数" + i + "]", replacement);
            }

            // 将格式化后的结果添加到结果集合中
            results.add(formattedResult);
        }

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

        if(attributes == null || attributes.isEmpty()) {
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

    /***************************************** 文本 转 拼音带限制长度 *****************************************/
    /**
     * 将汉字转换为拼音
     *
     * @param chineseText 需要转换的中文文本
     * @param caseType    大小写类型（0：全小写，1：全大写，2：首字母大写）
     * @param separator   拼音之间的间隔符
     * @param withTone    是否输出带音调的拼音
     * @param maxLength   拼音的最大长度限制
     * @return 转换后的拼音（如果长度超过 maxLength，则进行截取）
     */
    public static String convertToPinyin(String chineseText, int caseType, String separator, boolean withTone, int maxLength) {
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

        // 设置 ü 的显示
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

                        // 拼音拼接
                        pinyinBuilder.append(pinyin).append(separator);

                        // 判断是否已达到最大长度限制
                        if (pinyinBuilder.length() >= maxLength) {
                            break;
                        }
                    }
                } else {
                    pinyinBuilder.append(c); // 非汉字字符原样保留

                    // 判断是否已达到最大长度限制
                    if (pinyinBuilder.length() >= maxLength) {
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

        // 如果拼音长度超过最大长度限制，则进行截取
        if (pinyinBuilder.length() > maxLength) {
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

        if (!avoidTagsMode) {
            // 简单模式：不考虑标签，随意插入
            for (int i = 0; i < insertCount; i++) {
                int randomPosition = random.nextInt(result.length());
                result.insert(randomPosition, contentToInsert);
            }
        } else {
            // 考虑标签模式：不会插入到标签内部
            List<Integer> validPositions = getValidInsertionPositions(htmlSource);

            for (int i = 0; i < insertCount && !validPositions.isEmpty(); i++) {
                int randomIndex = random.nextInt(validPositions.size());
                int insertPosition = validPositions.get(randomIndex);
                result.insert(insertPosition, contentToInsert);

                // 每次插入后，更新合法插入位置
                validPositions = updateValidPositionsAfterInsert(validPositions, insertPosition, contentToInsert.length());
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


}
