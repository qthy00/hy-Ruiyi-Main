package cn.iocoder.yudao.framework.common.util.servlet;


import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.servlet.JakartaServletUtil;
import cn.hutool.http.useragent.UserAgent;
import cn.hutool.http.useragent.UserAgentUtil;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.MediaType;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * 客户端工具类
 *
 * @author 芋道源码
 */
public class ServletUtils {
    /**
     * www主域
     */
    public static final String WWW = "www.";

    /**
     * http请求
     */
    public static final String HTTP = "http://";

    /**
     * https请求
     */
    public static final String HTTPS = "https://";

    /**
     * Cookie.path默认值
     */
    private static final String COOKIE_PATH = "/";

    /**
     * RequestHeader[User-Agent]
     */
    public static final String HEADER_USER_AGENT = "User-Agent";

    /**
     * RequestHeader[Referer]
     */
    public static final String HEADER_REFERER = "Referer";

    /**
     * RequestHeader[Accept-Language]
     */
    public static final String HEADER_ACCEPT_LANGUAGE = "Accept-Language";

    public static final String UNKNOWN = "0";

    public static final String INTERNAL_IP = "InternalIP";
    /**
     * 返回 JSON 字符串
     *
     * @param response 响应
     * @param object   对象，会序列化成 JSON 字符串
     */
    @SuppressWarnings("deprecation") // 必须使用 APPLICATION_JSON_UTF8_VALUE，否则会乱码
    public static void writeJSON(HttpServletResponse response, Object object) {
        String content = JsonUtils.toJsonString(object);
        JakartaServletUtil.write(response, content, MediaType.APPLICATION_JSON_UTF8_VALUE);
    }


    /**
     * 获得请求
     *
     * @return HttpServletRequest
     */
    public static HttpServletRequest getRequest() {
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        if (!(requestAttributes instanceof ServletRequestAttributes)) {
            return null;
        }
        return ((ServletRequestAttributes) requestAttributes).getRequest();
    }

    /**
     * 获取response
     */
    public static HttpServletResponse getResponse() {
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        if (!(requestAttributes instanceof ServletRequestAttributes)) {
            return null;
        }
        return ((ServletRequestAttributes) requestAttributes).getResponse();
    }

    /**
     * @param request 请求
     * @return ua
     */
    public static String getUserAgent(HttpServletRequest request) {
        String ua = request.getHeader("User-Agent");
        return ua != null ? ua : "";
    }

    public static String getUserAgent() {
        HttpServletRequest request = getRequest();
        if (request == null) {
            return null;
        }
        return getUserAgent(request);
    }

    /**
     * @param request 请求
     * @return cs
     */
    public static Long getCurrentSite(HttpServletRequest request) {
        String cs = request.getHeader("Current-Site");
        return Optional.ofNullable(cs)
                .map(s -> {
                    try {
                        return Long.parseLong(s);
                    } catch (NumberFormatException e) {
                        return null; // 或者其他默认值
                    }
                })
                .orElse(null);
    }

    public static Long getCurrentSite() {
        HttpServletRequest request = getRequest();
        if (request == null) {
            return null;
        }
        return getCurrentSite(request);
    }


    public static String getDeviceId(HttpServletRequest request) {
        String deviceId = request.getHeader("X-DEVICE-ID");
        return Optional.ofNullable(deviceId)
                .map(s -> {
                    try {
                        return s;
                    } catch (NumberFormatException e) {
                        return null;
                    }
                })
                .orElse(null);
    }

    public static String getDeviceId() {
        HttpServletRequest request = getRequest();
        if (request == null) {
            return null;
        }
        return getDeviceId(request);
    }




