package cn.iocoder.yudao.module.statistic.baidu.api;

import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Lilia
 * @Description BaiduTjResponse
 * @date 2025/3/21 15:18
 **/
@Getter
@Setter
public class BaiduTjResponse {

    private String error_msg;

    public void fromJson(JsonNode jsonNode) {
        if (jsonNode.has("error_msg")) {
            this.setError_msg(jsonNode.required("error_msg").asText());
        }
    }

    public boolean isSuccess() {
        return StrUtils.isEmpty(getError_msg());
    }
}
