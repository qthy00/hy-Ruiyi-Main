package cn.iocoder.yudao.module.cms.service.model.impl;

import cn.iocoder.yudao.module.cms.service.model.IMetaControlType;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description 元数据模型字段类型：单行文本
 * @date 2025/2/22 23:32
 **/
@Component(IMetaControlType.BEAN_PREFIX + MetaControlType_Input.TYPE)
public class MetaControlType_Input implements IMetaControlType {

    public static final String TYPE = "input";

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public String getName() {
        return "单行文本框";
    }
}
