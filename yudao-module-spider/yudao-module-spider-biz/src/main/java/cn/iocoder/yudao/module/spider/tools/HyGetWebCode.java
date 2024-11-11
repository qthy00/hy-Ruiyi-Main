package cn.iocoder.yudao.module.spider.tools;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


/**
 * @author hy-yfd
 * @date 2024/10/5 9:13
 * 代码说明：获取网站源码
 * 1。
 */

public class HyGetWebCode {


    public static void main(String[] args) throws IOException {
        /** 检查url返回值 - 示例调用
         String url1 = "https://www.xueciyuan.com/data/235380.html";  // 正常链接
         String url2 = "https://www.xueciyuan.com/data/2353888.html.com";  // 无效链接
         String url ="https://www.32r.com/app/5395.html";
         System.out.println("URL: " + url1 + " is accessible: " + isURLAccessible(url1));
         System.out.println("URL: " + url2 + " is accessible: " + isURLAccessible(url2));
         System.out.println("URL: " + url + " is accessible: " + isURLAccessible(url));
         */


        /** 获取网页源码-基础版测试
         //String url = "https://www.xueciyuan.com"; // 你的URL
         //String url = "https://detail.tmall.com/item.htm?id=534580179217"; // 天猫
         //String url = "https://item.jd.com/12507045.html"; // 京东
         //String url = "http://product.dangdang.com/29666741.html"; // 当当网
         //String url = "https://api.32r.com/down/136866"; // 会重定向的下载url
         //String url ="https://www.32r.com/app/5395.html";
         String url = "https://detail.1688.com/offer/820734309627.html";
         try {
         String pageSource = getWebRequest(url);
         System.out.println(pageSource); // 打印网页源码
         } catch (Exception e) {
         e.printStackTrace();
         }
         */

        /** 调用带参数的Getcode
         try {
         String url = "http://product.dangdang.com/29790163.html";
         //String url = "https://www.xueciyuan.com/";
         String method = "GET"; // 可以是 GET、POST、PUT 等
         int timeout = 5000; // 超时时间，单位为毫秒

         // 添加请求头
         Map<String, String> headers = new HashMap<>();

         //            //headers.put("Accept", "*"/*");
         //            headers.put("Accept-Encoding", "gzip, deflate");
         headers.put("Accept-Language", "zh-cn,zh;q=0.5");
         headers.put("Connection", "keep-alive");
         headers.put("Cookie", "__permanent_id=20240920111143714192640100438671079; secret_key=793354ad0d5b44793cdb0e97e33de12e; ddscreen=2; dest_area=country_id%3D9000%26province_id%3D111%26city_id%3D0%26district_id%3D0%26town_id%3D0; __visit_id=20241106035634370710176854011247154; __out_refer=; bind_cust_third_id=ocil5uEZok09gMfD8MTWhth0J_5o; tx_open_id=oqh4kuOyDt5FnfnntEvBIDquYi3A; tx_nickname=RE9D; tx_figureurl=https://thirdwx.qlogo.cn/mmopen/vi_32/Q0j4TwGTfTJAFFqEfyLFBRhp6NUDsnV78Fz8KaQm8ibx38QKQ1anHYqkhpCCMaMia8rXevpTOibWGetWFTuSO6sKw/132; bind_mobile=18806888608; USERNUM=Y8o66BkUWzbQBULwhtG9qg==; login.dangdang.com=.AYH=&.ASPXAUTH=wWMZwJl5HElVB8aic1RIDMEjIfW+GNvQjyV4daFI4Wd8nJ9hf+XWNA==; pos_9_end=1730836997535; ad_ids=3554377%2C3554373%2C2097580%2C3554365%7C%233%2C3%2C2%2C2; pos_0_start=1730836998148; pos_0_end=1730836998152; __rpm=s_112100.94003212839%2C94003212840.1.1730836998640%7Clogin_page...1730837002811; dangdang.com=email=MTg4MDY4ODg2MDgzMzYwNkBkZG1vYmlscGhvbmVfX3VzZXIuY29t&nickname=RE9D&display_id=3700231840477&customerid=bHlOfyCuIu/IIZ4jOkjxkA==&viptype=&show_name=188%2A%2A%2A%2A8608; ddoy=email=1880688860833606%40ddmobilphone__user.com&nickname=DOC&validatedflag=0&agree_date=1; sessionID=pc_c1ebed6cb7ff93bcfc81409f23d0d540408d6843361f02f0ef35b9f42a1fded; bind_custid=176554269; order_follow_source=-%7C-O-123%7C%2311%7C%23login_third_weixin%7C%230%7C%23; LOGIN_TIME=1730837012338; pos_6_start=1730837017547; pos_6_end=1730837017551; __trace_id=20241106040348960411815606997319088");
         headers.put("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.6261.95 Safari/537.36");

         // 请求体（仅在 POST 或 PUT 方法中生效）
         String body = "{\"key\":\"value\"}";

         // 调用 GET 请求方法
         String response = getWebRequest(url, headers, timeout);

         // 打印响应内容
         System.out.println("响应内容：");
         System.out.println(response);
         } catch (Exception e) {
         e.printStackTrace();
         }
         */

        try {
            String url = "http://product.dangdang.com/29790163.html";
            int timeout = 5000;

            Map<String, String> headers = new HashMap<>();
            headers.put("Accept", "*/*");
            //headers.put("Accept-Encoding", "gzip, deflate");
            headers.put("Accept-Language", "zh-cn,zh;q=0.5");
            headers.put("Connection", "keep-alive");
            headers.put("Cookie", "__permanent_id=20240920111143714192640100438671079; secret_key=793354ad0d5b44793cdb0e97e33de12e; ddscreen=2; dest_area=country_id%3D9000%26province_id%3D111%26city_id%3D0%26district_id%3D0%26town_id%3D0; __visit_id=20241106035634370710176854011247154; __out_refer=; bind_cust_third_id=ocil5uEZok09gMfD8MTWhth0J_5o; tx_open_id=oqh4kuOyDt5FnfnntEvBIDquYi3A; tx_nickname=RE9D; tx_figureurl=https://thirdwx.qlogo.cn/mmopen/vi_32/Q0j4TwGTfTJAFFqEfyLFBRhp6NUDsnV78Fz8KaQm8ibx38QKQ1anHYqkhpCCMaMia8rXevpTOibWGetWFTuSO6sKw/132; bind_mobile=18806888608; USERNUM=Y8o66BkUWzbQBULwhtG9qg==; login.dangdang.com=.AYH=&.ASPXAUTH=wWMZwJl5HElVB8aic1RIDMEjIfW+GNvQjyV4daFI4Wd8nJ9hf+XWNA==; pos_9_end=1730836997535; ad_ids=3554377%2C3554373%2C2097580%2C3554365%7C%233%2C3%2C2%2C2; pos_0_start=1730836998148; pos_0_end=1730836998152; __rpm=s_112100.94003212839%2C94003212840.1.1730836998640%7Clogin_page...1730837002811; dangdang.com=email=MTg4MDY4ODg2MDgzMzYwNkBkZG1vYmlscGhvbmVfX3VzZXIuY29t&nickname=RE9D&display_id=3700231840477&customerid=bHlOfyCuIu/IIZ4jOkjxkA==&viptype=&show_name=188%2A%2A%2A%2A8608; ddoy=email=1880688860833606%40ddmobilphone__user.com&nickname=DOC&validatedflag=0&agree_date=1; sessionID=pc_c1ebed6cb7ff93bcfc81409f23d0d540408d6843361f02f0ef35b9f42a1fded; bind_custid=176554269; order_follow_source=-%7C-O-123%7C%2311%7C%23login_third_weixin%7C%230%7C%23; LOGIN_TIME=1730837012338; pos_6_start=1730837017547; pos_6_end=1730837017551; __trace_id=20241106040348960411815606997319088");
            headers.put("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.6261.95 Safari/537.36");

            // 使用 GBK 编码
            Charset encoding = Charset.forName("GBK");
            // 指定使用 UTF-8 编码
            String response = getWebRequest(url, headers, timeout, encoding);
            System.out.println("响应内容：");
            System.out.println(response);


        } catch (Exception e) {
            e.printStackTrace();
        }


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


    /***************************************** 重载一个带cookie的方法 *****************************************/
    public static String getWebRequest(String urlString) throws Exception {
        return getWebRequest(urlString, "");
    }
    /***************************************** 获取网页源码（基础版） *****************************************/
    /**
     * 获取网页源码
     *
     * @param urlString 要访问的网页 URL 字符串
     * @return 网页的源码内容
     * @throws Exception 如果请求失败或无法处理响应时抛出异常
     */
    public static String getWebRequest(String urlString, String cookie) throws Exception {
        // 创建 URL 对象，并打开一个 HTTP 连接
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();

        // 设置请求头信息，模拟浏览器行为
        connection.setRequestProperty("User-Agent", "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.2; .NET CLR 1.0.3705)");
        connection.setRequestProperty("Accept", "*/*");
        connection.setRequestProperty("Accept-Language", "zh-cn,en-us;q=0.5");
        connection.setRequestProperty("Connection", "keep-alive");
        connection.setRequestProperty("Cookie", cookie);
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


    /***************************************** 获取网页源码（参数版） *****************************************/
    /**
     * 通过 GET 方式获取指定 URL 的网页源码。
     *
     * @param urlString 目标网页的 URL 字符串
     * @param headers   请求头信息，以键值对形式传递（可以设置 User-Agent 等）
     * @param timeout   连接和读取的超时时间（单位为毫秒）
     * @return 获取到的网页源码内容（字符串形式）
     * @throws Exception 如果请求失败或者响应状态码不是 200（HTTP_OK），抛出异常
     */
    public static String getWebRequest(String urlString, Map<String, Object> headers, int timeout) throws Exception {
        // 创建 URL 对象，并打开一个 HTTP 连接
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();

        // 设置请求方法为 GET
        connection.setRequestMethod("GET");

        // 设置连接和读取超时时间
        connection.setConnectTimeout(timeout);
        connection.setReadTimeout(timeout);

        // 设置请求头信息（模拟浏览器行为，或其他特定的头信息）
        if (headers != null) {
            for (Map.Entry<String, Object> header : headers.entrySet()) {
                connection.setRequestProperty(header.getKey(), header.getValue().toString());
            }
        }

        // 发起请求并建立连接
        connection.connect();

        // 获取服务器响应的状态码，判断是否请求成功
        int responseCode = connection.getResponseCode();

        if (responseCode == HttpURLConnection.HTTP_OK) {
            // 尝试从 Content-Type 获取编码信息
            String contentType = connection.getContentType();
            Charset encoding = getEncodingFromHeader(contentType);

            // 如果未找到编码信息，默认使用 UTF-8 读取
            if (encoding == null) {
                encoding = StandardCharsets.UTF_8;
            }

            // 读取响应输入流，将网页源码读入字符串并返回
            try (InputStream inputStream = connection.getInputStream();
                 BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, encoding))) {

                StringBuilder responseContent = new StringBuilder();
                String line;

                // 逐行读取响应内容，并将其拼接成一个完整的字符串
                while ((line = reader.readLine()) != null) {
                    responseContent.append(line);
                }

                // 如果初始编码不正确，尝试从内容中获取真正的编码信息
                String content = responseContent.toString();
                Charset detectedCharset = detectCharsetFromContent(content);
                if (detectedCharset != null && !detectedCharset.equals(encoding)) {
                    // 如果检测到的编码与初始编码不同，使用正确的编码重新编码
                    return new String(content.getBytes(encoding), detectedCharset);
                }
                return content;  // 返回最终的网页源码内容
            }
        } else {
            throw new Exception("无法获取网页，响应代码：" + responseCode);
        }
    }

