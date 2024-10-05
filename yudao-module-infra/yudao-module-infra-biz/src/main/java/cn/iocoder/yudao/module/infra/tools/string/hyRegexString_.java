package cn.iocoder.yudao.module.infra.tools.string;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


/**
 * @author hy-yfd
 * @date 2024/9/28 9:58
 * 代码说明：使用正则表达式处理字符串
 * 1。spiderExtractAndFormat：局限给spider调用使用，主要用于采集字段，(*)为通配符，[参数]为占位符【详见调用示例代码】
 * 2。
 */

public class hyRegexString_ {


    public static void main(String[] args) {
        /** 对应采集规则中，获取字段功能 */
         String input = "<meta name=\"keywords\" content=\"学次元,学次元网,探索学海,踏上学次元\"/>" +
         "<meta name=\"description\" content=\"与学习为伴，与智慧同行。《学次元》汇聚资源，引领你不断前行。\"/>"+
         "<link rel=\"canonical\" href=\"https://www.xueciyuan.com/\">";
         // 匹配条件，将 (*) 替换为实际的正则表达式通配符 .*?
         String matchPattern = "keywords(*)=\"[参数]\"(*)description(*)=\"[参数]\"(*)canonical(*)=\"[参数]\"";
         // 组合格式
         String resultFormat = "关键字：[参数1]###描述：[参数2]###额外内容：[参数3]";
         // 调用方法提取内容并格式化输出
         String result = spiderExtractAndFormat(input, matchPattern, resultFormat);
         // 输出结果
         System.out.println(result);


        /** 通过正则表达式 只保留字符串
         String input = "Hello, 你好! 123 @#$%^&*()";
         // 使用默认正则表达式，保留中文、英文字母和数字
         String result = cleanString(input);
         System.out.println("留中文、英文字母和数字: " + result);
         // 仅保留中文字符和数字
         result = cleanString(input, "[^\\u4e00-\\u9fa50-9]");
         System.out.println("保留中文字符和数字: " + result);
         // 仅保留英文字母
         result = cleanString(input, "[^a-zA-Z]");
         System.out.println("保留英文字母: " + result);
         */

        /** 批量替换内容 - 调用实例代码
         // 原始字符串
         String originalText = "Hello world! This is a test. Please replace test and hello.";
         // 创建一个 Map，存储需要替换的键值对
         Map<String, String> replacements = new HashMap<>();
         replacements.put("Hello", "<<666>>");
         replacements.put("test", "<<666>>");
         replacements.put("hello", "<<666>>");
//         replacements.put("Hello", "<<666>>");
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

        /** 提取关键内容 - 调用示例代码
         String webSource = "aabbTTTTTlccXXeedddddhhhh iiiippppccc aabbccXXeedddddhhhh iiiippppccc aabbccXXeedddddhhhh iiiippppccc aabbccXXeedddddhhhh iiiippppccc aabbccXXeedddddhhhh iiiipAAAAApppccc";
         String start = "TTTTT(*)XXee";
         String start1 = "TTTTT";
         String end = "AAAAA";

         String extractedWithMarkers = extractContent(webSource, start1, end);
         // 调用方法提取内容，传入 true 保留标志
//                 String extractedWithMarkers = extractContentS(webSource, start, end);
         // 调用方法提取内容，传入 false 不保留标志
         //        String extractedWithoutMarkers = extractContentE(webSource, start, end);

         //        String extractedWithMarkers = extractContent(webSource, start, end, true);
         //        String extractedWithoutMarkers = extractContent(webSource, start, end, false);
         System.out.println("保留标志的提取内容: " + extractedWithMarkers);
         //        System.out.println("不保留标志的提取内容: " + extractedWithoutMarkers);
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
         List<String> result = extract(source, regex);
         // 输出提取的结果
         System.out.println("提取到的内容:");
         result.forEach(System.out::println);
         */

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
                .replace("[参数]", "([^\"]+)")  // 替换 [参数] 为捕获组
                .replace("(*)", ".*?");         // 将通配符替换为 .*?

        // 编译正则表达式
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(input);

        // 存储提取到的参数值
        String[] extractedParams = new String[10]; // 假设最多能提取10个参数
        int index = 0;

        // 遍历匹配的内容，提取参数值
        if (matcher.find()) {
            for (int i = 1; i <= matcher.groupCount(); i++) {
                extractedParams[index] = matcher.group(i);  // 捕获组的内容
                index++;
            }
        }

        // 提取格式中的参数占位符个数
        int placeholderCount = countPlaceholders(resultFormat);

        // 遍历替换参数，如果参数不足，填充 "无" 占位符
        for (int i = 1; i <= placeholderCount; i++) {
            String replacement = (i <= index) ? extractedParams[i - 1] : "无";  // 若参数不足，用 "无" 填充
            resultFormat = resultFormat.replace("[参数" + i + "]", replacement);
        }

        return resultFormat;
    }

