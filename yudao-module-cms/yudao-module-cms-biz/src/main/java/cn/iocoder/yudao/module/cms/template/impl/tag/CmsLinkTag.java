package cn.iocoder.yudao.module.cms.template.impl.tag;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.datasource.utils.SafeConditionParser;
import cn.iocoder.yudao.module.cms.dal.dataobject.link.CmsLinkDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.link.CmsLinkGroupDO;
import cn.iocoder.yudao.module.cms.dal.mysql.link.CmsLinkGroupMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.link.CmsLinkMapper;
import cn.iocoder.yudao.module.cms.service.link.CmsLinkGroupService;
import cn.iocoder.yudao.module.cms.service.link.CmsLinkService;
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
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.LINK_GROUP_NOT_EXISTS;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/18 11:03
 **/
@Component
@RequiredArgsConstructor
public class CmsLinkTag extends AbstractListTag {

    public final static String TAG_NAME = "cms_link";
    public final static String NAME = "友链列表标签";
    public final static String DESC = "获取友链数据列表，内嵌`<#list DataList as link>${link.name}</#list>`遍历数据";
    public final static String ATTR_USAGE_CODE = "友链分组编码";

    private static final String ATTR_CODE = "code";

    private final CmsLinkGroupMapper linkGroupService;

    private final CmsLinkMapper linkService;

    @Override
    public List<TagAttr> getTagAttrs() {
        List<TagAttr> tagAttrs = super.getTagAttrs();
        tagAttrs.add(new TagAttr(ATTR_CODE, true, TagAttrDataType.STRING, ATTR_USAGE_CODE) );
        return tagAttrs;
    }

    @Override
    public TagPageData prepareData(Environment env, Map<String, String> attrs, boolean page, int size, int pageIndex) throws TemplateException {
        String code = MapUtils.getString(attrs, ATTR_CODE);
        Long siteId = TemplateUtils.evalSiteId(env);
        CmsLinkGroupDO group = this.linkGroupService.selectOne(new LambdaQueryWrapper<CmsLinkGroupDO>()
                .eq(CmsLinkGroupDO::getSiteId, siteId)
                .eq(CmsLinkGroupDO::getCode, code));
        if(group == null){
            throw exception(LINK_GROUP_NOT_EXISTS);
        }

        String condition = MapUtils.getString(attrs, TagAttr.AttrName_Condition);
        LambdaQueryWrapper<CmsLinkDO> q = new LambdaQueryWrapper<CmsLinkDO>().eq(CmsLinkDO::getGroupId, group.getId());
        q.apply(SafeConditionParser.isSafe(condition), condition);
        q.orderByAsc(CmsLinkDO::getSortFlag);

        PageParam pageParam = new PageParam().setPageNo(pageIndex).setPageSize(size);
        PageResult<CmsLinkDO> pageResult = this.linkService.selectPage(pageParam, q);
        return TagPageData.of(pageResult.getList(), pageResult.getTotal());
    }

    @Override
    public Class<CmsLinkDO> getDataClass() {
        return CmsLinkDO.class;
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
