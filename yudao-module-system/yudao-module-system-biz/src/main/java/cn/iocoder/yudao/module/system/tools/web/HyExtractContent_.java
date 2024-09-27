package cn.iocoder.yudao.module.system.tools.web;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.List;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.util.HashSet;
import java.util.Set;
import java.text.SimpleDateFormat;


/**
 * @author hy-yfd
 * @date 2024/9/21 11:45
 * 代码说明：
 * 一：匹配文本内容，从源码中提取关键性内容。功能区分三个方法
 * 1。extractContent为普通没有模糊匹配功能，执行效率快2-3倍，三个方法都区分大小写。如果硬性匹配则建议调用该方法。（执行代码耗时：340900 纳秒）
 * 2。extractContentS：支持模糊匹配，从前往后查找第一次标志。 通配符固定使用 (*) 来表示，并且支持多重通配（执行代码耗时：960800 纳秒）
 * 3。extractContentE：支持模糊匹配，从后往前查找匹配。 通配符固定使用 (*) 来表示，倒叙匹配并不需要多重通配（执行代码耗时：726600 纳秒）
 * 调用说明：
 * 参数1：aabbTTTTTlccXXeedddddhhhh iiiippppccc aabbccXXeedddddhhhh iiiippppccc aabbccXXeedddddhhhh iiiippppccc aabbccXXeedddddhhhh iiiippppccc aabbccXXeedddddhhhh iiiipAAAAApppccc
 * 参数2：TTTTT(*)XXee
 * 参数3：AAAAA
 * extractContentS 返回结果：dddddhhhh iiiippppccc aabbccXXeedddddhhhh iiiippppccc aabbccXXeedddddhhhh iiiippppccc aabbccXXeedddddhhhh iiiippppccc aabbccXXeedddddhhhh iiiip
 * extractContentE 返回结果：dddddhhhh iiiip
 * 二、批量替换文本中的内容，传递参数map集合，key匹配值，value替换值。支持多组数据，支持多次出现即全部替换。返回处理后的字符串（执行代码耗时：1056000 纳秒）
 * 三、循环提取文本内容，重复标签等，从源码中提取图片集等
 * extractContentPro：支持模糊匹配，通配符固定使用 (*) 来表示，并且支持多重通配。返回提取到的内容集合（执行代码耗时：1220600 纳秒）
 * 调用说明： List<String> extractedContents = extractContentPro(originalText, startPattern, endPattern);
 * 参数1： "QQQQQQ\n<li><img src=\"https://111SSS /></li>\n<li><img src=\"https://222SSS /></li>\n<li><img src=\"https://333SSS /></li>\nEEEEEE";
 * 参数2："<li><img(*)src=";
 * 参数3："/>(*)</li>";
 * 返回结果：["https://111SSS, "https://222SSS, "https://333SSS]
 * 四、清除html标签中的样式和属性，用于提取不同网站文章时，属性样式混乱，清除后自己网址统一样式。
 * 五、清除html标签，保留内容。
 * 六、过滤html整个标签。
 * 七、通过正则表达式替换内容，返回处理后文本。补充说明：如果要过滤指定内容，只要把第三个参数传递空字符串，则可实现过滤。
 * 八、通过正则表达式提取内容，返回提取的内容集合
 * 九、内容摘要，截取字符串指定长度，支持正向和反向截取。汉字和字母都按数量 1 计算
 * 十、内容前后增加指定文本
 * 十一、计算文本长度
 * 十二、随机位置插入内容，默认无参则完全随机插入，第三个参数true则避免插入到HTML标签内以防止混乱
 * 十三、通过时间变化，数值变化，字母变化等，批量处理url地址，返回集合
 * 十四、
 * <p>
 * 支持多重模糊匹配，通配符 (*) ，执行效率比没有模糊匹配的 extractContent方法要慢2-3倍；
 * 2。
 */


public class HyExtractContent_ {


