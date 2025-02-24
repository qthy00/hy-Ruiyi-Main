package cn.iocoder.yudao.module.cms.service.model.impl;

import cn.iocoder.yudao.module.cms.service.model.IMetaControlType;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author Lilia
 * @Description 元数据模型字段类型：图片上传
 * @date 2025/2/24 00:06
 **/
@Component(IMetaControlType.BEAN_PREFIX + MetaControlType_CmsImage.TYPE)
public class MetaControlType_CmsImage extends MetaControlType_CmsResource {

    public static final String TYPE = "CMSImage";

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public String getName() {
        return "图片上传";
    }

    @Override
    public Object stringAsValue(String valueStr) {
        // 兼容历史数据处理
        if (InternalUrlUtils.isInternalUrl(valueStr)) {
            CmsResourceMetaValue v = new CmsResourceMetaValue();
            v.setPath(valueStr);
            v.setSrc(InternalUrlUtils.getActualPreviewUrl(valueStr));
            v.setName(StringUtils.substringAfterLast(v.getSrc(), "/"));
            return List.of(v);
        }
        return super.stringAsValue(valueStr);
    }
}
