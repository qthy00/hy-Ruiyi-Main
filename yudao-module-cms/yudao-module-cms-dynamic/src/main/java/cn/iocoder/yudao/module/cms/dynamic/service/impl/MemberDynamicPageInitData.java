package cn.iocoder.yudao.module.cms.dynamic.service.impl;

import cn.iocoder.yudao.module.cms.dynamic.service.IDynamicPageInitData;
import cn.iocoder.yudao.module.cms.member.CmsMemberConstants;
import cn.iocoder.yudao.module.member.utils.MemberUtils;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/24 10:31
 **/
@RequiredArgsConstructor
@Component(IDynamicPageInitData.BEAN_PREFIX + MemberDynamicPageInitData.TYPE)
public class MemberDynamicPageInitData implements IDynamicPageInitData {

    private final AdminUserApi adminUserApi;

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
        String memberId = parameters.get("memberId");
        if(StringUtils.isEmpty(memberId)) return;
        AdminUserRespDTO user = adminUserApi.getUser(Long.parseLong(memberId));
        if (user != null ) {
            context.getVariables().put(CmsMemberConstants.TEMPLATE_VARIABLE_MEMBER, user);
            context.getVariables().put(CmsMemberConstants.TEMPLATE_VARIABLE_MEMBER_RESOURCE_PREFIX,
                    MemberUtils.getMemberResourcePrefix(context.isPreview()));
        }
    }
}
