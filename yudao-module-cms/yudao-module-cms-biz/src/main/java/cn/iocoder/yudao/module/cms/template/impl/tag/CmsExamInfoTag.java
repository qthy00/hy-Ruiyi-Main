package cn.iocoder.yudao.module.cms.template.impl.tag;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.CmsSubjectWithChapterVO;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.TagExamInfoVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.subject.CmsSubjectDO;
import cn.iocoder.yudao.module.cms.dal.mysql.subject.CmsSubjectMapper;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
import cn.iocoder.yudao.module.staticize.enums.TagAttrDataType;
import cn.iocoder.yudao.module.staticize.tag.AbstractListTag;
import cn.iocoder.yudao.module.staticize.tag.TagAttr;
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

    public final static String ATTR_CATALOG_ID = "catalogId";
    public final static String ATTR_CATALOG_ALIAS = "catalogAlias";



    private final CmsColumnService catalogService;

    private final CmsSubjectMapper subjectMapper;

    @Override
    public List<TagAttr> getTagAttrs() {
        List<TagAttr> tagAttrs = new ArrayList<>();
        tagAttrs.add(new TagAttr(TagAttr.AttrName_Page, false, TagAttrDataType.BOOLEAN, "可分页", Boolean.FALSE.toString()));
        tagAttrs.add(new TagAttr(TagAttr.AttrName_PageSize, false, TagAttrDataType.INTEGER, "一页的数量，默认: 20"));
        tagAttrs.add(new TagAttr(ATTR_CATALOG_ID, false, TagAttrDataType.INTEGER, ATTR_USAGE_CATALOG_ID));
        tagAttrs.add(new TagAttr(ATTR_CATALOG_ALIAS, false, TagAttrDataType.STRING, ATTR_USAGE_CATALOG_ALIAS));
        return tagAttrs;
    }

    @Override
    public TagPageData prepareData(Environment env, Map<String, String> attrs, boolean page, int size, int pageIndex)
            throws Exception {
        long siteId = TemplateUtils.evalSiteId(env);
        // 1. 获取栏目对象（根据 catalogId 或 alias）
        CmsColumnDO catalog = resolveCatalog(attrs, siteId);
        Long catalogId = (catalog != null) ? catalog.getId() : null;

        // 2. 执行查询
        List<CmsSubjectDO> allSubjects = subjectMapper.selectList(new LambdaQueryWrapper<CmsSubjectDO>()
                .eq(CmsSubjectDO::getSiteId, siteId));
        // 3. 若传入了栏目，精确过滤
        List<CmsSubjectDO> filteredSubjects = allSubjects;
        if (catalogId != null) {
            filteredSubjects = allSubjects.stream()
                    .filter(s -> CollUtil.isNotEmpty(s.getCategoryIds()) && s.getCategoryIds().contains(catalogId))
                    .toList();
        }
        // 5. 计算总数
        int total = filteredSubjects.size();
        // 6. 手动分页（因为数据库分页是未经过滤的）
        int fromIndex = Math.min((pageIndex - 1) * size, total);
        int toIndex = Math.min(fromIndex + size, total);
        List<CmsSubjectDO> pageList = filteredSubjects.subList(fromIndex, toIndex);
        // 提前批量查询所有栏目信息（避免循环查库）
        Set<Long> allCategoryIds = pageList.stream()
                .flatMap(subject -> Optional.ofNullable(subject.getCategoryIds()).stream().flatMap(List::stream))
                .collect(Collectors.toSet());

        Map<Long, CmsColumnDO> catalogMap = catalogService.getCatalogMap(allCategoryIds);

        // 构造 VO 列表
        List<TagExamInfoVO> voList = pageList.stream()
                .map(subject -> buildTagExamInfoVO(subject, catalogMap))
                .toList();



        return TagPageData.of(voList, total);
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

    private TagExamInfoVO buildTagExamInfoVO(CmsSubjectDO subject, Map<Long, CmsColumnDO> catalogMap) {
        List<Long> categoryIds = subject.getCategoryIds();
        Long firstCateId = CollUtil.isNotEmpty(categoryIds) ? categoryIds.getFirst() : null;
        CmsColumnDO cate = firstCateId != null ? catalogMap.get(firstCateId) : null;

        TagExamInfoVO vo = new TagExamInfoVO();
        vo.setName(cate != null ? cate.getName() : null);
        vo.setSubject(subject.getName());

        CmsSubjectWithChapterVO.SubjectInfo props = subject.getProperties();
        if (props != null) {

            vo.setExamTime(props.getExamTime());
            vo.setRegisterTime(props.getRegisterTime());

            vo.setCondition(props.getCondition());

            List<TagExamInfoVO.Property> questionInfo = new ArrayList<>();
            List<CmsSubjectWithChapterVO.Property> properties = props.getQuestionInfo();
            for (CmsSubjectWithChapterVO.Property property : properties) {
                // 创建一个新对象，并设置属性
                TagExamInfoVO.Property newProperty = new TagExamInfoVO.Property();
                newProperty.setCount(property.getCount());
                newProperty.setScore(property.getScore());


                //newProperty.setType(type);
                questionInfo.add(newProperty);
            }

            vo.setQuestionInfo(questionInfo);
        }

        return vo;
    }

}
