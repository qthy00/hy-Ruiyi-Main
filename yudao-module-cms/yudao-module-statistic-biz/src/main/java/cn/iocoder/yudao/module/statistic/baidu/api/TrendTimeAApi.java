package cn.iocoder.yudao.module.statistic.baidu.api;


import cn.iocoder.yudao.framework.common.util.http.HttpUtils;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.statistic.baidu.BaiduTjMetrics;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;


/**
 * @author Lilia
 * @Description 趋势分析接口请求参数
 * @date 2025/3/21 15:22
 **/
@Getter
@Setter
@SuperBuilder
public class TrendTimeAApi extends BaiduTjDataApi {

    private String start_date;

    private String end_date;

    /**
     * 时间粒度
     */
    private String gran;

    /**
     * 来源类型
     */
    private String source;

    /**
     * 设备类型
     */
    private String clientDevice;

    /**
     * 地域（中国=china，北京=province,1，上海=province,2）
     */
    private String area;

    /**
     * 访客类型（新访客=new，老访客=old）
     */
    private String visitor;

    private List<BaiduTjMetrics> metrics;

    public TrendTimeAResponse request() {
        String url = generateApiUrl();
        String responseText = HttpUtils.get(URI.create(url));
        TrendTimeAResponse response = new TrendTimeAResponse();
        response.fromJson(JsonUtils.parseObject(responseText, ObjectNode.class));
        return response;
    }

    public String generateApiUrl() {
        String url = API_URL + "?method=trend/time/a&access_token=" + getAccess_token() + "&site_id=" + getSite_id()
                + "&start_date=" + start_date + "&end_date=" + end_date + "&gran=" + gran
                + "&metrics=" + metrics.stream().map(BaiduTjMetrics::name).collect(Collectors.joining(","));
        url = StrUtils.appendIfNotEmpty(url, area, "&area=" + area);
        url = StrUtils.appendIfNotEmpty(url, source, "&source=" + source);
        url = StrUtils.appendIfNotEmpty(url, clientDevice, "&clientDevice=" + clientDevice);
        url = StrUtils.appendIfNotEmpty(url, visitor, "&visitor=" + visitor);
        return url;
    }
}
