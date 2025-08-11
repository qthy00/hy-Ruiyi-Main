package cn.iocoder.yudao.module.infra.tools.web;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;


/**
 * @author hy-yfd
 * @date 2024/9/21 9:57
 * 代码说明：
 * 1。该功能主要用于获取网页源码，会自动判断字节码形式。
 * 2。传递网页url参数
 */


public class hyGetCode_ {

    // 调用示例代码
    public static void main(String[] args) throws NoSuchAlgorithmException {
        //String url = "https://www.xueciyuan.com"; // 你的URL
        //String url = "https://detail.tmall.com/item.htm?id=534580179217"; // 天猫
        //String url = "https://item.jd.com/12507045.html"; // 京东
//        String url = "http://product.dangdang.com/29666741.html"; // 当当网
        String url = "https://avatars.githubusercontent.com/u/1351884?v=4?s=400"; // 当当网
        //String url = "https://api.32r.com/down/136866"; // 会重定向的下载url

        try {
            String pageSource = getWebRequest(url);

            // 文件路径（可以根据需要调整路径）
            String filePath = "D:\\temp\\1\\1ddd.txt";

            // 调用方法写出字符串到文件
            writeStringToFile(pageSource, filePath);

            System.out.println(pageSource); // 打印网页源码
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 将字符串写入到文件的方法
    public static void writeStringToFile(String content, String filePath) {
        FileWriter writer = null;
        try {
            // 创建 FileWriter 对象，用于写入文件
            writer = new FileWriter(filePath);

            // 将字符串内容写入文件
            writer.write(content);

            System.out.println("文件写入成功: " + filePath);
        } catch (IOException e) {
            e.printStackTrace();  // 捕获并打印异常
        } finally {
            // 确保 FileWriter 被关闭，释放资源
            try {
                if (writer != null) {
                    writer.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }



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
                encoding = StandardCharsets.US_ASCII;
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


    public static byte[] downloadImage(String urlString) throws IOException {
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(5000); // 设置连接超时时间
        connection.setReadTimeout(5000);    // 设置读取超时时间

        // 检查 HTTP 响应码是否成功
        if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
            throw new IOException("Failed to download image, HTTP status: " + connection.getResponseCode());
        }

        // 从连接中获取输入流
        try (InputStream inputStream = connection.getInputStream();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            // 创建缓冲区
            byte[] buffer = new byte[4096];
            int bytesRead;

            // 将输入流中的数据写入字节数组输出流
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }

            // 返回完整的字节数组
            return outputStream.toByteArray();
        } finally {
            connection.disconnect(); // 关闭连接
        }
    }


}
