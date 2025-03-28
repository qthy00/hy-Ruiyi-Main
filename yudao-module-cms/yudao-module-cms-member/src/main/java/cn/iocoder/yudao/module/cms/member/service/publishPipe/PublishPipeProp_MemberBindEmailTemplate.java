package cn.iocoder.yudao.module.cms.member.service.publishPipe;

import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author Lilia
 * @Description 会员绑定邮箱页模板
 * @date 2025/3/8 02:43
 **/
@Component(CmsPublishPipeProp.BEAN_PREFIX + PublishPipeProp_MemberBindEmailTemplate.KEY)
public class PublishPipeProp_MemberBindEmailTemplate implements CmsPublishPipeProp {

    public static final String KEY = "memberBindEmailTemplate";

    public static final String DEFAULT_VALUE = "account/account_change_email.template.html";

    @Override
    public String getKey() {
        return KEY;
    }

    @Override
    public String getName() {
        return "会员绑定邮箱页模板";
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