    public static void main(String[] args) {

        //long statTime = System.currentTimeMillis();   //毫秒
        long qs = System.nanoTime();        //纳秒

/** 提取关键内容 - 调用示例代码
 String webSource = "aabbTTTTTlccXXeedddddhhhh iiiippppccc aabbccXXeedddddhhhh iiiippppccc aabbccXXeedddddhhhh iiiippppccc aabbccXXeedddddhhhh iiiippppccc aabbccXXeedddddhhhh iiiipAAAAApppccc";
 String start = "TTTTT(*)XXee";
 String start1 = "TTTTT";
 String end = "AAAAA";

 String extractedWithMarkers = extractContent(webSource, start1, end);
 // 调用方法提取内容，传入 true 保留标志
 //        String extractedWithMarkers = extractContentS(webSource, start, end);
 // 调用方法提取内容，传入 false 不保留标志
 //        String extractedWithoutMarkers = extractContentE(webSource, start, end);

 //        String extractedWithMarkers = extractContent(webSource, start, end, true);
 //        String extractedWithoutMarkers = extractContent(webSource, start, end, false);
 System.out.println("保留标志的提取内容: " + extractedWithMarkers);
 //        System.out.println("不保留标志的提取内容: " + extractedWithoutMarkers);
 */

        /** 批量替换内容 - 调用实例代码
         // 原始字符串
         String originalText = "Hello world! This is a test. Please replace test and hello.";
         // 创建一个 Map，存储需要替换的键值对
         Map<String, String> replacements = new HashMap<>();
         replacements.put("Hello", "Hi");
         replacements.put("test", "experiment");
         replacements.put("hello", "greeting");
         String updatedText = replaceText(originalText, replacements);
         System.out.println("处理后的字符串: " + updatedText);
         */

        /** 循环提取关键内容 图片集
         // 示例文本
         String originalText = "QQQQQQ\n<li><img src=\"https://111SSS /></li>\n<li><img src=\"https://222SSS /></li>\n<li><img src=\"https://333SSS /></li>\nEEEEEE";

         // 提取功能示例
         String startPattern = "<li><img(*)src=";
         String endPattern = "/>(*)</li>";
         List<String> extractedContents = extractContentPro(originalText, startPattern, endPattern);
         System.out.println("提取的内容: " + extractedContents);
         */

        /** 清除html标签内的样式和属性 - 调用示例
         String htmlSource = "<p title=\"666\" class=\"fw_dy\">111</p>" +
         "<p class=\"art-img\" style=\"djj\">222</p>" +
         "<p class=\"art-img\" id=\"dyy\">333</p>" +
         "<a dd_name=\"收藏商品\" href=\"lj\">444</a>" +
         "<h1 class=\"header\"><li class=\"on\">555</li></h1>" +

         "<img class=\"app\" src=\"app.jpg\">";
         Set<String> tagsToClean = new HashSet<>(Arrays.asList("p", "a", "h1", "img"));
         // 要删除的属性
         //        Set<String> attributesToRemove = new HashSet<>(Arrays.asList("class", "style", "id", "title", "alt"));
         Set<String> attributesToRemove = new HashSet<>(Arrays.asList("class", "style", "id", "alt"));
         // 执行清理
         String cleanedHtml = cleanHtml(htmlSource, tagsToClean, attributesToRemove);
         System.out.println("处理后的 HTML 源码:\n" + cleanedHtml);
         */

        /** 过滤整个标签 调用示例
         String htmlSource = "<h1>标题</h1><p>这是一个段落。</p><div><p>这个段落也会被清除。</p></div><span>这将被保留。</span>";
         Set<String> tagsToRemove = new HashSet<>(Arrays.asList("p", "div","span"));
         String cleanedHtml = removeTags(htmlSource, tagsToRemove);
         System.out.println("处理后的 HTML 源码:\n" + cleanedHtml);
         */

        /** 清理标签，保留标签里的内容 - 调用示例
         String htmlSource = "<h1>标题</h1><p>这是一个段落。</p><div><p>这个段落也会被清除。</p></div><span>这将被保留。</span>";
         Set<String> tagsToRemove = new HashSet<>(Arrays.asList("h1", "p", "div"));
         // 执行标签清除但保留内容
         String cleanedHtml = removeTagsButKeepContent(htmlSource, tagsToRemove);
         System.out.println("处理后的 HTML 源码:\n" + cleanedHtml);
         */

        /** 通过传递正则表达式，替换字符串中内容。 - 调用示例
         String source = "This is a test st1ring. It cont666ains some numbers like 123 and 456.";
         String regex = "\\d+";
         String replacement = "[NUMBER]";
         String result = replaceWithRegex(source, regex, replacement);
         System.out.println("处理后的字符串:\n" + result);
         */

        /** 通过正则表达式提取内容，返回提取的内容集合 - 调用示例
         String source = "Emails: john.doe@example.com, jane.smith@company.org.";
         // 正则表达式匹配电子邮件地址
         String regex = "[\\w.%+-]+@[\\w.-]+\\.[a-zA-Z]{2,6}";
         // 执行正则提取
         List<String> result = extractWithRegex(source, regex);
         // 输出提取的结果
         System.out.println("提取到的内容:");
         result.forEach(System.out::println);
         */

        /** 自动摘要 - 调用示例
         //String source = "This is a sample string for truncation.";
         String source = "请我额人太有哦怕啊是的分个好几块了这些才吧你吗";
         // 从头部截取
         System.out.println("从头截取10个字符:");
         System.out.println(truncateString(source, 10));
         // 从末尾截取
         System.out.println("从末尾截取10个字符:");
         System.out.println(truncateString(source, 10, true));
         // 默认从头截取
         System.out.println("使用默认方法从头截取20个字符:");
         System.out.println(truncateString(source, 20));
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


        /** 计算字符串长度 - 调用实例
         String source = "Hello 你好 World 世界";
         // 计算长度，英文字母占 1，汉字占 2
         int lengthDefault = calculateStringLength(source);
         System.out.println("默认计算方式长度: " + lengthDefault); // 输出: 21
         // 计算长度，将所有字符都占 1 个数量
         int lengthAllOne = calculateStringLength(source, true);
         System.out.println("所有字符占 1 长度: " + lengthAllOne); // 输出: 17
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

        /** 批量处理url地址，返回集合*/
        //String urlTemplate = "https://www.qq.com/data/180-[param].html";
        //// 数字变化
        //List<String> numericUrls = generateUrls(urlTemplate, "110000-1000000");
        //System.out.println("数字变化的 URLs:");
        //numericUrls.forEach(System.out::println);
        //// 字母变化
        //List<String> letterUrls = generateUrls(urlTemplate, "F-Z");
        //System.out.println("字母变化的 URLs:");
        //letterUrls.forEach(System.out::println);
        //// 日期变化
        //List<String> dateUrls = generateUrls(urlTemplate, "ddyyyyMM", -10, 0);
        //System.out.println("日期变化的 URLs（10天前到今天）:");
        //dateUrls.forEach(System.out::println);
        //
        //List<String> dateUrlsFuture = generateUrls(urlTemplate, "yyyyddMM", 0, 10);
        //System.out.println("日期变化的 URLs（今天到10天后）:");
        //dateUrlsFuture.forEach(System.out::println);
        //
        //
        //long js = System.nanoTime();
        //
        //long executionTime = js - qs;
        //System.out.println("执行代码耗时：" + executionTime + " 纳秒");

    }



