package cn.iocoder.yudao.module.system.tools.string;

import com.github.houbb.opencc4j.util.ZhConverterUtil;

import net.sourceforge.pinyin4j.PinyinHelper;
import net.sourceforge.pinyin4j.format.HanyuPinyinCaseType;
import net.sourceforge.pinyin4j.format.HanyuPinyinOutputFormat;
import net.sourceforge.pinyin4j.format.HanyuPinyinToneType;
import net.sourceforge.pinyin4j.format.HanyuPinyinVCharType;
import net.sourceforge.pinyin4j.format.exception.BadHanyuPinyinOutputFormatCombination;


/**
 * @author hy-yfd
 * @date 2024年09月23日 14:24
 * 代码说明：该类为 中文翻译器 所有中文汉字类的功能都集成在此类中
 * 1、用于中文汉字的简体繁体转换。引入 opencc4j 依赖，开发环境为 1.8.1
 * 2、用于中文汉字转拼音。引入 pinyin4j 依赖
 */
public class chineseConverter_ {

    public static void main(String[] args) {

        /** 简体繁体转换 示例代码
         String traditionalText = "繁體字範例";
         String simplifiedText = "简体字范例";
         // 繁体转简体
         String resultSimplified = convertChinese(traditionalText);
         System.out.println("繁体转简体: " + resultSimplified);
         // 简体转繁体
         String resultTraditional = convertChinese(simplifiedText, true);
         System.out.println("简体转繁体: " + resultTraditional);
         */

        /** 文字转换成拼音 示例代码 */
        String chineseText = "汉字转换为拼音";
        // 使用空格作为分隔符，不带音调
        String pinyinWithSpace = convertToPinyin(chineseText, " ", false);
        System.out.println("拼音 (空格分隔, 无音调): " + pinyinWithSpace);
        // 使用短横线作为分隔符，带音调
        String pinyinWithHyphenAndTone = convertToPinyin(chineseText, "###", true);
        System.out.println("拼音 (短横线分隔, 带音调): " + pinyinWithHyphenAndTone);
        // 使用无分隔符，不带音调
        String pinyinWithoutSeparator = convertToPinyin(chineseText, "", false);
        System.out.println("拼音 (无分隔符, 无音调): " + pinyinWithoutSeparator);


    }


    /**
     * 将汉字转换为拼音
     *
     * @param chineseText 需要转换的中文文本
     * @param separator   拼音之间的间隔符
     * @param withTone    是否输出带音调的拼音
     * @return 转换后的拼音
     */
    public static String convertToPinyin(String chineseText, String separator, boolean withTone) {
        HanyuPinyinOutputFormat format = new HanyuPinyinOutputFormat();

        // 设置拼音格式
        format.setCaseType(HanyuPinyinCaseType.LOWERCASE); // 小写字母
        if (withTone) {
            format.setToneType(HanyuPinyinToneType.WITH_TONE_MARK); // 带音调符号
        } else {
            format.setToneType(HanyuPinyinToneType.WITHOUT_TONE); // 不带音调
        }
        format.setVCharType(HanyuPinyinVCharType.WITH_U_UNICODE); // 使用 ü

        StringBuilder pinyinBuilder = new StringBuilder();

        for (char c : chineseText.toCharArray()) {
            // 如果是中文字符，进行拼音转换
            try {
                if (Character.toString(c).matches("[\\u4E00-\\u9FA5]")) {
                    String[] pinyinArray = PinyinHelper.toHanyuPinyinStringArray(c, format);
                    if (pinyinArray != null) {
                        pinyinBuilder.append(pinyinArray[0]).append(separator); // 取第一个读音，并加自定义分隔符
                    }
                } else {
                    pinyinBuilder.append(c); // 非汉字字符原样保留
                }
            } catch (BadHanyuPinyinOutputFormatCombination e) {
                e.printStackTrace();
            }
        }

        // 移除最后一个多余的分隔符
        if (pinyinBuilder.length() > 0 && !separator.isEmpty()) {
            pinyinBuilder.setLength(pinyinBuilder.length() - separator.length());
        }

        return pinyinBuilder.toString();
    }

    /**
     * 默认转换为不带音调的拼音，并使用空格作为分隔符
     *
     * @param chineseText 需要转换的中文文本
     * @return 转换后的拼音
     */
    public static String convertToPinyin(String chineseText) {
        return convertToPinyin(chineseText, " ", false); // 默认不带音调，使用空格作为分隔符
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
        return convertChinese(text, false); // 默认繁体转简体
    }
}
