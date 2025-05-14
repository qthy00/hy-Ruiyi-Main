package cn.iocoder.yudao.module.cms.member.service.dynamicPage;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.cms.member.CmsMemberConstants;
import cn.iocoder.yudao.module.cms.member.controller.app.vo.DynamicPageUserRespVO;
import cn.iocoder.yudao.module.cms.member.service.publishPipe.PublishPipeProp_MemberSettingTemplate;
import cn.iocoder.yudao.module.cms.service.dynamicPage.CmsDynamicPageTypeService;
import cn.iocoder.yudao.module.cms.utils.TemplateUtils;

import cn.iocoder.yudao.module.member.controller.admin.user.vo.MemberUserRespVO;
import cn.iocoder.yudao.module.member.dal.dataobject.user.MemberUserDO;
import cn.iocoder.yudao.module.member.dto.MemberCacheVO;
import cn.iocoder.yudao.module.member.service.stat.MemberStatDataService;
import cn.iocoder.yudao.module.member.service.user.MemberUserService;
import cn.iocoder.yudao.module.member.utils.MemberUtils;
import cn.iocoder.yudao.module.pay.api.wallet.PayWalletApi;
import cn.iocoder.yudao.module.pay.api.wallet.dto.PayWalletRespDTO;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author Lilia
 * @Description 会员设置页
 * @date 2025/3/8 08:58
 **/
@RequiredArgsConstructor
@Component(CmsDynamicPageTypeService.BEAN_PREFIX + AccountSettingDynamicPageType.TYPE)
public class AccountSettingDynamicPageType implements CmsDynamicPageTypeService {

    public static final String TYPE = "AccountSetting";

    public static final String REQUEST_PATH = "account/setting";

    public static final List<RequestArg> REQUEST_ARGS =  List.of(
            REQUEST_ARG_SITE_ID,
            REQUEST_ARG_PUBLISH_PIPE_CODE,
            REQUEST_ARG_PREVIEW
    );

    private final MemberStatDataService memberStatDataService;

    private final MemberUserService memberService;

    private final PayWalletApi payWalletApi;

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public String getName() {
        return "会员设置页";
    }

    @Override
    public String getRequestPath() {
        return REQUEST_PATH;
    }

    @Override
    public List<RequestArg> getRequestArgs() {
        return REQUEST_ARGS;
    }

    @Override
    public String getPublishPipeKey() {
        return PublishPipeProp_MemberSettingTemplate.KEY;
    }

    @Override
    public void validate(Map<String, String> parameters) {
        Long memberId = MapUtils.getLong(parameters, "memberId");

        MemberCacheVO member = this.memberStatDataService.getMemberCache(memberId);
        if (Objects.isNull(member)) {
            throw new RuntimeException("Member not found: " + memberId);
        }
    }

    @Override
    public void initTemplateData(Map<String, String> parameters, TemplateContext templateContext) {
        Long memberId = MapUtils.getLong(parameters, "memberId");
        MemberUserRespVO member = this.memberService.getRespUser(memberId);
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