    /**
     * 处理 URL 地址，支持数字、字母和时间的变化
     *
     * @param urlTemplate  URL 模板，例如 "https://www.qq.com/data/180-[param].html"
     * @param changeParam  变化参数，例如 "1-3"、"a-c"、"A-Z"、"aa-zz"、"yyyyMMdd"
     * @return 生成的 URL 地址集合
     */
    public static List<String> generateUrls(String urlTemplate, String changeParam) {
        List<String> urls = new ArrayList<>();

        // 判断变化参数类型
        if (changeParam.matches("\\d+-\\d+")) { // 数字变化
            String[] parts = changeParam.split("-");
            int start = Integer.parseInt(parts[0]);
            int end = Integer.parseInt(parts[1]);

            for (int i = start; i <= end; i++) {
                urls.add(urlTemplate.replace("[param]", String.valueOf(i)));
            }
        } else if (changeParam.matches("[a-zA-Z]-[a-zA-Z]")) { // 单字母变化
            char start = changeParam.charAt(0);
            char end = changeParam.charAt(2);

            for (char c = start; c <= end; c++) {
                urls.add(urlTemplate.replace("[param]", String.valueOf(c)));
            }
        }
        return urls;
    }

    /**
     * 通过时间变化生成 URL 地址
     *
     * @param urlTemplate  URL 模板
     * @param dateFormat   时间格式，例如 "yyyyMMdd"、"MMddyyyy"等
     * @param rangeStart   范围开始，例如 -10（表示10天前）
     * @param rangeEnd     范围结束，例如 10（表示10天后）
     * @return 生成的 URL 地址集合
     */
    public static List<String> generateUrls(String urlTemplate, String dateFormat, int rangeStart, int rangeEnd) {
        List<String> urls = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat(dateFormat);
        Calendar calendar = Calendar.getInstance();

        // 当前日期
        Date currentDate = calendar.getTime();

        // 计算变化范围
        for (int i = rangeStart; i <= rangeEnd; i++) {
            calendar.setTime(currentDate);
            calendar.add(Calendar.DAY_OF_YEAR, i);
            String formattedDate = sdf.format(calendar.getTime());
            urls.add(urlTemplate.replace("[param]", formattedDate));
        }

        return urls;
    }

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


