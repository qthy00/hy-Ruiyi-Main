package cn.iocoder.yudao.module.cms.tools;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class String_ {


    /**
     * 组合文件名功能说明：
     * 1. 传递多个集合，或者文件配置，如（主语、修饰语等）生成随机标题
     * 2. 需要配置标题限制长度、分隔符、前缀和后缀
     * 3.
     */



    /**
     * 题目字符串特殊符号处理
     * 1. 末尾英文符号如：.\?\!等，替换为。\？\！
     * 2. 统一替换关键括号如：( )替换为（） 。 括号中间不管有几个空格，统一替换成（　）。
     * 3. 统一替换关键符号如：,\*\; 替换为，\×\；
     * 4. 限制替换，前后不是数字的情况下，把:替换为：
     * 5. 限制替换，前后不是数字的情况下，把.替换为。
     */



    /**
     * 比较字符串，返回int类型匹配百分比
     * @param hy-yfd
     */
    public static void main(String[] args) {
        // 示例调用
        String str1 = "hallo2222222333339999999lkjhg";
        String str2 = "9999999hello222222233333kjhg";

        int similarity = compareStrings(str1, str2);
        System.out.println("相似度百分比: " + similarity);
    }


    /**
     * 比较两个字符串的相似度，并返回相似度百分比（0-100）
     *
     * @param str1 第一个字符串
     * @param str2 第二个字符串
     * @return 相似度百分比（0-100）
     */
    public static int compareStrings(String str1, String str2) {
        if (str1 == null || str2 == null) {
            throw new IllegalArgumentException("Invalid input strings!");
        }
        // 计算编辑距离（Levenshtein distance）
        int distance = calculateLevenshteinDistance(str1, str2);
        int maxLen = Math.max(str1.length(), str2.length());
        // 计算相似度百分比
        double similarity = (1.0 - (double) distance / maxLen) * 100;
        return (int) similarity;
    }

    /**
     * 计算两个字符串之间的编辑距离（Levenshtein distance）
     *
     * @param str1 第一个字符串
     * @param str2 第二个字符串
     * @return 编辑距离
     */
    private static int calculateLevenshteinDistance(String str1, String str2) {
        // 获取第一个字符串的长度
        int len1 = str1.length();
        // 获取第二个字符串的长度
        int len2 = str2.length();
        // 创建一个二维数组，用于存储编辑距离
        // dp[i][j] 表示 str1 的前 i 个字符和 str2 的前 j 个字符之间的编辑距离
        int[][] dp = new int[len1 + 1][len2 + 1];
        // 遍历第一个字符串的每个字符，包括空字符
        for (int i = 0; i <= len1; i++) {
            // 遍历第二个字符串的每个字符，包括空字符
            for (int j = 0; j <= len2; j++) {
                // 如果第一个字符串为空，则编辑距离等于第二个字符串的长度
                if (i == 0) {
                    dp[i][j] = j;
                    // 如果第二个字符串为空，则编辑距离等于第一个字符串的长度
                } else if (j == 0) {
                    dp[i][j] = i;
                    // 如果两个字符串的当前字符相同，不需要操作，取前面的编辑距离
                } else {
                    // cost 表示替换操作的代价，如果字符相同则为0，否则为1
                    int cost = (str1.charAt(i - 1) == str2.charAt(j - 1)) ? 0 : 1;
                    // 计算 dp[i][j]，取三种操作中的最小值：
                    // 1. 删除一个字符（dp[i-1][j] + 1）
                    // 2. 插入一个字符（dp[i][j-1] + 1）
                    // 3. 替换一个字符（dp[i-1][j-1] + cost）
                    dp[i][j] = Math.min(
                            Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                            dp[i - 1][j - 1] + cost
                    );
                }
            }
        }
        // 返回两个字符串的编辑距离，即 dp[len1][len2]
        return dp[len1][len2];
    }


    /**
     * 取字符串中指定内容。
     * */

    // 调用示例
//    public static void main(String[] args) {
//        try {
//            String input = "Hello, 你好! 123 @#$%^&*()";
//
//            // 使用默认正则表达式，保留中文、英文字母和数字
//            String result = cleanString(input);
//            System.out.println("Original: " + input);
//            System.out.println("Cleaned (default): " + result);
//
//            // 仅保留中文字符和数字
//            result = cleanString(input, "[^\\u4e00-\\u9fa50-9]");
//            System.out.println("Cleaned (Chinese & Numbers): " + result);
//
//            // 仅保留英文字母
//            result = cleanString(input, "[^a-zA-Z]");
//            System.out.println("Cleaned (English letters only): " + result);
//
//        } catch (IllegalArgumentException e) {
//            e.printStackTrace();
//        }
//    }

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
