package cn.iocoder.yudao.module.cms.service.content.impl;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.listener.event.*;
import cn.iocoder.yudao.module.cms.mq.producer.CmsElasticProducer;
import cn.iocoder.yudao.module.cms.utils.ContentCoreUtils;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.cms.fixed.dict.ContentOpType;
import cn.iocoder.yudao.module.cms.fixed.ContentStatus;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.IContent;
import cn.iocoder.yudao.module.cms.service.internal.IInternalDataType;
import cn.iocoder.yudao.module.cms.service.internal.InternalURL;
import cn.iocoder.yudao.module.cms.service.property.impl.PublishedContentEditProperty;
import cn.iocoder.yudao.module.cms.service.publish.CmsPublishService;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.utils.*;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 05:06
 **/
@Slf4j
public abstract class AbstractContent<T> implements IContent<T> {

    private CmsContentDO content;

    @Setter
    private T extendEntity;

    private Set<Long> categoryIds;

    private CmsSiteDO site;

    private List<CmsColumnDO> catalogs;

    private CmsSiteService siteService;

    private CmsColumnService catalogService;

    private CmsContentService contentService;

    private CmsPublishService publishService;

    private CmsElasticProducer elasticProducer;

    private Map<String, Object> params;

    private AdminUserRespDTO operator;

    public static String defaultIfBlank(String value, String defaultValue) {
        return StringUtils.isNotBlank(value) ? value : defaultValue;
    }

    @Override
    public AdminUserRespDTO getOperator() {
        return this.operator;
    }

    @Override
    public void setOperator(AdminUserRespDTO operator) {
        this.operator = operator;
    }

    @Override
    public CmsSiteDO getSite() {
        if (this.site == null) {
            this.site = this.getSiteService().getSite(this.getSiteId());
        }
        return this.site;
    }

    @Override
    public Set<Long> getCatalogIds() {
        if (CollUtil.isEmpty(this.categoryIds)) {
            this.categoryIds = this.getContentEntity().getClassifications().stream()
                    .map(CmsClassificationsReqVO::getCategoryId)
                    .collect(Collectors.toSet());
        }
        return this.categoryIds;
    }

    @Override
    public List<CmsColumnDO> getCatalogs() {
        if (CollUtil.isEmpty(this.catalogs)) {
            Map<Long, CmsColumnDO> catalogMap = this.getCatalogService().getCatalogMap(this.getCatalogIds());
            this.catalogs = new ArrayList<>(catalogMap.values());
        }
        return this.catalogs;
    }

    @Override
    public Long getSiteId() {
        return this.getContentEntity().getSiteId();
    }



    @Override
    public String getContentType() {
        return this.getContentEntity().getContentType();
    }

    @Override
    public CmsContentDO getContentEntity() {
        return content;
    }

    @Override
    public void setContentEntity(CmsContentDO content) {
        this.content = content;
    }

    @Override
    public T getExtendEntity() {
        return this.extendEntity;
    }

    @Override
    public boolean hasExtendEntity() {
        return !this.getContentEntity().isLinkContent();
    }

    @Override
    public Long add() {

        checkRedirectUrl();

        Map<Long, CmsColumnDO> catalogMap = validateCatalogAndTitle();

        SpringUtils.publishEvent(new BeforeContentSaveEvent(this, this, true, catalogMap));

        initContentDefaults();

        this.add0();
        this.getContentService().dao().save(this.getContentEntity());
        // 分类关联 & 内容数更新
        this.getCatalogService().handleClassifications(this.getContentEntity().getClassifications(),
                this.getContentEntity().getId(), false);

        ContentLogUtils.addLog(ContentOpType.ADD, this.getContentEntity());
        SpringUtils.publishEvent(new AfterContentSaveEvent(this, this, true, TenantContextHolder.getTenantId()));

        return this.getContentEntity().getId();
    }

    protected abstract void add0();

