package cn.iocoder.yudao.module.cms.template.impl.tag;

import cn.hutool.core.lang.Assert;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsQuestionAssignDO;
import cn.iocoder.yudao.module.cms.fixed.ContentStatus;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.staticize.FreeMarkerUtils;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import cn.iocoder.yudao.module.staticize.enums.TagAttrDataType;
import cn.iocoder.yudao.module.staticize.tag.AbstractListTag;
import cn.iocoder.yudao.module.staticize.tag.TagAttr;
import cn.iocoder.yudao.module.staticize.tag.TagAttrOption;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import freemarker.core.Environment;
import freemarker.template.TemplateException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * @author Lilia
 * @Description 内容前后篇标签
 * @date 2025/3/3 10:46
 **/
@Component
@RequiredArgsConstructor
public class CmsContentClosestTag extends AbstractListTag {

    public final static String TAG_NAME = "cms_content_closest";
    public final static String NAME = "内容前后篇标签";
    public final static String DESC = "内容前后篇标签，仅支持指定内容当前栏目列表，标签体内可使用`${Data.title}`获取数据";
    public final static String ATTR_USAGE_CONTENT_ID = "內容ID";
    public final static String ATTR_USAGE_CATALOG_ID = "当前栏目ID";
    public final static String ATTR_USAGE_TYPE = "类型";
    public final static String ATTR_USAGE_SORT = "排序值";
    public final static String ATTR_OPTION_TYPE_PREV = "上一篇";
    public final static String ATTR_OPTION_TYPE_NEXT = "{下一篇";

    final static String ATTR_CONTENT_ID = "contentId";

    final static String ATTR_CATALOG_ID = "catalogId";

    final static String ATTR_SORT = "sort";

    final static String ATTR_TYPE = "type";

    private final CmsContentService contentService;

    @Override
    public TagPageData prepareData(Environment env, Map<String, String> attrs, boolean page, int size, int pageIndex) throws TemplateException {
        boolean isNext = TypeTagAttr.isNext(attrs.get(ATTR_TYPE));
        String sort = attrs.get(ATTR_SORT);
        Long contentId = MapUtils.getLongValue(attrs, ATTR_CONTENT_ID);
        Long catalogId = MapUtils.getLongValue(attrs, ATTR_CATALOG_ID);

        CmsContentDO content = this.contentService.dao().getById(contentId);
        Assert.notNull(content, () -> new TemplateException(StrUtils.messageFormat("Tag attr[contentid={0}] data not found.", contentId), env));

        MPJLambdaWrapper<CmsContentDO> q = new MPJLambdaWrapper<CmsContentDO>()
                .leftJoin(CmsQuestionAssignDO.class, CmsQuestionAssignDO::getInfoId, CmsContentDO::getId)
                .eq(CmsQuestionAssignDO::getCategoryId, catalogId)
                .eq(CmsContentDO::getStatus, ContentStatus.PUBLISHED);
        if (CmsContentTag.SortTagAttr.isRecent(sort)) {
            q.gt(isNext, CmsContentDO::getPublishDate, content.getPublishDate());
            q.lt(!isNext, CmsContentDO::getPublishDate, content.getPublishDate());
            q.orderBy(true, isNext, CmsContentDO::getPublishDate);
        } else if(CmsContentTag.SortTagAttr.isViews(sort)) {
            q.gt(isNext, CmsContentDO::getViewCount, content.getViewCount());
            q.lt(!isNext, CmsContentDO::getViewCount, content.getViewCount());
            q.orderBy(true, isNext, CmsContentDO::getViewCount);
        } else {
            q.gt(isNext, CmsContentDO::getSortFlag, content.getSortFlag());
            q.lt(!isNext, CmsContentDO::getSortFlag, content.getSortFlag());
            q.orderBy(true, isNext, CmsContentDO::getSortFlag);
        }
        TemplateContext context = FreeMarkerUtils.getTemplateContext(env);

        PageParam pageParam = new PageParam().setPageNo(1).setPageSize(1);
        PageResult<CmsContentDO> pageResult = this.contentService.getContentPageByQuery(pageParam, q);

        if (pageResult.getList().isEmpty()) {
            return TagPageData.of(List.of(), 0);
        }
        List<CmsContentRespVO> dataList = pageResult.getList().stream().map(c -> {
            CmsContentRespVO dto = CmsContentRespVO.newInstance(c, context.getPublishPipeCode(), context.isPreview());
            dto.setLink(this.contentService.getContentLink(c, 1, context.getPublishPipeCode(), context.isPreview(), catalogId));
            return dto;
        }).toList();
        return TagPageData.of(dataList, dataList.size());
    }

    @Override
    public Class<CmsContentRespVO> getDataClass() {
        return CmsContentRespVO.class;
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

    @Override
    public List<TagAttr> getTagAttrs() {
        return List.of(
                new TagAttr(ATTR_CONTENT_ID, true, TagAttrDataType.INTEGER, ATTR_USAGE_CONTENT_ID),
                new TagAttr(ATTR_CATALOG_ID, true, TagAttrDataType.INTEGER, ATTR_USAGE_CATALOG_ID),
                new TagAttr(ATTR_TYPE, true, TagAttrDataType.STRING, ATTR_USAGE_TYPE, TypeTagAttr.toTagAttrOptions(), TypeTagAttr.Prev.name()),
                new TagAttr(ATTR_SORT, false, TagAttrDataType.STRING, ATTR_USAGE_SORT, CmsContentTag.SortTagAttr.toTagAttrOptions(), CmsContentTag.SortTagAttr.Default.name())
        );
    }

    enum TypeTagAttr {
        Prev(ATTR_OPTION_TYPE_PREV), Next(ATTR_OPTION_TYPE_NEXT);

        private final String desc;

        TypeTagAttr(String desc){
            this.desc = desc;
        }

        public static List<TagAttrOption> toTagAttrOptions() {
            return List.of(
                    new TagAttrOption(Prev.name(), Prev.desc),
                    new TagAttrOption(Next.name(), Next.desc)
            );
        }

        public static boolean isNext(String v) {
            return Next.name().equalsIgnoreCase(v);
        }
    }
}
