package cn.iocoder.yudao.module.cms.template.impl.tag;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.fixed.ContentStatus;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.utils.CatalogUtils;

import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
import cn.iocoder.yudao.module.staticize.FreeMarkerUtils;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import cn.iocoder.yudao.module.staticize.enums.TagAttrDataType;
import cn.iocoder.yudao.module.staticize.tag.AbstractListTag;
import cn.iocoder.yudao.module.staticize.tag.TagAttr;
import cn.iocoder.yudao.module.staticize.tag.TagAttrOption;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import freemarker.core.Environment;
import cn.iocoder.yudao.module.cms.fixed.dict.ContentAttribute;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.MISSION_TAG_CATALOG;

/**
 * @author Lilia
 * @Description 内容列表标签
 * @date 2025/3/3 10:09
 **/
@Component
@RequiredArgsConstructor
public class CmsContentTag extends AbstractListTag {

    public final static String TAG_NAME = "cms_content";
    public final static String NAME = "内容列表标签";
    public final static String DESC = "获取内容数据列表，内嵌`<#list DataList as content>${content.name}</#list>`遍历数据";

    public final static String ATTR_USAGE_CATALOG_ID = "栏目ID";
    public final static String ATTR_USAGE_CATALOG_ALIAS = "栏目别名";

    public final static String ATTR_USAGE_LEVEL = "数据获取范围，值为`Root`时忽略属性`catalogId`、`catalogAlias`";
    public final static String ATTR_OPTION_LEVEL_ROOT = "所有栏目";
    public final static String ATTR_OPTION_LEVEL_CURRENT = "当前栏目";
    public final static String ATTR_OPTION_LEVEL_CHILD = "子栏目";
    public final static String ATTR_OPTION_LEVEL_CURRENT_AND_CHILD = "当前栏目及子栏目";

    public final static String ATTR_USAGE_SORT = "排序方式";
    public final static String ATTR_OPTION_SORT_RECENT = "发布时间降序";
    public final static String ATTR_OPTION_SORT_VIEWS = "浏览量降序";
    public final static String ATTR_OPTION_SORT_DEFAULT = "排序字段降序（默认）";

    public final static String ATTR_USAGE_HAS_ATTRIBUTE = "包含内容属性，多个属性英文逗号分隔";
    public final static String ATTR_USAGE_NO_ATTRIBUTE = "不包含内容属性，多个属性英文逗号分隔";
    public final static String ATTR_USAGE_STATUS = "状态，'-1'表示不限制状态";
    public final static String ATTR_DEFAULT_NO_STATUS = "30: 已发布";
    public final static String ATTR_USAGE_TOP_FLAG = "是否允许置顶";

    public final static String ATTR_CATALOG_ID = "catalogId";
    public final static String ATTR_CATALOG_ALIAS = "catalogAlias";
    public final static String ATTR_LEVEL = "level";
    public final static String ATTR_SORT = "sort";
    public final static String ATTR_HAS_ATTRIBUTE = "hasAttr";
    public final static String ATTR_NO_ATTRIBUTE = "noAttr";
    public final static String ATTR_STATUS = "status";
    public final static String ATTR_TOP_FLAG = "top";

    private final CmsContentService contentService;

    private final CmsColumnService catalogService;

    @Override
    public List<TagAttr> getTagAttrs() {
        List<TagAttr> tagAttrs = super.getTagAttrs();
        tagAttrs.add(new TagAttr(ATTR_CATALOG_ID, false, TagAttrDataType.INTEGER, ATTR_USAGE_CATALOG_ID));
        tagAttrs.add(new TagAttr(ATTR_CATALOG_ALIAS, false, TagAttrDataType.STRING, ATTR_USAGE_CATALOG_ALIAS));
        tagAttrs.add(new TagAttr(ATTR_LEVEL, false, TagAttrDataType.STRING, ATTR_USAGE_LEVEL,
                LevelTagAttr.toTagAttrOptions(), LevelTagAttr.Current.name()));
        tagAttrs.add(new TagAttr(ATTR_SORT, false, TagAttrDataType.STRING, ATTR_USAGE_SORT,
                SortTagAttr.toTagAttrOptions(), SortTagAttr.Default.name()));
        tagAttrs.add(new TagAttr(ATTR_HAS_ATTRIBUTE, false, TagAttrDataType.STRING, ATTR_USAGE_HAS_ATTRIBUTE));
        tagAttrs.add(new TagAttr(ATTR_NO_ATTRIBUTE, false, TagAttrDataType.STRING, ATTR_USAGE_NO_ATTRIBUTE));
        tagAttrs.add(new TagAttr(ATTR_STATUS, false, TagAttrDataType.STRING, ATTR_USAGE_STATUS,
                ATTR_DEFAULT_NO_STATUS));
        tagAttrs.add(new TagAttr(ATTR_TOP_FLAG, false, TagAttrDataType.BOOLEAN, ATTR_USAGE_TOP_FLAG,
                Boolean.TRUE.toString()));
        return tagAttrs;
    }

