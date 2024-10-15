package cn.iocoder.yudao.module.spider.tools;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author hy-yfd
 * @date 2024/10/14 6:10
 * 代码说明：
 *  1。
 */


public class HyConvertTime {


    public static void main(String[] args) {
        // 示例输入
        String input1 = "Today is yyyy-MM-dd HH:mm:ss";     // 非严格模式
        String input2 = "Today is [yyyy]-【MM】-[dd]";  // 严格模式

        String input3 = "d://qthy/yyyyddMM/HHMM/111.png";


        // 非严格模式调用
        String result1 = convertDateTimeFormat(input1, false);
        System.out.println("Non-strict mode result: " + result1);

        // 严格模式调用
        String result2 = convertDateTimeFormat(input2, true);
        System.out.println("Strict mode result: " + result2);

        // 严格模式调用
        String result3 = convertDateTimeFormat(input3, false);
        System.out.println("Strict mode result: " + result3);


        // 示例输入，非严格模式下的路径字符串
        String input4 = "d://qthy/yyyyddMM/HHMM/111.png";

        // 非严格模式调用
        String result4 = convertDateTimeFormat(input4, false);
        System.out.println("Non-strict mode result: " + result4);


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
        StringBuffer result = new StringBuffer();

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

}
