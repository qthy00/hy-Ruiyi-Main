package cn.iocoder.yudao.module.statistic.baidu;

import cn.iocoder.yudao.framework.common.util.http.HttpUtils;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;

import java.net.URI;
import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/21 15:10
 **/
@Slf4j
public class BaiduTongjiUtils {

    /**
     * 刷新AccessToken
     */
    private static final String API_REFRESH_ACCESS_TOKEN = "http://openapi.baidu.com/oauth/2.0/token?grant_type=refresh_token&refresh_token={0}&client_id={1}&client_secret={2}";

    /**
     * 刷新AccessToken
     *
     * @param config
     * @return
     */
    public static Map<String, Object> refreshAccessToken(BaiduTongjiConfig config) {
        String url = StrUtils.messageFormat(API_REFRESH_ACCESS_TOKEN, config.getRefreshToken(),
                config.getApiKey(), config.getSecretKey());
        String result = HttpUtils.get(URI.create(url));
        return JsonUtils.parseMap(result, new TypeReference<Map<String, Object>>(){});
    }
}
