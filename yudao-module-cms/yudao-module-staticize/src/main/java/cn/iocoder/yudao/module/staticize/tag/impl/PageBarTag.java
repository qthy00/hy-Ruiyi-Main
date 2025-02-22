package cn.iocoder.yudao.module.staticize.tag.impl;

import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.staticize.FreeMarkerUtils;
import cn.iocoder.yudao.module.staticize.StaticizeConstants;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import cn.iocoder.yudao.module.staticize.enums.TagAttrDataType;
import cn.iocoder.yudao.module.staticize.tag.AbstractTag;
import cn.iocoder.yudao.module.staticize.tag.TagAttr;
import cn.iocoder.yudao.module.staticize.tag.TagAttrOption;
import freemarker.core.Environment;
import freemarker.template.TemplateException;
import freemarker.template.TemplateModel;
import org.apache.commons.collections.MapUtils;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/20 17:22
 **/
@Component
public class PageBarTag extends AbstractTag {

    public final static String TAG_NAME = "page_bar";
    public final static String NAME = "分页条标签";
    public final static String DESC = "生成固定格式的分页条html代码，样式由模板样式决定";
    public final static String ATTR_USAGE_TYPE = "类型";
    public final static String ATTR_USAGE_TARGET = "打开方式";
    public final static String ATTR_USAGE_FIRST = "首页链接名称";
    public final static String ATTR_USAGE_LAST = "末页链接名称";
    public final static String ATTR_DEFAULT_FIRST = "首页";
    public final static String ATTR_DEFAULT_LAST = "末页";
    public final static String ATTR_OPTIONS_TYPE_MINI = "极简（页码）";
    public final static String ATTR_OPTIONS_TYPE_SIMPLE = "简单（页码+首末页）";
    public final static String ATTR_OPTIONS_TARGET_BLANK = "新标签页打开";
    public final static String ATTR_OPTIONS_TARGET_SELF = "当前页打开";

    final static String ATTR_TYPE = "type";
    final static String ATTR_TARGET = "target";
    final static String ATTR_FIRST = "first";
    final static String ATTR_LAST = "last";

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
        List<TagAttr> tagAttrs = new ArrayList<>();
        tagAttrs.add(new TagAttr(ATTR_TYPE, false, TagAttrDataType.STRING, ATTR_USAGE_TYPE,
                PageBarType.toTagAttrOptions(), PageBarType.Simple.name()));
        tagAttrs.add(new TagAttr(ATTR_TARGET, false, TagAttrDataType.STRING, ATTR_USAGE_TARGET,
                LinkTarget.toTagAttrOptions(), LinkTarget._self.name()));
        tagAttrs.add(new TagAttr(ATTR_FIRST, false, TagAttrDataType.STRING, ATTR_USAGE_FIRST, ATTR_DEFAULT_FIRST));
        tagAttrs.add(new TagAttr(ATTR_LAST, false, TagAttrDataType.STRING, ATTR_USAGE_LAST, ATTR_DEFAULT_LAST));
        return tagAttrs;
    }

    @Override
    public Map<String, TemplateModel> execute0(Environment env, Map<String, String> attrs)
            throws TemplateException, IOException {
        String type = MapUtils.getString(attrs, ATTR_TYPE, PageBarType.Simple.name());
        String target = MapUtils.getString(attrs, ATTR_TARGET, LinkTarget._self.name());
        String firstPage = MapUtils.getString(attrs, ATTR_FIRST, ATTR_DEFAULT_FIRST);
        String lastPage = MapUtils.getString(attrs, ATTR_LAST, ATTR_DEFAULT_LAST);

        env.getOut().write(switch (PageBarType.valueOf(type)) {
            case Mini -> generateMinPageBar(target, firstPage, lastPage, env);
            case Simple -> generateSimplePageBar(target, firstPage, lastPage, env);
        });
        return null;
    }

    private String generateMinPageBar(String target, String firstPage, String lastPage, Environment env)
            throws TemplateException {
        return generatePageBar(target, firstPage, lastPage, false, env);
    }

    private String generateSimplePageBar(String target, String firstPage, String lastPage, Environment env)
            throws TemplateException {
        return generatePageBar(target, firstPage, lastPage, true, env);
    }


    /**
     * <a href="#" class="page_link page_active" target="_blank">1</a>
     * [首页]...[2][3][4] 5 [6][7][8]...[末页]
     * 最多显示7个页码，当前页前后各三个
     */
    private String generatePageBar(String target, String firstPage, String lastPage, boolean withFirstAndLast, Environment env)
            throws TemplateException {
        TemplateContext context = FreeMarkerUtils.getTemplateContext(env);
        int pageSize = context.getPageSize() == 0 ? 20 : context.getPageSize();
        int pageCount = Long.valueOf((context.getPageTotal() + pageSize - 1 ) / pageSize).intValue();
        int startPage = 1;
        int endPage = 7;
        if (context.getPageIndex() > 4) {
            int maxMove = Math.max(pageCount - endPage, 0);
            startPage += Math.min(context.getPageIndex() - 4, maxMove);
        }
        endPage = Math.min(startPage + 6, pageCount);

        String firstPageLink = FreeMarkerUtils.evalStringVariable(env, StaticizeConstants.TemplateVariable_FirstPage);
        String otherPageLink = FreeMarkerUtils.evalStringVariable(env, StaticizeConstants.TemplateVariable_OtherPage);
        String temp = "<a href=\"{0}\" class=\"page_link{1}\" target=\"{2}\">{3}</a>";
        StringBuilder sb = new StringBuilder();
        sb.append("<div class=\"pagination\">");
        if (withFirstAndLast && startPage > 1) {
            sb.append(StrUtils.messageFormat(temp, firstPageLink, " page_first", target, firstPage));
            sb.append("<a href=\"javascript:;\" class=\"page_white\">...</a>");
        }
        for (int i = startPage; i <= endPage; i++) {
            String pageLink = "javascript:;";
            String active = " page_active";
            if (i != context.getPageIndex()) {
                pageLink = i > 1 ? StrUtils.messageFormat(otherPageLink, i) : firstPageLink;
                active = "";
            }
            sb.append(StrUtils.messageFormat(temp, pageLink, active, target, i));
        }
        if (withFirstAndLast && endPage < pageCount) {
            sb.append("<a href=\"javascript:;\" class=\"page_white\">...</a>");
            sb.append(StrUtils.messageFormat(temp, StrUtils.messageFormat(otherPageLink, pageCount), " page_last", target, lastPage));
        }
        sb.append("</div>");
        return sb.toString();
    }

    private enum PageBarType {

        Mini(ATTR_OPTIONS_TYPE_MINI),
        Simple(ATTR_OPTIONS_TYPE_SIMPLE);

        private final String desc;

        PageBarType(String desc) {
            this.desc = desc;
        }

        static List<TagAttrOption> toTagAttrOptions() {
            return List.of(
                    new TagAttrOption(Mini.name(), Mini.desc),
                    new TagAttrOption(Simple.name(), Simple.desc)
            );
        }
    }

    private enum LinkTarget {

        _blank(ATTR_OPTIONS_TARGET_BLANK),
        _self(ATTR_OPTIONS_TARGET_SELF);

        private final String desc;

        LinkTarget(String desc) {
            this.desc = desc;
        }

        static List<TagAttrOption> toTagAttrOptions() {
            return List.of(
                    new TagAttrOption(_blank.name(), _blank.desc),
                    new TagAttrOption(_self.name(), _self.desc)
            );
        }
    }

}
