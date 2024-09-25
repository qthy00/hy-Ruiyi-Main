package cn.iocoder.yudao.module.system.tools.string;


import java.util.*;

/**
 * @author hy-yfd
 * 用于文本的重复检查，逐字匹配
 * 功能说明：
 * 1.接受一个包含标题的Map集合（键为ID，值为标题）。
 * 2.根据用户设定的重复率阈值，检测标题是否重复。
 * 3.如果两个标题在处理后的内容上相似度超过指定的阈值（百分比），则认为它们是重复的。
 * 4.使用正则表达式清理文本内容（可选），以便在匹配之前去除无关的字符。
 * 5.返回所有重复的标题ID，按组返回，每个组中的ID表示它们的标题是相互重复的。
 */


public class infoRepeat_ {


    public static void main(String[] args) {
        // 示例数据
        Map<Integer, String> titleMap = new HashMap<>();
        titleMap.put(1, "11111111111");
        titleMap.put(2, "1111111111111");
        titleMap.put(3, "11111111111111");
        titleMap.put(4, "22222222222");
        titleMap.put(5, "2222222222222");
        titleMap.put(6, "33333333333333");
        titleMap.put(7, "444444444444444");
        titleMap.put(8, "5555555555555555");
        titleMap.put(9, "6666666666666666");
        titleMap.put(10, "2111111111111111");
        titleMap.put(11, "1111111111111112");
        titleMap.put(12, "444444444444444");
        titleMap.put(13, "6666666666666666");


        // 设置阈值和正则表达式（只保留中文和英文字母）
        int threshold = 80;
        //String regex = "[^a-zA-Z\u4e00-\u9fa5]";      // 只保留汉字和字母
        String regex = "[^\\u4e00-\\u9fa5a-zA-Z0-9]";   // 保留汉字和字母、数字

        // 执行重复检查
        List<Set<Integer>> duplicateGroups = checkDuplicates(titleMap, threshold, regex);

        // 输出结果
        for (Set<Integer> group : duplicateGroups) {
            System.out.println("重复的标题ID组：" + group);
        }

    }


    /**
     * 检查文本重复的方法
     *
     * @param titleMap  包含ID和标题的Map集合，key为ID，value为标题
     * @param threshold 重复率阈值，10到100，表示两个标题内容相似的百分比阈值
     * @param regex     正则表达式，用于清除标题中的特定内容（可选）
     * @return List<Set < Integer>>，返回所有相互重复标题的ID组，每组都是一个Set，表示这些ID的标题内容相似
     */
    public static List<Set<Integer>> checkDuplicates(Map<Integer, String> titleMap, int threshold, String regex) {
        // 校验传入的阈值是否合法，必须在10到100之间
        if (threshold < 10 || threshold > 100) {
            throw new IllegalArgumentException("匹配度阈值必须在10到100之间");
        }

        // 用于存储相互重复的标题ID组
        List<Set<Integer>> duplicateGroups = new ArrayList<>();
        // 用于存储已经处理过的标题ID，避免重复处理
        Set<Integer> processedKeys = new HashSet<>();

        // 遍历titleMap的每一个元素，外层循环
        for (Map.Entry<Integer, String> entry1 : titleMap.entrySet()) {
            // 获取第一个标题的ID
            int key1 = entry1.getKey();
            // 获取第一个标题的内容
            String title1 = entry1.getValue();
            // 如果当前ID已经被处理过，跳过
            if (processedKeys.contains(key1)) {
                continue;
            }

            // 如果传入了正则表达式，则根据正则清理标题内容，去除不相关字符
            String processedTitle1 = (regex != null && !regex.isEmpty())
                    ? title1.replaceAll(regex, "")
                    : title1;

            // 创建一个新的Set来存储当前找到的相互重复的标题ID
            Set<Integer> currentGroup = new HashSet<>();
            currentGroup.add(key1);  // 将第一个ID加入当前组

            // 内层循环，再次遍历titleMap，寻找与第一个标题重复的其他标题
            for (Map.Entry<Integer, String> entry2 : titleMap.entrySet()) {
                int key2 = entry2.getKey();  // 获取第二个标题的ID
                if (key1 == key2 || processedKeys.contains(key2)) {
                    continue;  // 跳过相同ID的标题，或者已经处理过的标题
                }
                // 获取第二个标题的内容
                String title2 = entry2.getValue();
                // 同样根据正则表达式清理第二个标题的内容
                String processedTitle2 = (regex != null && !regex.isEmpty())
                        ? title2.replaceAll(regex, "")
                        : title2;
                // 检查两个标题的重复率是否超过阈值，若是，则认为它们是重复的
                if (isDuplicate(processedTitle1, processedTitle2, threshold)) {
                    currentGroup.add(key2);  // 如果重复，将第二个标题的ID加入当前组
                    processedKeys.add(key2);  // 标记第二个ID为已处理，避免后续重复比较
                }
            }
            // 如果当前组中有多个标题，说明它们是重复的，将这个组加入到结果集合中
            if (currentGroup.size() > 1) {
                duplicateGroups.add(currentGroup);
            }
            processedKeys.add(key1);  // 标记第一个ID为已处理
        }
        return duplicateGroups;  // 返回所有重复的标题组
    }

    /**
     * 判断两个标题的重复率
     *
     * @param title1    第一个标题
     * @param title2    第二个标题
     * @param threshold 重复率阈值
     * @return boolean 如果两个标题的重复率大于或等于阈值，返回true，否则返回false
     */
    private static boolean isDuplicate(String title1, String title2, int threshold) {
        // 计算最长公共子序列长度
        int lcsLength = longestCommonSubsequence(title1, title2);
        // 找出两个标题中较长的长度
        int maxLen = Math.max(title1.length(), title2.length());
        // 计算相似度百分比
        double similarity = (double) lcsLength / maxLen * 100;
        // 返回相似度是否超过阈值
        return similarity >= threshold;
    }

    /**
     * 计算两个字符串的最长公共子序列（LCS）长度
     *
     * @param s1 第一个字符串
     * @param s2 第二个字符串
     * @return int 最长公共子序列的长度
     */
    private static int longestCommonSubsequence(String s1, String s2) {
        int m = s1.length();
        int n = s2.length();
        int[][] dp = new int[m + 1][n + 1];  // 创建动态规划数组，存储LCS长度

        // 动态规划算法，计算LCS长度
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1] + 1;  // 当字符相同时，LCS长度加1
                } else {
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);  // 否则取之前状态的最大值
                }
            }
        }
        // 返回LCS的最终长度
        return dp[m][n];
    }


}