    /**
     * 截取指定字符串的长度
     *
     * @param source  需要被处理的字符串
     * @param length  截取的长度
     * @param fromEnd 是否从末尾开始截取（默认为 false 表示从头截取）
     * @return 截取后的字符串
     */
    public static String truncateString(String source, int length, boolean fromEnd) {
        if (source == null || length <= 0) {
            return "";
        }

        // 如果从末尾开始截取
        if (fromEnd) {
            return length > source.length() ? source : source.substring(source.length() - length);
        }

        // 默认从头部截取
        return length > source.length() ? source : source.substring(0, length);
    }

    /**
     * 重载方法：如果没有提供 fromEnd 参数，默认从头截取
     *
     * @param source 需要被处理的字符串
     * @param length 截取的长度
     * @return 截取后的字符串
     */
    public static String truncateString(String source, int length) {
        return truncateString(source, length, false);  // 默认从头截取
    }


    /**
     * 使用正则表达式提取匹配的内容
     *
     * @param source 需要被处理的字符串
     * @param regex  正则表达式
     * @return 匹配的内容列表
     */
    public static List<String> extractWithRegex(String source, String regex) {
        List<String> extractedValues = new ArrayList<>();

        // 编译正则表达式
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(source);

        // 查找匹配的内容并添加到列表中
        while (matcher.find()) {
            extractedValues.add(matcher.group());
        }

        return extractedValues;
    }


