package cn.iocoder.yudao.module.cms.template.impl.tag;

import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.datasource.utils.SafeConditionParser;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsTagWordGroupDO;
import cn.iocoder.yudao.module.cms.dal.mysql.words.CmsTagWordGroupMapper;
import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
import cn.iocoder.yudao.module.staticize.enums.TagAttrDataType;
import cn.iocoder.yudao.module.staticize.tag.AbstractListTag;
import cn.iocoder.yudao.module.staticize.tag.TagAttr;
import cn.iocoder.yudao.module.staticize.tag.TagAttrOption;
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
 * @date 2025/3/18 12:17
 **/
@Component
@RequiredArgsConstructor
public class CmsTagWordGroupTag extends AbstractListTag {

    public final static String TAG_NAME = "cms_tag_word_group";
    public final static String NAME = "TAG词分组列表标签";
    public final static String DESC = "根据TAG词分组编码获取TAG词分组列表，内嵌`<#list DataList as group>${group.name}</#list>`遍历数据";
    public final static String ATTR_USAGE_CODE = "TAG词分组编码";
    public final static String ATTR_USAGE_LEVEL = "数据获取范围，值为`Root`时忽略属性`code`";
    public final static String ATTR_OPTION_LEVEL_ROOT = "所有分组";
    public final static String ATTR_OPTION_LEVEL_CURRENT = "同级分组";
    public final static String ATTR_OPTION_LEVEL_CHILD = "子分组";

    private static final String ATTR_CODE = "code";
    private static final String ATTR_LEVEL = "level";

    private final CmsTagWordGroupMapper tagWordGroupMapper;

    @Override
    public List<TagAttr> getTagAttrs() {
        List<TagAttr> tagAttrs = super.getTagAttrs();
        tagAttrs.add(new TagAttr(ATTR_CODE, true, TagAttrDataType.STRING, ATTR_USAGE_CODE) );
        tagAttrs.add(new TagAttr(ATTR_LEVEL, false, TagAttrDataType.STRING, ATTR_USAGE_LEVEL,
                TagWordGroupTagLevel.toTagAttrOptions(), TagWordGroupTagLevel.Current.name()));
        return tagAttrs;
    }

    @Override
    public TagPageData prepareData(Environment env, Map<String, String> attrs, boolean page, int size, int pageIndex) throws TemplateException {
        String group = MapUtils.getString(attrs, ATTR_CODE);
        Long siteId = TemplateUtils.evalSiteId(env);
        CmsTagWordGroupDO parent = tagWordGroupMapper.selectOne(new LambdaQueryWrapperX<CmsTagWordGroupDO>()
                .eq(CmsTagWordGroupDO::getOwner, siteId)
                .eq(CmsTagWordGroupDO::getCode, group));
        if (parent == null) {
            throw new TemplateException("Tag word group not found: " + group, env);
        }
        String level = MapUtils.getString(attrs, ATTR_LEVEL);

        LambdaQueryWrapper<CmsTagWordGroupDO> q = new LambdaQueryWrapper<>();
        if (TagWordGroupTagLevel.isCurrent(level)) {
            q.eq(CmsTagWordGroupDO::getParentId, parent.getParentId());
        } else if (TagWordGroupTagLevel.isChild(level)) {
            q.eq(CmsTagWordGroupDO::getParentId, parent.getId());
        }

        String condition = MapUtils.getString(attrs, TagAttr.AttrName_Condition);
        q.apply(SafeConditionParser.isSafe(condition), condition);
        q.orderByAsc(CmsTagWordGroupDO::getSortFlag);

        Page<CmsTagWordGroupDO> pageResult = this.tagWordGroupMapper.selectPage(new Page<>(pageIndex, size, page), q);
        return TagPageData.of(pageResult.getRecords(), pageResult.getTotal());
    }

    @Override
    public Class<CmsTagWordGroupDO> getDataClass() {
        return CmsTagWordGroupDO.class;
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

    private enum TagWordGroupTagLevel {
        Root(ATTR_OPTION_LEVEL_ROOT),
        Current(ATTR_OPTION_LEVEL_CURRENT),
        Child(ATTR_OPTION_LEVEL_CHILD);

        private final String desc;

        TagWordGroupTagLevel(String desc) {
            this.desc = desc;
        }

        static boolean isRoot(String level) {
            return Root.name().equalsIgnoreCase(level);
        }

        static boolean isCurrent(String level) {
            return Current.name().equalsIgnoreCase(level);
        }

        static boolean isChild(String level) {
            return Child.name().equalsIgnoreCase(level);
        }

        static List<TagAttrOption> toTagAttrOptions() {
            return List.of(
                    new TagAttrOption(Root.name(), Root.desc),
                    new TagAttrOption(Current.name(), Current.desc),
                    new TagAttrOption(Child.name(), Child.desc)
            );
        }
    }
}

