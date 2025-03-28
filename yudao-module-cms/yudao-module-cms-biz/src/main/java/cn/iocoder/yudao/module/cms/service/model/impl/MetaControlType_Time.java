package cn.iocoder.yudao.module.cms.service.model.impl;

import cn.iocoder.yudao.module.cms.service.model.IMetaControlType;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/24 18:25
 **/
@Component(IMetaControlType.BEAN_PREFIX + MetaControlType_Time.TYPE)
public class MetaControlType_Time implements IMetaControlType {

    public static final String TYPE = "time";

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public String getName() {
        return "时间选择框";
    }
}
