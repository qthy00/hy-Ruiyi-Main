package cn.iocoder.yudao.module.cms.publish.staticize;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.publishPipe.CmsPublishPipeDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import cn.iocoder.yudao.module.cms.publish.IStaticizeType;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.column.impl.CatalogType_Link;
import cn.iocoder.yudao.module.cms.service.property.impl.MaxPageOnContentPublishProperty;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import cn.iocoder.yudao.module.cms.service.publishPipe.impl.PublishPipeProp_DefaultListTemplate;
import cn.iocoder.yudao.module.cms.service.publishPipe.impl.PublishPipeProp_IndexTemplate;
import cn.iocoder.yudao.module.cms.service.publishPipe.impl.PublishPipeProp_ListTemplate;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.service.template.CmsTemplateService;
import cn.iocoder.yudao.module.cms.template.ITemplateType;
import cn.iocoder.yudao.module.cms.template.impl.CatalogTemplateType;
import cn.iocoder.yudao.framework.common.util.io.FileExUtils;
import cn.iocoder.yudao.module.cms.utils.SiteUtils;
import cn.iocoder.yudao.module.staticize.StaticizeService;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import freemarker.template.TemplateException;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Objects;

import static cn.iocoder.yudao.module.system.async.AsyncTaskManager.addErrMessage;

/**
 * @author Lilia
 * @Description CatalogStaticizeType
 * @date 2025/2/26 20:40
 **/
@RequiredArgsConstructor
@Component(IStaticizeType.BEAN_PREFIX + CatalogStaticizeType.TYPE)
public class CatalogStaticizeType implements IStaticizeType {
    public static final String TYPE = "catalog";

    private final CmsSiteService siteService;

    private final CmsColumnService catalogService;

    private final CmsPublishPipeService publishPipeService;

    private final CmsTemplateService templateService;

    private final StaticizeService staticizeService;

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public void staticize(String dataId) {
        Long catalogId = Long.valueOf(dataId);
        if (IdUtils.validate(catalogId)) {
            CmsColumnDO catalog = this.catalogService.getCatalog(catalogId);
            if (Objects.nonNull(catalog)) {
                this.catalogStaticize(catalog);
            }
        }
    }

    public void catalogStaticize(CmsColumnDO catalog) {
        CmsSiteDO site = this.siteService.getSite(catalog.getSiteId());
        int maxPage = MaxPageOnContentPublishProperty.getValue(site.getConfigProps());
        this.catalogStaticize(catalog, maxPage);
    }

    public void catalogStaticize(CmsColumnDO catalog, int pageMax) {
        List<CmsPublishPipeDO> publishPipes = this.publishPipeService.getPublishPipeList(catalog.getSiteId());
        for (CmsPublishPipeDO pp : publishPipes) {
            this.doCatalogStaticize(catalog, pp.getCode(), pageMax);
        }
    }

