package cn.iocoder.yudao.module.system.tools.web;

import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;

import java.io.IOException;
import java.net.*;

import java.net.HttpURLConnection;
import java.net.URL;


/**
 * @author hy-yfd
 * @date 2024年09月23日 16:12
 * 代码说明：该类用于Url链接检测，检查功能
 * 1。isURLAccessible方法：检查url返回值，是否为有效url。 true则为有效，反之亦然
 * 2。getRealDownloadURL方法：探测文件真实下载地址。（ CV 大法失败，后续再完善！）
 * 3。
 */
public class HyUrlChecker_ {

    public static void main(String[] args) throws IOException {
        /** 检查url返回值 - 示例调用
         String url1 = "https://www.xueciyuan.com/data/235380.html";  // 正常链接
         String url2 = "https://www.xueciyuan.com/data/2353888.html.com";  // 无效链接

         System.out.println("URL: " + url1 + " is accessible: " + isURLAccessible(url1));
         System.out.println("URL: " + url2 + " is accessible: " + isURLAccessible(url2));
         */

    }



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

}