    /**
     * 使用正则表达式替换内容
     *
     * @param source      需要被处理的字符串
     * @param regex       正则表达式
     * @param replacement 替换后的内容
     * @return 处理后的字符串
     */
    public static String replaceWithRegex(String source, String regex, String replacement) {
        // 编译正则表达式
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(source);

        // 使用正则表达式进行替换
        return matcher.replaceAll(replacement);
    }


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
//            element.clearAttributes(); // 清除所有其他自定义属性
        }

        // 递归清理子元素
        for (Element child : element.children()) {
            cleanElement(child, attributes);
        }
    }


    /**
     * 提取指定内容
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


    public static String extractContentS(String source, String startPattern, String endPattern) {
        // 构建正则表达式，处理起始和结束标志中的模糊匹配
        String startRegex = buildRegex(startPattern);
        String endRegex = buildRegex(endPattern);

        // 编译正则表达式
        Pattern startPatternCompiled = Pattern.compile(startRegex, Pattern.DOTALL); // DOTALL 模式下，"." 匹配换行符
        Pattern endPatternCompiled = Pattern.compile(endRegex, Pattern.DOTALL);

        // 查找从起始标志到结束标志的部分
        Matcher startMatcher = startPatternCompiled.matcher(source);
        if (startMatcher.find()) {
            int startIndex = startMatcher.end();  // 获取起始匹配的结束位置
            Matcher endMatcher = endPatternCompiled.matcher(source);
            if (endMatcher.find(startIndex)) { // 从起始位置后的部分开始匹配结束标志
                int endIndex = endMatcher.start();
                // 不保留标志，只返回中间的部分
                return source.substring(startIndex, endIndex);
            }
        }
        return null; // 如果没有匹配到，返回 null
    }

    /**
     * 从网页源码中截取从起始标志到结束标志的内容，并根据标志是否包含(*)进行模糊匹配
     *
     * @param source         网页源码
     * @param startPattern   起始标志，包含(*)表示模糊匹配
     * @param endPattern     结束标志，包含(*)表示模糊匹配
     * @param includeMarkers 是否保留起始和结束标志
     * @return 匹配到的内容，如果没有找到则返回 null
     */
    public static String extractContentS(String source, String startPattern, String endPattern, boolean includeMarkers) {
        // 构建正则表达式，处理起始和结束标志中的模糊匹配
        String startRegex = buildRegex(startPattern);
        String endRegex = buildRegex(endPattern);

        // 编译正则表达式
        Pattern startPatternCompiled = Pattern.compile(startRegex, Pattern.DOTALL); // DOTALL 模式下，"." 匹配换行符
        Pattern endPatternCompiled = Pattern.compile(endRegex, Pattern.DOTALL);

        // 查找从起始标志到结束标志的部分
        Matcher startMatcher = startPatternCompiled.matcher(source);
        if (startMatcher.find()) {
            int startIndex = startMatcher.end();  // 获取起始匹配的结束位置
            Matcher endMatcher = endPatternCompiled.matcher(source);
            if (endMatcher.find(startIndex)) { // 从起始位置后的部分开始匹配结束标志
                int endIndex = endMatcher.start();
                if (includeMarkers) {
                    // 保留标志，返回完整匹配
                    return source.substring(startMatcher.start(), endMatcher.end());
                } else {
                    // 不保留标志，只返回中间的部分
                    //return source.substring(startIndex, endIndex).trim();     // 会清除前后空格
                    return source.substring(startIndex, endIndex);
                }
            }
        }
        return null; // 如果没有匹配到，返回 null
    }

    public static String extractContentE(String source, String startPattern, String endPattern) {
        // 分解 startPattern：将其分成通配符 (*) 前后的两部分
        String[] startParts = startPattern.split("\\(\\*\\)", 2); // 使用正则将通配符作为分隔符
        String startPrefix = startParts[0];  // 获取通配符 (*) 前面的部分
        String startSuffix = startParts.length > 1 ? startParts[1] : "";  // 获取通配符 (*) 后面的部分，如果存在

        // 查找前半部分（startPrefix）匹配的第一个出现位置
        int startPrefixIndex = source.indexOf(startPrefix);
        if (startPrefixIndex == -1) {
            return null;  // 如果前半部分未找到，直接返回 null
        }

        // 起始点为前缀匹配到的位置之后
        int startSearchIndex = startPrefixIndex + startPrefix.length();

        // 倒着查找后半部分（startSuffix）的匹配
        int startSuffixIndex = -1;
        if (!startSuffix.isEmpty()) {
            // 如果有 startSuffix，则从文本末尾倒序查找它
            for (int i = source.length(); i >= startSearchIndex; i--) {
                // 检查从 startSearchIndex 到当前字符的子串是否以 startSuffix 结尾
                if (source.substring(startSearchIndex, i).endsWith(startSuffix)) {
                    startSuffixIndex = i;
                    break;
                }
            }
        } else {
            // 如果没有 startSuffix，直接使用起始搜索点
            startSuffixIndex = startSearchIndex;
        }
        // 查找结束标志（endPattern）
        Pattern endPatternCompiled = Pattern.compile(Pattern.quote(endPattern), Pattern.DOTALL);  // 处理结束标志的正则表达式，支持跨行匹配
        Matcher endMatcher = endPatternCompiled.matcher(source);

        // 从找到的 startSuffix 位置开始查找 endPattern
        if (startSuffixIndex != -1 && endMatcher.find(startSuffixIndex)) {
            int endIndex = endMatcher.start();  // 结束标志的起始位置

            // 返回不保留标志的提取内容，即从 startSuffix 结束到 endPattern 起始之间的内容
            return source.substring(startSuffixIndex, endIndex);
        }

        return null;  // 如果没有匹配到结束标志，返回 null
    }


    public static String extractContent(String source, String startPattern, String endPattern) {
        // 直接查找起始标志和结束标志的位置
        int startIndex = source.indexOf(startPattern);
        if (startIndex != -1) {
            // 从起始标志之后的位置开始查找结束标志
            int endIndex = source.indexOf(endPattern, startIndex + startPattern.length());
            if (endIndex != -1) {
                // 不保留标志，返回中间部分
                return source.substring(startIndex + startPattern.length(), endIndex);
            }
        }
        return null; // 如果没有匹配到，返回 null
    }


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
