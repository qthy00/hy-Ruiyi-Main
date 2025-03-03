package cn.iocoder.yudao.module.cms.template.impl.tag;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.controller.admin.column.vo.CmsColumnRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
import cn.iocoder.yudao.module.staticize.FreeMarkerUtils;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import cn.iocoder.yudao.module.staticize.enums.TagAttrDataType;
import cn.iocoder.yudao.module.staticize.tag.AbstractListTag;
import cn.iocoder.yudao.module.staticize.tag.TagAttr;
import cn.iocoder.yudao.module.staticize.tag.TagAttrOption;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import freemarker.core.Environment;
import freemarker.template.TemplateException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.MISSION_TAG_CATALOG;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/2 20:55
 **/
@Component
@RequiredArgsConstructor
public class CmsCatalogTag extends AbstractListTag {

    public final static String TAG_NAME = "cms_catalog";
    public final static String NAME = "栏目列表标签";
    public final static String DESC = "获取栏目数据列表，内嵌`<#list DataList as catalog>${catalog.name}</#list>`遍历数据";
    public final static String ATTR_USAGE_ID = "栏目ID";
    public final static String ATTR_USAGE_ALIAS = "栏目别名";
    public final static String ATTR_USAGE_LEVEL = "数据获取范围，值为`Root`时忽略属性`id`、`alias`";
    public final static String ATTR_OPTION_LEVEL_ROOT = "所有栏目";
    public final static String ATTR_OPTION_LEVEL_CURRENT = "同级栏目";
    public final static String ATTR_OPTION_LEVEL_CHILD = "子栏目";
    public final static String ATTR_OPTION_LEVEL_CURRENT_AND_CHILD = "当前栏目及子栏目";
    public final static String ATTR_OPTION_LEVEL_SELF = "当前栏目";

    private static final String ATTR_ID = "id";
    private static final String ATTR_ALIAS = "alias";
    private static final String ATTR_LEVEL = "level";

    private final CmsColumnService catalogService;

    @Override
    public List<TagAttr> getTagAttrs() {
        List<TagAttr> tagAttrs = super.getTagAttrs();
        tagAttrs.add(new TagAttr(ATTR_ID, false, TagAttrDataType.INTEGER, ATTR_USAGE_ID));
        tagAttrs.add(new TagAttr(ATTR_ALIAS, false, TagAttrDataType.STRING, ATTR_USAGE_ALIAS));
        tagAttrs.add(new TagAttr(ATTR_LEVEL, false, TagAttrDataType.STRING, ATTR_USAGE_LEVEL,
                CatalogTagLevel.toTagAttrOptions(), CatalogTagLevel.Current.name()));
        return tagAttrs;
    }

    @Override
    public TagPageData prepareData(Environment env, Map<String, String> attrs, boolean page, int size, int pageIndex)
            throws Exception {
        long catalogId = MapUtils.getLongValue(attrs, ATTR_ID);
        CmsColumnDO catalog = this.catalogService.getCatalog(catalogId);

        Long siteId = TemplateUtils.evalSiteId(env);
        String alias = MapUtils.getString(attrs, ATTR_ALIAS);
        if (Objects.isNull(catalog) && StrUtils.isNotEmpty(alias)) {
            catalog = this.catalogService.getCatalogByAlias(siteId, alias);
        }
        String level = MapUtils.getString(attrs, ATTR_LEVEL);
        if (!CatalogTagLevel.isRoot(level) && Objects.isNull(catalog)) {
            throw exception(MISSION_TAG_CATALOG, getTagName(), catalogId, alias);
        }
        String condition = MapUtils.getString(attrs, TagAttr.AttrName_Condition);

        LambdaQueryWrapper<CmsColumnDO> q = new LambdaQueryWrapper<CmsColumnDO>()
                .eq(CmsColumnDO::getSiteId, siteId)
                .eq(CmsColumnDO::getVisibleFlag, YesOrNo.YES)
                .ne(CmsColumnDO::getTagIgnore, YesOrNo.YES);
        if (CatalogTagLevel.isCurrent(level)) {
            q.eq(CmsColumnDO::getParentId, catalog.getParentId());
        } else if (CatalogTagLevel.isChild(level)) {
            q.eq(CmsColumnDO::getParentId, catalog.getId());
        } else if (CatalogTagLevel.isCurrentAndChild(level)) {
            q.likeRight(CmsColumnDO::getParentList, catalog.getParentList());
        } else if (CatalogTagLevel.isSelf(level)) {
            q.eq(CmsColumnDO::getId, catalog.getId());
        }
        q.apply(StringUtils.isNotEmpty(condition), condition);
        q.orderByAsc(CmsColumnDO::getMyOrder);

        TemplateContext context = FreeMarkerUtils.getTemplateContext(env);

        PageParam pageParam = new PageParam().setPageNo(pageIndex).setPageSize(size);
        PageResult<CmsColumnDO> pageResult = this.catalogService.getPageByQuery(pageParam, q);
        List<CmsColumnRespVO> dataList = pageResult.getList().stream().map(c -> {
            CmsColumnRespVO vo = BeanUtils.toBean(c, CmsColumnRespVO.class);
            vo.setLink(catalogService.getCatalogLink(c, 1, context.getPublishPipeCode(), context.isPreview()));
            if (StringUtils.isNotEmpty(c.getIndexTemplate(context.getPublishPipeCode()))
                    && StringUtils.isNotEmpty(c.getListTemplate(context.getPublishPipeCode()))) {
                vo.setListLink(catalogService.getCatalogListLink(c, 1, context.getPublishPipeCode(), context.isPreview()));
            }
            return vo;
        }).toList();
        return TagPageData.of(dataList, pageResult.getTotal());
    }

    @Override
    public Class<CmsColumnRespVO> getDataClass() {
        return CmsColumnRespVO.class;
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

    public enum CatalogTagLevel {
        Root(ATTR_OPTION_LEVEL_ROOT),
        Current(ATTR_OPTION_LEVEL_CURRENT),
        Child(ATTR_OPTION_LEVEL_CHILD),
        CurrentAndChild(ATTR_OPTION_LEVEL_CURRENT_AND_CHILD),
        Self(ATTR_OPTION_LEVEL_SELF);

        private final String desc;

        CatalogTagLevel(String desc) {
            this.desc = desc;
        }

        public static boolean isRoot(String level) {
            return Root.name().equalsIgnoreCase(level);
        }

        public static boolean isCurrent(String level) {
            return Current.name().equalsIgnoreCase(level);
        }

        public static boolean isChild(String level) {
            return Child.name().equalsIgnoreCase(level);
        }

        public static boolean isCurrentAndChild(String level) {
            return CurrentAndChild.name().equalsIgnoreCase(level);
        }

        public static boolean isSelf(String level) {
            return Self.name().equalsIgnoreCase(level);
        }

        public static List<TagAttrOption> toTagAttrOptions() {
            return List.of(
                    new TagAttrOption(Root.name(), Root.desc),
                    new TagAttrOption(Current.name(), Current.desc),
                    new TagAttrOption(Child.name(), Child.desc),
                    new TagAttrOption(CurrentAndChild.name(), CurrentAndChild.desc),
                    new TagAttrOption(Self.name(), Self.desc)
            );
        }
    }
}
