package cn.iocoder.yudao.module.cms.template.impl.tag;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.datasource.utils.SafeConditionParser;
import cn.iocoder.yudao.module.cms.controller.admin.site.vo.CmsSiteRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.utils.SiteUtils;
import cn.iocoder.yudao.module.staticize.FreeMarkerUtils;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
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
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.MISSION_TAG_SITE;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/2 20:42
 **/
@Component
@RequiredArgsConstructor
public class CmsSiteTag extends AbstractListTag {

    public final static String TAG_NAME = "cms_site";
    public final static String NAME = "站点列表标签";
    public final static String DESC = "获取站点数据列表，内嵌`<#list DataList as site>${catalog.site}</#list>`遍历数据";
    public final static String ATTR_USAGE_ID = "站点ID";
    public final static String ATTR_USAGE_LEVEL = "数据获取范围，值为`Root`时忽略属性`id`";
    public final static String ATTR_OPTION_LEVEL_ROOT = "所有站点";
    public final static String ATTR_OPTION_LEVEL_CURRENT = "同级站点";
    public final static String ATTR_OPTION_LEVEL_CHILD = "子站点";

    public final static String ATTR_ID = "id";

    public final static String ATTR_LEVEL = "level";

    private final CmsSiteService siteService;

    @Override
    public List<TagAttr> getTagAttrs() {
        List<TagAttr> tagAttrs = super.getTagAttrs();
        tagAttrs.add(new TagAttr(ATTR_ID, false, TagAttrDataType.INTEGER, ATTR_USAGE_ID));
        tagAttrs.add(new TagAttr(ATTR_LEVEL, false, TagAttrDataType.STRING, ATTR_USAGE_LEVEL,
                SiteTagLevel.toTagAttrOptions(), SiteTagLevel.Current.name()));
        return tagAttrs;
    }

    @Override
    public TagPageData prepareData(Environment env, Map<String, String> attrs, boolean page, int size, int pageIndex)
            throws TemplateException {
        Long siteId = MapUtils.getLong(attrs, ATTR_ID);
        String level = MapUtils.getString(attrs, ATTR_LEVEL);

        CmsSiteDO site = this.siteService.getSite(siteId);
        if (!SiteTagLevel.isRoot(level) && Objects.isNull(site)) {
            throw exception(MISSION_TAG_SITE, getTagName(), siteId);
        }

        LambdaQueryWrapper<CmsSiteDO> q = new LambdaQueryWrapper<>();
        if (SiteTagLevel.isCurrent(level)) {
            q.eq(CmsSiteDO::getParentId, site.getParentId());
        } else if (SiteTagLevel.isChild(level)) {
            q.eq(CmsSiteDO::getParentId, site.getId());
        }
        String condition = MapUtils.getString(attrs, TagAttr.AttrName_Condition);
        q.apply(SafeConditionParser.isSafe(condition), condition);
        q.orderByAsc(CmsSiteDO::getMyOrder);

        TemplateContext context = FreeMarkerUtils.getTemplateContext(env);

        PageParam pageParam = new PageParam().setPageNo(pageIndex).setPageSize(size);

        PageResult<CmsSiteDO> pageResult = this.siteService.getPageByQuery(pageParam, q);

        List<CmsSiteRespVO> dataList = pageResult.getList().stream().map(s -> {
            CmsSiteRespVO vo = BeanUtils.toBean(s, CmsSiteRespVO.class);
            vo.setLink(SiteUtils.getSiteLink(s, context.getPublishPipeCode(), context.isPreview()));
            return vo;
        }).toList();
        return TagPageData.of(dataList, pageResult.getTotal());
    }

    @Override
    public Class<CmsSiteRespVO> getDataClass() {
        return CmsSiteRespVO.class;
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

    private enum SiteTagLevel {
        // 所有站点
        Root(ATTR_OPTION_LEVEL_ROOT),
        // 同级站点
        Current(ATTR_OPTION_LEVEL_CURRENT),
        // 子站点
        Child(ATTR_OPTION_LEVEL_CHILD);

        private final String desc;

        SiteTagLevel(String desc) {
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
