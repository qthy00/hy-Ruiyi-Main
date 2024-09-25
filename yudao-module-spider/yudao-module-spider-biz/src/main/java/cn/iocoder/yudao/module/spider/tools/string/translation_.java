////package cn.iocoder.yudao.module.system.tools.string;
//package cn.iocoder.yudao.module.spider.tools.string;
//
//import org.apache.hc.client5.http.classic.methods.HttpPost;
//import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
//import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
//import org.apache.hc.client5.http.impl.classic.HttpClients;
//import org.apache.hc.core5.http.io.entity.StringEntity;
//import org.json.JSONArray;
//import org.json.JSONObject;
//
//import java.io.BufferedReader;
//import java.io.InputStreamReader;
//import java.net.URLEncoder;
//import java.nio.charset.StandardCharsets;
//import java.security.MessageDigest;
//import java.util.HashMap;
//import java.util.Map;
//
//
///**
// * @author hy-yfd
// * @date 2024年09月23日 15:59
// * 调用API接口 中英文翻译
// */
//public class translation_ {
//
//
//    public static void main(String[] args) {
//        String chineseText = "你好，世界！";
////        String translatedToEnglish = translateChineseToEnglish(chineseText);
////        System.out.println("中文到英文翻译结果: " + translatedToEnglish);
//
//        String englishText = "Hello, world!";
//        String translatedToChinese = translateEnglishToChinese(englishText);
//        System.out.println("英文到中文翻译结果: " + translatedToChinese);
//    }
//
//
//    private static final String BAIDU_TRANSLATE_URL = "https://fanyi-api.baidu.com/api/trans/vip/translate";
//    private static final String APP_ID = "20240923002158256"; // 替换成你的 APP ID
//    private static final String SECRET_KEY = "hJdy_VrgPBuiveiLvj60"; // 替换成你的密钥
//
//    /**
//     * 翻译中文到英文
//     *
//     * @param query 需要翻译的中文文本
//     * @return 翻译后的英文文本
//     */
//    public static String translateChineseToEnglish(String query) {
//        try {
//            Map<String, String> params = buildParams(query, "zh", "en");
//            String response = sendHttpRequest(params);
//            return parseResponse(response);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        return null;
//    }
//
//    /**
//     * 翻译英文到中文
//     *
//     * @param query 需要翻译的英文文本
//     * @return 翻译后的中文文本
//     */
//    public static String translateEnglishToChinese(String query) {
//        try {
//            Map<String, String> params = buildParams(query, "en", "zh");
//            String response = sendHttpRequest(params);
//            return parseResponse(response);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        return null;
//    }
//
//    /**
//     * 构建请求参数
//     *
//     * @param query 需要翻译的文本
//     * @param from  翻译源语言
//     * @param to    翻译目标语言
//     * @return 请求参数集合
//     */
//    private static Map<String, String> buildParams(String query, String from, String to) throws Exception {
//        Map<String, String> params = new HashMap<>();
//        params.put("q", URLEncoder.encode(query, "UTF-8"));
//        params.put("from", from);
//        params.put("to", to);
//        params.put("appid", APP_ID);
//        String salt = String.valueOf(System.currentTimeMillis());
//        params.put("salt", salt);
//        String sign = md5(APP_ID + query + salt + SECRET_KEY);
//        params.put("sign", sign);
//        return params;
//    }
//
//    /**
//     * 发送 HTTP 请求
//     *
//     * @param params 请求参数
//     * @return 请求结果
//     */
//    private static String sendHttpRequest(Map<String, String> params) throws Exception {
//        StringBuilder urlWithParams = new StringBuilder(BAIDU_TRANSLATE_URL + "?");
//        params.forEach((key, value) -> urlWithParams.append(key).append("=").append(value).append("&"));
//        urlWithParams.deleteCharAt(urlWithParams.length() - 1); // 删除末尾多余的 "&"
//
//        CloseableHttpClient httpClient = HttpClients.createDefault();
//        HttpPost httpPost = new HttpPost(urlWithParams.toString());
//        httpPost.setEntity(new StringEntity(""));
//
//        try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
//            BufferedReader reader = new BufferedReader(new InputStreamReader(response.getEntity().getContent(), StandardCharsets.UTF_8));
//            StringBuilder result = new StringBuilder();
//            String line;
//            while ((line = reader.readLine()) != null) {
//                result.append(line);
//            }
//            return result.toString();
//        }
//    }
//
//    /**
//     * 解析翻译 API 返回的 JSON 响应
//     *
//     * @param response API 响应字符串
//     * @return 翻译结果
//     */
//    private static String parseResponse(String response) {
//        System.out.println("API Response: " + response); // 打印 API 返回的完整响应 用于出现错误时 准确定位
//
//        JSONObject jsonObject = new JSONObject(response);
//
//        // 检查是否包含错误信息
//        if (jsonObject.has("error_code")) {
//            String errorMsg = jsonObject.optString("error_msg", "Unknown error");
//            System.err.println("API Error: " + errorMsg);
//            return "Translation failed: " + errorMsg;
//        }
//
//        JSONArray translationArray = jsonObject.getJSONArray("trans_result");
//        JSONObject translationObject = translationArray.getJSONObject(0);
//        return translationObject.getString("dst");
//    }
//
//    /**
//     * 生成 MD5 签名
//     *
//     * @param input 输入字符串
//     * @return MD5 签名
//     */
//    private static String md5(String input) throws Exception {
//        MessageDigest md = MessageDigest.getInstance("MD5");
//        byte[] array = md.digest(input.getBytes(StandardCharsets.UTF_8));
//        StringBuilder sb = new StringBuilder();
//        for (byte b : array) {
//            sb.append(String.format("%02x", b));
//        }
//        return sb.toString();
//    }
//
//}
