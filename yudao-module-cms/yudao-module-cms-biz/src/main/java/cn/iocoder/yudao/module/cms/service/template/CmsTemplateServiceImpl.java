package cn.iocoder.yudao.module.cms.service.template;

import cn.iocoder.yudao.module.cms.fixed.config.TemplateSuffix;
import cn.iocoder.yudao.module.cms.dal.dataobject.publishPipe.CmsPublishPipeDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.redis.TemplateMonitoredDAO;
import cn.iocoder.yudao.module.cms.enums.CmsCoreConstants;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.template.ITemplateType;
import cn.iocoder.yudao.framework.common.util.io.FileExUtils;
import cn.iocoder.yudao.module.cms.utils.SiteUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import cn.iocoder.yudao.module.cms.controller.admin.template.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.template.CmsTemplateDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.template.CmsTemplateMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 模板管理 Service 实现类
 *
 * @author Lilia
 */
@Slf4j
@Service
@Validated
@RequiredArgsConstructor
public class CmsTemplateServiceImpl implements CmsTemplateService {


    private final CmsTemplateMapper templateMapper;

    private final CmsSiteService siteService;

    private final TemplateMonitoredDAO templateMonitoredDAO;

    private final CmsPublishPipeService publishPipeService;

    private final  Map<String, ITemplateType> templateTypes;

    @Override
    public Long createTemplate(CmsTemplateSaveReqVO createReqVO) throws IOException {
        // 插入
        CmsTemplateDO template = BeanUtils.toBean(createReqVO, CmsTemplateDO.class);
        template.setPath(FileExUtils.normalizePath(createReqVO.getPath()));
        File file = getTemplateFile(template);
        if (file.exists()) {
            throw exception(TEMPLATE_PATH_EXISTS);
        }
        FileUtils.writeStringToFile(file, StringUtils.EMPTY, StandardCharsets.UTF_8);
        template.setModifyTime(file.lastModified());
        template.setFilesize(file.length());

        templateMapper.insert(template);
        // 返回
        return template.getId();
    }

    @Override
    public void updateTemplate(CmsTemplateSaveReqVO updateReqVO) throws IOException {
        CmsTemplateDO template = getTemplateDO(updateReqVO.getId());

        String newPath = FileExUtils.normalizePath(updateReqVO.getPath());
        if(!newPath.equals(template.getPath())){
            CmsSiteDO site = siteService.getSite(template.getSiteId());
            String siteRoot = SiteUtils.getSiteRoot(site, template.getPublishPipeCode());
            File file = new File(siteRoot + CmsCoreConstants.TEMPLATE_DIRECTORY + template.getPath());
            File dest = new File(siteRoot + CmsCoreConstants.TEMPLATE_DIRECTORY + newPath);
            FileUtils.moveFile(file, dest);
            updateReqVO.setPath(newPath);
        }
        // 更新
        CmsTemplateDO updateObj = BeanUtils.toBean(updateReqVO, CmsTemplateDO.class);
        templateMapper.updateById(updateObj);
    }

    @Override
    public void updateTemplateContent(CmsTemplateSaveReqVO updateReqVO) throws IOException {
        CmsTemplateDO template = getTemplateDO(updateReqVO.getId());
        template.setContent(updateReqVO.getContent());
        // 变更文件内容
        File file = getTemplateFile(template);
        FileExUtils.mkdirs(file.getParentFile().getAbsolutePath());

        // 如果文件存在，则备份旧文件：将旧文件重命名，添加时间戳后缀，作为备份文件
        if (file.exists()) {
            backupFile(file);
        }
        // 新建一个同名文件并写入新内容
        FileUtils.writeStringToFile(file, updateReqVO.getContent(), StandardCharsets.UTF_8);

        template.setModifyTime(file.lastModified());
        template.setFilesize(file.length());
        templateMapper.updateById(template);
        // 清理include缓存
        clearTemplateStaticContentCache(template);
    }



