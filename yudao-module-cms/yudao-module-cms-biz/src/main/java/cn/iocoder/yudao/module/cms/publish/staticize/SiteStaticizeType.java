package cn.iocoder.yudao.module.cms.publish.staticize;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import cn.iocoder.yudao.module.cms.publish.IStaticizeType;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.service.template.CmsTemplateService;
import cn.iocoder.yudao.module.cms.template.ITemplateType;
import cn.iocoder.yudao.module.cms.template.impl.SiteTemplateType;
import cn.iocoder.yudao.module.cms.utils.SiteUtils;
import cn.iocoder.yudao.module.staticize.StaticizeService;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.Objects;

import static cn.iocoder.yudao.module.system.async.AsyncTaskManager.addErrMessage;

/**
 * @author Lilia
 * @Description SiteStaticizeType
 * @date 2025/2/26 20:17
 **/
@RequiredArgsConstructor
@Component(IStaticizeType.BEAN_PREFIX + SiteStaticizeType.TYPE)
public class SiteStaticizeType implements IStaticizeType {

    public static final String TYPE = "site";

    @Resource
    private CmsSiteService siteService;
    @Resource
    private CmsPublishPipeService publishPipeService;
    @Resource
    private CmsTemplateService templateService;
    @Resource
    private StaticizeService staticizeService;

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public void staticize(String dataId) {
        Long siteId = Long.valueOf(dataId);
        if (IdUtils.validate(siteId)) {
            CmsSiteDO site = siteService.getSite(siteId);
            if (Objects.nonNull(site)) {
                siteStaticize(site);
            }
        }
    }

    public void siteStaticize(CmsSiteDO site) {
        publishPipeService.getPublishPipeList(site.getId())
                .forEach(pp -> doSiteStaticize(site, pp.getCode()));
    }


    private void doSiteStaticize(CmsSiteDO site, String publishPipeCode) {
        try {
            AsyncTaskManager.setTaskMessage(StrUtils.messageFormat("[{0}]正在发布站点首页：{1}",
                    publishPipeCode, site.getName()));

            String indexTemplate = site.getIndexTemplate(publishPipeCode);
            File templateFile = this.templateService.findTemplateFile(site, indexTemplate, publishPipeCode);

            if (Objects.isNull(templateFile)) {
                String msg = StrUtils.messageFormat("[{0}]站点首页模板未配置或不存在[{1}",
                        publishPipeCode, site.getId() + "#" + site.getName());
                logger.warn(msg);
                addErrMessage(msg);
                return;
            }
            // 模板ID = 通道:站点目录:模板文件名
            String templateKey = SiteUtils.getTemplateKey(site.getPath(), publishPipeCode, indexTemplate);
            TemplateContext context = new TemplateContext(templateKey, false, publishPipeCode);
            // init template data mode
            TemplateUtils.initGlobalVariables(site, context);
            // init templateType data to data mode
            ITemplateType templateType = templateService.getTemplateType(SiteTemplateType.TypeId);
            templateType.initTemplateData(site.getId(), context, null);

            long s = System.currentTimeMillis();
            context.setDirectory(SiteUtils.getSiteRoot(site, publishPipeCode));
            context.setFirstFileName("index" + StrUtils.DOT + site.getStaticSuffix(publishPipeCode));
            staticizeService.process(context);
            logger.debug("[{}]首页模板解析：{}，耗时：{}ms", publishPipeCode, site.getName(), (System.currentTimeMillis() - s));
        } catch (Exception e) {
            String msg = StrUtils.messageFormat("[{0}]{1}站点首页解析失败：{2}",
                    publishPipeCode, site.getName(), e.getMessage());
            logger.error(msg, e);
            addErrMessage(msg);
        }
    }
}
