package cn.iocoder.yudao.module.cms.template.impl.tag;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.application.TagApplicationVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.application.CmsApplicationDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.application.CmsApplicationMapper;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.staticize.FreeMarkerUtils;
import cn.iocoder.yudao.module.staticize.StaticizeConstants;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import cn.iocoder.yudao.module.staticize.enums.TagAttrDataType;
import cn.iocoder.yudao.module.staticize.tag.AbstractListTag;
import cn.iocoder.yudao.module.staticize.tag.AbstractTag;
import cn.iocoder.yudao.module.staticize.tag.TagAttr;
import freemarker.core.Environment;
import freemarker.template.TemplateException;
import freemarker.template.TemplateModel;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/4/8 18:17
 **/
@RequiredArgsConstructor
@Component
public class CmsApplicationTag extends AbstractTag {

    public final static String TAG_NAME = "cms_application";
    public final static String NAME = "应用程序数据标签";
    public final static String DESC = "获取应用程序数据，标签内使用`${ApplicationContent}`获取应用程序数据详情";

    public final static String ATTR_USAGE_CONTENT_ID = "信息ID";

    public final static String ATTR_CONTENT_ID = "contentId";

    public static final String TemplateVariable_ApplicationContent = "ApplicationContent";

    private final CmsContentMapper contentMapper;

    private final CmsApplicationMapper applicationMapper;

    @Override
    public List<TagAttr> getTagAttrs() {
        List<TagAttr> tagAttrs = new ArrayList<>();
        tagAttrs.add(new TagAttr(ATTR_CONTENT_ID, true, TagAttrDataType.INTEGER, ATTR_CONTENT_ID));
        return tagAttrs;
    }

    @Override
    public Map<String, TemplateModel> execute0(Environment env, Map<String, String> attrs)
            throws TemplateException {
        String contentHtml;
        long contentId = MapUtils.getLongValue(attrs, ATTR_CONTENT_ID, 0);
        if (!IdUtils.validate(contentId)) {
            throw new TemplateException("Invalid contentId: " + contentId, env);
        }

        CmsContentDO content = this.contentMapper.selectById(contentId);
        if (content.isLinkContent()) {
            return Map.of(TemplateVariable_ApplicationContent, this.wrap(env, StringUtils.EMPTY));
        }
        if (ContentCopyType.isMapping(content.getCopyType())) {
            contentId = content.getCopyId();
        }
        CmsApplicationDO applicationDetail = this.applicationMapper.selectById(contentId);
        if (Objects.isNull(applicationDetail)) {
            throw new TemplateException("Article details not found: " + contentId, env);
        }
        contentHtml = applicationDetail.getContentHtml();

        TagApplicationVO data = TagApplicationVO.newInstance(content, applicationDetail);


        return Map.of(
                TemplateVariable_ApplicationContent, this.wrap(env, contentHtml),
                StaticizeConstants.TemplateVariable_Data, this.wrap(env, data));

    }


    @Override
    public Class<TagApplicationVO> getDataClass() {
        return TagApplicationVO.class;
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
