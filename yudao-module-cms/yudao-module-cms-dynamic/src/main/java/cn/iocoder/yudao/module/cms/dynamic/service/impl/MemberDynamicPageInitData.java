package cn.iocoder.yudao.module.cms.dynamic.service.impl;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.cms.dynamic.service.IDynamicPageInitData;
import cn.iocoder.yudao.module.cms.member.CmsMemberConstants;
import cn.iocoder.yudao.module.cms.member.controller.app.vo.DynamicPageUserRespVO;
import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
import cn.iocoder.yudao.module.member.utils.MemberUtils;
import cn.iocoder.yudao.module.pay.api.wallet.PayWalletApi;
import cn.iocoder.yudao.module.pay.api.wallet.dto.PayWalletRespDTO;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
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

    private final MemberUserApi memberUserApi;

    private final PayWalletApi payWalletApi;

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
        Long memberId = MapUtils.getLong(parameters, "memberId");
        if(!IdUtils.validate(memberId)) return;

        MemberUserRespDTO user = memberUserApi.getUser(memberId);
        if (user != null ) {
            DynamicPageUserRespVO userRespVO = BeanUtils.toBean(user, DynamicPageUserRespVO.class);
            PayWalletRespDTO wallet = payWalletApi.getWallet(memberId);
            userRespVO.setBalance(wallet.getBalance())
                    .setTotalExpense(wallet.getTotalExpense()/100 + "")
                    .setTotalRecharge(wallet.getTotalRecharge()/100  + "");

            context.getVariables().put(CmsMemberConstants.TEMPLATE_VARIABLE_USER, userRespVO);
            context.getVariables().put(CmsMemberConstants.TEMPLATE_VARIABLE_MEMBER_RESOURCE_PREFIX,
                    MemberUtils.getMemberResourcePrefix(context.isPreview()));
        }
    }
}