    /***************************************** 获取网页源码（参数+编码） *****************************************/
    /**
     * 通过 GET 方式获取指定 URL 的网页源码，使用指定的字符编码。
     *
     * @param urlString 目标网页的 URL 字符串
     * @param headers   请求头信息，以键值对形式传递（可设置 User-Agent 等）
     * @param timeout   连接和读取的超时时间（单位为毫秒）
     * @param encoding  指定的字符编码，用于解码网页内容。使用utf-8编码：（StandardCharsets.UTF_8）
     *                  使用gbk编码：Charset encoding = Charset.forName("GBK");   // Charset.forName("GB2312") 同理
     * @return 获取到的网页源码内容（字符串形式）
     * @throws Exception 如果请求失败或者响应状态码不是 200（HTTP_OK），抛出异常
     */
    public static String getWebRequest(String urlString, Map<String, String> headers, int timeout, Charset encoding) throws Exception {
        // 创建 URL 对象，并打开一个 HTTP 连接
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();

        // 设置请求方法为 GET
        connection.setRequestMethod("GET");

        // 设置连接和读取超时时间
        connection.setConnectTimeout(timeout);
        connection.setReadTimeout(timeout);

        // 设置请求头信息（模拟浏览器行为，或其他特定的头信息）
        if (headers != null) {
            for (Map.Entry<String, String> header : headers.entrySet()) {
                connection.setRequestProperty(header.getKey(), header.getValue());
            }
        }

        // 发起请求并建立连接
        connection.connect();

        // 获取服务器响应的状态码，判断是否请求成功
        int responseCode = connection.getResponseCode();

        if (responseCode == HttpURLConnection.HTTP_OK) {
            // 使用指定编码读取响应输入流，将网页源码读入字符串并返回
            try (InputStream inputStream = connection.getInputStream();
                 BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, encoding))) {

                StringBuilder responseContent = new StringBuilder();
                String line;

                // 逐行读取响应内容，并将其拼接成一个完整的字符串
                while ((line = reader.readLine()) != null) {
                    responseContent.append(line);
                }
                return responseContent.toString();  // 返回网页源码内容
            }
        } else {
            throw new Exception("无法获取网页，响应代码：" + responseCode);
        }
    }


    /**
     * 通过 GET 方式获取指定 URL 的网页源码，使用指定的字符编码。
     *
     * @param urlString 目标网页的 URL 字符串
     * @param headers   请求头信息，以键值对形式传递（可设置 User-Agent 等）
     * @param timeout   连接和读取的超时时间（单位为毫秒）
     * @param encoding  指定的字符编码（例如 "UTF-8", "GBK", "GB2312" 等） 如果传递参数有误，则默认使用utf-8
     * @return 获取到的网页源码内容（字符串形式）
     * @throws Exception 如果请求失败或者响应状态码不是 200（HTTP_OK），抛出异常
     */
    public static String getWebRequest(String urlString, Map<String, Object> headers, int timeout, String encoding) throws Exception {
        // 创建 URL 对象，并打开一个 HTTP 连接
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();

        // 设置请求方法为 GET
        connection.setRequestMethod("GET");

        // 设置连接和读取超时时间
        connection.setConnectTimeout(timeout);
        connection.setReadTimeout(timeout);

        // 设置请求头信息（模拟浏览器行为，或其他特定的头信息）
        if (headers != null) {
            for (Map.Entry<String, Object> header : headers.entrySet()) {
                connection.setRequestProperty(header.getKey(), header.getValue().toString());
            }
        }

        // 发起请求并建立连接
        connection.connect();

        // 获取服务器响应的状态码，判断是否请求成功
        int responseCode = connection.getResponseCode();

        if (responseCode == HttpURLConnection.HTTP_OK) {
            // 使用指定编码读取响应输入流，将网页源码读入字符串并返回
            Charset charset = getCharset(encoding);  // 调用单独的编码获取方法

            try (InputStream inputStream = connection.getInputStream();
                 BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, charset))) {

                StringBuilder responseContent = new StringBuilder();
                String line;

                // 逐行读取响应内容，并将其拼接成一个完整的字符串
                while ((line = reader.readLine()) != null) {
                    responseContent.append(line);
                }
                return responseContent.toString();  // 返回网页源码内容
            }
        } else {
            throw new Exception("无法获取网页，响应代码：" + responseCode);
        }
    }

    /**
     * 根据给定的编码名称返回对应的 Charset 对象。
     * 如果编码不可用，则返回默认编码 UTF-8。
     *
     * @param encoding 编码名称（如 "UTF-8", "GBK", "GB2312"）
     * @return 对应的 Charset 对象，如果未找到则返回 UTF-8
     */
    private static Charset getCharset(String encoding) {
        if( encoding == null || encoding.isEmpty()) {
            return StandardCharsets.UTF_8;
        }
        try {
            // 尝试使用给定的编码名称获取 Charset
            return Charset.forName(encoding);
        } catch (Exception e) {
            // 如果编码名称无效或不支持，使用 UTF-8 作为默认编码
            return StandardCharsets.UTF_8;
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


    /**
     * 从 HTML 内容中检测字符集编码信息。
     *
     * @param content HTML 内容
     * @return 检测到的字符编码（Charset），如果无法检测则返回 null
     */
    private static Charset detectCharsetFromContent(String content) {
        Pattern pattern = Pattern.compile("<meta[^>]*charset=[\"']?([^\"'\\s>]+)", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(content);
        if (matcher.find()) {
            String charset = matcher.group(1).trim();
            try {
                return Charset.forName(charset);  // 返回 HTML 中指定的编码
            } catch (Exception e) {
                return null;  // 如果解析编码失败，返回 null
            }
        }
        return null;  // 未找到编码信息
    }

}
