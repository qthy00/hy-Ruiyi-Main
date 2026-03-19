package cn.iocoder.yudao.module.cms.member.service.dynamicPage;

import cn.iocoder.yudao.module.cms.member.CmsMemberConstants;
import cn.iocoder.yudao.module.cms.member.service.publishPipe.PublishPipeProp_MemberCenterTemplate;
import cn.iocoder.yudao.module.cms.service.dynamicPage.CmsDynamicPageTypeService;
import cn.iocoder.yudao.module.cms.utils.TemplateUtils;


import cn.iocoder.yudao.module.member.dal.dto.MemberCacheVO;
import cn.iocoder.yudao.module.member.service.stat.MemberStatDataService;
import cn.iocoder.yudao.module.member.utils.MemberUtils;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author Lilia
 * @Description 会员个人中心页
 * @date 2025/3/8 05:32
 **/
@RequiredArgsConstructor
@Component(CmsDynamicPageTypeService.BEAN_PREFIX + MemberCenterDynamicPageType.TYPE)
public class MemberCenterDynamicPageType implements CmsDynamicPageTypeService {
    public static final String TYPE = "MemberCenter";

    public static final String REQUEST_PATH = "account/{memberId}";

    public static final List<RequestArg> REQUEST_ARGS =  List.of(
            REQUEST_ARG_SITE_ID,
            REQUEST_ARG_PUBLISH_PIPE_CODE,
            REQUEST_ARG_PREVIEW,
            new RequestArg("memberId", "会员ID", RequestArgType.Path, true)
    );

    private final MemberStatDataService memberStatDataService;

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public String getName() {
        return "个人中心页";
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
        return PublishPipeProp_MemberCenterTemplate.KEY;
    }

    @Override
    public void validate(Map<String, String> parameters) {
        Long memberId = MapUtils.getLong(parameters, "memberId");
        Long userId = MapUtils.getLong(parameters, "userId");
        MemberCacheVO member = this.memberStatDataService.getMemberCache(memberId);
        if (Objects.isNull(member)) {
            throw new RuntimeException("Member not found: " + memberId);
        }

        if(!Objects.equals(userId, memberId)){
            MemberCacheVO user = this.memberStatDataService.getMemberCache(userId);
            if (Objects.isNull(user)) {
                throw new RuntimeException("User not found: " + userId);
            }
        }
    }

    @Override
    public void initTemplateData(Map<String, String> parameters, TemplateContext templateContext) {
        Long siteId = MapUtils.getLong(parameters, "sid");
        Long memberId = MapUtils.getLong(parameters, "memberId");
        Long userId = MapUtils.getLong(parameters, "userId");
        MemberCacheVO member = this.memberStatDataService.getMemberCache(memberId);
        MemberCacheVO user = this.memberStatDataService.getMemberCache(userId);
        templateContext.getVariables().put(CmsMemberConstants.TEMPLATE_VARIABLE_MEMBER, member);
        templateContext.getVariables().put(CmsMemberConstants.TEMPLATE_VARIABLE_USER, user);
        templateContext.getVariables().put(CmsMemberConstants.TEMPLATE_VARIABLE_MEMBER_RESOURCE_PREFIX,
                MemberUtils.getMemberResourcePrefix(templateContext.isPreview()));
        templateContext.getVariables().put(TemplateUtils.TemplateVariable_Request, parameters);
        templateContext.setPageIndex(MapUtils.getIntValue(parameters, "page", 1));

        String link = "account/" + memberId + "?type=" + parameters.get("type");
        if (templateContext.isPreview()) {
            link += "&sid=" + siteId + "&pp=" + templateContext.getPublishPipeCode() + "&preview=true";
        }
        templateContext.setFirstFileName(link);
        templateContext.setOtherFileName(link + "&page=" + TemplateContext.PlaceHolder_PageNo);
    }
}