package cn.iocoder.yudao.module.infra.tools.string;

/**
 * @author hy-yfd
 * @date 2024/9/28 23:14
 * 代码说明：处理字符串的通用功能
 *  1。
 */


public class hyCleanString_ {

    public static void main(String[] args) {
        /** 截取指定字符串 - 调用示例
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


}
