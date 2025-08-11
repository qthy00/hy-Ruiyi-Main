package cn.iocoder.yudao.module.infra.tools.string;

import com.github.houbb.opencc4j.util.ZhConverterUtil;

import java.io.*;
import java.nio.charset.StandardCharsets;

/**
 * @author hy-yfd
 * @date 2024/9/28 9:29
 * 代码说明：用于中文汉字的简体繁体转换。引入 opencc4j 依赖，开发环境为 1.8.1
 * 1。调用方法名统一【convertChinese】 ， 支持【字符串】 和 【数据流】
 * 参数1：需要转换字符串
 * 参数2：false则默认繁体转简体，true则简体转繁体
 * 返回转换后的字符串
 */


public class hyConvertFanTi_ {


    public static void main(String[] args) {
        /** 简体繁体转换 示例代码 */

        String traditionalText = "繁體字範例";
        String simplifiedText = "简体字范例";
        // 繁体转简体
        String resultSimplified = convertChinese(traditionalText);
        System.out.println("繁体转简体: " + resultSimplified);
        // 简体转繁体
        String resultTraditional = convertChinese(simplifiedText, true);
        System.out.println("简体转繁体: " + resultTraditional);


        // 创建一个包含繁体中文的输入流（字符串和数据流的转换）
        String traditionalChineseText = "繁體中文";
        InputStream inputStream = new ByteArrayInputStream(traditionalChineseText.getBytes(StandardCharsets.UTF_8));

        // 转换为简体
        String simplifiedTextFromStream = convertChinese(inputStream);
        System.out.println("从输入流转换后的简体文本: " + simplifiedTextFromStream);

    }


    /**
     * 汉字繁体简体转换
     *
     * @param text          需要转换的文本
     * @param toTraditional 是否转换为繁体，默认 false（繁体转简体），传 true 则简体转繁体
     * @return 转换后的文本
     */
    public static String convertChinese(String text, boolean toTraditional) {
        if (toTraditional) {
            // 简体转繁体
            return ZhConverterUtil.toTraditional(text);
        } else {
            // 繁体转简体
            return ZhConverterUtil.toSimple(text);
        }
    }

    /**
     * 如果不传递参数，则默认繁体转简体
     *
     * @param text 需要转换的文本
     * @return 转换后的文本
     */
    public static String convertChinese(String text) {
        // 默认繁体转简体
        return convertChinese(text, false);
    }


    /**
     * 使用 InputStream 读取文本进行汉字繁体简体转换
     *
     * @param inputStream   输入流
     * @param toTraditional 是否转换为繁体，默认 false（繁体转简体），传 true 则简体转繁体
     * @return 转换后的文本
     */
    public static String convertChinese(InputStream inputStream, boolean toTraditional) {
        if (inputStream == null) {
            return "";  // 输入为空时返回空字符串
        }
        StringBuilder textBuilder = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                textBuilder.append(line);
            }
        } catch (IOException e) {
            e.printStackTrace();  // 捕获异常并打印
        }

        return convertChinese(textBuilder.toString(), toTraditional);
    }

    /**
     * 如果不传递参数，则默认繁体转简体，并使用 InputStream
     *
     * @param inputStream 输入流
     * @return 转换后的文本
     */
    public static String convertChinese(InputStream inputStream) {
        return convertChinese(inputStream, false);  // 默认繁体转简体
    }

}
