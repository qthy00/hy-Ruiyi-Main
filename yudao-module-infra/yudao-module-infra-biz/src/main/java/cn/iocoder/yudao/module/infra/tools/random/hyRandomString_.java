package cn.iocoder.yudao.module.infra.tools.random;

import org.jetbrains.annotations.NotNull;

import java.util.Random;


/**
 * @author hy-yfd
 * @date 2024/9/27 23:48
 * 代码说明：
 *  1。随机生成字符串
 */
public class hyRandomString_ {


    public static void main(String[] args) {
        int length = 15;
        String charPool = "㛑返回隔热管二个等等等副热带多少度安抚阿达杂费安全法人";

        //String randomString = RandomString(length);
        String randomString = RandomString(length,charPool);
        System.out.println("生成的随机字符串：" + randomString);
    }


    /**
     * 生成指定长度的随机字符串
     *
     * @param length 生成的字符串长度
     * @return 生成的随机字符串
     */
    public static String RandomString(int length) {
        if (length <= 0) {
            throw new IllegalArgumentException("字符串长度必须大于0！");
        }
        String charPool = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

        return getString(length, charPool);
    }

    /**
     * 生成指定长度的随机字符串
     *
     * @param length   生成的字符串长度
     * @param charPool 生成的字符串范围
     * @return 生成的随机字符串
     */
    public static String RandomString(int length, String charPool) {
        if (length <= 0) {
            throw new IllegalArgumentException("字符串长度必须大于0！");
        }
        if (charPool == null || charPool.isEmpty()) {
            throw new IllegalArgumentException("字符池不能为空！");
        }

        return getString(length, charPool);
    }

    @NotNull
    private static String getString(int length, String charPool) {
        Random random = new Random();
        StringBuilder randomString = new StringBuilder(length);

        for (int i = 0; i < length; i++) {
            int randomIndex = random.nextInt(charPool.length());
            randomString.append(charPool.charAt(randomIndex));
        }

        return randomString.toString();
    }


}
