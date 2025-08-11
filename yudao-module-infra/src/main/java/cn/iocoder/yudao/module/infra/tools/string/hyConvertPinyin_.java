package cn.iocoder.yudao.module.infra.tools.string;

import net.sourceforge.pinyin4j.PinyinHelper;
import net.sourceforge.pinyin4j.format.HanyuPinyinCaseType;
import net.sourceforge.pinyin4j.format.HanyuPinyinOutputFormat;
import net.sourceforge.pinyin4j.format.HanyuPinyinToneType;
import net.sourceforge.pinyin4j.format.HanyuPinyinVCharType;
import net.sourceforge.pinyin4j.format.exception.BadHanyuPinyinOutputFormatCombination;

/**
 * @author hy-yfd
 * @date 2024/9/28 9:19
 * 代码说明：该类为 中文翻译器 所有中文汉字类的功能都集成在此类中
 * 1、用于中文汉字的简体繁体转换。引入 opencc4j 依赖，开发环境为 1.8.1
 * 2、用于中文汉字转拼音。引入 pinyin4j 依赖
 * 3。将字符串转拼音功能，可分多种情况。
 * 1）默认转拼音全小写
 * 2）转拼音全大写
 * 3）转拼音首字母大写
 * 4）转拼音带声调
 * 5）拼音和拼音使用指定分隔符间隔
 */


public class hyConvertPinyin_ {


    public static void main(String[] args) {

        // 无参数调用，默认首字母大写，无音调，无分隔符。
        String pinyin1 = convertToPinyin("你好");
        System.out.println(pinyin1);  // 输出: NiHao

        // 参数2为 大小写类型，（0：全小写，1：全大写，2：首字母大写）
        String pinyin2 = convertToPinyin("你好", 1);
        System.out.println(pinyin2);  // 输出: NIHAO

        // 参数3为 拼音之间的间隔符
        String pinyin3 = convertToPinyin("你好", 0, ",");
        System.out.println(pinyin3);  // 输出: ni,hao

        // 参数4为 是否输出带音调的拼音（false默认不带，true则带音调，特别注意带音调字符码必须是utf8或者其他支持的字符码）
        String pinyin4 = convertToPinyin("你好", 2, " ", true);
        System.out.println(pinyin4);  // 输出: Nǐ Hǎo


    }


    /**
     * 将汉字转换为拼音
     *
     * @param chineseText 需要转换的中文文本
     * @param caseType    大小写类型（0：全小写，1：全大写，2：首字母大写）
     * @param separator   拼音之间的间隔符
     * @param withTone    是否输出带音调的拼音
     * @return 转换后的拼音
     */
    public static String convertToPinyin(String chineseText, int caseType, String separator, boolean withTone) {
        if (chineseText == null || chineseText.isEmpty()) {
            return "";
        }

        HanyuPinyinOutputFormat format = new HanyuPinyinOutputFormat();

        // 设置大小写类型
        switch (caseType) {
            case 1:
                format.setCaseType(HanyuPinyinCaseType.UPPERCASE); // 全大写
                break;
            case 2:
                format.setCaseType(HanyuPinyinCaseType.LOWERCASE); // 首字母大写后手动处理
                break;
            default:
                format.setCaseType(HanyuPinyinCaseType.LOWERCASE); // 默认全小写
        }

        // 设置是否带音调
        format.setToneType(withTone ? HanyuPinyinToneType.WITH_TONE_MARK : HanyuPinyinToneType.WITHOUT_TONE);

        // 设置 ü
        format.setVCharType(HanyuPinyinVCharType.WITH_U_UNICODE);

        StringBuilder pinyinBuilder = new StringBuilder();

        for (char c : chineseText.toCharArray()) {
            // 如果是中文字符，进行拼音转换
            try {
                if (Character.toString(c).matches("[\\u4E00-\\u9FA5]")) {
                    String[] pinyinArray = PinyinHelper.toHanyuPinyinStringArray(c, format);
                    if (pinyinArray != null) {
                        String pinyin = pinyinArray[0];

                        // 首字母大写处理
                        if (caseType == 2) {
                            pinyin = pinyin.substring(0, 1).toUpperCase() + pinyin.substring(1);
                        }

                        pinyinBuilder.append(pinyin).append(separator);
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

    // 重载方法1：只传递文本，默认首字母大写、无音调、无分隔符
    public static String convertToPinyin(String chineseText) {
        return convertToPinyin(chineseText, 2, "", false); // 默认首字母大写，无音调，无分隔符
    }

    // 重载方法2：传递文本和大小写类型，默认无音调、无分隔符
    public static String convertToPinyin(String chineseText, int caseType) {
        return convertToPinyin(chineseText, caseType, "", false); // 默认无音调，无分隔符
    }

    // 重载方法3：传递文本、大小写类型、分隔符，默认无音调
    public static String convertToPinyin(String chineseText, int caseType, String separator) {
        return convertToPinyin(chineseText, caseType, separator, false); // 默认无音调
    }
}
