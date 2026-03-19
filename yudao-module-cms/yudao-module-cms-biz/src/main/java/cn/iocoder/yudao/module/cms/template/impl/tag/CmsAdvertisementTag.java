package cn.iocoder.yudao.module.cms.template.impl.tag;

import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.datasource.utils.SafeConditionParser;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo.CmsAdvertisementRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo.CmsPageWidgetPageReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsAdvertisementDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsPageWidgetDO;
import cn.iocoder.yudao.module.cms.service.advertisement.CmsAdvertisementService;
import cn.iocoder.yudao.module.cms.service.advertisement.CmsPageWidgetService;

import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
import cn.iocoder.yudao.module.staticize.FreeMarkerUtils;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import cn.iocoder.yudao.module.staticize.enums.TagAttrDataType;
import cn.iocoder.yudao.module.staticize.tag.AbstractListTag;
import cn.iocoder.yudao.module.staticize.tag.TagAttr;
import cn.iocoder.yudao.module.staticize.tag.TagAttrOption;
import freemarker.core.Environment;
import freemarker.template.TemplateException;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections.MapUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * @author Lilia
 * @Description 广告列表标签
 * @date 2025/3/2 19:28
 **/
@RequiredArgsConstructor
@Component
public class CmsAdvertisementTag extends AbstractListTag {

    public final static String TAG_NAME = "cms_advertisement";
    public final static String NAME = "广告列表标签";
    public final static String DESC = "获取广告数据列表，内嵌`<#list DataList as ad>${ad.name}</#list>`遍历数据";
    public final static String ATTR_USAGE_CODE = "广告位编码";
    public final static String ATTR_USAGE_TYPE = "广告链接类型";
    public final static String ATTR_OPTION_TYPE_NONE = "原始链接";
    public final static String ATTR_OPTION_TYPE_STAT = "统计链接";

    final static String ATTR_CODE = "code";
    final static String ATTR_TYPE = "type";

    @Resource
    private CmsAdvertisementService advertisementService;

    @Resource
    private CmsPageWidgetService pageWidgetService;


    @Override
    public List<TagAttr> getTagAttrs() {
        List<TagAttr> tagAttrs = super.getTagAttrs();
        tagAttrs.add(new TagAttr(ATTR_CODE, true, TagAttrDataType.STRING, ATTR_USAGE_CODE));
        tagAttrs.add(new TagAttr(ATTR_TYPE, false, TagAttrDataType.STRING, ATTR_USAGE_TYPE,
                RedirectType.toTagAttrOptions(), RedirectType.None.name()));
        return tagAttrs;
    }

    @Override
    public TagPageData prepareData(Environment env, Map<String, String> attrs, boolean page, int size, int pageIndex) throws Exception {
        String code = MapUtils.getString(attrs, ATTR_CODE);
        String redirectType = MapUtils.getString(attrs, ATTR_TYPE, RedirectType.None.name());

        Long siteId = TemplateUtils.evalSiteId(env);
        CmsPageWidgetDO adSpace = pageWidgetService.getOne(new CmsPageWidgetPageReqVO().setSiteId(siteId).setCode(code));
        if (adSpace == null) {
            throw new TemplateException(StrUtils.messageFormat("Advertising space `{0}` not exists.", code), env)  ;
        }
        String condition = MapUtils.getString(attrs, TagAttr.AttrName_Condition);

        LambdaQueryWrapperX<CmsAdvertisementDO> q = new LambdaQueryWrapperX<CmsAdvertisementDO>()
                .eq(CmsAdvertisementDO::getAdSpaceId, adSpace.getId())
                .eq(CmsAdvertisementDO::getStatus, CommonStatusEnum.ENABLE);
        q.apply(SafeConditionParser.isSafe(condition), condition);

        PageParam pageParam = new PageParam().setPageNo(pageIndex).setPageSize(size);
        PageResult<CmsAdvertisementDO> pageResult = advertisementService.getPageByQuery(pageParam, q);

        TemplateContext context = FreeMarkerUtils.getTemplateContext(env);
        List<CmsAdvertisementRespVO> list = pageResult.getList().stream().map(ad ->{
            CmsAdvertisementRespVO vo = BeanUtils.toBean(ad, CmsAdvertisementRespVO.class);

            if (RedirectType.isStat(redirectType)) {
                vo.setLink(advertisementService.getAdvertisementStatLink(ad, context.getPublishPipeCode()));
            } else {
                vo.setLink(vo.getRedirectUrl());
            }
            return vo;
        }).toList();
        return TagPageData.of(list, pageResult.getTotal());
    }

    @Override
    public Class<CmsAdvertisementRespVO> getDataClass() {
        return CmsAdvertisementRespVO.class;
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

    private enum RedirectType {
        None(ATTR_OPTION_TYPE_NONE),
        Stat(ATTR_OPTION_TYPE_STAT);

        private final String desc;

        RedirectType(String desc) {
            this.desc = desc;
        }

        static boolean isStat(String level) {
            return Stat.name().equalsIgnoreCase(level);
        }

        static List<TagAttrOption> toTagAttrOptions() {
            return List.of(
                    new TagAttrOption(None.name(), None.desc),
                    new TagAttrOption(Stat.name(), Stat.desc)
            );
        }
    }
}
