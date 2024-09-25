package cn.iocoder.yudao.module.cms.tools;


import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class WebAnaly_ {


    /**
     * 网页解析（采集数据使用）
     */


//    public static void main(String[] args) {
//        String html = "<html><body><p>abegtreteccSomdde contentmmm</p><div>abcSome  sas c more contentmmm</div></body></html>";
//        String prefix = "abc";
//        String suffix = "mmm";
//
//        String extractedContent = extractContent(html, prefix, suffix);
//        System.out.println("提取的内容：" + extractedContent);
//
//        prefix = "ab*c*d";
//        extractedContent = extractContent(html, prefix, suffix);
//        System.out.println("提取的内容：" + extractedContent);
//    }

    // 获取url源代码
    public static void main(String[] args) {
        try {
            String url = "http://www.bilianku.com/shiti-197859/";
            String sourceCode = getSourceCode(url);
            System.out.println("URL源代码：");
            System.out.println(sourceCode);

            String prefix = "<div class=\"item_analysis\" id=\"analysis\" style=\"display: block;\">*<p>";
            String suffix = "</div>";

            String extractedContent = extractContent(sourceCode, prefix, suffix);
            System.out.println("提取的内容：" + extractedContent);

            String tagToExclude = " ";
            String result = excludeTag(extractedContent, tagToExclude);
            System.out.println("处理后的HTML：");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    /**
     * 解析HTML代码并提取指定内容
     *
     * @param html   HTML代码
     * @param prefix 提取条件前缀
     * @param suffix 提取条件后缀
     * @return 提取的内容
     */
    public static String extractContent(String html, String prefix, String suffix) {
        if (html == null || html.isEmpty()) {
            throw new IllegalArgumentException("HTML代码不能为空！");
        }
        if (prefix == null || prefix.isEmpty()) {
            throw new IllegalArgumentException("前缀不能为空！");
        }
        if (suffix == null || suffix.isEmpty()) {
            throw new IllegalArgumentException("后缀不能为空！");
        }

        // 将前缀中的通配符 '*' 转换为正则表达式中的 '.*?'
        String regexPrefix = prefix.replace("*", ".*?");
        String regex = regexPrefix + "(.*?)" + Pattern.quote(suffix);

        Pattern pattern = Pattern.compile(regex, Pattern.DOTALL);
        Matcher matcher = pattern.matcher(html);

        if (matcher.find()) {
            return matcher.group(1);
        } else {
            return null;
        }
    }


    /**
     * 获取指定URL的源代码
     *
     * @param urlString 目标URL
     * @return URL的源代码
     * @throws Exception 如果发生错误
     */
    public static String getSourceCode(String urlString) throws Exception {
        StringBuilder result = new StringBuilder();
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        // 检查响应码
        int responseCode = conn.getResponseCode();
        if (responseCode != 200) {
            throw new RuntimeException("HTTP GET请求失败，响应码：" + responseCode);
        }

        // 读取输入流
        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        String line;
        while ((line = reader.readLine()) != null) {
            result.append(line).append("\n");
        }
        reader.close();

        return result.toString();
    }

    /**
     * 从HTML字符串中移除指定的标签
     *
     * @param html      原始HTML字符串
     * @param tagToExclude 要排除的标签名称
     * @return 移除指定标签后的HTML字符串
     */
    public static String excludeTag(String html, String tagToExclude) {
        if (html == null || tagToExclude == null || tagToExclude.isEmpty()) {
            throw new IllegalArgumentException("HTML内容和标签名称不能为空！");
        }

        // 创建用于匹配标签的正则表达式模式
        String regex = "<\\s*" + Pattern.quote(tagToExclude) + "\\b[^>]*>(.*?)<\\s*/\\s*" + Pattern.quote(tagToExclude) + "\\s*>";
        Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
        Matcher matcher = pattern.matcher(html);

        // 使用StringBuffer来存储处理后的结果
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            matcher.appendReplacement(result, "");
        }
        matcher.appendTail(result);

        return result.toString();
    }
}
