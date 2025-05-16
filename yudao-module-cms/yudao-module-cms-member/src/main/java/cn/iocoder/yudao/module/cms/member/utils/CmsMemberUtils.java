package cn.iocoder.yudao.module.cms.member.utils;


import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.member.CmsMemberConstants;
import cn.iocoder.yudao.module.cms.member.controller.app.vo.DynamicPageUserRespVO;
import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
import cn.iocoder.yudao.module.member.controller.admin.user.vo.MemberUserRespVO;
import cn.iocoder.yudao.module.member.service.user.MemberUserService;
import cn.iocoder.yudao.module.member.utils.MemberUtils;
import cn.iocoder.yudao.module.pay.api.wallet.PayWalletApi;
import cn.iocoder.yudao.module.pay.api.wallet.dto.PayWalletRespDTO;
import cn.iocoder.yudao.module.staticize.FreeMarkerUtils;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import freemarker.core.Environment;
import freemarker.template.TemplateModelException;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;


/**
 * @author Lilia
 * @Description
 * @date 2025/4/12 05:56
 **/
public class CmsMemberUtils {

    public static String getAccountUrl(Long memberId, String type, Environment env, boolean includeBaseArgs) throws TemplateModelException {
        String url;
        Long siteId = TemplateUtils.evalSiteId(env);
        TemplateContext context = FreeMarkerUtils.getTemplateContext(env);
        if (context.isPreview()) {
            url = FreeMarkerUtils.evalStringVariable(env, TemplateUtils.TemplateVariable_ApiPrefix)
                    + "account/" + memberId + "?sid=" + siteId + "&pp=" + context.getPublishPipeCode() + "&preview=true";
        } else {
            url = FreeMarkerUtils.evalStringVariable(env, "Prefix") + "account/" + memberId;
            if (includeBaseArgs) {
                url += "?sid=" + siteId + "&pp=" + context.getPublishPipeCode();
            }
        }
        if (StrUtils.isNotEmpty(type)) {
            url += (url.contains("?") ? "&" : "?") + "type=" + type;
        }
        return url;
    }


    public static void initMemberTemplateData(Map<String, String> parameters,
                                              TemplateContext templateContext,
                                              MemberUserService memberService,
                                              PayWalletApi payWalletApi) {

        Long memberId = MapUtils.getLong(parameters, "memberId");
        MemberUserRespVO member = memberService.getRespUser(memberId);
        DynamicPageUserRespVO userRespVO = BeanUtils.toBean(member, DynamicPageUserRespVO.class);
        userRespVO.setDisplayName(StringUtils.isNotEmpty(member.getNickname()) ? member.getNickname() : member.getUserName());
        userRespVO.setUserName(StringUtils.isNotEmpty(member.getUserName()) ? member.getNickname() : member.getUid());
        PayWalletRespDTO wallet = payWalletApi.getWallet(memberId);
        userRespVO.setBalance(wallet.getBalance())
                .setTotalExpense(wallet.getTotalExpense()/100 + "")
                .setTotalRecharge(wallet.getTotalRecharge()/100 + "");


        templateContext.getVariables().put(CmsMemberConstants.TEMPLATE_VARIABLE_USER, userRespVO);
        templateContext.getVariables().put(CmsMemberConstants.TEMPLATE_VARIABLE_MEMBER_RESOURCE_PREFIX,
                MemberUtils.getMemberResourcePrefix(templateContext.isPreview()));
        templateContext.getVariables().put(TemplateUtils.TemplateVariable_Request, parameters);
    }
}
