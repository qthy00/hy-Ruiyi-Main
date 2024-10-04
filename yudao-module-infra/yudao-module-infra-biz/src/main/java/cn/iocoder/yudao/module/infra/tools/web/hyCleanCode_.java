package cn.iocoder.yudao.module.infra.tools.web;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @author hy-yfd
 * @date 2024/9/28 19:15
 * 代码说明：
 * 1。用于清理html源码中的各种标签
 * <p>
 * 四、清除html标签中的样式和属性，用于提取不同网站文章时，属性样式混乱，清除后自己网址统一样式。
 * 五、清除html标签，保留内容。
 * 六、过滤html整个标签。
 */

public class hyCleanCode_ {

    public static void main(String[] args) {

        /** 清除html标签内的样式和属性 - 调用示例
        String htmlSource2 = "<p title=\"666\" class=\"fw_dy\">111</p>" +
                "<p class=\"art-img\" style=\"djj\">222</p>" +
                "<p class=\"art-img\" id=\"dyy\">333</p>" +
                "<a dd_name=\"收藏商品\" href=\"lj\">444</a>" +
                "<h1 class=\"header\"><li class=\"on\">555</li></h1>" +

                "<img class=\"app\" src=\"app.jpg\">";
        Set<String> tagsToClean2 = new HashSet<>(Arrays.asList("p", "a", "h1", "img"));
        // 要删除的属性
        //        Set<String> attributesToRemove = new HashSet<>(Arrays.asList("class", "style", "id", "title", "alt"));
        Set<String> attributesToRemove2 = new HashSet<>(Arrays.asList("class", "style", "id", "alt"));
        // 执行清理
        String cleanedHtml2 = cleanHtml(htmlSource2, tagsToClean2, attributesToRemove2);
        System.out.println("清除html标签内的样式和属性:\n" + cleanedHtml2);
         */

        /** 过滤整个标签 调用示例
        String htmlSource = "<h1>标题</h1><p>这是一个段落。</p><div><p>这个段落也会被清除。</p></div><span>这将被保留。</span>";
        Set<String> tagsToRemove = new HashSet<>(Arrays.asList("div", "span"));
        String cleanedHtml = removeTags(htmlSource, tagsToRemove);
        System.out.println("过滤整个标签处理后的 HTML 源码:\n" + cleanedHtml);
         */

        /** 清理标签，保留标签里的内容 - 调用示例
        String htmlSource1 = "<h1>标题</h1><p>这是一个段落。</p><div><p>这个段落也会被清除。</p></div><span>这将被保留。</span>";
        Set<String> tagsToRemove1 = new HashSet<>(Arrays.asList("h1", "div"));
        // 执行标签清除但保留内容
        String cleanedHtml1 = removeTagsButKeepContent(htmlSource1, tagsToRemove1);
        System.out.println("保留标签里处理后的 HTML 源码:\n" + cleanedHtml1);
         */

    }


//    /**
//     * 清除 HTML 源码中指定标签，但保留标签内的内容
//     *
//     * @param html 需要处理的 HTML 源码
//     * @param tags 需要清除的标签集合
//     * @return 处理后的 HTML 源码
//     */
//    public static String removeTagsButKeepContent(String html, Set<String> tags) {
//        Document document = Jsoup.parse(html);
//        // 如果没有指定标签，则返回原始 HTML
//        if (tags == null || tags.isEmpty()) {
//            return html;
//        }
//        // 清除指定标签但保留其内容
//        for (String tag : tags) {
//            Elements elements = document.getElementsByTag(tag);
//            for (Element element : elements) {
//                // 将子元素和文本添加到父元素中，然后移除当前标签
//                element.parent().insertChildren(element.siblingIndex(), element.childNodes());
//                element.remove(); // 移除标签
//            }
//        }
//        return document.body().html(); // 返回处理后的 HTML 内容
//    }
//
//
//    /**
//     * 清除 HTML 源码中指定标签及其内容
//     *
//     * @param html 需要处理的 HTML 源码
//     * @param tags 需要清除的标签集合
//     * @return 处理后的 HTML 源码
//     */
//    public static String removeTags(String html, Set<String> tags) {
//        Document document = Jsoup.parse(html);
//
//        // 如果没有指定标签，则返回原始 HTML
//        if (tags == null || tags.isEmpty()) {
//            return html;
//        }
//
//        // 清除指定标签及其内容
//        for (String tag : tags) {
//            Elements elements = document.getElementsByTag(tag);
//            for (Element element : elements) {
//                element.remove(); // 移除整个标签及其内容
//            }
//        }
//
//        return document.body().html(); // 返回处理后的 HTML 内容
//    }
//
//
//    /**
//     * 删除 HTML 源码中指定标签的属性，保留内容
//     *
//     * @param html       需要处理的 HTML 源码
//     * @param tags       需要处理的标签集合
//     * @param attributes 需要删除的属性集合
//     * @return 处理后的 HTML 源码
//     */
//    public static String cleanHtml(String html, Set<String> tags, Set<String> attributes) {
//        Document document = Jsoup.parse(html);
//        // 如果没有指定标签，则处理所有标签
//        if (tags == null || tags.isEmpty()) {
//            tags = new HashSet<>(List.of("a", "tr", "td", "p", "div", "span", "b", "strong", "h1", "h2", "h3", "h4", "h5", "h6", "li", "ul", "dd", "dt", "img"));
//        }
//        // 处理指定标签
//        for (String tag : tags) {
//            Elements elements = document.getElementsByTag(tag);
//            for (Element element : elements) {
//                cleanElement(element, attributes);
//            }
//        }
//        return document.body().html(); // 返回处理后的 HTML 内容
//    }
//
//    /**
//     * 递归清理元素的属性
//     *
//     * @param element    需要清理的元素
//     * @param attributes 需要删除的属性集合
//     */
//    private static void cleanElement(Element element, Set<String> attributes) {
//        // 如果标签是 img，保留 src 属性
//        if ("img".equals(element.tagName()) && attributes != null && !attributes.isEmpty()) {
//            attributes.remove("src"); // 保留 src 属性，其他属性删除
//        }
//        // 删除指定属性
//        if (attributes == null || attributes.isEmpty()) {
//            element.clearAttributes(); // 删除所有属性
//        } else {
//            for (String attribute : attributes) {
//                element.removeAttr(attribute); // 删除指定属性
//            }
//        }
//        // 递归清理子元素
//        for (Element child : element.children()) {
//            cleanElement(child, attributes);
//        }
//    }


}