    private static void backupFile(File file) throws IOException {
        String backupFileName = file.getName() + ".bak." + System.currentTimeMillis();
        File backupFile = new File(file.getParent(), backupFileName);
        FileUtils.moveFile(file, backupFile);
    }

    private void clearTemplateStaticContentCache(CmsTemplateDO template) {
        CmsSiteDO site = siteService.getSite(template.getSiteId());
        String templateKey = SiteUtils.getTemplateKey(site.getPath(), template.getPublishPipeCode(), template.getPath());
        clearTemplateStaticContentCache(templateKey);
    }

    private void clearTemplateStaticContentCache(String templateKey) {
        templateMonitoredDAO.delete(templateKey);
    }

    @Override
    public void deleteTemplate(Long id) {
        // 校验存在
        validateTemplateExists(id);
        // 删除
        templateMapper.deleteById(id);
    }

    @Override
    public void deleteTemplates(List<Long> ids, Long siteId) throws IOException {
        CmsSiteDO site = siteService.getSite(siteId);
        List<CmsTemplateDO> templates = templateMapper.selectListByIds(ids, siteId);
        for (CmsTemplateDO template : templates) {
            File file = getTemplateFile(template);
            if (file.exists()) {
                //FileUtils.delete(file);
                backupFile(file);
            }
            // 清理include缓存
            clearTemplateStaticContentCache(template);
        }
        templateMapper.deleteByIds(ids);
    }

    @Override
    public void clearIncludeCache(List<Long> ids, Long siteId) {
        CmsSiteDO site = siteService.getSite(siteId);
        List<CmsTemplateDO> templates = templateMapper.selectListByIds(ids, siteId);
        for (CmsTemplateDO template : templates) {
            String templateKey = SiteUtils.getTemplateKey(site.getPath(), template.getPublishPipeCode(), template.getPath());
            clearTemplateStaticContentCache(templateKey);
        }
    }

    private void validateTemplateExists(Long id) {
        if (templateMapper.selectById(id) == null) {
            throw exception(TEMPLATE_NOT_EXISTS);
        }
    }

    public CmsTemplateDO getTemplateDO(Long id) {
        CmsTemplateDO templateDO = templateMapper.selectById(id);
        if (templateDO == null) {
            throw exception(TEMPLATE_NOT_EXISTS);
        }
        return templateDO;
    }


    @Override
    public CmsTemplateDO getTemplate(Long id, Long siteId) {
        CmsSiteDO site = siteService.getSite(siteId);
        scanTemplates(site);
        return getTemplateDO(id);
    }

    @Override
    public PageResult<CmsTemplateDO> getTemplatePage(CmsTemplatePageReqVO pageReqVO) {
        CmsSiteDO site = siteService.getSite(pageReqVO.getSiteId());
        scanTemplates(site);
        return templateMapper.selectPage(pageReqVO);
    }


