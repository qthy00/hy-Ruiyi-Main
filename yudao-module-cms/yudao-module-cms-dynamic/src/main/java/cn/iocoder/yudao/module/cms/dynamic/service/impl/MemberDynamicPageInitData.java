package cn.iocoder.yudao.module.cms.dynamic.service.impl;

import cn.iocoder.yudao.framework.security.core.LoginUser;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.cms.dynamic.service.IDynamicPageInitData;
import cn.iocoder.yudao.module.cms.member.CmsMemberConstants;
import cn.iocoder.yudao.module.member.utils.MemberUtils;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/24 10:31
 **/
@Component(IDynamicPageInitData.BEAN_PREFIX + MemberDynamicPageInitData.TYPE)
public class MemberDynamicPageInitData implements IDynamicPageInitData {

    public static final String TYPE = "Member";

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public String getName() {
        return "登录会员";
    }

    @Override
    public void initTemplateData(TemplateContext context, Map<String, String> parameters) {
        LoginUser loginUser = SecurityFrameworkUtils.getLoginUser();
        if (loginUser != null ) {
            context.getVariables().put(CmsMemberConstants.TEMPLATE_VARIABLE_MEMBER, loginUser);
            context.getVariables().put(CmsMemberConstants.TEMPLATE_VARIABLE_MEMBER_RESOURCE_PREFIX,
                    MemberUtils.getMemberResourcePrefix(context.isPreview()));
        }
    }
}
