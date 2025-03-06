package cn.iocoder.yudao.module.cms.service.content;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.config.SiteApiUrl;
import cn.iocoder.yudao.module.cms.dal.dao.CmsContentDAO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.publishPipe.CmsPublishPipeDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.job.AsyncTaskManager;
import cn.iocoder.yudao.module.cms.publish.IContentPathRule;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.column.impl.CatalogType_Common;
import cn.iocoder.yudao.module.cms.service.internal.IInternalDataType;
import cn.iocoder.yudao.module.cms.service.internal.impl.InternalDataType_Content;
import cn.iocoder.yudao.module.cms.service.property.impl.RepeatTitleCheckProperty;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.utils.ContentCoreUtils;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import cn.iocoder.yudao.module.cms.utils.SiteUtils;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.ServletConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentMapper;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 内容信息 Service 实现类
 *
 * @author Lilia
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CmsContentServiceImpl implements CmsContentService {


    private final CmsContentMapper contentMapper;


    private final CmsSiteService siteService;


    private final CmsColumnService catalogService;


    private final CmsPublishPipeService publishPipeService;


    private final CmsContentDAO dao;
    private final ServletConfig servletConfig;


    @Override
    public CmsContentDAO dao() {
        return dao;
    }

    @Override
    public Long createContent(CmsContentSaveReqVO createReqVO) {
        // 插入
        CmsContentDO content = BeanUtils.toBean(createReqVO, CmsContentDO.class);
        contentMapper.insert(content);
        // 返回
        return content.getId();
    }

    @Override
    public void updateContent(CmsContentSaveReqVO updateReqVO) {
        // 校验存在
        validateContentExists(updateReqVO.getId());
        // 更新
        CmsContentDO updateObj = BeanUtils.toBean(updateReqVO, CmsContentDO.class);
        contentMapper.updateById(updateObj);
    }

    @Override
    public void deleteContent(Long id) {
        // 校验存在
        validateContentExists(id);
        // 删除
        contentMapper.deleteById(id);
    }

    private void validateContentExists(Long id) {
        if (contentMapper.selectById(id) == null) {
            throw exception(CONTENT_NOT_EXISTS);
        }
    }

    @Override
    public CmsContentDO getContent(Long id) {
        return contentMapper.selectById(id);
    }

    @Override
    public PageResult<CmsContentDO> getContentPage(CmsContentPageReqVO pageReqVO) {
        return contentMapper.selectPage(pageReqVO);
    }

    @Override
    public String getContentLink(CmsContentDO content, int pageIndex, String publishPipeCode, boolean isPreview) {
        if (content.isLinkContent()) {
            return InternalUrlUtils.getActualUrl(content.getRedirectUrl(), publishPipeCode, isPreview);
        }
        if (isPreview) {
            String previewPath = IInternalDataType.getPreviewPath(InternalDataType_Content.ID, content.getId(),
                    publishPipeCode, pageIndex);
            return SiteApiUrl.getValue() + previewPath;
        }
        CmsSiteDO site = siteService.getSite(content.getSiteId());
        CmsColumnDO catalog = catalogService.getCatalog(content.getCatalogId());
        if (catalog.isStaticize()) {
            String contentPath = content.getStaticPath();
            if (StringUtils.isEmpty(contentPath)) {
                IContentPathRule rule = ContentCoreUtils.getContentPathRule(catalog.getDetailNameRule());
                String path = Objects.isNull(rule) ? catalog.getClassUrl() : rule.getDirectory(site, catalog, content);
                contentPath = path + content.getId() + "." + site.getStaticSuffix(publishPipeCode);
            }
            return site.getUrl(publishPipeCode) + contentPath;
        } else {
            String viewPath = IInternalDataType.getViewPath(InternalDataType_Content.ID, content.getId(),
                    publishPipeCode, pageIndex);
            return site.getUrl(publishPipeCode) + viewPath;
        }

    }

    @Override
    public PageResult<CmsContentDO> getContentPageByQuery(PageParam page, LambdaQueryWrapper<CmsContentDO> query) {
        return contentMapper.selectPage(page, query);
    }

    @Override
    public boolean checkSameTitle(Long siteId, Long catalogId, Long contentId, String title) {
        CmsSiteDO site = this.siteService.getSite(siteId);

        String repeatTitleCheckType = RepeatTitleCheckProperty.getValue(site.getConfigProps());

        LambdaQueryWrapper<CmsContentDO> q = new LambdaQueryWrapper<CmsContentDO>()
                .eq(CmsContentDO::getTitle, title)
                .ne(contentId != null && contentId > 0, CmsContentDO::getId, contentId);

        if (StringUtils.isNotEmpty(repeatTitleCheckType)) {
            if (RepeatTitleCheckProperty.CheckType_Site.equals(repeatTitleCheckType)) {
                q.eq(CmsContentDO::getSiteId, siteId);
                return this.dao().count(q) > 0;
            } else if (RepeatTitleCheckProperty.CheckType_Catalog.equals(repeatTitleCheckType)) {
                q.eq(CmsContentDO::getCatalogId, catalogId);
                return this.dao().count(q) > 0;
            }
        }
        return false;
    }

    @Override
    public Long selectCount(LambdaQueryWrapper<CmsContentDO> queryWrapper) {
        return contentMapper.selectCount(queryWrapper);
    }

    @Override
    public void deleteStaticFiles(CmsContentDO content) {
        if (content.isLinkContent()) {
            return;
        }
        CmsColumnDO catalog = this.catalogService.getCatalog(content.getCatalogId());
        String path = content.getStaticPath();
        if (StringUtils.isEmpty(path)) {
            path = catalog.getClassUrl() + content.getId() + StrUtils.DOT;
        }

        CmsSiteDO site = this.siteService.getSite(content.getSiteId());
        List<CmsPublishPipeDO> publishPipes = this.publishPipeService.getPublishPipeList(site.getId());
        for (CmsPublishPipeDO publishPipe : publishPipes) {
            String siteRoot = SiteUtils.getSiteRoot(site, publishPipe.getCode());
            String filePath = siteRoot + path + site.getStaticSuffix(publishPipe.getCode());
            File file = new File(filePath);
            if (file.exists()) {
                try {
                    FileUtils.delete(file);
                } catch (IOException e) {
                    log.error("Delete file failed: {}", filePath, e);
                }
            }
        }
    }

    @Override
    public void deleteContentsByCatalog(Long catalogId, String ancestors, boolean includeChild, AdminUserRespDTO operator) {
        long pageSize = 100;
        long total = this.dao().lambdaQuery()
                .eq(!includeChild, CmsContentDO::getCatalogId, catalogId)
                .likeRight(includeChild, CmsContentDO::getCatalogAncestors, ancestors)
                .count();

        for (int i = 0; i * pageSize < total; i++) {
            AsyncTaskManager.setTaskProgressInfo((int) (i * pageSize / total),
                    "正在删除栏目下的内容：" + (i * pageSize) + " / " + total);
            this.dao().lambdaQuery()
                    .eq(!includeChild, CmsContentDO::getCatalogId, catalogId)
                    .likeRight(includeChild, CmsContentDO::getCatalogAncestors, ancestors)
                    .page(new Page<>(i, pageSize, false)).getRecords().forEach(content -> {
                        IContentType contentType = ContentCoreUtils.getContentType(content.getContentType());
                        IContent<?> icontent = contentType.loadContent(content);
                        icontent.setOperator(operator);
                        icontent.delete();
                    });
        }
    }

    @Override
    public void moveContent(CmsContentDO cmsContent, CmsColumnDO toCatalog) {
        if (cmsContent.getCatalogId().equals(toCatalog.getId())) {
            log.warn("Cannot move content to source catalog!");
            return;
        }
        if (!toCatalog.getCatalogType().equals(CatalogType_Common.ID)) {
            log.warn("Cannot move content to catalog which type is not common!");
            return;
        }
        IContentType ct = ContentCoreUtils.getContentType(cmsContent.getContentType());
        IContent<?> content = ct.loadContent(cmsContent);
        content.moveTo(toCatalog);
    }

    @Override
    public PageResult<CmsContentDO> selectPage(PageParam pageParam, LambdaQueryWrapper<CmsContentDO> query) {
        return contentMapper.selectPage(pageParam, query);
    }

}