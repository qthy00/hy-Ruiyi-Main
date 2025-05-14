package cn.iocoder.yudao.module.cms.template.impl.tag;

import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.datasource.utils.SafeConditionParser;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsTagWordDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsTagWordGroupDO;
import cn.iocoder.yudao.module.cms.dal.mysql.words.CmsTagWordGroupMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.words.CmsTagWordMapper;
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

/**
 * @author Lilia
 * @Description
 * @date 2025/3/18 12:22
 **/
@Component
@RequiredArgsConstructor
public class CmsTagWordTag extends AbstractListTag {

    public final static String TAG_NAME = "cms_tag_word";
    public final static String NAME = "TAG词列表标签";
    public final static String DESC = "根据TAG词分组编码获取TAG词列表，内嵌`<#list DataList as tag>${tag.word}</#list>`遍历数据";
    public final static String ATTR_USAGE_CODE = "TAG词分组编码";

    private static final String ATTR_GROUP = "group";

    private final CmsTagWordGroupMapper tagWordGroupMapper;

    private final CmsTagWordMapper tagWordMapper;

    @Override
    public List<TagAttr> getTagAttrs() {
        List<TagAttr> tagAttrs = super.getTagAttrs();
        tagAttrs.add(new TagAttr(ATTR_GROUP, true, TagAttrDataType.STRING, ATTR_USAGE_CODE));
        return tagAttrs;
    }

    @Override
    public TagPageData prepareData(Environment env, Map<String, String> attrs, boolean page, int size, int pageIndex) throws TemplateException {
        String group = MapUtils.getString(attrs, "group");
        Long siteId = TemplateUtils.evalSiteId(env);
        CmsTagWordGroupDO tagWordGroup = tagWordGroupMapper.selectOne(new LambdaQueryWrapperX<CmsTagWordGroupDO>()
                .eq(CmsTagWordGroupDO::getOwner, siteId)
                .eq(CmsTagWordGroupDO::getCode, group));
        if (tagWordGroup == null) {
            throw new TemplateException("Tag word group not found: " + group, env);
        }

        LambdaQueryWrapper<CmsTagWordDO> q = new LambdaQueryWrapper<CmsTagWordDO>()
                .eq(CmsTagWordDO::getGroupId, tagWordGroup.getId());

        String condition = MapUtils.getString(attrs, TagAttr.AttrName_Condition);
        q.apply(SafeConditionParser.isSafe(condition), condition);
        q.orderByAsc(CmsTagWordDO::getSortFlag);

        Page<CmsTagWordDO> pageResult = this.tagWordMapper.selectPage(new Page<>(pageIndex, size, page), q);
        return TagPageData.of(pageResult.getRecords(), pageResult.getTotal());
    }

    @Override
    public Class<CmsTagWordDO> getDataClass() {
        return CmsTagWordDO.class;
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
