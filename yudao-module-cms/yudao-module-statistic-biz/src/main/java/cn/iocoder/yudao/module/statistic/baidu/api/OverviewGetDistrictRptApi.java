package cn.iocoder.yudao.module.statistic.baidu.api;

import cn.iocoder.yudao.framework.common.util.http.HttpUtils;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.statistic.baidu.BaiduTjMetrics;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.net.URI;

/**
 * @author Lilia
 * @Description  网站概况(地域分布)接口请求参数 只支持PV数据占比查询
 * @date 2025/3/21 15:17
 **/
@Getter
@Setter
@SuperBuilder
public class OverviewGetDistrictRptApi extends BaiduTjDataApi {

    private String start_date;

    private String end_date;

    public OverviewGetDistrictRptResponse request() {
        String url = generateApiUrl();
        String responseText = HttpUtils.get(URI.create(url));
        ObjectNode responseJson = JsonUtils.parseObject(responseText, ObjectNode.class);
        OverviewGetDistrictRptResponse response = new OverviewGetDistrictRptResponse();
        response.fromJson(responseJson);
        return response;
    }

    public String generateApiUrl() {
        return API_URL + "?method=overview/getDistrictRpt&access_token=" + this.getAccess_token()
                + "&site_id=" + this.getSite_id()
                + "&start_date=" + start_date + "&end_date=" + end_date
                + "&metrics=" + BaiduTjMetrics.pv_count.name() + "," + BaiduTjMetrics.ratio.name();
    }
}
