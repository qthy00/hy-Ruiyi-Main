package cn.iocoder.yudao.module.cms.template.impl.tag;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.subject.CmsSubjectDO;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.subject.CmsSubjectService;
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
public class CmsExamInfoTag extends AbstractListTag {

    public final static String TAG_NAME = "cms_exam";
    public final static String NAME = "考试列表标签";
    public final static String DESC = "获取考试数据列表，内嵌`<#list DataList as exam>${exam.name}</#list>`遍历数据";

    public final static String ATTR_USAGE_CATALOG_ID = "栏目ID";
    public final static String ATTR_USAGE_CATALOG_ALIAS = "栏目别名";

    public final static String ATTR_USAGE_LEVEL = "数据获取范围，值为`Root`时忽略属性`catalogId`、`catalogAlias`";
    public final static String ATTR_OPTION_LEVEL_ROOT = "所有栏目";
    public final static String ATTR_OPTION_LEVEL_CURRENT = "当前栏目";
    public final static String ATTR_OPTION_LEVEL_CHILD = "子栏目";
    public final static String ATTR_OPTION_LEVEL_CURRENT_AND_CHILD = "当前栏目及子栏目";

    public final static String ATTR_CATALOG_ID = "catalogId";
    public final static String ATTR_CATALOG_ALIAS = "catalogAlias";
    public final static String ATTR_LEVEL = "level";


    private final CmsColumnService catalogService;

    private final CmsSubjectService subjectService;

    @Override
    public List<TagAttr> getTagAttrs() {
        List<TagAttr> tagAttrs = super.getTagAttrs();
        tagAttrs.add(new TagAttr(ATTR_CATALOG_ID, false, TagAttrDataType.INTEGER, ATTR_USAGE_CATALOG_ID));
        tagAttrs.add(new TagAttr(ATTR_CATALOG_ALIAS, false, TagAttrDataType.STRING, ATTR_USAGE_CATALOG_ALIAS));
        tagAttrs.add(new TagAttr(ATTR_LEVEL, false, TagAttrDataType.STRING, ATTR_USAGE_LEVEL,
                LevelTagAttr.toTagAttrOptions(), LevelTagAttr.Current.name()));
        return tagAttrs;
    }

    @Override
    public TagPageData prepareData(Environment env, Map<String, String> attrs, boolean page, int size, int pageIndex)
            throws Exception {
        CmsColumnDO catalog = null;
        long catalogId = MapUtils.getLongValue(attrs, ATTR_CATALOG_ID);
        if (IdUtils.validate(catalogId)) {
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

        LambdaQueryWrapper<CmsSubjectDO> q = new LambdaQueryWrapper<CmsSubjectDO>()
                .eq(CmsSubjectDO::getSiteId, siteId);

        //if (Objects.nonNull(catalog)) {
        //    if (LevelTagAttr.isCurrent(level)) {
        //        q.eq(CmsContentDO::getCatalogId, catalog.getId());
        //    } else if (LevelTagAttr.isChild(level)) {
        //        q.likeLeft(CmsContentDO::getCatalogAncestors, catalog.getParentList() + CatalogUtils.ANCESTORS_SPLITTER);
        //    } else if (LevelTagAttr.isCurrentAndChild(level)) {
        //        q.likeLeft(CmsContentDO::getCatalogAncestors, catalog.getParentList());
        //    }
        //}
        //
        //
        //TemplateContext context = FreeMarkerUtils.getTemplateContext(env);
        //Page<CmsContentDO> pageResult = this.contentService.dao().page(new Page<>(pageIndex, size, page), q);
        //List<CmsContentRespVO> list = new ArrayList<>();
        //pageResult.getRecords().forEach(c -> {
        //    CmsContentRespVO dto = CmsContentRespVO.newInstance(c, context.getPublishPipeCode(), context.isPreview());
        //    dto.setLink(this.contentService.getContentLink(c, 1, context.getPublishPipeCode(), context.isPreview()));
        //    list.add(dto);
        //});
        //return TagPageData.of(list, pageResult.getTotal());
        return TagPageData.of(List.of(), 0);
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

}
