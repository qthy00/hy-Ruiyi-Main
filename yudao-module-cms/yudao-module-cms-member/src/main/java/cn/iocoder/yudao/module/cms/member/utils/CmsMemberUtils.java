package cn.iocoder.yudao.module.cms.member.utils;


import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
import cn.iocoder.yudao.module.staticize.FreeMarkerUtils;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import freemarker.core.Environment;
import freemarker.template.TemplateModelException;


/**
 * @author Lilia
 * @Description
 * @date 2025/4/12 05:56
 **/
public class CmsMemberUtils {

    public static String getAccountUrl(Long memberId, String type, Environment env, boolean includeBaseArgs) throws TemplateModelException {
        String url;
        Long siteId = TemplateUtils.evalSiteId(env);
        TemplateContext context = FreeMarkerUtils.getTemplateContext(env);
        if (context.isPreview()) {
            url = FreeMarkerUtils.evalStringVariable(env, TemplateUtils.TemplateVariable_ApiPrefix)
                    + "account/" + memberId + "?sid=" + siteId + "&pp=" + context.getPublishPipeCode() + "&preview=true";
        } else {
            url = FreeMarkerUtils.evalStringVariable(env, "Prefix") + "account/" + memberId;
            if (includeBaseArgs) {
                url += "?sid=" + siteId + "&pp=" + context.getPublishPipeCode();
            }
        }
        if (StrUtils.isNotEmpty(type)) {
            url += (url.contains("?") ? "&" : "?") + "type=" + type;
        }
        return url;
    }
}