    @Override
    public TagPageData prepareData(Environment env, Map<String, String> attrs, boolean page, int size, int pageIndex)
            throws Exception {
        CmsColumnDO catalog = null;
        long catalogId = MapUtils.getLongValue(attrs, ATTR_CATALOG_ID);
        if (catalogId > 0) {
            catalog = this.catalogService.getCatalog(catalogId);
        }

        long siteId = TemplateUtils.evalSiteId(env);
        String alias = MapUtils.getString(attrs, ATTR_CATALOG_ALIAS);
        if (Objects.isNull(catalog) && StringUtils.isNotEmpty(alias)) {
            catalog = this.catalogService.getCatalogByAlias(siteId, alias);
        }

        String level = MapUtils.getString(attrs, ATTR_LEVEL);
        if (!LevelTagAttr.isRoot(level) && Objects.isNull(catalog)) {
            throw exception(MISSION_TAG_CATALOG, getTagName(), catalogId, alias);
        }
        String condition = MapUtils.getString(attrs, TagAttr.AttrName_Condition);
        String status = MapUtils.getString(attrs, ATTR_STATUS, ContentStatus.PUBLISHED);

        LambdaQueryWrapper<CmsContentDO> q = new LambdaQueryWrapper<CmsContentDO>()
                .eq(CmsContentDO::getSiteId, siteId)
                .eq(!"-1".equals(status), CmsContentDO::getStatus, ContentStatus.PUBLISHED);

        if (Objects.nonNull(catalog)) {
            if (LevelTagAttr.isCurrent(level)) {
                q.eq(CmsContentDO::getCatalogId, catalog.getId());
            } else if (LevelTagAttr.isChild(level)) {
                q.likeRight(CmsContentDO::getCatalogAncestors, catalog.getParentList() + CatalogUtils.ANCESTORS_SPLITTER);
            } else if (LevelTagAttr.isCurrentAndChild(level)) {
                q.likeRight(CmsContentDO::getCatalogAncestors, catalog.getParentList());
            }
        }

        String hasAttribute = MapUtils.getString(attrs, ATTR_HAS_ATTRIBUTE);
        if (StringUtils.isNotEmpty(hasAttribute)) {
            int attrTotal = ContentAttribute.convertInt(hasAttribute.split(","));
            q.apply(attrTotal > 0, "attributes&{0}={1}", attrTotal, attrTotal);
        }
        String noAttribute = MapUtils.getString(attrs, ATTR_NO_ATTRIBUTE);
        if (StringUtils.isNotEmpty(noAttribute)) {
            String[] contentAttrs = noAttribute.split(",");
            int attrTotal = ContentAttribute.convertInt(contentAttrs);
            for (String attr : contentAttrs) {
                int bit = ContentAttribute.bit(attr);
                q.apply(bit > 0, "attributes&{0}<>{1}", attrTotal, bit);
            }
        }
        q.apply(StringUtils.isNotEmpty(condition), condition);
        String sortType = MapUtils.getString(attrs, ATTR_SORT);
        q.orderByDesc(MapUtils.getBooleanValue(attrs, ATTR_TOP_FLAG, true), CmsContentDO::getTopFlag);
        if (SortTagAttr.isRecent(sortType)) {
            q.orderByDesc(CmsContentDO::getPublishDate);
        } else if(SortTagAttr.isViews(sortType)) {
            q.orderByDesc(CmsContentDO::getViewCount);
        } else {
            q.orderByDesc(CmsContentDO::getSortFlag);
        }

        TemplateContext context = FreeMarkerUtils.getTemplateContext(env);
        Page<CmsContentDO> pageResult = this.contentService.dao().page(new Page<>(pageIndex, size, page), q);
        List<CmsContentRespVO> list = new ArrayList<>();
        pageResult.getRecords().forEach(c -> {
            CmsContentRespVO dto = CmsContentRespVO.newInstance(c, context.getPublishPipeCode(), context.isPreview());
            dto.setLink(this.contentService.getContentLink(c, 1, context.getPublishPipeCode(), context.isPreview()));
            list.add(dto);
        });
        return TagPageData.of(list, pageResult.getTotal());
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

    public enum LevelTagAttr {
        Root(ATTR_OPTION_LEVEL_ROOT),
        Current(ATTR_OPTION_LEVEL_CURRENT),
        Child(ATTR_OPTION_LEVEL_CHILD),
        CurrentAndChild(ATTR_OPTION_LEVEL_CURRENT_AND_CHILD);

        private final String desc;

        LevelTagAttr(String desc){
            this.desc = desc;
        }

        public static List<TagAttrOption> toTagAttrOptions() {
            return List.of(
                    new TagAttrOption(Root.name(), Root.desc),
                    new TagAttrOption(Current.name(), Current.desc),
                    new TagAttrOption(Child.name(), Child.desc),
                    new TagAttrOption(CurrentAndChild.name(), CurrentAndChild.desc)
            );
        }

        public static boolean isCurrent(String v) {
            return Current.name().equalsIgnoreCase(v);
        }

        public static boolean isCurrentAndChild(String v) {
            return CurrentAndChild.name().equalsIgnoreCase(v);
        }

        public static boolean isChild(String v) {
            return Child.name().equalsIgnoreCase(v);
        }

        public static boolean isRoot(String v) {
            return Root.name().equalsIgnoreCase(v);
        }
    }

    public enum SortTagAttr {
        Recent(ATTR_OPTION_SORT_RECENT),
        Views(ATTR_OPTION_SORT_VIEWS),
        Default(ATTR_OPTION_SORT_DEFAULT);

        private final String desc;

        SortTagAttr(String desc){
            this.desc = desc;
        }

        public static List<TagAttrOption> toTagAttrOptions() {
            return List.of(
                    new TagAttrOption(Recent.name(), Recent.desc),
                    new TagAttrOption(Views.name(), Views.desc),
                    new TagAttrOption(Default.name(), Default.desc)
            );
        }

        public static boolean isRecent(String v) {
            return Recent.name().equalsIgnoreCase(v);
        }

        public static boolean isViews(String v) {
            return Views.name().equalsIgnoreCase(v);
        }
    }
}
