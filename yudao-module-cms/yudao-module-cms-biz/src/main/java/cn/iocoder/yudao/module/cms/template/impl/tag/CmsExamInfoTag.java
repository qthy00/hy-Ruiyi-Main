package cn.iocoder.yudao.module.cms.template.impl.tag;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.TagExamInfoVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.subject.CmsSubjectDO;
import cn.iocoder.yudao.module.cms.dal.mysql.subject.CmsSubjectMapper;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.utils.QBankUtils;
import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
import cn.iocoder.yudao.module.staticize.enums.TagAttrDataType;
import cn.iocoder.yudao.module.staticize.tag.AbstractListTag;
import cn.iocoder.yudao.module.staticize.tag.TagAttr;
import cn.iocoder.yudao.module.staticize.tag.TagAttrOption;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import freemarker.core.Environment;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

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

    public final static String ATTR_USAGE_LEVEL = "数据获取范围，值为`Root`时忽略属性`id`、`alias`";
    public final static String ATTR_OPTION_LEVEL_ROOT = "所有栏目";
    public final static String ATTR_OPTION_LEVEL_CURRENT = "当前栏目及其同级栏目";
    public final static String ATTR_OPTION_LEVEL_CHILD = "当前栏目下所有子栏目";
    public final static String ATTR_OPTION_LEVEL_CURRENT_AND_CHILD = "当前栏目及其所有子栏目";
    public final static String ATTR_OPTION_LEVEL_LAST = "当前栏目下所有终极栏目";
    public final static String ATTR_OPTION_LEVEL_SELF = "当前栏目";


    private final static String ATTR_CATALOG_ID = "catalogId";
    private final static String ATTR_CATALOG_ALIAS = "catalogAlias";
    private final static String ATTR_LEVEL = "level";
    private final static String ATTR_GROUP = "group";


    private final CmsColumnService catalogService;

    private final CmsSubjectMapper subjectMapper;

    @Override
    public List<TagAttr> getTagAttrs() {
        List<TagAttr> tagAttrs = new ArrayList<>();
        tagAttrs.add(new TagAttr(TagAttr.AttrName_Page, false, TagAttrDataType.BOOLEAN, "可分页", Boolean.FALSE.toString()));
        tagAttrs.add(new TagAttr(TagAttr.AttrName_PageSize, false, TagAttrDataType.INTEGER, "一页的数量，默认: 20"));
        tagAttrs.add(new TagAttr(ATTR_CATALOG_ID, false, TagAttrDataType.INTEGER, ATTR_USAGE_CATALOG_ID));
        tagAttrs.add(new TagAttr(ATTR_CATALOG_ALIAS, false, TagAttrDataType.STRING, ATTR_USAGE_CATALOG_ALIAS));
        tagAttrs.add(new TagAttr(ATTR_LEVEL, false, TagAttrDataType.STRING, ATTR_USAGE_LEVEL,
                CatalogTagLevel.toTagAttrOptions(), CatalogTagLevel.Current.name()));
        tagAttrs.add(new TagAttr(ATTR_GROUP, false, TagAttrDataType.BOOLEAN, "是否按栏目分组", Boolean.FALSE.toString()));
        return tagAttrs;
    }

    @Override
    public TagPageData prepareData(Environment env, Map<String, String> attrs, boolean page, int size, int pageIndex)
            throws Exception {
        long siteId = TemplateUtils.evalSiteId(env);
        // 1. 获取栏目对象（ID优先，别名次之）
        CmsColumnDO catalog = resolveCatalog(attrs, siteId);
        // 2. 校验层级合法性
        String level = MapUtils.getString(attrs, ATTR_LEVEL);
        // 3. 构建栏目查询条件
        List<CmsColumnDO> catalogList = catalogService.resolveCatalogList(siteId, catalog, level);

        Set<Long> filterCatalogIds = catalogList.stream().map(CmsColumnDO::getId).collect(Collectors.toSet());
        // 4. 获取所有学科
        List<CmsSubjectDO> allSubjects = subjectMapper.selectList(new LambdaQueryWrapper<CmsSubjectDO>()
                .eq(CmsSubjectDO::getSiteId, siteId));

        // 5. 按栏目过滤学科（避免重复）
        List<CmsSubjectDO> filteredSubjects = allSubjects.stream()
                .filter(subject -> {
                    List<Long> categoryIds = subject.getCategoryIds();
                    return CollUtil.isNotEmpty(categoryIds) &&
                            categoryIds.stream().anyMatch(filterCatalogIds::contains);
                })
                .distinct()
                .toList();

        // 提前批量查询所有栏目信息（避免循环查库）
        Set<Long> allCategoryIds = filteredSubjects.stream()
                .flatMap(subject -> Optional.ofNullable(subject.getCategoryIds()).stream().flatMap(List::stream))
                .collect(Collectors.toSet());

        Map<Long, CmsColumnDO> catalogMap = catalogService.getCatalogMap(allCategoryIds);

        // 构造 VO 列表
        List<TagExamInfoVO> voList = filteredSubjects.stream()
                .map(subject -> QBankUtils.buildTagExamInfoVO(subject, catalogMap, catalogService))
                .toList();

        Boolean groupByName = MapUtils.getBoolean(attrs, ATTR_GROUP);
        if(Boolean.TRUE.equals(groupByName)) {
            voList = QBankUtils.filterLatestByName(voList);
        }
        // 6. 手动分页（因为数据库分页是未经过滤的）
        int total = voList.size();
        int fromIndex = Math.max(0, Math.min((pageIndex - 1) * size, total));
        int toIndex = Math.max(fromIndex, Math.min(fromIndex + size, total));
        List<TagExamInfoVO> pageList = voList.subList(fromIndex, toIndex);
        return TagPageData.of(pageList, total);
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


    private CmsColumnDO resolveCatalog(Map<String, String> attrs, Long siteId) {
        Long catalogId = MapUtils.getLongValue(attrs, ATTR_CATALOG_ID);
        if (IdUtils.validate(catalogId)) {
            return this.catalogService.getCatalog(catalogId);
        }

        String alias = MapUtils.getString(attrs, ATTR_CATALOG_ALIAS);
        if (StringUtils.isNotEmpty(alias)) {
            return this.catalogService.getCatalogByAlias(siteId, alias);
        }
        return null;
    }
}
