package cn.iocoder.yudao.module.stat.core;

import cn.hutool.http.useragent.UserAgent;
import cn.iocoder.yudao.framework.common.util.IP2RegionUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.ip.core.utils.IPUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/21 14:14
 **/
@Data
public class RequestEventData {
    /**
     * 请求域
     */
    private String host;

    /**
     * 请求地址
     */
    private String uri;

    /**
     * IP地址
     */
    private String ip;

    /**
     * IP所属地区
     */
    private String address;

    /**
     * 来源地址
     */
    private String referer;

    /**
     * 浏览器类型
     */
    private String browser;

    /**
     * UserAgent
     */
    private String userAgent;

    /**
     * 操作系统
     */
    private String os;

    /**
     * 设备类型
     */
    private String deviceType;

    /**
     * 语言
     */
    private String locale;

    /**
     * 事件发生时间
     */
    private LocalDateTime evtTime;

    /**
     * 提取request请求信息到RequestEvent
     *
     * @param request request请求
     */
    public void fill(HttpServletRequest request) {
        this.setHost(request.getRemoteHost());
        this.setUri(request.getRequestURI());
        this.setIp(ServletUtils.getClientIP(request));
        this.setAddress(IPUtils.getArea(this.getIp()).getName());
        this.setReferer(ServletUtils.getReferer(request));
        this.setLocale(StringUtils.substringBefore(ServletUtils.getAcceptLanguage(request), ","));

        this.setUserAgent(ServletUtils.getUserAgent(request));
        UserAgent ua = ServletUtils.parseUserAgent(request);
        this.setBrowser(ua.getBrowser().getName());
        this.setOs(ua.getOs().getName());
        this.setDeviceType(ua.getPlatform().getName());
    }
}
