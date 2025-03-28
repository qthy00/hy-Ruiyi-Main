package cn.iocoder.yudao.module.cms.service.model.impl;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsExamDO;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.CmsExamService;
import cn.iocoder.yudao.module.cms.service.model.IMetaControlType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.stereotype.Component;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Optional;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/24 00:11
 **/
@RequiredArgsConstructor
@Component(IMetaControlType.BEAN_PREFIX + MetaControlType_ContentSelect.TYPE)
public class MetaControlType_ContentSelect implements IMetaControlType {

    public static final String TYPE = "CMSContentSelect";

    private final CmsContentService contentService;

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public String getName() {
        return "内容选择";
    }

    @Override
    public String valueAsString(Object obj) {
        return JsonUtils.toJsonString(obj);
    }

    @Override
    public Object stringAsValue(String valueStr) {
        if (StringUtils.isBlank(valueStr)) {
            return new ContentSelectMetaValue();
        }
        ContentSelectMetaValue v;
        if (NumberUtils.isDigits(valueStr)) {
            v = new ContentSelectMetaValue();
            v.setContentId(Long.valueOf(valueStr));
        } else {
            v = JsonUtils.parseObject(valueStr, ContentSelectMetaValue.class);
        }
        if (v != null && IdUtils.validate(v.getContentId())) {
            Optional<CmsContentDO> content = contentService.dao().lambdaQuery()
                    .select(List.of(CmsContentDO::getId, CmsContentDO::getTitle))
                    .eq(CmsContentDO::getId, v.getContentId()).oneOpt();
            if (content.isEmpty()) {
                v.setContentId(0L);
            } else {
                v.setTitle(content.get().getTitle());
            }
        }
        return v;
    }

    @Getter
    @Setter
    public static class ContentSelectMetaValue {

        private Long contentId = 0L;

        private String title;
    }
}
