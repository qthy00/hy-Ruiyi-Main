package cn.iocoder.yudao.module.system.tools.string;

import java.util.regex.Matcher;
import java.util.regex.Pattern;


/**
 * 通过正则表达式，处理指定字符串
 */


public class cleanString_ {




    // 调用示例
    public static void main(String[] args) {
        try {
            String input = "Hello, 你好! 123 @#$%^&*()";

            // 使用默认正则表达式，保留中文、英文字母和数字
            String result = cleanString(input);
            System.out.println("Original: " + input);
            System.out.println("Cleaned (default): " + result);

            // 仅保留中文字符和数字
            result = cleanString(input, "[^\\u4e00-\\u9fa50-9]");
            System.out.println("Cleaned (Chinese & Numbers): " + result);

            // 仅保留英文字母
            result = cleanString(input, "[^a-zA-Z]");
            System.out.println("Cleaned (English letters only): " + result);

        } catch (IllegalArgumentException e) {
            e.printStackTrace();
        }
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


}
