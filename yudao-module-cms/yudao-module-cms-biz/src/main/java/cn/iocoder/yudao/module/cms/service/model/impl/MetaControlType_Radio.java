package cn.iocoder.yudao.module.cms.service.model.impl;

import cn.iocoder.yudao.module.cms.service.model.IMetaControlType;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description 元数据模型字段类型：单选框
 * @date 2025/2/24 18:26
 **/
@Component(IMetaControlType.BEAN_PREFIX + MetaControlType_Radio.TYPE)
public class MetaControlType_Radio implements IMetaControlType {

    public static final String TYPE = "radio";

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public String getName() {
        return "单选框";
    }
}
