package cn.iocoder.yudao.module.staticize.tag;

import cn.iocoder.yudao.module.staticize.FreeMarkerUtils;
import cn.iocoder.yudao.module.staticize.StaticizeConstants;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import cn.iocoder.yudao.module.staticize.enums.TagAttrDataType;
import freemarker.core.Environment;
import freemarker.template.TemplateException;
import freemarker.template.TemplateModel;
import org.apache.commons.collections.MapUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.staticize.enums.ErrorCodeConstants.FREEMARKER_ERR_DUPLICATE_PAGE_FLAG;
import static cn.iocoder.yudao.module.staticize.enums.ErrorCodeConstants.FREEMARKER_ERR_PAGE_INDEX_OUT_OF_BOUNDS;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/20 17:14
 **/
public abstract class AbstractListTag extends AbstractTag{

    static final int PAGE_SIZE = 10;

    @Override
    public List<TagAttr> getTagAttrs() {
        List<TagAttr> tagAttrs = new ArrayList<>();
        tagAttrs.add(new TagAttr(TagAttr.AttrName_Page, false, TagAttrDataType.BOOLEAN, "可分页", Boolean.FALSE.toString()));
        tagAttrs.add(new TagAttr(TagAttr.AttrName_PageSize, false, TagAttrDataType.INTEGER, "一页的数量，默认: 20"));
        tagAttrs.add(new TagAttr(TagAttr.AttrName_Condition, false, TagAttrDataType.STRING, "扩展Sql语句，例如: title like 'a%'"));
        return tagAttrs;
    }

    public abstract TagPageData prepareData(Environment env, Map<String, String> attrs, boolean page, int size, int pageIndex) throws TemplateException;

    @Override
    public Map<String, TemplateModel> execute0(Environment env, Map<String, String> attrs)
            throws TemplateException {
        TemplateContext context = FreeMarkerUtils.getTemplateContext(env);
        boolean isPage = MapUtils.getBooleanValue(attrs, TagAttr.AttrName_Page);
        int size = MapUtils.getIntValue(attrs, TagAttr.AttrName_PageSize,
                context.getPageSize() < 1 ? PAGE_SIZE : context.getPageSize());
        if (isPage) {
            if (context.isPaged()) {
                throw exception(FREEMARKER_ERR_DUPLICATE_PAGE_FLAG);
            }
            context.setPaged(true);
            context.setPageSize(size);
        }
        TagPageData pageData;
        try {
            pageData = this.prepareData(env, attrs, isPage, size, isPage ? context.getPageIndex() : 1);
        } catch (Exception e) {
            throw new TemplateException(e, env);
        }
        if (Objects.nonNull(pageData) && isPage) {
            context.setPageTotal(pageData.total);
            int pageCount = context.getPageCount();
            if (context.getPageIndex() > pageCount) {
                throw exception(FREEMARKER_ERR_PAGE_INDEX_OUT_OF_BOUNDS, context.getPageIndex(), pageCount);
            }
            env.setGlobalVariable(StaticizeConstants.TemplateVariable_PageSize, this.wrap(env, context.getPageSize()));
            env.setGlobalVariable(StaticizeConstants.TemplateVariable_PageTotal, this.wrap(env, context.getPageTotal()));
        }
        return Map.of(StaticizeConstants.TemplateVariable_DataList, this.wrap(env, pageData.list));
    }

    public static class TagPageData {
        List<?> list;
        long total;

        public static TagPageData of(List<?> list, long total) {
            TagPageData pageData = new TagPageData();
            pageData.list = list;
            pageData.total = total;
            return pageData;
        }

        public static  TagPageData of(List<?> list) {
            TagPageData pageData = new TagPageData();
            pageData.list = list;
            pageData.total = list.size();
            return pageData;
        }
    }
}
