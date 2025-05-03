package cn.iocoder.yudao.module.statistic.template;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
import cn.iocoder.yudao.module.staticize.FreeMarkerUtils;
import cn.iocoder.yudao.module.staticize.tag.AbstractTag;
import freemarker.core.Environment;
import freemarker.template.TemplateException;
import freemarker.template.TemplateModel;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingClass;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/18 12:10
 **/
@Component
@ConditionalOnMissingClass("cn.iocoder.yudao.module.statistic.template.CmsStatTag")
public class CmsStatTag extends AbstractTag {

    public final static String TAG_NAME = "cms_stat";
    public final static String NAME = "访问统计标签";
    public final static String DESC = "用于在模板页面中插入内置访问统计脚本代码";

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
    public Map<String, TemplateModel> execute0(Environment env, Map<String, String> attrs)
            throws TemplateException, IOException {
        String apiPrefix = FreeMarkerUtils.getStringVariable(env, TemplateUtils.TemplateVariable_ApiPrefix);
        Long siteId = TemplateUtils.evalSiteId(env);
        String statApi = apiPrefix + "api/stat/visit?sid=" + siteId;
        if (Objects.nonNull(env.getVariable(TemplateUtils.TemplateVariable_Catalog))) {
            Long catalogId = TemplateUtils.evalCatalogId(env);
            if (IdUtils.validate(catalogId)) {
                statApi += "&cid=" + catalogId;
            }
        }
        if (Objects.nonNull(env.getVariable(TemplateUtils.TemplateVariable_Content))) {
            Long contentId = TemplateUtils.evalContentId(env);
            if (IdUtils.validate(contentId)) {
                statApi += "&id=" + contentId;
            }
        }
        String script = "<script type=\"text/javascript\">(function(){var s=document.createElement(\"script\");s.src=\"%s\";(document.getElementsByTagName(\"head\")[0] || document.getElementsByTagName(\"body\")[0]).appendChild(s);})();</script>".formatted(statApi);
        env.getOut().write(script);
        return null;
    }
}
