package cn.iocoder.yudao.module.cms.member.service.publishPipe;

import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/21 00:43
 **/
@Component(CmsPublishPipeProp.BEAN_PREFIX + PublishPipeProp_MemberLoginTemplate.KEY)
public class PublishPipeProp_MemberLoginTemplate implements CmsPublishPipeProp {
    public static final String KEY = "memberLoginTemplate";

    static final String DEFAULT_VALUE = "account/login.template.html";

    @Override
    public String getKey() {
        return KEY;
    }

    @Override
    public String getName() {
        return "会员登录页模板";
    }

    @Override
    public String getDefaultValue() {
        return DEFAULT_VALUE;
    }

    @Override
    public List<PublishPipePropUseType> getUseTypes() {
        return List.of(PublishPipePropUseType.Site);
    }

    public static String getValue(String publishPipeCode, Map<String, Map<String, Object>> publishPipeProps) {
        if (Objects.nonNull(publishPipeProps)) {
            return MapUtils.getString(publishPipeProps.get(publishPipeCode), KEY, DEFAULT_VALUE);
        }
        return DEFAULT_VALUE;
    }
}