    /**
     * 统计结果格式中参数占位符的个数
     *
     * @param resultFormat 组合结果的格式
     * @return 占位符的数量
     */
    private static int countPlaceholders(String resultFormat) {
        Matcher matcher = Pattern.compile("\\[参数\\d+\\]").matcher(resultFormat);
        int count = 0;
        while (matcher.find()) {
            count++;
        }
        return count;
    }


    /**
     * 清除字符串中除指定正则表达式匹配的内容以外的所有内容
     *
     * @param input 输入的字符串
     * @param regex 保留内容的正则表达式（默认保留中文、英文字母和数字）
     * @return 处理后的字符串，仅保留正则表达式匹配的内容
     * @throws IllegalArgumentException 内容为空或无效时抛出
     */
    public static String cleanString(String input, String regex) {
        if (input == null || input.isEmpty()) {
            throw new IllegalArgumentException("Invalid input string!");
        }
        // 默认正则表达式，保留中文字符、英文字母和数字
        if (regex == null || regex.isEmpty()) {
            regex = "[^\\u4e00-\\u9fa5a-zA-Z0-9]";
        }
        // 使用正则表达式匹配内容
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(input);
        // 替换所有匹配到的字符为空字符串
        String cleanedString = matcher.replaceAll("");
        return cleanedString;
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
     * 根据输入的模式构建正则表达式，如果包含(*)，则表示模糊匹配，(*)表示匹配任意字符
     *
     * @param pattern 输入的模式字符串
     * @return 对应的正则表达式字符串
     */
    private static String buildRegex(String pattern) {
        // 将 (*) 替换为匹配任意字符的正则表达式 .*
        return pattern.replace("(*)", ".*?");
    }


    /**
     * 清除字符串中除中文、英文字母和数字以外的所有内容
     *
     * @param input 输入的字符串
     * @return 处理后的字符串，仅包含中文、英文字母和数字
     */
    public static String cleanString(String input) {
        if (input == null || input.isEmpty()) {
            throw new IllegalArgumentException("Invalid input string!");
        }
        // 正则表达式匹配中文字符、英文字母和数字
        String regex = "[^\\u4e00-\\u9fa5a-zA-Z0-9]";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(input);
        // 替换所有匹配到的字符为空字符串
        String cleanedString = matcher.replaceAll("");
        return cleanedString;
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

    /**
     * 查找字符串中匹配正则表达式的部分
     *
     * @param input 输入字符串
     * @param regex 正则表达式
     * @return 是否存在匹配项
     */
    public static boolean find(String input, String regex) {
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(input);
        return matcher.find();
    }

    /**
     * 验证字符串是否完全匹配正则表达式
     *
     * @param input 输入字符串
     * @param regex 正则表达式
     * @return 是否完全匹配
     */
    public static boolean validate(String input, String regex) {
        return input.matches(regex);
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

        // return source.replaceAll(regex, replacement);  // 另一种代码形式
    }


    /**
     * 使用正则表达式提取匹配的内容
     *
     * @param source 需要被处理的字符串
     * @param regex  正则表达式
     * @return 匹配的内容列表
     */
    public static List<String> extract(String source, String regex) {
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


}
