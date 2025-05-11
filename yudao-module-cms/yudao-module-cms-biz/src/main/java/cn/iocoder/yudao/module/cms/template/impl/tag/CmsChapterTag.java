package cn.iocoder.yudao.module.cms.template.impl.tag;

import cn.iocoder.yudao.module.cms.controller.admin.column.vo.CmsColumnRespVO;
import cn.iocoder.yudao.module.cms.controller.app.chapter.vo.AppCmsChapterRespVO;
import cn.iocoder.yudao.module.cms.service.chapter.CmsChapterService;
import cn.iocoder.yudao.module.staticize.enums.TagAttrDataType;
import cn.iocoder.yudao.module.staticize.tag.AbstractListTag;
import cn.iocoder.yudao.module.staticize.tag.TagAttr;
import freemarker.core.Environment;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/2 20:55
 **/
@Component
@RequiredArgsConstructor
public class CmsChapterTag extends AbstractListTag {

    public final static String TAG_NAME = "cms_chapter";
    public final static String NAME = "题库章节列表标签";
    public final static String DESC = "获取题库章节数据列表，内嵌`<#list DataList as subject>${subject.name}</#list>`遍历数据";

    public final static String ATTR_USAGE_SUBJECT_ID = "科目ID";


    private static final String ATTR_SUBJECT_ID = "subjectId";
    private static final String ATTR_SIZE = "size";


    private final CmsChapterService chapterService;

    @Override
    public List<TagAttr> getTagAttrs() {
        List<TagAttr> tagAttrs = new ArrayList<>();
        tagAttrs.add(new TagAttr(ATTR_SUBJECT_ID, false, TagAttrDataType.INTEGER, ATTR_USAGE_SUBJECT_ID));
        tagAttrs.add(new TagAttr(ATTR_SIZE, false, TagAttrDataType.INTEGER, "列表数据量"));
        return tagAttrs;
    }

    @Override
    public TagPageData prepareData(Environment env, Map<String, String> attrs, boolean page, int size, int pageIndex)
            throws Exception {

        long subjectId = MapUtils.getLongValue(attrs, ATTR_SUBJECT_ID);
        int limit = MapUtils.getIntValue(attrs, ATTR_SIZE);

        List<AppCmsChapterRespVO> list = chapterService.getChapterListBySubjectId(subjectId);

        if(limit > 0) {
            list = list.subList(0, limit);
        }

        return TagPageData.of(list, list.size());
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

}
