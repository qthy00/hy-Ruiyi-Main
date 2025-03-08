package cn.iocoder.yudao.module.cms.member.service.dynamicPage;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsArticleDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.member.CmsMemberConstants;
import cn.iocoder.yudao.module.cms.member.domain.vo.ContributeArticleVO;
import cn.iocoder.yudao.module.cms.member.service.publishPipe.PublishPipeProp_MemberContributeTemplate;
import cn.iocoder.yudao.module.cms.service.content.CmsArticleService;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.dynamicPage.CmsDynamicPageTypeService;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
import cn.iocoder.yudao.module.member.controller.admin.user.vo.MemberCacheVO;
import cn.iocoder.yudao.module.member.dal.dataobject.user.MemberUserDO;

import cn.iocoder.yudao.module.member.service.stat.MemberStatDataService;
import cn.iocoder.yudao.module.member.service.user.MemberUserService;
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
 * @Description 会员投稿页
 * @date 2025/3/8 05:35
 **/
@RequiredArgsConstructor
@Component(CmsDynamicPageTypeService.BEAN_PREFIX + AccountContributeDynamicPageType.TYPE)
public class AccountContributeDynamicPageType implements CmsDynamicPageTypeService {
    public static final String TYPE = "AccountContribute";

    public static final String REQUEST_PATH = "account/contribute";

    public static final List<RequestArg> REQUEST_ARGS =  List.of(
            REQUEST_ARG_SITE_ID,
            REQUEST_ARG_PUBLISH_PIPE_CODE,
            REQUEST_ARG_PREVIEW,
            new RequestArg("cid", "内容ID", RequestArgType.Parameter, false)
    );

    private final MemberStatDataService memberStatDataService;

    private final MemberUserService memberService;

    private final CmsContentService contentService;

    private final CmsArticleService articleService;

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public String getName() {
        return "会员投稿页";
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
        return PublishPipeProp_MemberContributeTemplate.KEY;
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
        MemberUserDO member = this.memberService.getUser(memberId);
        templateContext.getVariables().put(CmsMemberConstants.TEMPLATE_VARIABLE_MEMBER, member);
        templateContext.getVariables().put(CmsMemberConstants.TEMPLATE_VARIABLE_MEMBER_RESOURCE_PREFIX,
                MemberUtils.getMemberResourcePrefix(templateContext.isPreview()));
        templateContext.getVariables().put(TemplateUtils.TemplateVariable_Request, parameters);

        Long contentId = MapUtils.getLong(parameters, "cid", 0L);
        if (IdUtils.validate(contentId)) {
            CmsContentDO content = this.contentService.dao().getById(contentId);
            CmsArticleDO articleDetail = this.articleService.dao().getById(content.getId());
            ContributeArticleVO article = ContributeArticleVO.newInstance(content, articleDetail);
            if (StrUtils.isNotEmpty(content.getLogo())) {
                article.setLogoSrc(InternalUrlUtils.getActualUrl(article.getLogo(), templateContext.getPublishPipeCode(), templateContext.isPreview()));
            }
            article.setContentHtml(InternalUrlUtils.dealResourceInternalUrl(article.getContentHtml()));
            templateContext.getVariables().put("Article", article);
        } else {
            templateContext.getVariables().put("Article", new ContributeArticleVO());
        }
    }
}