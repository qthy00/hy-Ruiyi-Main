package cn.iocoder.yudao.module.cms.service.template;

import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.content.IContentType;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import cn.iocoder.yudao.module.cms.service.publishPipe.impl.PublishPipeProp_DefaultListTemplate;
import cn.iocoder.yudao.module.cms.service.publishPipe.impl.PublishPipeProp_IndexTemplate;
import cn.iocoder.yudao.module.cms.service.publishPipe.impl.PublishPipeProp_ListTemplate;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author Lilia
 * @Description 模板决策与解析的工具类
 * @date 2025/6/26 22:41
 **/
public class CmsTemplateResolver {

    private final CmsSiteDO site;
    private final CmsColumnDO catalog;
    private final String publishPipeCode;

    private final Map<String, Map<String, Object>> columnProps;
    private final Map<String, Map<String, Object>> siteProps;

    private final CmsPublishPipeService publishPipeService;

    public CmsTemplateResolver(CmsSiteDO site, CmsColumnDO catalog, String publishPipeCode, CmsPublishPipeService publishPipeService) {
        this.site = site;
        this.catalog = catalog;
        this.publishPipeCode = publishPipeCode;
        this.publishPipeService = publishPipeService;
        this.columnProps = catalog.getPublishPipeProps();
        this.siteProps = site.getPublishPipeProps();
    }

    /** 获取内容类型模板路径 */
    public String getTypeListTemplate(String typeId) {
        return publishPipeService.getPublishPipePropValue(
                CmsPublishPipeProp.ListTemplatePropPrefix + typeId, publishPipeCode, columnProps);
    }

    /** 获取通用列表模板（栏目级 > 站点级） */
    public String getFallbackListTemplate() {
        String columnDefault = PublishPipeProp_ListTemplate.getValue(publishPipeCode, columnProps);
        if (StringUtils.isNotBlank(columnDefault)) return columnDefault;

        return PublishPipeProp_DefaultListTemplate.getValue(publishPipeCode, siteProps);
    }

    /** 获取栏目首页模板 */
    public String getIndexTemplate() {
        return PublishPipeProp_IndexTemplate.getValue(publishPipeCode, columnProps);
    }

    /** 获取内容类型绑定的标签 */
    public List<String> getTagsForType(String typeId) {
        String tagStr = publishPipeService.getPublishPipePropValue(
                CmsPublishPipeProp.FilterTagsPropPrefix + typeId, publishPipeCode, columnProps);
        return parseTagString(tagStr);
    }

    /** 是否有任何内容类型模板配置 */
    public boolean hasAnyTypeTemplate(List<IContentType> types) {
        return types.stream().anyMatch(t -> StringUtils.isNotBlank(getTypeListTemplate(t.getId())));
    }

    /** 通用标签解析工具 */
    private List<String> parseTagString(String tagStr) {
        if (StringUtils.isBlank(tagStr)) return Collections.emptyList();
        return Arrays.stream(tagStr.substring(1, tagStr.length() - 1).split(","))
                .map(String::trim)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
    }
}
