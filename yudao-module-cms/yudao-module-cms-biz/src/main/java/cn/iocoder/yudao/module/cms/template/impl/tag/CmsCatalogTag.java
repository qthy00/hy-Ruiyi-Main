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
import freemarker.core.Environment;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.formula.functions.T;
import org.checkerframework.checker.units.qual.C;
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
    public final static String NAME = "栏目/专题列表标签";
    public final static String DESC = "获取栏目/专题数据列表，内嵌`<#list DataList as catalog>${catalog.name}</#list>`遍历数据";

    public final static String ATTR_USAGE_ID = "栏目/专题ID";
    public final static String ATTR_USAGE_ALIAS = "栏目/专题别名";
    public final static String ATTR_USAGE_LEVEL = "数据获取范围，值为`Root`时忽略属性`id`、`alias`";
    public final static String ATTR_USAGE_TOPIC = "是否为专题，默认false";

    public final static String ATTR_OPTION_LEVEL_ROOT = "所有栏目/专题";
    public final static String ATTR_OPTION_LEVEL_CURRENT = "当前栏目/专题及其同级栏目/专题";
    public final static String ATTR_OPTION_LEVEL_CHILD = "当前栏目/专题下所有子栏目/专题";
    public final static String ATTR_OPTION_LEVEL_CURRENT_AND_CHILD = "当前栏目/专题及其子栏目/专题";
    public final static String ATTR_OPTION_LEVEL_LAST = "当前栏目/专题下所有终极栏目/专题";
    public final static String ATTR_OPTION_LEVEL_SELF = "当前栏目/专题";

    private static final String ATTR_ID = "id";
    private static final String ATTR_ALIAS = "alias";
    private static final String ATTR_LEVEL = "level";
    private static final String ATTR_TOPIC = "topic";

    private final CmsColumnService catalogService;

    @Override
    public List<TagAttr> getTagAttrs() {
        List<TagAttr> tagAttrs = super.getTagAttrs();
        tagAttrs.add(new TagAttr(ATTR_ID, false, TagAttrDataType.INTEGER, ATTR_USAGE_ID));
        tagAttrs.add(new TagAttr(ATTR_ALIAS, false, TagAttrDataType.STRING, ATTR_USAGE_ALIAS));
        tagAttrs.add(new TagAttr(ATTR_LEVEL, false, TagAttrDataType.STRING, ATTR_USAGE_LEVEL,
                CatalogTagLevel.toTagAttrOptions(), CatalogTagLevel.Current.name()));
        tagAttrs.add(new TagAttr(ATTR_TOPIC, false, TagAttrDataType.BOOLEAN, ATTR_USAGE_TOPIC,
                Boolean.FALSE.toString()));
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
        } else if (CatalogTagLevel.isLast(level)) {
            q.likeRight(CmsColumnDO::getParentList, catalog.getParentList());
            q.eq(CmsColumnDO::getIsLast, true);
        } else if (CatalogTagLevel.isSelf(level)) {
            q.eq(CmsColumnDO::getId, catalog.getId());
        }

        q.apply(StringUtils.isNotEmpty(condition), condition);
        q.orderByAsc(CmsColumnDO::getId);

        TemplateContext context = FreeMarkerUtils.getTemplateContext(env);

        PageParam pageParam = new PageParam().setPageNo(pageIndex).setPageSize(size);

        boolean isTopic = MapUtils.getBooleanValue(attrs, ATTR_TOPIC);

        PageResult<CmsColumnDO> pageResult = null;
        if (isTopic) {
            //TODO 专题暂未实现
            //pageResult = this.topicService.getPageByQuery(pageParam, q);
        } else {
            pageResult = this.catalogService.getPageByQuery(pageParam, q);
        }

        List<CmsColumnRespVO> dataList = pageResult.getList().stream().map(c -> {
            CmsColumnRespVO vo = new CmsColumnRespVO();
            if (isTopic) {

            }else {
                vo = BeanUtils.toBean(c, CmsColumnRespVO.class);
            }
            vo.setLink(catalogService.getCatalogLink(c, 1, context.getPublishPipeCode(), context.isPreview()));
            if (StringUtils.isNotEmpty(c.getIndexTemplate(context.getPublishPipeCode()))
                    && StringUtils.isNotEmpty(c.getListTemplate(context.getPublishPipeCode()))) {
                vo.setListLink(catalogService.getCatalogListLink(c, 1, context.getPublishPipeCode(), null, null, context.isPreview()));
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
        Last(ATTR_OPTION_LEVEL_LAST),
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

        public static boolean isLast(String level) {
            return Last.name().equalsIgnoreCase(level);
        }

        public static List<TagAttrOption> toTagAttrOptions() {
            return List.of(
                    new TagAttrOption(Root.name(), Root.desc),
                    new TagAttrOption(Current.name(), Current.desc),
                    new TagAttrOption(Child.name(), Child.desc),
                    new TagAttrOption(CurrentAndChild.name(), CurrentAndChild.desc),
                    new TagAttrOption(Last.name(), Last.desc),
                    new TagAttrOption(Self.name(), Self.desc)
            );
        }
    }
}
