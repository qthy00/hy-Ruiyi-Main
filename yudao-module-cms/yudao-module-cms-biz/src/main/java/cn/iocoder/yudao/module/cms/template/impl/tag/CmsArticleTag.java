package cn.iocoder.yudao.module.cms.template.impl.tag;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.article.CmsArticleDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.article.CmsArticleMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentMapper;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.staticize.FreeMarkerUtils;
import cn.iocoder.yudao.module.staticize.StaticizeConstants;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import cn.iocoder.yudao.module.staticize.enums.TagAttrDataType;
import cn.iocoder.yudao.module.staticize.tag.AbstractTag;
import cn.iocoder.yudao.module.staticize.tag.TagAttr;
import freemarker.core.Environment;
import freemarker.template.TemplateException;
import freemarker.template.TemplateModel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.DUPLICATE_PAGE_FLAG;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.PAGE_INDEX_OUT_OF_BOUNDS;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/18 03:36
 **/
@Component
@RequiredArgsConstructor
public class CmsArticleTag extends AbstractTag {

    public static final String TAG_NAME = "cms_article";
    public final static String NAME = "文章正文数据标签";
    public final static String DESC = "获取文章正文数据，标签内使用`${ArticleContent}`获取正文详情";
    public final static String ATTR_USAGE_CONTENT_ID = "文章ID";
    public final static String ATTR_USAGE_PAGE = "是否分页";

    public static final String ATTR_CONTENT_ID = "contentId";
    public static final String ATTR_PAGE = "page";

    public static final String TemplateVariable_ArticleContent = "ArticleContent";

    //	private static final String PAGE_BREAK_SPLITTER = "<div[^>]+class=['\"]page-break['\"].*?</div>";
    private static final String PAGE_BREAK_SPLITTER = "__XY_UEDITOR_PAGE_BREAK__";

    private final CmsContentMapper contentMapper;

    private final CmsArticleMapper articleMapper;

    @Override
    public List<TagAttr> getTagAttrs() {
        List<TagAttr> tagAttrs = new ArrayList<>();
        tagAttrs.add(new TagAttr(ATTR_CONTENT_ID, true, TagAttrDataType.INTEGER, ATTR_USAGE_CONTENT_ID));
        tagAttrs.add(new TagAttr(ATTR_PAGE, false, TagAttrDataType.BOOLEAN, ATTR_USAGE_PAGE, Boolean.FALSE.toString()));
        return tagAttrs;
    }

    @Override
    public Map<String, TemplateModel> execute0(Environment env, Map<String, String> attrs)
            throws TemplateException {
        String contentHtml;
        long contentId = MapUtils.getLongValue(attrs, ATTR_CONTENT_ID, 0);
        if (contentId <= 0) {
            throw new TemplateException("Invalid contentId: " + contentId, env);
        }
        CmsContentDO content = this.contentMapper.selectById(contentId);
        if (content.isLinkContent()) {
            return Map.of(TemplateVariable_ArticleContent, this.wrap(env, StringUtils.EMPTY));
        }
        if (ContentCopyType.isMapping(content.getCopyType())) {
            contentId = content.getCopyId();
        }
        CmsArticleDO articleDetail = this.articleMapper.selectById(contentId);
        if (Objects.isNull(articleDetail)) {
            throw new TemplateException("Article details not found: " + contentId, env);
        }
        contentHtml = articleDetail.getContentHtml();
        TemplateContext context = FreeMarkerUtils.getTemplateContext(env);
        boolean page = MapUtils.getBooleanValue(attrs, ATTR_PAGE, false);
        if (page) {
            if (context.isPaged()) {
                throw exception(DUPLICATE_PAGE_FLAG);
            }
            context.setPaged(true);

            String[] pageContents = contentHtml.split(PAGE_BREAK_SPLITTER);
            if (context.getPageIndex() > pageContents.length) {
                throw exception(PAGE_INDEX_OUT_OF_BOUNDS, context.getPageIndex(), pageContents.length);
            }
            context.setPageTotal(pageContents.length);
            env.setGlobalVariable(StaticizeConstants.TemplateVariable_PageTotal,
                    this.wrap(env, context.getPageTotal()));
            contentHtml = pageContents[context.getPageIndex() - 1];
        }
        ArticleTagData data = new ArticleTagData(articleDetail.getFormat(), contentHtml);
        return Map.of(
                TemplateVariable_ArticleContent, this.wrap(env, contentHtml), // 兼容历史版本保留ArticleContent
                StaticizeConstants.TemplateVariable_Data, this.wrap(env, data)
        );
    }

    @Override
    public Class<ArticleTagData> getDataClass() {
        return ArticleTagData.class;
    }

    @Override
    public String getTagName() {
        return TAG_NAME;
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String getDescription() {
        return DESC;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    public static class ArticleTagData {

        @Schema(description = "文章正文格式")
        private String Format;

        @Schema(description = "文章正文")
        private String ArticleContent;

        public ArticleTagData(String format, String articleContent) {
            this.Format = format;
            this.ArticleContent = articleContent;
        }
    }
}
