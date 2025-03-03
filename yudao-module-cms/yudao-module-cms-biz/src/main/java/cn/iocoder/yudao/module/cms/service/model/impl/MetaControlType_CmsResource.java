package cn.iocoder.yudao.module.cms.service.model.impl;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.cms.service.model.IMetaControlType;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * @author Lilia
 * @Description 元数据模型字段类型：资源文件上传
 * @date 2025/2/24 00:06
 **/
@Component(IMetaControlType.BEAN_PREFIX + MetaControlType_CmsResource.TYPE)
public class MetaControlType_CmsResource implements IMetaControlType {

    public static final String TYPE = "CMSResource";

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public String getName() {
        return "资源文件上传";
    }

    @Override
    public String valueAsString(Object obj) {
        if (Objects.isNull(obj)) {
            return "[]";
        }
        String jsonStr = JsonUtils.toJsonString(obj);
        List<CmsResourceMetaValue> list = JsonUtils.parseArray(jsonStr, CmsResourceMetaValue.class);
        //if (Objects.nonNull(list)) {
        //    list.forEach(v -> v.src = null);
        //}
        jsonStr = JsonUtils.toJsonString(list);
        return jsonStr;
    }

    @Override
    public Object stringAsValue(String valueStr) {
        if (StringUtils.isBlank(valueStr)) {
            return List.of();
        }
        List<CmsResourceMetaValue> metaValue = JsonUtils.parseArray(valueStr, CmsResourceMetaValue.class);
        //if (Objects.nonNull(metaValue)) {
        //    metaValue.forEach(item -> item.setSrc(InternalUrlUtils.getActualPreviewUrl(item.getPath())));
        //}
        return metaValue;
    }

    @Setter
    @Getter
    public static class CmsResourceMetaValue {

        private String name;

        private String path;

        private String src;
    }
}
