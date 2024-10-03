package cn.iocoder.yudao.module.infra.tools.string;

/**
 * @author hy-yfd
 * @date 2024/9/28 23:11
 * 代码说明：
 * 1。用于计算字符串长度
 */


public class hyStringLength_ {

    public static void main(String[] args) {
        /** 计算字符串长度 - 调用实例 */
         String source = "Hello 你好 World 世界";
         // 计算长度，英文字母占 1，汉字占 2
         int lengthDefault = calculateStringLength(source);
         System.out.println("默认计算方式长度: " + lengthDefault); // 输出: 21
         // 计算长度，将所有字符都占 1 个数量
         int lengthAllOne = calculateStringLength(source, true);
         System.out.println("所有字符占 1 长度: " + lengthAllOne); // 输出: 17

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

}