    /**
     * 扫描模板目录，创建模板数据库记录
     *
     * @param site 站点数据
     */
    private void scanTemplates(CmsSiteDO site) {
        List<CmsTemplateDO> dbTemplates = templateMapper.selectListByIds(null, site.getId());
        List<CmsPublishPipeDO> pipeList = publishPipeService.getPublishPipeList(site.getId());
        for (CmsPublishPipeDO pipe : pipeList) {
            String siteRoot = SiteUtils.getSiteRoot(site, pipe.getCode());
            String templateDirectory = siteRoot + CmsCoreConstants.TEMPLATE_DIRECTORY;
            // 处理变更模板
            List<File> templateFiles = FileExUtils.loopFiles(templateDirectory,
                    f -> f.getName().endsWith(TemplateSuffix.getValue()));

            for (File file : templateFiles) {
                String path = StringUtils.substringAfterLast(FileExUtils.normalizePath(file.getAbsolutePath()),
                        CmsCoreConstants.TEMPLATE_DIRECTORY);
                Optional<CmsTemplateDO> opt = dbTemplates.stream()
                        .filter(t -> t.getPublishPipeCode().equals(pipe.getCode()) && t.getPath().equals(path))
                        .findFirst();

                opt.ifPresentOrElse(t->{
                    if (t.getModifyTime() != file.lastModified()) {
                        try {
                            t.setFilesize(file.length());
                            t.setContent(FileUtils.readFileToString(file, StandardCharsets.UTF_8));
                            t.setModifyTime(file.lastModified());
                            templateMapper.updateById(t);
                            // 清理include缓存
                            clearTemplateStaticContentCache(t);
                        } catch (IOException e) {
                            log.error("Read file content failed: {}", file.getAbsolutePath(), e);
                        }
                    }
                }, ()->{
                    try {
                        CmsTemplateDO t = new CmsTemplateDO()
                                .setSiteId(site.getId())
                                .setPublishPipeCode(pipe.getCode())
                                .setPath(path)
                                .setFilesize(file.length())
                                .setContent(FileUtils.readFileToString(file, StandardCharsets.UTF_8))
                                .setModifyTime(file.lastModified());
                        templateMapper.insert(t);
                    } catch (IOException e) {
                        log.error("Read file content failed: {}", file.getAbsolutePath(), e);
                    }
                });
            }
            // 处理删除掉的模板
            List<String> templatePaths = templateFiles.stream().map(f -> {
                return StringUtils.substringAfterLast(FileExUtils.normalizePath(f.getAbsolutePath()),
                        CmsCoreConstants.TEMPLATE_DIRECTORY);
            }).toList();
            List<CmsTemplateDO> list = templateMapper.selectListByCode(site.getId(), pipe.getCode());
            for (CmsTemplateDO template : list) {
                if (!templatePaths.contains(template.getPath())) {
                    templateMapper.deleteById(template.getId());
                }
            }
        }
    }

    @Override
    public File getTemplateFile(CmsTemplateDO template) {
        CmsSiteDO site = siteService.getSite(template.getSiteId());
        String siteRoot = SiteUtils.getSiteRoot(site, template.getPublishPipeCode());
        File templateFile = new File(siteRoot + CmsCoreConstants.TEMPLATE_DIRECTORY + template.getPath());
        if (templateFile.exists() && !templateFile.isFile()) {
            throw exception(TEMPLATE_PATH_EXISTS);
        }
        return templateFile;
    }

    @Override
    public File findTemplateFile(CmsSiteDO site, String templatePath, String publishPipeCode) {
        if (StringUtils.isEmpty(templatePath)) {
            return null;
        }

        String siteRoot = SiteUtils.getSiteRoot(site, publishPipeCode);
        File templateFile = new File(siteRoot + CmsCoreConstants.TEMPLATE_DIRECTORY + templatePath);
        if (!templateFile.exists() || !templateFile.isFile()) {
            return null;
        }
        return templateFile;
    }

    @Override
    public ITemplateType getTemplateType(String typeId) {
        return templateTypes.get(ITemplateType.BEAN_NAME_PREFIX + typeId);
    }

    @Override
    public void clearSiteAllTemplateStaticContentCache(Long siteId, String sitePath) {
        List<CmsTemplateDO> dbTemplates = templateMapper.selectListByIds(null, siteId);
        dbTemplates.forEach(template -> {
            String templateKey = SiteUtils.getTemplateKey(sitePath, template.getPublishPipeCode(), template.getPath());
            clearTemplateStaticContentCache(templateKey);
        });
    }

    @Override
    public String getTemplateStaticContentCache(String templateKey) {
        return this.templateMonitoredDAO.get(templateKey);
    }

    @Override
    public void setTemplateStaticContentCache(String templateKey, String staticContent) {
        this.templateMonitoredDAO.set(templateKey, staticContent, 24, TimeUnit.HOURS);
    }

    @Override
    public Long selectCountBySiteId(Long siteId) {
        return templateMapper.selectCount(CmsTemplateDO::getSiteId, siteId);
    }

    @Override
    public void deleteByQuery(LambdaQueryWrapper<CmsTemplateDO> wrapper) {
        templateMapper.delete(wrapper);
    }

}