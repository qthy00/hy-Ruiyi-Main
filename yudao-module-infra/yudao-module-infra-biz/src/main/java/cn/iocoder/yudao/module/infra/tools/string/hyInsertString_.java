package cn.iocoder.yudao.module.infra.tools.string;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author hy-yfd
 * @date 2024/9/28 10:33
 * 代码说明：随机插入字符串
 * 1。
 */
public class hyInsertString_ {
    public static void main(String[] args) {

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

        /** 给内容增加前缀和后缀*/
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

}