    private void doCatalogStaticize(CmsColumnDO catalog, String publishPipeCode, int pageMax) {
        CmsSiteDO site = this.siteService.getSite(catalog.getSiteId());
        if (!catalog.isStaticize()) {
            String msg = StrUtils.messageFormat("【{0}】未启用静态化的栏目跳过静态化：{1}",
                    publishPipeCode, catalog.getName());
            logger.warn(msg);
            addErrMessage(msg);
            return;
        }
        if (!catalog.isVisible()) {
            String msg = StrUtils.messageFormat("【{0}】不可见状态的栏目跳过静态化：{1}",
                    publishPipeCode, catalog.getName());
            logger.warn(msg);
            addErrMessage(msg);
            return;
        }
        if (CatalogType_Link.ID.equals(catalog.getCatalogType())) {
            String msg = StrUtils.messageFormat("【{0}】链接类型栏目跳过静态化：{1}",
                    publishPipeCode, catalog.getName());
            logger.warn(msg);
            addErrMessage(msg);
            return;
        }

        String indexTemplate = PublishPipeProp_IndexTemplate.getValue(publishPipeCode, catalog.getPublishPipeProps());
        String listTemplate = PublishPipeProp_ListTemplate.getValue(publishPipeCode, catalog.getPublishPipeProps());
        if (StringUtils.isEmpty(listTemplate)) {
            listTemplate = PublishPipeProp_DefaultListTemplate.getValue(publishPipeCode, site.getPublishPipeProps()); // 取站点默认模板
        }
        File indexTemplateFile = this.templateService.findTemplateFile(site, indexTemplate, publishPipeCode);
        File listTemplateFile = this.templateService.findTemplateFile(site, listTemplate, publishPipeCode);

        if (indexTemplateFile == null && listTemplateFile == null) {
            String msg = StrUtils.messageFormat("[{0}]栏目首页模板和列表页模板未配置或不存在：{1}",
                    publishPipeCode, catalog.getId() + "#" + catalog.getName());
            logger.warn(msg);
            addErrMessage(msg);
            return;
        }

        String siteRoot = SiteUtils.getSiteRoot(site, publishPipeCode);
        String path = catalog.getClassUrl().endsWith("/") ? catalog.getClassUrl() : catalog.getClassUrl() + "/";
        String dirPath = siteRoot + path;
        FileExUtils.mkdirs(dirPath);
        String staticSuffix = site.getStaticSuffix(publishPipeCode); // 静态化文件类型

        // 发布栏目首页
        long s = System.currentTimeMillis();
        if (Objects.nonNull(indexTemplateFile)) {
            try {
                String templateKey = SiteUtils.getTemplateKey(site.getPath(), publishPipeCode, indexTemplate);
                TemplateContext templateContext = new TemplateContext(templateKey, false, publishPipeCode);
                templateContext.setDirectory(dirPath);
                templateContext.setFirstFileName("index" + StrUtils.DOT + staticSuffix);
                // init template variables
                TemplateUtils.initGlobalVariables(site, templateContext);
                // init templateType variables
                ITemplateType templateType = templateService.getTemplateType(CatalogTemplateType.TypeId);
                templateType.initTemplateData(catalog.getId(), templateContext, null);
                // staticize
                this.staticizeService.process(templateContext);
                logger.debug("[{}]栏目首页模板解析：{}，耗时：{}ms", publishPipeCode, catalog.getId() + "#" + catalog.getName(), (System.currentTimeMillis() - s));
            } catch (IOException | TemplateException e) {
                String msg = StrUtils.messageFormat("[{0}]栏目首页解析失败：[{1}]",
                        publishPipeCode, catalog.getId() + "#" + catalog.getName());
                logger.error(msg, e);
                addErrMessage(msg);
            }
        }
        // 发布栏目列表页
        if (Objects.nonNull(listTemplateFile)) {
            s = System.currentTimeMillis();
            try {
                String templateKey = SiteUtils.getTemplateKey(site.getPath(), publishPipeCode, listTemplate);
                TemplateContext templateContext = new TemplateContext(templateKey, false, publishPipeCode);
                templateContext.setMaxPageNo(pageMax);
                templateContext.setDirectory(dirPath);
                String name = Objects.nonNull(indexTemplateFile) ? "list" : "index";
                templateContext.setFirstFileName(name + StrUtils.DOT + staticSuffix);
                templateContext.setOtherFileName(
                        name + "_" + TemplateContext.PlaceHolder_PageNo + StrUtils.DOT + staticSuffix);
                // init template variables
                TemplateUtils.initGlobalVariables(site, templateContext);
                // init templateType variables
                ITemplateType templateType = templateService.getTemplateType(CatalogTemplateType.TypeId);
                templateType.initTemplateData(catalog.getId(), templateContext, null);
                // staticize
                this.staticizeService.process(templateContext);
                logger.debug("[{}]栏目列表模板解析：{}，耗时：{}ms", publishPipeCode, catalog.getId() + "#" + catalog.getName(), (System.currentTimeMillis() - s));
            } catch (Exception e1) {
                String msg = StrUtils.messageFormat("[{0}]栏目列表页解析失败：[{1}]",
                        publishPipeCode, catalog.getId() + "#" + catalog.getName());
                logger.error(msg, e1);
                addErrMessage(msg);
            }

            // ===== 标签页静态化逻辑 =====

        }
    }
}
