package cn.iocoder.yudao.module.search.service;

import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.service.dynamicPage.CmsDynamicPageTypeService;
import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
import cn.iocoder.yudao.module.search.publishPipe.PublishPipeProp_SearchTemplate;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * @author Lilia
 * @Description 搜索结果页
 * @date 2025/3/8 08:46
 **/
@Component(CmsDynamicPageTypeService.BEAN_PREFIX + SearchDynamicPageType.TYPE)
public class SearchDynamicPageType implements CmsDynamicPageTypeService {

    public static final String TYPE = "Search";

    public static final String REQUEST_PATH = "_search";

    public static final List<RequestArg> REQUEST_ARGS =  List.of(
            REQUEST_ARG_SITE_ID,
            REQUEST_ARG_PUBLISH_PIPE_CODE,
            REQUEST_ARG_PREVIEW,
            new RequestArg("q", "搜索词", RequestArgType.Parameter, false),
            new RequestArg("cid", "栏目ID", RequestArgType.Parameter, false),
            new RequestArg("ot", "是否只搜索标题", RequestArgType.Parameter, false, Boolean.FALSE.toString()),
            new RequestArg("ct", "内容类型", RequestArgType.Parameter, false),
            new RequestArg("page", "页码", RequestArgType.Parameter, false, "1")
    );

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public String getName() {
        return "搜索结果页";
    }

    @Override
    public String getRequestPath() {
        return REQUEST_PATH;
    }

    @Override
    public List<RequestArg> getRequestArgs() {
        return REQUEST_ARGS;
    }

    @Override
    public String getPublishPipeKey() {
        return PublishPipeProp_SearchTemplate.KEY;
    }

    @Override
    public void initTemplateData(Map<String, String> parameters, TemplateContext templateContext) {
        templateContext.getVariables().put(TemplateUtils.TemplateVariable_Request, ServletUtils.getParameters());
        String link = "_search?q=" + parameters.get("q");
        if (templateContext.isPreview()) {
            link += "&sid=" + parameters.get("sid") + "&pp=" + templateContext.getPublishPipeCode() + "&preview=true";
        }
        boolean onlyTitle = MapUtils.getBooleanValue(parameters, "ot", false);
        if (onlyTitle) {
            link += "&ot=true";
        }
        String contentType = parameters.get("ct");
        if (StrUtils.isNotEmpty(contentType)) {
            link += "&ct=" + contentType;
        }
        String catalogId = parameters.get("cid");
        if (StrUtils.isNotEmpty(catalogId)) {
            link += "&cid=" + catalogId;
        }
        if (templateContext.isPreview()) {
            link = TemplateUtils.appendTokenParameter(link);
        }
        templateContext.setPageIndex(MapUtils.getIntValue(parameters, "page", 1));
        templateContext.setFirstFileName(link);
        templateContext.setOtherFileName(link + "&page=" + TemplateContext.PlaceHolder_PageNo);
    }
}
