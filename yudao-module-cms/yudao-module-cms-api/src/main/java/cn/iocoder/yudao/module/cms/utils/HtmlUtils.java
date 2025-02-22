package cn.iocoder.yudao.module.cms.utils;

import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
/**
 * @author Lilia
 * @Description 转义和反转义工具类
 * @date 2025/2/20 17:52
 **/
public class HtmlUtils extends org.springframework.web.util.HtmlUtils {

    /**
     * 清除所有HTML标签，但是不删除标签内的内容
     *
     * @param content 文本
     * @return 清除标签后的文本
     */
    public static String clean(String content) {
        return Jsoup.clean(content, Safelist.none());
    }

    public static String clean(String content, Safelist safelist) {
        return Jsoup.clean(content, safelist);
    }
}