    @Override
    public Long save() {
        checkLock();
        checkRedirectUrl();

        Map<Long, CmsColumnDO> catalogMap = validateCatalogAndTitle();

        if (ContentStatus.isPublished(content.getStatus())) {
            boolean editPublishedContent = PublishedContentEditProperty.getValue(this.getSite().getConfigProps());
            if (!editPublishedContent) {
                throw exception(CANNOT_EDIT_PUBLISHED_CONTENT);
            }
        }

        SpringUtils.publishEvent(new BeforeContentSaveEvent(this, this, false, catalogMap));
        if (ContentStatus.isToPublishOrPublished(content.getStatus())) {
            content.setStatus(ContentStatus.EDITING);
        }

        this.save0();
        contentService.dao().updateById(this.getContentEntity());
        // 信息分配到栏目
        this.getCatalogService().handleClassifications(this.getContentEntity().getClassifications(),
                this.getContentEntity().getId(), true);

        ContentLogUtils.addLog(ContentOpType.UPDATE, this.getContentEntity());
        SpringUtils.publishEvent(new AfterContentSaveEvent(this, this, false, TenantContextHolder.getTenantId()));

        return this.getContentEntity().getId();
    }

    protected abstract void save0();

    private Map<Long, CmsColumnDO> validateCatalogAndTitle() {
        Set<Long> categoryIds = extractCategoryIds();
        Map<Long, CmsColumnDO> catalogMap = validateAndFetchCatalogs(categoryIds);
        checkTitleDuplicate(catalogMap);
        return catalogMap;
    }

    private Set<Long> extractCategoryIds() {
        return getContentEntity().getClassifications().stream()
                .map(CmsClassificationsReqVO::getCategoryId)
                .collect(Collectors.toSet());
    }

    private Map<Long, CmsColumnDO> validateAndFetchCatalogs(Set<Long> categoryIds) {
        Map<Long, CmsColumnDO> catalogMap = getCatalogService().getCatalogMap(categoryIds);
        Set<Long> foundIds = catalogMap.keySet();

        List<Long> notFound = categoryIds.stream()
                .filter(id -> !foundIds.contains(id))
                .toList();

        if (CollUtil.isNotEmpty(notFound)) {
            throw exception(COLUMN_MANAGER_NOT_EXISTS, notFound.toString());
        }
        return catalogMap;
    }

    private void checkTitleDuplicate(Map<Long, CmsColumnDO> catalogMap) {
        for (CmsColumnDO catalog : catalogMap.values()) {
            if (getContentService().checkSameTitle(
                    catalog.getSiteId(),
                    catalog.getId(),
                    getContentEntity().getId(),
                    getContentEntity().getTitle())) {
                throw exception(CONTENT_TITLE_REPEATED);
            }
        }
    }

    private void initContentDefaults() {

        content.setDeptId(Optional.ofNullable(this.getOperator().getDeptId()).orElse(0L));
        content.setContentType(this.getContentType());
        content.setStatus(ContentStatus.DRAFT);
        content.setSortFlag(SortUtils.getDefaultSortValue());
        content.setIsLock(YesOrNo.NO);

        content.setSeoTitle(defaultIfBlank(content.getSeoTitle(), content.getTitle()));
        content.setSeoDescription(defaultIfBlank(content.getSeoDescription(), content.getSummary()));
        if (content.getKeywords() != null && content.getKeywords().length > 0) {
            content.setSeoKeywords(defaultIfBlank(content.getSeoKeywords(), String.join(",", content.getKeywords())));
        }

        if (content.getLinkFlag() == null) {
            content.setLinkFlag(YesOrNo.NO);
        }

        if (content.getCopyType() == null) {
            content.setCopyType(ContentCopyType.NONE);
        }
        // 将正文的第一张图片设置为封面图
        if(CollUtil.isNotEmpty(content.getImages())) {

        }

    }

    void checkLock() {
        boolean lockContent = content.isLock() && StringUtils.isNotEmpty(content.getLockUser())
                && !content.getLockUser().equals(this.getOperatorUName());
        if (lockContent) {
            throw exception(CONTENT_LOCKED, content.getLockUser());
        }
    }

