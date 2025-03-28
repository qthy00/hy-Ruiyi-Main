package cn.iocoder.yudao.module.statistic.baidu;


import cn.iocoder.yudao.module.statistic.properties.BaiduTjAccessTokenProperty;
import cn.iocoder.yudao.module.statistic.properties.BaiduTjApiKeyProperty;
import cn.iocoder.yudao.module.statistic.properties.BaiduTjRefreshTokenProperty;
import cn.iocoder.yudao.module.statistic.properties.BaiduTjSecretKeyProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/21 15:09
 **/
@Data
@AllArgsConstructor
public class BaiduTongjiConfig {

    private String apiKey;
    private String secretKey;
    private String accessToken;
    private String refreshToken;

    public boolean validate() {
        return !StringUtils.isAnyBlank(apiKey, secretKey, refreshToken, accessToken);
    }

    public static BaiduTongjiConfig read(Map<String, String> siteConfigProps) {
        String apiKey = BaiduTjApiKeyProperty.getValue(siteConfigProps);
        String secretKey = BaiduTjSecretKeyProperty.getValue(siteConfigProps);
        String accessToken = BaiduTjAccessTokenProperty.getValue(siteConfigProps);
        String refreshToken = BaiduTjRefreshTokenProperty.getValue(siteConfigProps);
        return new BaiduTongjiConfig(apiKey, secretKey, accessToken, refreshToken);
    }
}
