package cn.iocoder.yudao.module.cms.service.model.impl;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.service.model.IMetaControlType;
import org.springframework.stereotype.Component;

import java.util.List;
import org.apache.commons.lang3.StringUtils;

/**
 * @author Lilia
 * @Description 元数据模型字段类型：多选框
 * @date 2025/2/22 23:28
 **/
@Component(IMetaControlType.BEAN_PREFIX + MetaControlType_Checkbox.TYPE)
public class MetaControlType_Checkbox implements IMetaControlType {

    public static final String TYPE = "checkbox";

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public String getName() {
        return "多选框";
    }

    @Override
    public String valueAsString(Object obj) {
        return JsonUtils.toJsonString(obj);
    }

    @Override
    public Object stringAsValue(String valueStr) {
        if (StringUtils.isEmpty(valueStr)) {
            return List.of();
        }
        if (!JsonUtils.isJson(valueStr)) {
            return StringUtils.split(valueStr, StrUtils.COMMA);
        }
        return JsonUtils.parseArray(valueStr, String.class);
    }
}
