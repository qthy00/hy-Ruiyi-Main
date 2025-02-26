package cn.iocoder.yudao.module.cms.service.content;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.module.cms.config.SiteApiUrl;
import cn.iocoder.yudao.module.cms.dal.dao.CmsContentDAO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.publish.IContentPathRule;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.internal.IInternalDataType;
import cn.iocoder.yudao.module.cms.service.internal.impl.InternalDataType_Content;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.utils.ContentCoreUtils;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentMapper;

import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 内容信息 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsContentServiceImpl implements CmsContentService {

    @Resource
    private CmsContentMapper contentMapper;

    @Resource
    private CmsSiteService siteService;

    @Resource
    private CmsColumnService catalogService;

    @Resource
    private CmsContentDAO dao;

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

}