    void checkRedirectUrl() {
        if (content.isLinkContent()) {
            // 校验redirectUrl是否是内部链接且非链接数据
            InternalURL internalURL = InternalUrlUtils.parseInternalUrl(content.getRedirectUrl());
            if (Objects.nonNull(internalURL)) {
                IInternalDataType idt = ContentCoreUtils.getInternalDataType(internalURL.getType());
                if (idt.isLinkData(internalURL.getId())) {
                    throw exception(DENY_LINK_TO_LINK_INTERNAL_DATA);
                }
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete() {
        this.checkLock();
        String status = this.getContentEntity().getStatus();
        if (ContentStatus.isPublished(status)) {
            List<CmsColumnDO> catalogs = this.getCatalogs();
            // 已发布内容删除静态页面
            this.getContentService().deleteStaticFiles(this.getContentEntity(), catalogs);
        }
        // 删除到备份表
        this.getContentService().dao().deleteByIdAndBackup(this.getContentEntity());
        this.delete0();
        // 直接删除站内映射内容
        this.getContentService().dao().remove(new LambdaQueryWrapper<CmsContentDO>()
                .eq(CmsContentDO::getCopyType, ContentCopyType.Mapping)
                .eq(CmsContentDO::getCopyId, this.getContentEntity().getId()));
        // 栏目内容数-1
        Set<Long> categoryIds = this.getCatalogService().getCategoryIdsByClassifications(this.getContentEntity().getId());
        this.getCatalogService().changeContentCount(categoryIds, -1);
        ContentLogUtils.addLog(ContentOpType.DELETE, this.getContentEntity());
        SpringUtils.publishEvent(new AfterContentDeleteEvent(this, this, TenantContextHolder.getTenantId()));
        getElasticProducer().sendAfterContentDeleteMessage(content.getSiteId(), content.getId());
    }

    protected abstract void delete0();

    @Override
    public boolean publish() {
        checkLock();
        boolean update = false;
        if (content.getPublishDate() == null) {
            content.setPublishDate(LocalDateTime.now());
            update = true;
        } else if (content.getPublishDate().isAfter(LocalDateTime.now())
                && ContentStatus.isToPublish(content.getStatus())) {
            return false; // 待发布内容并且指定了发布时间的未到发布时间直接跳过
        }
        if (!ContentStatus.isPublished(content.getStatus())) {
            content.setStatus(ContentStatus.PUBLISHED);
            update = true;
        }
        if (update) {
            this.getContentService().dao().updateById(content);
            ContentLogUtils.addLog(ContentOpType.PUBLISH, this.getContentEntity());
        }
        // 静态化
        this.getPublishService().asyncPublishContent(this);
        return true;
    }

    @Override
    public void copyTo(CmsColumnDO toCatalog, Integer copyType) {
        checkLock();
        if (this.getContentService().checkSameTitle(toCatalog.getSiteId(), toCatalog.getId(), null,
                this.getContentEntity().getTitle())) {
            throw exception(CONTENT_TITLE_REPEATED);
        }

        CmsContentDO newContent = new CmsContentDO();
        BeanUtils.copyProperties(this.getContentEntity(), newContent,
                "contentId", "siteId", "template", "staticPath", "topFlag", "topDate", "isLock", "lockUser");

        newContent.setId(IdUtils.getSnowflakeId());
        newContent.setSiteId(toCatalog.getSiteId());
        newContent.setSortFlag(SortUtils.getDefaultSortValue());
        newContent.setCopyType(copyType);
        if (content.getCopyId() > 0 && ContentCopyType.isMapping(content.getCopyType())) {
            newContent.setCopyId(content.getCopyId()); // 映射内容溯源
        } else {
            newContent.setCopyId(content.getId());
        }
        if (ContentCopyType.isIndependence(copyType)) {
            newContent.setStatus(ContentStatus.DRAFT);
            newContent.setPublishDate(null);
            newContent.setOfflineDate(null);
        }
        this.getContentService().dao().save(newContent);
        copyTo0(newContent, copyType);
        // 栏目内容数
        CmsClassificationsReqVO classification = new CmsClassificationsReqVO();
        classification.setCategoryId(toCatalog.getId());
        classification.setCategoryName(toCatalog.getName());

        this.getCatalogService().handleClassifications(List.of(classification), newContent.getId(), false);

        SpringUtils.publishEvent(new AfterContentCopyEvent(this, this.getContentEntity(), newContent, toCatalog));


    }

    protected abstract void copyTo0(CmsContentDO newContent, Integer copyType);

    @Override
    public void moveTo(CmsColumnDO fromCatalog, CmsColumnDO toCatalog) {
        checkLock();
        if (this.getContentService().checkSameTitle(toCatalog.getSiteId(), toCatalog.getId(), null,
                this.getContentEntity().getTitle())) {
            throw exception(CONTENT_TITLE_REPEATED);
        }
        // 重置内容信息
        content.setSiteId(toCatalog.getSiteId());
        content.setSortFlag(SortUtils.getDefaultSortValue());
        content.setTopFlag(0L);
        content.setPublishPipe(null);
        content.setPublishPipeProps(null);
        // 重置发布状态
        content.setStatus(ContentStatus.DRAFT);
        this.getContentService().dao().updateById(content);
        // 目标栏目内容数量+
        this.getCatalogService().addClassificationsByCategoryId(content.getId(), toCatalog);
        // 源栏目内容数量-
        this.getCatalogService().deleteClassificationsByCategoryId(content.getId(), fromCatalog.getId());
        this.moveTo0();
    }

    protected abstract void moveTo0();

    @Override
    public void setTop(LocalDateTime topEndTime) {
        content.setTopFlag(Instant.now().toEpochMilli());
        content.setTopDate(topEndTime);
        updateAndRepublish(ContentOpType.TOP);
    }

    @Override
    public void cancelTop() {
        if (content.getTopFlag() <= 0L) return;

        content.setTopFlag(0L);
        content.setTopDate(null);
        updateAndRepublish(ContentOpType.CANCEL_TOP);
    }

    private void updateAndRepublish(String opType) {
        this.getContentService().dao().updateById(content);

        if (ContentStatus.isPublished(this.getContentEntity().getStatus())) {
            this.getPublishService().publishContent(content.getSiteId(), List.of(content.getId()), null, null);
        }

        ContentLogUtils.addLog(opType, this.getContentEntity());
    }

    @Override
    public void sort(Long targetContentId) {
        //if (targetContentId.equals(this.getContentEntity().getId())) {
        //    return;
        //}
        //checkLock();
        //CmsContentDO next = this.getContentService().dao().getById(targetContentId);
        //if (next.getTopFlag() > 0 && this.getContentEntity().getTopFlag() == 0) {
        //    this.content.setTopFlag(next.getTopFlag() + 1); // 非置顶内容排到置顶内容前需要置顶
        //} else if (this.getContentEntity().getTopFlag() > 0 && next.getTopFlag() == 0) {
        //    this.content.setTopFlag(0L); // 置顶内容排到非置顶内容前取消置顶
        //    this.content.setTopDate(null);
        //}
        //LambdaQueryWrapper<CmsContentDO> q = new LambdaQueryWrapper<CmsContentDO>()
        //        .eq(CmsContentDO::getCatalogId, next.getCatalogId())
        //        .gt(CmsContentDO::getSortFlag, next.getSortFlag())
        //        .orderByAsc(CmsContentDO::getSortFlag)
        //        .last("limit 1");
        //CmsContentDO prev = this.getContentService().dao().getOne(q);
        //if (prev == null) {
        //    this.content.setSortFlag(SortUtils.getDefaultSortValue());
        //} else {
        //    this.content.setSortFlag((next.getSortFlag() + prev.getSortFlag()) / 2);
        //}
        //this.getContentService().dao().updateById(content);
        //ContentLogUtils.addLog(ContentOpType.SORT, this.getContentEntity());
    }

    @Override
    public void offline() {
        String status = this.getContentEntity().getStatus();
        if (!ContentStatus.isOffline(status)) {
            this.getContentEntity().setStatus(ContentStatus.OFFLINE);
            this.getContentService().dao().updateById(this.getContentEntity());
        }
        if (ContentStatus.isPublished(status)) {
            List<CmsColumnDO> catalogs = this.getCatalogs();
            // 已发布内容删除静态页面
            this.getContentService().deleteStaticFiles(this.getContentEntity(), catalogs);
            // 重新发布内容所在栏目和父级栏目(需手动更新)
            //Set<String> parentListStrs = catalogs.stream()
            //        .map(CmsColumnDO::getParentList).collect(Collectors.toSet());
            //
            //Set<Long> catalogIds = CatalogUtils.parseAncestorIds(parentListStrs);
            //
            //this.getPublishService().publishCatalog(catalogIds, false, false, null);

        }
        ContentLogUtils.addLog(ContentOpType.OFFLINE, this.getContentEntity());
        SpringUtils.publishEvent(new AfterContentOfflineEvent(this, this, TenantContextHolder.getTenantId()));
        getElasticProducer().sendAfterContentOfflineMessage(content.getSiteId(), content.getId());
    }

    @Override
    public void toPublish() {
        if (!ContentStatus.isToPublish(this.getContentEntity().getStatus())) {
            this.getContentEntity().setStatus(ContentStatus.TO_PUBLISHED);
            this.getContentService().dao().updateById(this.getContentEntity());
        }
        ContentLogUtils.addLog(ContentOpType.TO_PUBLISH, this.getContentEntity());
        SpringUtils.publishEvent(new AfterContentToPublishEvent(this, this, TenantContextHolder.getTenantId()));
    }

    @Override
    public void archive() {
        // TODO 归档
    }

    @Override
    public String getFullText() {
        StringBuilder sb = new StringBuilder();
        sb.append(this.content.getTitle());
        if (StringUtils.isNotEmpty(this.content.getSubTitle())) {
            sb.append(StringUtils.SPACE).append(this.content.getSubTitle());
        }
        if (StringUtils.isNotEmpty(this.content.getShortTitle())) {
            sb.append(StringUtils.SPACE).append(this.content.getShortTitle());
        }
        if (StrUtils.isNotEmpty(this.content.getKeywords())) {
            sb.append(StringUtils.SPACE).append(StringUtils.join(this.content.getKeywords(), StringUtils.SPACE));
        }
        if (StrUtils.isNotEmpty(this.content.getTags())) {
            sb.append(StringUtils.SPACE).append(StringUtils.join(this.content.getTags(), StringUtils.SPACE));
        }
        return sb.toString();
    }

    @Override
    public Map<String, Object> getParams() {
        if (this.params == null) {
            this.params = new HashMap<>();
        }
        return this.params;
    }

    @Override
    public void setParams(Map<String, Object> params) {
        this.params = params;
    }

    ;

    public CmsSiteService getSiteService() {
        if (this.siteService == null) {
            this.siteService = SpringUtils.getBean(CmsSiteService.class);
        }
        return this.siteService;
    }

    public CmsColumnService getCatalogService() {
        if (this.catalogService == null) {
            this.catalogService = SpringUtils.getBean(CmsColumnService.class);
        }
        return this.catalogService;
    }

    public CmsContentService getContentService() {
        if (this.contentService == null) {
            this.contentService = SpringUtils.getBean(CmsContentService.class);
        }
        return this.contentService;
    }

    public CmsPublishService getPublishService() {
        if (this.publishService == null) {
            this.publishService = SpringUtils.getBean(CmsPublishService.class);
        }
        return this.publishService;
    }

    public CmsElasticProducer getElasticProducer() {
        if (this.elasticProducer == null) {
            this.elasticProducer = SpringUtils.getBean(CmsElasticProducer.class);
        }
        return this.elasticProducer;
    }
}
