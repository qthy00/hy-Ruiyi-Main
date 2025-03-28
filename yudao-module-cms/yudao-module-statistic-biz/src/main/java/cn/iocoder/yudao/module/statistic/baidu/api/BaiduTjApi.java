package cn.iocoder.yudao.module.statistic.baidu.api;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * @author Lilia
 * @Description BaiduTjApi
 * @date 2025/3/21 15:17
 **/
@Getter
@Setter
@SuperBuilder
public class BaiduTjApi {

    /**
     * 获取站点统计数据（百度账号）
     */
    static final String API_URL = "https://openapi.baidu.com/rest/2.0/tongji/report/getData";

    private String access_token;
}
