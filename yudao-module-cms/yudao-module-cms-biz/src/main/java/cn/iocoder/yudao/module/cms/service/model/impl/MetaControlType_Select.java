package cn.iocoder.yudao.module.cms.service.model.impl;

import cn.iocoder.yudao.module.cms.service.model.IMetaControlType;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/24 18:26
 **/
@Component(IMetaControlType.BEAN_PREFIX + MetaControlType_Select.TYPE)
public class MetaControlType_Select implements IMetaControlType {

    public static final String TYPE = "select";

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public String getName() {
        return "下拉框";
    }
}
