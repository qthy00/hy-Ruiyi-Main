package cn.iocoder.yudao.module.statistic.baidu.api;


import cn.iocoder.yudao.framework.common.util.http.HttpUtils;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import lombok.experimental.SuperBuilder;

import java.net.URI;


/**
 * @author Lilia
 * @Description GetSiteListApi
 * @date 2025/3/21 15:19
 **/
@SuperBuilder
public class SiteListApi extends BaiduTjApi {

    /**
     * 获取站点列表（百度账号）
     */
    private static final String API_SITE_LIST = "https://openapi.baidu.com/rest/2.0/tongji/config/getSiteList";

    public SiteListResponse get() {
        String url = API_SITE_LIST + "?access_token=" + this.getAccess_token();
        String responseJson = HttpUtils.get(URI.create(url));
        return JsonUtils.parseObject(responseJson, SiteListResponse.class);
    }
}
