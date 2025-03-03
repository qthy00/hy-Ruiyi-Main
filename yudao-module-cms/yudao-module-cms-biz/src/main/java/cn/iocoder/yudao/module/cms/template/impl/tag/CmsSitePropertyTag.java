package cn.iocoder.yudao.module.cms.template.impl.tag;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.controller.admin.siteProperty.vo.CmsSitePropertyRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.siteProperty.CmsSitePropertyDO;
import cn.iocoder.yudao.module.cms.service.siteProperty.CmsSitePropertyService;
import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
import cn.iocoder.yudao.module.staticize.enums.TagAttrDataType;
import cn.iocoder.yudao.module.staticize.tag.AbstractListTag;
import cn.iocoder.yudao.module.staticize.tag.TagAttr;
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

/**
 * @author Lilia
 * @Description
 * @date 2025/3/3 10:39
 **/
@Component
@RequiredArgsConstructor
public class CmsSitePropertyTag extends AbstractListTag {

    public final static String TAG_NAME = "cms_site_property";
    public final static String NAME = "站点自定义属性标签";
    public final static String DESC = "获取站点自定义属性数据列表，内嵌`<#list DataList as prop>${prop.propName}</#list>`遍历数据";
    public final static String ATTR_USAGE_SITE_ID = "站点ID，默认从模板变量中获取`${Site.siteId}`";
    public final static String ATTR_USAGE_CODE = "属性编码";

    public final static String ATTR_SITE_ID = "siteid";

    public final static String ATTR_CODE = "code";

    private final CmsSitePropertyService sitePropertyService;

    @Override
    public List<TagAttr> getTagAttrs() {
        List<TagAttr> tagAttrs = super.getTagAttrs();
        tagAttrs.add(new TagAttr(ATTR_SITE_ID, false, TagAttrDataType.INTEGER, ATTR_USAGE_SITE_ID));
        tagAttrs.add(new TagAttr(ATTR_CODE, false, TagAttrDataType.STRING, ATTR_USAGE_CODE));
        return tagAttrs;
    }

    @Override
    public TagPageData prepareData(Environment env, Map<String, String> attrs, boolean page, int size, int pageIndex)
            throws Exception {
        long siteId = TemplateUtils.evalSiteId(env);
        String code = MapUtils.getString(attrs, ATTR_CODE);
        String condition = MapUtils.getString(attrs, TagAttr.AttrName_Condition);

        LambdaQueryWrapperX<CmsSitePropertyDO> q = new LambdaQueryWrapperX<CmsSitePropertyDO>()
                .eqIfPresent(CmsSitePropertyDO::getSiteId, siteId)
                .eqIfPresent(CmsSitePropertyDO::getPropCode, code);

        q.apply(StringUtils.isNotEmpty(condition), condition);

        PageParam pageParam = new PageParam().setPageNo(pageIndex).setPageSize(size);

        PageResult<CmsSitePropertyDO> pageResult = this.sitePropertyService.getPageByQuery(pageParam, q);
        return TagPageData.of(pageResult.getList(), pageResult.getTotal());
    }

    @Override
    public Class<CmsSitePropertyRespVO> getDataClass() {
        return CmsSitePropertyRespVO.class;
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
