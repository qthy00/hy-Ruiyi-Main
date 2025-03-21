package cn.iocoder.yudao.module.statistic.baidu.api;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.SuperBuilder;


/**
 * @author Lilia
 * @Description BaiduTjDataApi
 * @date 2025/3/21 15:17
 **/
@Getter
@Setter
@SuperBuilder
public class BaiduTjDataApi extends BaiduTjApi {

    private String site_id;
}
