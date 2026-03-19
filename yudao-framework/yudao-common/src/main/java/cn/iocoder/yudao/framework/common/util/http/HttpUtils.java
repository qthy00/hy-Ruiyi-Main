package cn.iocoder.yudao.framework.common.util.http;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.map.TableMap;
import cn.hutool.core.net.url.UrlBuilder;
import cn.hutool.core.util.ReflectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import org.apache.commons.lang3.RandomUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

import jakarta.servlet.http.HttpServletRequest;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.time.Duration;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * HTTP 工具类
 *
 * @author 芋道源码
 */
public class HttpUtils {

    public final static String[] USER_AGENTS = new String[] {
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/99.0.4844.84 Safari/537.36",
            "Mozilla/5.0 (Windows NT 6.1; WOW64) AppleWebKit/535.1 (KHTML, like Gecko) Chrome/14.0.835.163 Safari/535.1",
            "Mozilla/5.0 (Windows NT 6.1; WOW64) AppleWebKit/534.50 (KHTML, like Gecko) Version/5.1 Safari/534.50" };


    /**
     * 编码 URL 参数
     *
     * @param value 参数
     * @return 编码后的参数
     */
    public static String encodeUtf8(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    @SuppressWarnings("unchecked")
    public static String replaceUrlQuery(String url, String key, String value) {
        UrlBuilder builder = UrlBuilder.of(url, Charset.defaultCharset());
        // 先移除
        TableMap<CharSequence, CharSequence> query = (TableMap<CharSequence, CharSequence>)
                ReflectUtil.getFieldValue(builder.getQuery(), "query");
        query.remove(key);
        // 后添加
        builder.addQuery(key, value);
        return builder.build();
    }

    private String append(String base, Map<String, ?> query, boolean fragment) {
        return append(base, query, null, fragment);
    }

    /**
     * 拼接 URL
     *
     * copy from Spring Security OAuth2 的 AuthorizationEndpoint 类的 append 方法
     *
     * @param base 基础 URL
     * @param query 查询参数
     * @param keys query 的 key，对应的原本的 key 的映射。例如说 query 里有个 key 是 xx，实际它的 key 是 extra_xx，则通过 keys 里添加这个映射
     * @param fragment URL 的 fragment，即拼接到 # 中
     * @return 拼接后的 URL
     */
    public static String append(String base, Map<String, ?> query, Map<String, String> keys, boolean fragment) {
        UriComponentsBuilder template = UriComponentsBuilder.newInstance();
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(base);
        URI redirectUri;
        try {
            // assume it's encoded to start with (if it came in over the wire)
            redirectUri = builder.build(true).toUri();
        } catch (Exception e) {
            // ... but allow client registrations to contain hard-coded non-encoded values
            redirectUri = builder.build().toUri();
            builder = UriComponentsBuilder.fromUri(redirectUri);
        }
        template.scheme(redirectUri.getScheme()).port(redirectUri.getPort()).host(redirectUri.getHost())
                .userInfo(redirectUri.getUserInfo()).path(redirectUri.getPath());

        if (fragment) {
            StringBuilder values = new StringBuilder();
            if (redirectUri.getFragment() != null) {
                String append = redirectUri.getFragment();
                values.append(append);
            }
            for (String key : query.keySet()) {
                if (values.length() > 0) {
                    values.append("&");
                }
                String name = key;
                if (keys != null && keys.containsKey(key)) {
                    name = keys.get(key);
                }
                values.append(name).append("={").append(key).append("}");
            }
            if (values.length() > 0) {
                template.fragment(values.toString());
            }
            UriComponents encoded = template.build().expand(query).encode();
            builder.fragment(encoded.getFragment());
        } else {
            for (String key : query.keySet()) {
                String name = key;
                if (keys != null && keys.containsKey(key)) {
                    name = keys.get(key);
                }
                template.queryParam(name, "{" + key + "}");
            }
            template.fragment(redirectUri.getFragment());
            UriComponents encoded = template.build().expand(query).encode();
            builder.query(encoded.getQuery());
        }
        return builder.build().toUriString();
    }

    public static String[] obtainBasicAuthorization(HttpServletRequest request) {
        String clientId;
        String clientSecret;
        // 先从 Header 中获取
        String authorization = request.getHeader("Authorization");
        authorization = StrUtil.subAfter(authorization, "Basic ", true);
        if (StringUtils.hasText(authorization)) {
            authorization = Base64.decodeStr(authorization);
            clientId = StrUtil.subBefore(authorization, ":", false);
            clientSecret = StrUtil.subAfter(authorization, ":", false);
            // 再从 Param 中获取
        } else {
            clientId = request.getParameter("client_id");
            clientSecret = request.getParameter("client_secret");
        }

        // 如果两者非空，则返回
        if (StrUtil.isNotEmpty(clientId) && StrUtil.isNotEmpty(clientSecret)) {
            return new String[]{clientId, clientSecret};
        }
        return null;
    }

    /**
     * HTTP post 请求，基于 {@link cn.hutool.http.HttpUtil} 实现
     *
     * 为什么要封装该方法，因为 HttpUtil 默认封装的方法，没有允许传递 headers 参数
     *
     * @param url URL
     * @param headers 请求头
     * @param requestBody 请求体
     * @return 请求结果
     */
    public static String post(String url, Map<String, String> headers, String requestBody) {
        try (HttpResponse response = HttpRequest.post(url)
                .addHeaders(headers)
                .body(requestBody)
                .execute()) {
            return response.body();
        }
    }

    /**
     * HTTP get 请求，基于 {@link cn.hutool.http.HttpUtil} 实现
     *
     * 为什么要封装该方法，因为 HttpUtil 默认封装的方法，没有允许传递 headers 参数
     *
     * @param url URL
     * @param headers 请求头
     * @return 请求结果
     */
    public static String get(String url, Map<String, String> headers) {
        try (HttpResponse response = HttpRequest.get(url)
                .addHeaders(headers)
                .execute()) {
            return response.body();
        }
    }

    public static String randomUserAgent() {
        int index = RandomUtils.nextInt(0, USER_AGENTS.length);
        return USER_AGENTS[index];
    }

    public static SSLContext trustAllSSLContext() throws NoSuchAlgorithmException, KeyManagementException {
        TrustManager[] trustAllCerts = new TrustManager[] {
                new X509TrustManager() {
                    public void checkClientTrusted(X509Certificate[] certs, String authType) {}
                    public void checkServerTrusted(X509Certificate[] certs, String authType) {}
                    public X509Certificate[] getAcceptedIssuers() {
                        return new X509Certificate[0];
                    }
                }
        };

        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(null, trustAllCerts, new SecureRandom());
        return sslContext;
    }

    private static HttpClient buildHttpClient() throws NoSuchAlgorithmException, KeyManagementException {
        return buildHttpClient(false);
    }

    private static HttpClient buildHttpClient(boolean ignoreSSL) throws NoSuchAlgorithmException, KeyManagementException {
        return buildHttpClient(ignoreSSL, Duration.ofSeconds(30));
    }

    private static HttpClient buildHttpClient(boolean ignoreSSL, Duration connectTimeout) throws NoSuchAlgorithmException, KeyManagementException {
        HttpClient.Builder builder = HttpClient.newBuilder()
                .connectTimeout(Objects.requireNonNullElse(connectTimeout, Duration.ofSeconds(30)))
                .followRedirects(HttpClient.Redirect.ALWAYS);
        if (ignoreSSL) {
            builder.sslContext(trustAllSSLContext());
        }
        return builder.build();
    }

    /**
     * 发起一个简单的GET请求，同步返回字符串结果
     * <p>
     * Timeout: 30s
     * </p>
     *
     * @param uri
     * @return
     */
    public static String get(URI uri) {
        try {
            HttpClient httpClient = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(30))
                    .followRedirects(HttpClient.Redirect.ALWAYS)
                    .build();
            java.net.http.HttpRequest httpRequest = java.net.http.HttpRequest.newBuilder(uri)
                    .header("User-Agent", USER_AGENTS[0])
                    .GET()
                    .build();
            return httpClient.send(httpRequest, java.net.http.HttpResponse.BodyHandlers.ofString()).body();
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public static String post(URI uri, String body, Map<String, String> headers) throws Exception {
        if (Objects.isNull(body)) {
            body = org.apache.commons.lang3.StringUtils.EMPTY;
        }
        HttpClient httpClient = buildHttpClient(true);
        java.net.http.HttpRequest.Builder builder = java.net.http.HttpRequest.newBuilder(uri)
                .POST(java.net.http.HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8));
        headers.forEach(builder::header);
        if (!headers.containsKey("Content-Type")) {
            builder.header("Content-Type", "application/json");
        }
        java.net.http.HttpRequest httpRequest = builder.build();
        return httpClient.send(httpRequest, java.net.http.HttpResponse.BodyHandlers.ofString()).body();
    }

    /**
     * 发起一个简单的POST请求，同步返回字符串结果
     * <p>
     * Timeout: 30s
     * Content-Type: application/json
     * </p>
     *
     * @param uri
     * @param jsonBody
     * @return
     */
    public static String postJSON(URI uri, String jsonBody) throws Exception {
        return post(uri, jsonBody, Map.of("User-Agent", USER_AGENTS[0]));
    }


    public static byte[] syncDownload(String uri) throws Exception {
        return syncDownload(uri, false);
    }

    public static byte[] syncDownload(String uri, boolean ignoreSSL) throws Exception {
        HttpClient httpClient = buildHttpClient(ignoreSSL);
        java.net.http.HttpRequest httpRequest = java.net.http.HttpRequest.newBuilder(URI.create(uri))
                .setHeader("User-Agent", randomUserAgent())
                .GET().build();
        return httpClient.send(httpRequest, java.net.http.HttpResponse.BodyHandlers.ofByteArray()).body();
    }

    public static InputStream syncDownloadInputStream(String uri) throws Exception {
        return syncDownloadInputStream(uri, true);
    }

    public static InputStream syncDownloadInputStream(String uri, boolean ignoreSSL) throws Exception {
        HttpClient httpClient = buildHttpClient(ignoreSSL);
        java.net.http.HttpRequest httpRequest = java.net.http.HttpRequest.newBuilder(URI.create(uri))
                .setHeader("User-Agent", randomUserAgent())
                .GET().build();
        return httpClient.send(httpRequest, java.net.http.HttpResponse.BodyHandlers.ofInputStream()).body();
    }

    /**
     * 下载文件到指定路径
     *
     * @param uri
     * @param destPath
     */
    public static void asyncDownload(String uri, Path destPath) throws Exception {
        HttpClient httpClient = buildHttpClient(true);
        java.net.http.HttpRequest httpRequest = java.net.http.HttpRequest.newBuilder(URI.create(uri))
                .setHeader("User-Agent", randomUserAgent())
                .GET().build();
        httpClient.sendAsync(httpRequest, java.net.http.HttpResponse.BodyHandlers.ofFile(destPath));
    }

    public static void asyncDownload(String uri, String destPath) throws Exception {
        asyncDownload(uri, Path.of(destPath));
    }

    /**
     * 通过丢弃响应体的get请求获取响应头信息，抛弃get响应body
     *
     * @param uri
     */
    public static String getDiscardingContentType(String uri) throws Exception {
        return getDiscardingHeader(uri, "content-type");
    }

    /**
     * 通过丢弃响应体的get请求获取响应头信息，抛弃get响应body
     *
     * @param uri
     * @param headerName
     */
    public static String getDiscardingHeader(String uri, String headerName) throws Exception {
        HttpClient httpClient = buildHttpClient(true);
        java.net.http.HttpRequest httpRequest = java.net.http.HttpRequest.newBuilder(URI.create(uri))
                .setHeader("User-Agent", randomUserAgent())
                .GET().build();
        Optional<String> headerValue = httpClient.send(httpRequest, java.net.http.HttpResponse.BodyHandlers.discarding()).headers().firstValue(headerName);
        return headerValue.orElse(null);
    }


}
