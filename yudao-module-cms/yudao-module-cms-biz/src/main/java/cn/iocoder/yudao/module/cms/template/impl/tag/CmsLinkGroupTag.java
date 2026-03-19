package cn.iocoder.yudao.module.cms.template.impl.tag;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.datasource.utils.SafeConditionParser;
import cn.iocoder.yudao.module.cms.dal.dataobject.link.CmsLinkGroupDO;
import cn.iocoder.yudao.module.cms.service.link.CmsLinkGroupService;
import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
import cn.iocoder.yudao.module.staticize.enums.TagAttrDataType;
import cn.iocoder.yudao.module.staticize.tag.AbstractListTag;
import cn.iocoder.yudao.module.staticize.tag.TagAttr;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import freemarker.core.Environment;
import freemarker.template.TemplateException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/18 10:59
 **/
@Component
@RequiredArgsConstructor
public class CmsLinkGroupTag extends AbstractListTag {

    public final static String TAG_NAME = "cms_link_group";
    public final static String NAME = "友链分组列表标签";
    public final static String DESC = "获取友链分组数据列表，内嵌`<#list DataList as group>${group.name}</#list>`遍历数据";
    public final static String ATTR_USAGE_CODE = "友链分组编码";

    private static final String ATTR_CODE = "code";

    private final CmsLinkGroupService linkGroupService;

    @Override
    public List<TagAttr> getTagAttrs() {
        List<TagAttr> tagAttrs = super.getTagAttrs();
        tagAttrs.add(new TagAttr(ATTR_CODE, false, TagAttrDataType.STRING, ATTR_USAGE_CODE));
        return tagAttrs;
    }

    @Override
    public TagPageData prepareData(Environment env, Map<String, String> attrs, boolean page, int size, int pageIndex) throws TemplateException {
        String code = MapUtils.getString(attrs, ATTR_CODE);
        Long siteId = TemplateUtils.evalSiteId(env);
        LambdaQueryWrapper<CmsLinkGroupDO> q = new LambdaQueryWrapper<CmsLinkGroupDO>()
                .eq(siteId != null && siteId > 0, CmsLinkGroupDO::getSiteId, siteId)
                .eq(StrUtils.isNotEmpty(code), CmsLinkGroupDO::getCode, code);

        String condition = MapUtils.getString(attrs, TagAttr.AttrName_Condition);
        q.apply(SafeConditionParser.isSafe(condition), condition);
        q.orderByAsc(CmsLinkGroupDO::getSortFlag);

        PageParam pageParam = new PageParam().setPageNo(pageIndex).setPageSize(size);
        PageResult<CmsLinkGroupDO> pageResult = this.linkGroupService.getPageByQuery(pageParam, q);
        return TagPageData.of(pageResult.getList(), pageResult.getTotal());
    }

    @Override
    public Class<CmsLinkGroupDO> getDataClass() {
        return CmsLinkGroupDO.class;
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

