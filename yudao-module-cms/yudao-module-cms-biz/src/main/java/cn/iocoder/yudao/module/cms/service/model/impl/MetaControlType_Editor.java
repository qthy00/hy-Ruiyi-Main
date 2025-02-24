package cn.iocoder.yudao.module.cms.service.model.impl;

import cn.iocoder.yudao.module.cms.service.model.IMetaControlType;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/24 18:27
 **/
@Component(IMetaControlType.BEAN_PREFIX + MetaControlType_Editor.TYPE)
public class MetaControlType_Editor implements IMetaControlType {

    public static final String TYPE = "Editor";

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public String getName() {
        return "富文本编辑器";
    }
}
