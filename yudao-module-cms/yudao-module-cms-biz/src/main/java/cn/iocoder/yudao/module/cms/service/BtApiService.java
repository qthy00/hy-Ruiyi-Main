package cn.iocoder.yudao.module.cms.service;

import cn.iocoder.yudao.framework.common.util.http.HttpUtils;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.cms.controller.admin.site.vo.BaoTaDTO;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.SITE_ADD_ERROR;

/**
 * @author Lilia
 * @Description 宝塔API接口调用
 * @date 2025/4/27 17:03
 **/
@Service
@Slf4j
public class BtApiService {

    @Value("${bt.panel-url}")
    private String panelUrl;

    @Value("${bt.api-key}")
    private String apiKey;



    public Long addSite(String domain, String rootPath, String remark) {
        Map<String, Object> obj = new HashMap<>();
        obj.put("domain", domain);
        obj.put("domainlist", List.of());
        obj.put("count", 0);
        String webName = JsonUtils.toJsonString(obj);

        Map<String, Object> params = new HashMap<>();
        params.put("webname", webName);
        params.put("path", rootPath);
        params.put("type_id", 0);
        params.put("type", "PHP");
        params.put("version", "00");
        params.put("port", "80");
        params.put("ps", remark);
        params.put("ftp", false);
        params.put("sql", false);

        String response = httpRequest("site?action=AddSite", params);
        JSONObject object = handleResponse(domain, response);
        if (response.contains("siteStatus") && object.getBooleanValue("siteStatus")) {
            log.info("添加站点成功：{}", domain);
            return object.getLong("siteId");
        }
        log.error("添加站点失败：{}", domain);
        return null;
    }

    public void deleteSite(String name, Long siteId) {
        Map<String, Object> params = new HashMap<>();
        params.put("webname", name);
        params.put("id", siteId);
        String response = httpRequest("site?action=DeleteSite", params);
        JSONObject object = handleResponse(name, response);
        if (response.contains("status") && object.getBooleanValue("status")) {
            log.info("删除站点成功：{}", name);
        } else {
            log.error("删除站点失败：{}", name);
        }
    }


    public String stopSite(String name, Long siteId) {
        Map<String, Object> params = new HashMap<>();
        params.put("name", name);
        params.put("id", siteId);

        return httpRequest("site?action=SiteStop", params);
    }


    public List<BaoTaDTO.Domain> listDomain(Long siteId) {
        Map<String, Object> params = new HashMap<>();
        params.put("search", siteId);
        params.put("table", "domain");
        params.put("list", true);
        String response = httpRequest("data?action=getData", params);
        return JsonUtils.parseArray(response, BaoTaDTO.Domain.class);
    }

    public void addDomain(String name, Long siteId, String domain) {
        Map<String, Object> params = new HashMap<>();
        params.put("id", siteId);
        params.put("webname", name);
        params.put("domain", domain);
        String response = httpRequest("site?action=AddDomain", params);
        JSONObject object = JSON.parseObject(response);
        if (response.contains("status") && object.getBooleanValue("status")) {
            log.info("添加域名成功：{}", domain);
        } else {
            log.error("添加域名失败：{}", domain);
        }
    }

    public void deleteDomain(String name, Long siteId, String domain) {
        Map<String, Object> params = new HashMap<>();
        params.put("id", siteId);
        params.put("webname", name);
        params.put("domain", domain);
        params.put("port", 80);

        String response = httpRequest("site?action=DelDomain", params);
        JSONObject object = JSON.parseObject(response);
        if (response.contains("status") && object.getBooleanValue("status")) {
            log.info("删除域名成功：{}", domain);
        } else {
            log.error("删除域名失败：{}", domain);
        }
    }



    public void setSiteIndex(String index, Long siteId) {
        Map<String, Object> params = new HashMap<>();
        params.put("Index", index);
        params.put("id", siteId);
        String response = httpRequest("site?action=SetIndex", params);
        JSONObject object = JSON.parseObject(response);
        if (response.contains("status") && object.getBooleanValue("status")) {
            log.info("设置默认文档成功：{}", siteId);
        } else {
            log.error("设置默认文档失败：{}", siteId);
        }
    }

    public String getNginxConfig(String domain) {
        String path = "/www/server/panel/vhost/nginx/"+ domain +".conf";
        Map<String, Object> params = new HashMap<>();
        params.put("path", path);

        return httpRequest("files?action=GetFileBody", params);
    }

    public void setNginxConfig(String domain, String data) {
        String path = "/www/server/panel/vhost/nginx/"+ domain +".conf";
        Map<String, Object> params = new HashMap<>();
        params.put("path", path);
        params.put("data", data);
        params.put("encoding", "utf-8");
        String response = httpRequest("files?action=SaveFileBody", params);
        JSONObject object = handleResponse(domain, response);
        System.out.println(object);
    }


    // 重启服务
    public void restartService() {
        Map<String, Object> params = new HashMap<>();
        params.put("name", "nginx");
        params.put("type", "restart");
        String response = httpRequest("system?action=ServiceAdmin", params);
        JSONObject object = handleResponse("nginx_restart", response);
        System.out.println(object);
    }


    public String httpRequest(String action, Map<String, Object> params) {

        String url = panelUrl + action;
        String timestamp = System.currentTimeMillis() / 1000 + "";
        String md5Sign = createSign(apiKey);
        String temp = timestamp + md5Sign;
        String token = createSign(temp);

        params.put("request_time", timestamp);
        params.put("request_token", token);

        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/x-www-form-urlencoded");


        StringJoiner postData = new StringJoiner("&");
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            postData.add(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8) + "=" + URLEncoder.encode(String.valueOf(entry.getValue()), StandardCharsets.UTF_8));
        }

        return HttpUtils.post(url, headers, postData.toString());

    }


    private String createSign(String str) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashInBytes = md.digest(str.getBytes(StandardCharsets.UTF_8));

            StringBuilder sb = new StringBuilder();
            for (byte b : hashInBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        return null;
    }


    private JSONObject handleResponse(String domain, String response) {
        if (StringUtils.isBlank(response)) {
            throw exception(SITE_ADD_ERROR, "服务器API返回为空: " + domain);
        }
        JSONObject object = JSON.parseObject(response);
        if (response.contains("status") && !object.getBooleanValue("status")) {
            throw exception(SITE_ADD_ERROR, object.getString("msg") + "：" + domain);
        }
        return object;
    }



}
