package cn.iocoder.yudao.module.statistic.baidu.api;


import cn.iocoder.yudao.framework.common.util.http.HttpUtils;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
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
 * @Description 搜索引擎来源接口请求参数
 * @date 2025/3/21 15:21
 **/
@Getter
@Setter
@SuperBuilder
public class SourceEngineAApi extends BaiduTjDataApi {

    private String start_date;

    private String end_date;

    private List<BaiduTjMetrics> metrics;

    /**
     * 地域
     */
    private String area;

    /**
     * 设备类型
     * pc = 计算机
     * mobile = 移动设备
     */
    private String clientDevice;

    /**
     * 访客类型
     * new = 新访客
     * old = 老访客
     */
    private String visitor;

    public SourceEngineAResponse request() {
        String url = generateApiUrl();
        String responseText = HttpUtils.get(URI.create(url));
        SourceEngineAResponse response = new SourceEngineAResponse();
        response.fromJson(JsonUtils.parseObject(responseText, ObjectNode.class));
        return response;
    }

    public String generateApiUrl() {
        return API_URL + "?method=source/engine/a&access_token=" + this.getAccess_token()
                + "&site_id=" + this.getSite_id() + "&area=" + area
                + "&clientDevice=" + clientDevice + "&visitor=" + visitor
                + "&start_date=" + start_date + "&end_date=" + end_date
                + "&metrics=" + metrics.stream().map(BaiduTjMetrics::name).collect(Collectors.joining(","));
    }
}
