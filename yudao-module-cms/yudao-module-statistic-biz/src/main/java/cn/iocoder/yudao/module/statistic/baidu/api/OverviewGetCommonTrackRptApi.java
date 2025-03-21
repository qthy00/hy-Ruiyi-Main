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

/**
 * @author Lilia
 * @Description 网站概况（来源网站、搜索词、入口页面、受访页面）接口请求参数
 * @date 2025/3/21 15:18
 **/
@Getter
@Setter
@SuperBuilder
public class OverviewGetCommonTrackRptApi extends BaiduTjDataApi {

    private String start_date;

    private String end_date;

    private List<BaiduTjMetrics> metrics;

    public OverviewGetCommonTrackRptResponse request() {
        String url = generateApiUrl();
        String responseText = HttpUtils.get(URI.create(url));
        OverviewGetCommonTrackRptResponse response = new OverviewGetCommonTrackRptResponse();
        response.fromJson(JsonUtils.parseObject(responseText, ObjectNode.class));
        return response;
    }

    public String generateApiUrl() {
        return API_URL + "?method=overview/getCommonTrackRpt&access_token=" + this.getAccess_token()
                + "&site_id=" + this.getSite_id()
                + "&start_date=" + start_date + "&end_date=" + end_date
                + "&metrics=" + BaiduTjMetrics.pv_count.name();
    }

}
