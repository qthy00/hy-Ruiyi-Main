package cn.iocoder.yudao.module.cms.service.model.impl;

import cn.iocoder.yudao.module.cms.service.model.IMetaControlType;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description 元数据模型字段类型：多行文本
 * @date 2025/2/24 18:27
 **/
@Component(IMetaControlType.BEAN_PREFIX + MetaControlType_TextArea.TYPE)
public class MetaControlType_TextArea implements IMetaControlType {

    public static final String TYPE = "textarea";

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public String getName() {
        return "多行文本框";
    }
}
