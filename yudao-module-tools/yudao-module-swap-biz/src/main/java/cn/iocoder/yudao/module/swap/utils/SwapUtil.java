package cn.iocoder.yudao.module.swap.utils;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/27 19:16
 **/
public class SwapUtil {


    /**
     * 验证字符串是否符合指定格式：O + yyyyMMddHHmmss
     *
     * @param input 需要验证的字符串
     * @return 如果符合格式返回true，否则返回false
     */
    public static boolean isValidNoFormat(String input) {
        if (input == null) {
            return false;
        }
        // 检查是否以'O'开头
        if (input.charAt(0) != 'O') {
            return false;
        }
        // 检查剩余字符是否都是数字
        for (int i = 1; i < input.length(); i++) {
            if (!Character.isDigit(input.charAt(i))) {
                return false;
            }
        }
        return true;
    }
}
