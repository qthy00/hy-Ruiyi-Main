package cn.iocoder.yudao.module.spider.tools;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * @author hy-yfd
 * @date 2024/10/5 9:13
 * 代码说明：获取网站源码
 *  1。
 */

public class HyGetWebCode {


    public static void main(String[] args) throws IOException {
        /** 检查url返回值 - 示例调用*/
         String url1 = "https://www.xueciyuan.com/data/235380.html";  // 正常链接
         String url2 = "https://www.xueciyuan.com/data/2353888.html.com";  // 无效链接
         String url ="https://www.32r.com/app/5395.html";
         System.out.println("URL: " + url1 + " is accessible: " + isURLAccessible(url1));
         System.out.println("URL: " + url2 + " is accessible: " + isURLAccessible(url2));
         System.out.println("URL: " + url + " is accessible: " + isURLAccessible(url));



        /** 获取网页源码-基础版测试
        //String url = "https://www.xueciyuan.com"; // 你的URL
        //String url = "https://detail.tmall.com/item.htm?id=534580179217"; // 天猫
        //String url = "https://item.jd.com/12507045.html"; // 京东
       //String url = "http://product.dangdang.com/29666741.html"; // 当当网
        //String url = "https://api.32r.com/down/136866"; // 会重定向的下载url
        String url ="https://www.32r.com/app/5395.html";
        try {
            String pageSource = getWebRequest(url);
            System.out.println(pageSource); // 打印网页源码
        } catch (Exception e) {
            e.printStackTrace();
        }
         */


    }






    /***************************************** 判断Url链接是否有效 *****************************************/
    /**
     * 检查给定的URL链接是否能正常访问
     *
     * @param urlString 要检查的URL字符串
     * @return 如果可以正常访问返回true，否则返回false
     */
    public static boolean isURLAccessible(String urlString) {
        try {
            URL url = new URL(urlString);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000); // 设置连接超时为5秒
            connection.setReadTimeout(5000); // 设置读取超时为5秒

            // 获取返回的状态码
            int responseCode = connection.getResponseCode();

            // 打印响应码（可选）
            System.out.println("Response Code: " + responseCode);

            // 检查状态码是否在200-299之间（表示成功）
            return responseCode >= 200 && responseCode < 300;

        } catch (IOException e) {
            // 处理URL格式不正确或者网络异常的情况
            System.err.println("Error: " + e.getMessage());
            return false;
        }
    }


    /***************************************** 获取网页源码（基础版） *****************************************/
    /**
     * 获取网页源码
     *
     * @param urlString 要访问的网页 URL 字符串
     * @return 网页的源码内容
     * @throws Exception 如果请求失败或无法处理响应时抛出异常
     */
    public static String getWebRequest(String urlString) throws Exception {
        // 创建 URL 对象，并打开一个 HTTP 连接
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();

        // 设置请求头信息，模拟浏览器行为
        connection.setRequestProperty("User-Agent", "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.2; .NET CLR 1.0.3705)");
        connection.setRequestProperty("Accept", "*/*");
        connection.setRequestProperty("Accept-Language", "zh-cn,en-us;q=0.5");
        connection.setRequestProperty("Connection", "keep-alive");

        // 发起请求并建立连接
        connection.connect();

        // 获取服务器响应的状态码，判断是否请求成功
        int responseCode = connection.getResponseCode();

        // 如果返回状态码为 200 (HTTP_OK)，说明请求成功
        if (responseCode == HttpURLConnection.HTTP_OK) {
            // 获取响应头中的 Content-Type，用于获取网页编码信息
            String contentType = connection.getContentType();
            Charset encoding = getEncodingFromHeader(contentType); // 解析字符集编码

            // 如果未找到字符集编码信息，则默认使用 UTF-8 编码
            if (encoding == null) {
                encoding = StandardCharsets.UTF_8;
            }

            // 读取响应输入流，将网页源码读入字符串并返回
            try (InputStream inputStream = connection.getInputStream();
                 BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, encoding))) {

                StringBuilder responseContent = new StringBuilder(); // 用于保存响应内容
                String line;

                // 逐行读取响应内容，并将其拼接成一个完整的字符串
                while ((line = reader.readLine()) != null) {
                    responseContent.append(line);
                }

                // 返回完整的网页源码
                return responseContent.toString();
            }
        } else {
            // 如果响应状态码不是 200，抛出异常提示请求失败
            throw new Exception("无法获取网页，响应代码：" + responseCode);
        }
    }

    /**
     * 从响应头的 Content-Type 字段中提取字符编码
     *
     * @param contentType 响应头的 Content-Type 值
     * @return 提取到的字符编码（Charset），如果无法提取则返回 null
     */
    private static Charset getEncodingFromHeader(String contentType) {
        // 确保 Content-Type 非空，且包含有效的值
        if (contentType != null && !contentType.isEmpty()) {
            String charsetIndicator = "charset="; // 定义用于识别字符集的标志

            // 查找 charset= 的位置
            int charsetStartIndex = contentType.toLowerCase(Locale.ROOT).indexOf(charsetIndicator);

            // 如果找到字符集标志
            if (charsetStartIndex != -1) {
                int startIndex = charsetStartIndex + charsetIndicator.length(); // 确定字符集值的起始位置
                int endIndex = contentType.indexOf(';', startIndex); // 查找结束位置（以分号作为结束标志）

                // 如果找不到分号，则字符集值延续到末尾
                if (endIndex == -1) {
                    endIndex = contentType.length();
                }

                // 提取字符集名称
                String charset = contentType.substring(startIndex, endIndex).trim();

                try {
                    // 返回解析后的 Charset 对象
                    return Charset.forName(charset);
                } catch (Exception e) {
                    // 如果解析编码失败，返回 null
                    return null;
                }
            }
        }

        // 如果没有找到编码信息，返回 null
        return null;
    }



}
