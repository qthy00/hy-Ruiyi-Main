package cn.iocoder.yudao.module.cms.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.math.BigInteger;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.security.MessageDigest;
import java.util.*;

/**
 * @author Lilia
 * @Description 宝塔API接口调用
 * @date 2025/4/27 17:03
 **/
@Service
public class BtApiService {

    @Value("${bt.panel-url}")
    private String panelUrl;

    @Value("${bt.api-key}")
    private String apiKey;

    private final RestTemplate restTemplate;

    public BtApiService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public String post(String action, Map<String, Object> params) throws Exception {
        String url = panelUrl + action;
        String timestamp = (new Date().getTime()+"");
        String md5Sign = createSign(apiKey);
        String temp = timestamp+md5Sign;
        String token = createSign(temp);

        params.put("request_time", timestamp);
        params.put("request_token", token);

        StringBuilder json = new StringBuilder();

        for (Map.Entry<String, Object> entry : params.entrySet()) {
            json.append("&").append(entry.getKey()).append("=").append(entry.getValue());
        }

        //MultiValueMap<String, String> formParams = new LinkedMultiValueMap<>();
        //params.forEach((k, v) -> formParams.add(k, String.valueOf(v)));

        String responseText = sendPost(url, json.toString());
        System.out.println(responseText);
        return responseText;
        //return restTemplate.postForObject(url, formParams, String.class);
    }

    private String createSign(String str) throws Exception {
        try {
            // 生成一个MD5加密计算摘要
            MessageDigest md = MessageDigest.getInstance("MD5");
            // 计算md5函数
            md.update(str.getBytes());
            // digest()最后确定返回md5 hash值，返回值为8为字符串。因为md5 hash值是16位的hex值，实际上就是8位的字符
            // BigInteger函数则将8位的字符串转换成16位hex值，用字符串来表示；得到字符串形式的hash值
            return new BigInteger(1, md.digest()).toString(16);
        } catch (Exception e) {
            throw new Exception("MD5加密出现错误，" + e.toString());
        }
    }

    public static String sendPost(String url, String param) {
        PrintWriter out = null;
        BufferedReader in = null;
        StringBuilder result = new StringBuilder();
        try {
            URL realUrl = new URL(url);
            // 打开和URL之间的连接
            HttpURLConnection conn = (HttpURLConnection) realUrl.openConnection();
            conn.setRequestMethod("POST");
            // 设置通用的请求属性
            conn.setRequestProperty("accept", "text/xml,text/javascript,text/html,application/json");
            conn.setRequestProperty("connection", "Keep-Alive");
            // 发送POST请求必须设置如下两行
            conn.setDoOutput(true);
            conn.setDoInput(true);
            // 获取URLConnection对象对应的输出流
            out = new PrintWriter(conn.getOutputStream());
            // 发送请求参数
            out.print(param);
            // flush输出流的缓冲
            out.flush();
            int responseCode = conn.getResponseCode();
            System.out.println("responseCode:" + responseCode);
            // 定义BufferedReader输入流来读取URL的响应
            in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String line;
            while ((line = in.readLine()) != null) {
                result.append(line);
            }
        } catch (Exception e) {
            System.out.println("发送 POST 请求出现异常！"+e);
            e.printStackTrace();
        }
        //使用finally块来关闭输出流、输入流
        finally{
            try{
                if(out!=null){
                    out.close();
                }
                if(in!=null){
                    in.close();
                }
            }
            catch(IOException ex){
                ex.printStackTrace();
            }
        }
        return result.toString();
    }
}
