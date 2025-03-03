package cn.iocoder.yudao.module.cms.template.impl.tag;

import cn.hutool.core.lang.Assert;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo.CmsPageWidgetPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo.CmsPageWidgetTagVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsPageWidgetDO;
import cn.iocoder.yudao.module.cms.service.advertisement.CmsPageWidgetService;
import cn.iocoder.yudao.module.cms.service.pageWidget.IPageWidgetType;
import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
import cn.iocoder.yudao.module.staticize.FreeMarkerUtils;
import cn.iocoder.yudao.module.staticize.StaticizeConstants;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import cn.iocoder.yudao.module.staticize.enums.TagAttrDataType;
import cn.iocoder.yudao.module.staticize.tag.AbstractTag;
import cn.iocoder.yudao.module.staticize.tag.TagAttr;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import freemarker.core.Environment;
import freemarker.template.TemplateException;
import freemarker.template.TemplateModel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/2 20:33
 **/
@Component
@RequiredArgsConstructor
public class CmsPageWidgetDataTag extends AbstractTag {

    public final static String TAG_NAME = "cms_page_widget_data";
    public final static String NAME = "页面部件数据标签";
    public final static String DESC = "页面部件数据标签，标签体内可使用`${Data.name}`获取数据";
    public final static String ATTR_USAGE_CODE = "页面部件编码";

    final static String ATTR_CODE = "code";

    private final CmsPageWidgetService pageWidgetService;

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
        tagAttrs.add(new TagAttr(ATTR_CODE, true, TagAttrDataType.STRING, ATTR_USAGE_CODE));
        return tagAttrs;
    }

    @Override
    public Map<String, TemplateModel> execute0(Environment env, Map<String, String> attrs)
            throws Exception {
        String code = attrs.get(ATTR_CODE);
        Long siteId = TemplateUtils.evalSiteId(env);


        CmsPageWidgetDO pageWidget = this.pageWidgetService.getOne(new CmsPageWidgetPageReqVO().setSiteId(siteId).setCode(code));
        Assert.notNull(pageWidget, () -> new TemplateException(StrUtils.messageFormat("Page widget [code={0}] not found.", code), env));

        CmsPageWidgetTagVO tagPageWidgetVO = BeanUtils.toBean(pageWidget, CmsPageWidgetTagVO.class);

        IPageWidgetType pwt = this.pageWidgetService.getPageWidgetType(pageWidget.getType());
        TemplateContext context = FreeMarkerUtils.getTemplateContext(env);
        Object contentObj = pwt.parseContent(pageWidget, context.getPublishPipeCode(), context.isPreview());
        tagPageWidgetVO.setContentObj(contentObj);
        return Map.of(StaticizeConstants.TemplateVariable_Data, this.wrap(env, tagPageWidgetVO));
    }

    @Override
    public Class<CmsPageWidgetTagVO> getDataClass() {
        return CmsPageWidgetTagVO.class;
    }
}