    public static String getClientIP() {
        HttpServletRequest request = getRequest();
        if (request == null) {
            return null;
        }
        String ip = JakartaServletUtil.getClientIP(request);
        if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) {
            return "127.0.0.1";
        }
        return ip;
    }

    public static boolean isJsonRequest(ServletRequest request) {
        return StrUtil.startWithIgnoreCase(request.getContentType(), MediaType.APPLICATION_JSON_VALUE);
    }

    public static String getBody(HttpServletRequest request) {
        // 只有在 json 请求在读取，因为只有 CacheRequestBodyFilter 才会进行缓存，支持重复读取
        if (isJsonRequest(request)) {
            return JakartaServletUtil.getBody(request);
        }
        return null;
    }

    public static byte[] getBodyBytes(HttpServletRequest request) {
        // 只有在 json 请求在读取，因为只有 CacheRequestBodyFilter 才会进行缓存，支持重复读取
        if (isJsonRequest(request)) {
            return JakartaServletUtil.getBodyBytes(request);
        }
        return null;
    }

    public static String getClientIP(HttpServletRequest request) {
        return JakartaServletUtil.getClientIP(request);
    }

    public static Map<String, String> getParamMap(HttpServletRequest request) {
        return JakartaServletUtil.getParamMap(request);
    }

    public static boolean isHttpUrl(String url) {
        return StringUtils.startsWithIgnoreCase(url, HTTP) || StringUtils.startsWithIgnoreCase(url, HTTPS);
    }

    public static Map<String, String> getParameters() {
        return getParameters(Objects.requireNonNull(getRequest()));
    }

    public static Map<String, String> getParameters(HttpServletRequest request) {
        Map<String, String> params = new HashMap<>();
        request.getParameterMap().forEach((k, y) -> {
            if (y.length > 0) {
                params.put(k, StringUtils.join(y));
            }
        });
        return params;
    }

    /**
     * 读取指定name的Header值
     *
     * @param request
     * @param name
     * @return
     */
    public static String getHeader(HttpServletRequest request, String name) {
        String header = request.getHeader(name);
        if (Objects.isNull(header)) {
            header = StringUtils.EMPTY;
        }
        return header;
    }


    public static String getReferer() {
        HttpServletRequest request = getRequest();
        if (request == null) {
            return null;
        }
        return getHeader(request, HEADER_REFERER);
    }


    public static String getReferer(HttpServletRequest request) {
        return getHeader(request, HEADER_REFERER);
    }

    public static String getCookie(String name) {
        HttpServletRequest request = getRequest();
        if (request == null || name == null) {
            return null;
        }
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (name.equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }

    /**
     * 根据User-Agent解析客户端类型
     *
     * @return
     */
    public static String getDeviceType() {
        String userAgent = ServletUtils.getUserAgent();
        return getDeviceType(userAgent);
    }

    /**
     * 根据User-Agent解析客户端类型
     *
     * @param userAgent
     * @return
     */
    public static String getDeviceType(String userAgent) {
        UserAgent agent = UserAgentUtil.parse(userAgent);
        return agent.getPlatform().getName();
    }

    /**
     * 根据User-Agent解析客户端浏览器类型
     *
     * @return
     */
    public static String getBrowserType() {
        String userAgent = ServletUtils.getUserAgent();
        return getBrowserType(userAgent);
    }

    /**
     * 根据User-Agent解析客户端类型
     *
     * @param userAgent
     * @return
     */
    public static String getBrowserType(String userAgent) {
        UserAgent agent = UserAgentUtil.parse(userAgent);
        return agent.getBrowser().getName();
    }

    /**
     * 检测给定字符串是否为未知，多用于检测HTTP请求相关
     *
     * @param checkString 被检测的字符串
     * @return 是否未知
     */
    public static boolean isUnknown(String checkString) {
        return StringUtils.isBlank(checkString) || UNKNOWN.equalsIgnoreCase(checkString);
    }

    /**
     * 检查是否为内部IP地址
     *
     * @param ip IP地址
     * @return 结果
     */
    public static boolean isInternalIp(String ip) {
        byte[] addr = textToNumericFormatV4(ip);
        return isInternalIp(addr) || "127.0.0.1".equals(ip);
    }

    /**
     * 检查是否为内部IP地址
     *
     * @param addr byte地址
     * @return 结果
     */
    private static boolean isInternalIp(byte[] addr) {
        if (Objects.isNull(addr) || addr.length < 2) {
            return true;
        }
        final byte b0 = addr[0];
        final byte b1 = addr[1];
        // 10.x.x.x/8
        final byte SECTION_1 = 0x0A;
        // 172.16.x.x/12
        final byte SECTION_2 = (byte) 0xAC;
        final byte SECTION_3 = (byte) 0x10;
        final byte SECTION_4 = (byte) 0x1F;
        // 192.168.x.x/16
        final byte SECTION_5 = (byte) 0xC0;
        final byte SECTION_6 = (byte) 0xA8;
        switch (b0) {
            case SECTION_1:
                return true;
            case SECTION_2:
                if (b1 >= SECTION_3 && b1 <= SECTION_4) {
                    return true;
                }
            case SECTION_5:
                if (b1 == SECTION_6) {
                    return true;
                }
            default:
                return false;
        }
    }

    /**
     * 将IPv4地址转换成字节
     *
     * @param text IPv4地址
     * @return byte 字节
     */
    public static byte[] textToNumericFormatV4(String text) {
        if (text.isEmpty()) {
            return null;
        }

        byte[] bytes = new byte[4];
        String[] elements = text.split("\\.", -1);
        try {
            long l;
            int i;
            switch (elements.length) {
                case 1:
                    l = Long.parseLong(elements[0]);
                    if ((l < 0L) || (l > 4294967295L)) {
                        return null;
                    }
                    bytes[0] = (byte) (int) (l >> 24 & 0xFF);
                    bytes[1] = (byte) (int) ((l & 0xFFFFFF) >> 16 & 0xFF);
                    bytes[2] = (byte) (int) ((l & 0xFFFF) >> 8 & 0xFF);
                    bytes[3] = (byte) (int) (l & 0xFF);
                    break;
                case 2:
                    l = Integer.parseInt(elements[0]);
                    if ((l < 0L) || (l > 255L)) {
                        return null;
                    }
                    bytes[0] = (byte) (int) (l & 0xFF);
                    l = Integer.parseInt(elements[1]);
                    if ((l < 0L) || (l > 16777215L)) {
                        return null;
                    }
                    bytes[1] = (byte) (int) (l >> 16 & 0xFF);
                    bytes[2] = (byte) (int) ((l & 0xFFFF) >> 8 & 0xFF);
                    bytes[3] = (byte) (int) (l & 0xFF);
                    break;
                case 3:
                    for (i = 0; i < 2; ++i) {
                        l = Integer.parseInt(elements[i]);
                        if ((l < 0L) || (l > 255L)) {
                            return null;
                        }
                        bytes[i] = (byte) (int) (l & 0xFF);
                    }
                    l = Integer.parseInt(elements[2]);
                    if ((l < 0L) || (l > 65535L)) {
                        return null;
                    }
                    bytes[2] = (byte) (int) (l >> 8 & 0xFF);
                    bytes[3] = (byte) (int) (l & 0xFF);
                    break;
                case 4:
                    for (i = 0; i < 4; ++i) {
                        l = Integer.parseInt(elements[i]);
                        if ((l < 0L) || (l > 255L)) {
                            return null;
                        }
                        bytes[i] = (byte) (int) (l & 0xFF);
                    }
                    break;
                default:
                    return null;
            }
        } catch (NumberFormatException e) {
            return null;
        }
        return bytes;
    }



    public static String getAcceptLanguage(HttpServletRequest request) {
        return getHeader(request, HEADER_ACCEPT_LANGUAGE);
    }

    public static UserAgent parseUserAgent(HttpServletRequest request) {
        return UserAgentUtil.parse(getUserAgent(request));
    }

    public static boolean  isSuspiciousUA () {
        String userAgent = getUserAgent();
        return isSuspiciousUA(userAgent);
    }

    public static boolean  isSuspiciousUA (String ua) {
        if (ua == null || ua.isEmpty()) return true;
        String lower = ua.toLowerCase();
        return lower.contains("curl") || lower.contains("httpclient")
                || lower.contains("python") || lower.contains("java")
                || lower.contains("postman") || lower.contains("go-http-client");
    }

}
