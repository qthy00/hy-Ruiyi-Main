package cn.iocoder.yudao.module.cms.member.service.publishPipe;

import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author Lilia
 * @Description 个人中心页模板
 * @date 2025/3/8 02:29
 **/
@Component(CmsPublishPipeProp.BEAN_PREFIX + PublishPipeProp_MemberCenterTemplate.KEY)
public class PublishPipeProp_MemberCenterTemplate implements CmsPublishPipeProp {
    public static final String KEY = "memberCenterTemplate";

    static final String DEFAULT_VALUE = "account/member_center.template.html";

    @Override
    public String getKey() {
        return KEY;
    }

    @Override
    public String getName() {
        return "个人中心页模板";
    }

    @Override
    public List<PublishPipePropUseType> getUseTypes() {
        return List.of(PublishPipePropUseType.Site);
    }

    @Override
    public String getDefaultValue() {
        return DEFAULT_VALUE;
    }

    public static String getValue(String publishPipeCode, Map<String, Map<String, Object>> publishPipeProps) {
        if (Objects.nonNull(publishPipeProps)) {
            return MapUtils.getString(publishPipeProps.get(publishPipeCode), KEY, DEFAULT_VALUE);
        }
        return DEFAULT_VALUE;
    }
}
