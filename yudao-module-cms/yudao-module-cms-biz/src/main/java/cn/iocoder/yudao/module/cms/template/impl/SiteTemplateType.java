package cn.iocoder.yudao.module.cms.template.impl;

import cn.iocoder.yudao.module.cms.template.ITemplateType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/26 17:29
 **/
@RequiredArgsConstructor
@Component(ITemplateType.BEAN_NAME_PREFIX + SiteTemplateType.TypeId)
public class SiteTemplateType implements ITemplateType {

    public final static String TypeId = "SiteIndex";

    @Override
    public String getId() {
        return TypeId;
    }
}
