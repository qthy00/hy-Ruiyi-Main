package cn.iocoder.yudao.module.cms.service.content;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.BCmsContent;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsQuestionAssignDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.BCmsContentMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsQuestionAssignMapper;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.cms.fixed.ContentStatus;
import cn.iocoder.yudao.module.cms.fixed.dict.ContentOpType;
import cn.iocoder.yudao.module.cms.utils.*;
import cn.iocoder.yudao.module.member.utils.VoteCounter;
import cn.iocoder.yudao.module.system.async.AsyncTask;
import cn.iocoder.yudao.module.system.fixed.BackendContext;
import cn.iocoder.yudao.module.cms.dal.dao.CmsContentDAO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.publishPipe.CmsPublishPipeDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import cn.iocoder.yudao.module.cms.publish.IContentPathRule;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.column.impl.CatalogType_Common;
import cn.iocoder.yudao.module.cms.service.internal.IInternalDataType;
import cn.iocoder.yudao.module.cms.service.internal.impl.InternalDataType_Content;
import cn.iocoder.yudao.module.cms.service.property.impl.RepeatTitleCheckProperty;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentMapper;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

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

    private final BCmsContentMapper backupMapper;

    private final CmsSiteService siteService;

    private final CmsColumnService catalogService;

    private final CmsPublishPipeService publishPipeService;

    private final CmsQuestionAssignMapper questionAssignMapper;

    private final AsyncTaskManager asyncTaskManager;

    private final Map<String, DeleteProgressVO> progressMap = new ConcurrentHashMap<>();


    @Override
    public CmsContentDAO dao() {
        return new CmsContentDAO(contentMapper, backupMapper);
    }

    @Override
    public AsyncTask addContent(IContent<?> content) {
        AsyncTask task = new AsyncTask() {

            @Override
            public void run0() {
                addContent0(content);
            }
        };
        task.setType("AddContent-" + content.getContentEntity().getId());
        asyncTaskManager.execute(task);
        return task;
    }

    public void addContent0(IContent<?> content) {
        content.add();
        AsyncTaskManager.setTaskPercent(100);
    }

    @Override
    public AsyncTask saveContent(IContent<?> content) {
        AsyncTask task = new AsyncTask() {

            @Override
            public void run0() {
                saveContent0(content);
            }
        };
        task.setType("SaveContent-" + content.getContentEntity().getId());
        asyncTaskManager.execute(task);
        return task;
    }

    public void saveContent0(IContent<?> content) {
        content.save();
        AsyncTaskManager.setTaskPercent(100);
    }

    @Async
    @Override
    @Transactional
    public void deleteContent(String taskId, List<Long> ids, AdminUserRespDTO operator) {
        if (CollUtil.isEmpty(ids)) return;

        int total = ids.size();
        DeleteProgressVO progress = new DeleteProgressVO();
        progress.setTotal(total);
        progress.setProgressInfo("正在删除内容：[0/" + total + "]");
        progressMap.put(taskId, progress);

        List<Long> deleted = new ArrayList<>();
        List<Long> failed = new ArrayList<>();

        List<CmsContentDO> contentList = contentMapper.selectByIds(ids);
        Set<Long> foundIds = contentList.stream().map(CmsContentDO::getId).collect(Collectors.toSet());
        List<Long> notFound = new ArrayList<>(ids.stream().filter(id -> !foundIds.contains(id)).toList());

        int processed = 0;

        // 批量删除
        // 按内容类型分组
        Map<String, List<CmsContentDO>> typeMap = contentList.stream()
                .collect(Collectors.groupingBy(CmsContentDO::getContentType));
        for (Map.Entry<String, List<CmsContentDO>> entry : typeMap.entrySet()) {
            String contentType = entry.getKey();
            List<CmsContentDO> contents = entry.getValue();

            try {
                IContentType type = ContentCoreUtils.getContentType(contentType);
                List<IContent<?>> contentEntities = type.loadContentList(contents, operator);
                // 批量删除
                type.deleteBatch(contentEntities);
                // 成功的添加到 deleted 列表
                deleted.addAll(contents.stream().map(CmsContentDO::getId).toList());

            } catch (Exception e) {
                log.error("批量删除内容类型 [{}] 失败：{}", contentType, e.getMessage(), e);
                failed.addAll(contents.stream().map(CmsContentDO::getId).toList());
            }
            processed += contents.size();
            progress.updateProgress(processed, "正在删除内容：" + processed + "/" + total, deleted, notFound, failed);
        }
        // 更新栏目内容数据
        List<CmsQuestionAssignDO> list = questionAssignMapper.selectList(CmsQuestionAssignDO::getInfoId, ids);
        Map<Long, Integer> catalogContentDecr = list.stream()
                .collect(Collectors.groupingBy(
                        CmsQuestionAssignDO::getCategoryId,
                        Collectors.collectingAndThen(
                                Collectors.counting(),
                                count -> -count.intValue()
                        )
                ));
        catalogContentDecr.forEach(this.catalogService::changeContentCount);
        progress.updateProgress(processed, "删除完毕，正在更新栏目内容数量", deleted, notFound, failed);
        //for (CmsContentDO content : contentList) {
        //    processed++;
        //
        //    try {
        //        if (ContentStatus.canDelete(content.getStatus())) {
        //            IContentType type = ContentCoreUtils.getContentType(content.getContentType());
        //            IContent<?> contentEntity = type.loadContent(content);
        //            contentEntity.setOperator(operator);
        //            contentEntity.delete();
        //            deleted.add(content.getId());
        //        } else {
        //            failed.add(content.getId());
        //        }
        //    } catch (Exception e) {
        //        log.error("删除内容失败：{}", e.getMessage(), e);
        //        failed.add(content.getId());
        //    }
        //    String info = String.format("正在删除内容：[%s/%s]", processed, total);
        //    progress.updateProgress(processed, info, deleted, notFound, failed);
        //}
        progress.setCompleted(true);
    }


    @Override
    public CmsContentDO getContent(Long id) {
        CmsContentDO contentDO = contentMapper.selectById(id);
        if (Objects.isNull(contentDO)) {
            throw exception(DATA_NOT_FOUND_BY_ID, "contentId", id);
        }
        return contentDO;
    }


    @Override
    public PageResult<CmsContentDO> getContentPage(CmsContentPageReqVO pageReqVO) {
        PageResult<CmsContentDO> pageResult = contentMapper.selectPage(pageReqVO);
        List<CmsContentDO> distinctList = pageResult.getList().stream()
                .filter(Objects::nonNull)
                .collect(Collectors.collectingAndThen(
                        Collectors.toMap(CmsContentDO::getId, Function.identity(), (a, b) -> a),
                        map -> new ArrayList<>(map.values())
                ));
        return new PageResult<>(distinctList, pageResult.getTotal());
    }



    @Override
    public String getContentLink(CmsContentDO content, int pageIndex, String publishPipeCode, boolean isPreview, Long catalogId) {
        if (content.isLinkContent()) {
            return InternalUrlUtils.getActualUrl(content.getRedirectUrl(), publishPipeCode, isPreview);
        }
        if (isPreview) {
            String previewPath = IInternalDataType.getPreviewPath(InternalDataType_Content.ID, content.getId(),
                    publishPipeCode, pageIndex);
            return BackendContext.getValue() + previewPath;
        }
        CmsSiteDO site = siteService.getSite(content.getSiteId());
        CmsColumnDO catalog = catalogService.getCatalog(catalogId);
        if (catalog.isStaticize()) {
            String contentPath = content.getStaticPath();
            if (StringUtils.isEmpty(contentPath)) {
                IContentPathRule rule = ContentCoreUtils.getContentPathRule(catalog.getDetailNameRule());
                String path = Objects.isNull(rule) ? catalog.getClassUrl() : rule.getDirectory(site, catalog, content);
                contentPath = path + content.getId() + "." + site.getStaticSuffix(publishPipeCode);
            } else if (!contentPath.contains(".")) {
                contentPath = contentPath + "." + site.getStaticSuffix(publishPipeCode);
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
    public PageResult<CmsContentDO> getContentPageByQuery(PageParam page, MPJLambdaWrapper<CmsContentDO> query) {
        return contentMapper.selectPage(page, query);
    }

    @Override
    public List<CmsContentDO> getContentListByQuery(MPJLambdaWrapper<CmsContentDO> query) {
        return contentMapper.selectList(query);
    }

    @Override
    public Long getContentCountByQuery(MPJLambdaWrapper<CmsContentDO> query) {
        return contentMapper.selectCount(query);
    }


    @Override
    public List<CmsContentDO> selectListByQuery(LambdaQueryWrapper<CmsContentDO> query) {
        return contentMapper.selectList(query);
    }

    @Override
    public boolean checkSameTitle(Long siteId, Long catalogId, Long contentId, String title) {
        CmsSiteDO site = this.siteService.getSite(siteId);

        String repeatTitleCheckType = RepeatTitleCheckProperty.getValue(site.getConfigProps());

        MPJLambdaWrapper<CmsContentDO> q = new MPJLambdaWrapper<CmsContentDO>()
                .eq(CmsContentDO::getTitle, title)
                .ne(IdUtils.validate(contentId), CmsContentDO::getId, contentId);

        if (StringUtils.isNotEmpty(repeatTitleCheckType)) {
            if (RepeatTitleCheckProperty.CheckType_Site.equals(repeatTitleCheckType)) {
                q.eq(CmsContentDO::getSiteId, siteId);
            } else if (RepeatTitleCheckProperty.CheckType_Catalog.equals(repeatTitleCheckType)) {
                q.leftJoin(CmsQuestionAssignDO.class, CmsQuestionAssignDO::getInfoId, CmsContentDO::getId)
                        .eq(CmsQuestionAssignDO::getCategoryId, catalogId);
            }
            return contentMapper.selectCount(q) > 0;
        }

        return false;
    }

    @Override
    public Long selectCount(LambdaQueryWrapper<CmsContentDO> queryWrapper) {
        return contentMapper.selectCount(queryWrapper);
    }

    @Override
    public void deleteStaticFiles(CmsContentDO content, List<CmsColumnDO> catalogs) {
        if (content == null || content.getSiteId() == null || content.isLinkContent() || catalogs.isEmpty()) {
            return ;
        }
        CmsSiteDO site = this.siteService.getSite(content.getSiteId());
        // 提前查询发布管道列表
        List<CmsPublishPipeDO> publishPipes = this.publishPipeService.getPublishPipeList(site.getId());
        if (publishPipes.isEmpty()) {
            return;
        }

        boolean hasMultipleCatalogs = catalogs.size() > 1;
        String contentStaticPath = content.getStaticPath();
        boolean hasFileExtension = false;

        if(StringUtils.isNotBlank(contentStaticPath)){
            int slashIndex = contentStaticPath.lastIndexOf('/');
            int dotIndex = contentStaticPath.lastIndexOf('.');
            hasFileExtension = dotIndex > slashIndex;
        }

        for (CmsColumnDO catalog : catalogs) {

            String basePath = buildBasePath(content, catalog, site, hasMultipleCatalogs);
            if (basePath == null) {
                continue;
            }

            for (CmsPublishPipeDO publishPipe : publishPipes) {
                String filePath = buildFilePath(site, publishPipe, basePath, hasFileExtension);
                File file = new File(filePath);
                if (file.exists()) {
                    try {
                        FileUtils.delete(file);
                    } catch (IOException e) {
                        log.error("Failed to delete file for contentId: {}, catalogId: {}, path: {}",
                                content.getId(), catalog.getId(), filePath, e);
                    }
                }
            }
        }
    }

    private String buildBasePath(CmsContentDO content, CmsColumnDO catalog, CmsSiteDO site, boolean hasMultipleCatalogs) {
        String contentStaticPath = content.getStaticPath();
        if (StringUtils.isBlank(contentStaticPath)) {
            String name = content.getId().toString();
            if (hasMultipleCatalogs) {
                name = safeAlias(catalog) + name;
            }
            return ContentCoreUtils.getContentStaticPath(site, catalog, content) + name;
        } else if (hasMultipleCatalogs) {
            int index = contentStaticPath.lastIndexOf('/');
            String filename = index >= 0 ? contentStaticPath.substring(index + 1) : contentStaticPath;
            return safeAlias(catalog) + filename;
        }
        return contentStaticPath;
    }

    private String buildFilePath(CmsSiteDO site, CmsPublishPipeDO publishPipe, String basePath, boolean hasFileExtension) {
        String siteRoot = SiteUtils.getSiteRoot(site, publishPipe.getCode());
        String suffix = site.getStaticSuffix(publishPipe.getCode());
        return hasFileExtension ? siteRoot + basePath : siteRoot + basePath + StrUtils.DOT + suffix;
    }

    private String safeAlias(CmsColumnDO catalog) {
        return catalog != null && catalog.getAlias() != null ? catalog.getAlias() : "";
    }

    @Override
    public void deleteContentsByCatalog(Long catalogId, String ancestors, boolean includeChild, AdminUserRespDTO operator) {
        int pageSize = 100;

        MPJLambdaWrapper<CmsContentDO> q = new MPJLambdaWrapper<CmsContentDO>()
                .leftJoin(CmsQuestionAssignDO.class, CmsQuestionAssignDO::getInfoId, CmsContentDO::getId)
                .eq(CmsQuestionAssignDO::getCategoryId, catalogId);

        long total = this.contentMapper.selectCount(q);

        for (int i = 0; (long) i * pageSize < total; i++) {
            AsyncTaskManager.setTaskProgressInfo((int) (i * pageSize / total),
                    "正在删除栏目下的内容：" + (i * pageSize) + " / " + total);

            PageParam pageParam = new PageParam().setPageNo(i + 1).setPageSize(pageSize);
            PageResult<CmsContentDO> pageResult = this.getContentPageByQuery(pageParam, q);

            Map<String, List<CmsContentDO>> typeMap = pageResult.getList().stream()
                    .collect(Collectors.groupingBy(CmsContentDO::getContentType));
            for (Map.Entry<String, List<CmsContentDO>> entry : typeMap.entrySet()) {
                String contentType = entry.getKey();
                List<CmsContentDO> contents = entry.getValue();

                try {
                    IContentType type = ContentCoreUtils.getContentType(contentType);
                    List<IContent<?>> contentEntities = type.loadContentList(contents, operator);
                    // 批量删除
                    type.deleteBatch(contentEntities);
                } catch (Exception e) {
                    log.error("批量删除内容类型 [{}] 失败：{}", contentType, e.getMessage(), e);
                }
            }
        }
        questionAssignMapper.delete(CmsQuestionAssignDO::getCategoryId, catalogId);

    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void move(OpContentReqVO reqVO) {
        List<Long> contentIds = reqVO.getIds();
        if(contentIds.isEmpty()) return;

        if (reqVO.getCatalogId().equals(reqVO.getFromCatalogId())) {
            log.warn("不能向源栏目移动!");
            return;
        }

        CmsColumnDO catalog = this.catalogService.getCatalog(reqVO.getCatalogId());
        if (Objects.isNull(catalog)) {
            throw exception(DATA_NOT_FOUND_BY_ID, "catalogId", reqVO.getCatalogId());
        }
        CmsColumnDO sourceCatalog = this.catalogService.getCatalog(reqVO.getFromCatalogId());
        if (Objects.isNull(sourceCatalog)) {
            throw exception(DATA_NOT_FOUND_BY_ID, "catalogId", reqVO.getFromCatalogId());
        }

        List<CmsContentDO> contentList = contentMapper.selectByIds(contentIds);
        // 校验是否存在未查询到的内容
        validateContentExistence(contentIds, contentList);

        for (CmsContentDO content : contentList) {
            moveContent(content, sourceCatalog, catalog, reqVO.getOperator());
        }
    }

    @Override
    public void moveContent(CmsContentDO cmsContent, CmsColumnDO fromCatalog,
                            CmsColumnDO toCatalog,AdminUserRespDTO operator) {
        if (!toCatalog.getCatalogType().equals(CatalogType_Common.ID)) {
            log.warn("不能向非Common类型的栏目移动!");
            return;
        }

        IContentType ct = ContentCoreUtils.getContentType(cmsContent.getContentType());
        IContent<?> content = ct.loadContent(cmsContent);
        content.setOperator(operator);
        content.moveTo(fromCatalog, toCatalog);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void copy(OpContentReqVO reqVO) {
        List<Long> contentIds = reqVO.getIds();

        List<CmsContentDO> contentList = contentMapper.selectByIds(contentIds);
        // 校验是否存在未查询到的内容
        validateContentExistence(contentIds, contentList);

        Set<Long> foundIds = contentList.stream()
                .map(CmsContentDO::getId)
                .collect(Collectors.toSet());

        // 获取目标栏目
        Map<Long, CmsColumnDO> catalogMap = catalogService.getCatalogMap(new HashSet<>(reqVO.getCatalogIds()));

        if(ContentCopyType.isLink(reqVO.getCopyType())){
            doLinkCopy(foundIds, catalogMap.values());
        }else{
            doEntityCopy(contentList, catalogMap.values(), reqVO);
        }

    }

    private void doEntityCopy(List<CmsContentDO> contentList, Collection<CmsColumnDO> catalogs, OpContentReqVO reqVO) {
        for (CmsContentDO cmsContent : contentList) {
            for (CmsColumnDO catalog : catalogs) {
                if (!CatalogType_Common.ID.equals(catalog.getCatalogType())) {
                    continue; // 非普通栏目不支持实体复制
                }

                IContentType ct = ContentCoreUtils.getContentType(cmsContent.getContentType());
                IContent<?> content = ct.loadContent(cmsContent);
                content.setOperator(reqVO.getOperator());
                content.copyTo(catalog, reqVO.getCopyType());
            }
        }
    }

    private void doLinkCopy(Set<Long> contentIds, Collection<CmsColumnDO> catalogs) {
        List<CmsQuestionAssignDO> insertList = new ArrayList<>();
        for (Long contentId : contentIds) {
            for (CmsColumnDO catalog : catalogs) {
                CmsQuestionAssignDO assign = new CmsQuestionAssignDO();
                assign.setInfoId(contentId);
                assign.setCategoryId(catalog.getId());
                assign.setCategoryName(catalog.getName());
                insertList.add(assign);
            }
        }
        questionAssignMapper.insertBatch(insertList);
    }

    private void validateContentExistence(List<Long> requestedIds, List<CmsContentDO> foundList) {
        Set<Long> foundIds = foundList.stream()
                .map(CmsContentDO::getId)
                .collect(Collectors.toSet());

        String notFound = requestedIds.stream()
                .filter(id -> !foundIds.contains(id))
                .map(String::valueOf)
                .collect(Collectors.joining(","));

        if (StringUtils.isNotBlank(notFound)) {
            throw exception(DATA_NOT_FOUND_BY_ID, "contentId", notFound);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setTop(OpContentReqVO reqVO) {
        List<CmsContentDO> contents = this.dao().listByIds(reqVO.getIds());
        Map<String, List<CmsContentDO>> map = contents.stream().collect(Collectors.groupingBy(CmsContentDO::getContentType));
        for (String  contentType : map.keySet()) {
            IContentType ct = ContentCoreUtils.getContentType(contentType);
            List<IContent<?>> iContents = ct.loadContentList(map.get(contentType), reqVO.getOperator());

            for (IContent<?> content : iContents) {
                content.setTop(reqVO.getTopEndTime());
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelTop(OpContentReqVO reqVO) {
        List<CmsContentDO> contents = this.dao().listByIds(reqVO.getIds());
        Map<String, List<CmsContentDO>> map = contents.stream().collect(Collectors.groupingBy(CmsContentDO::getContentType));
        for (String  contentType : map.keySet()) {
            IContentType ct = ContentCoreUtils.getContentType(contentType);
            List<IContent<?>> iContents = ct.loadContentList(map.get(contentType), reqVO.getOperator());

            for (IContent<?> content : iContents) {
                content.cancelTop();
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sort(SortContentReqVO reqVO) {
        CmsContentDO c = this.dao().getById(reqVO.getContentId());
        IContentType ct = ContentCoreUtils.getContentType(c.getContentType());
        IContent<?> content = ct.loadContent(c);
        content.setOperator(reqVO.getOperator());
        content.sort(reqVO.getTargetContentId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void offline(List<Long> ids, AdminUserRespDTO operator) {
        List<CmsContentDO> contents = this.dao().listByIds(ids);
        Map<String, List<CmsContentDO>> map = contents.stream().collect(Collectors.groupingBy(CmsContentDO::getContentType));
        for (String  contentType : map.keySet()) {
            IContentType ct = ContentCoreUtils.getContentType(contentType);
            List<IContent<?>> iContents = ct.loadContentList(map.get(contentType), operator);

            for (IContent<?> content : iContents) {
                content.offline();
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toPublish(List<Long> ids, AdminUserRespDTO operator) {
        List<CmsContentDO> contents = this.dao().listByIds(ids);
        Map<String, List<CmsContentDO>> map = contents.stream().collect(Collectors.groupingBy(CmsContentDO::getContentType));
        for (String  contentType : map.keySet()) {
            IContentType ct = ContentCoreUtils.getContentType(contentType);
            List<IContent<?>> iContents = ct.loadContentList(map.get(contentType), operator);

            for (IContent<?> content : iContents) {
                content.toPublish();
            }
        }
    }

    @Override
    public void lock(Long contentId, String operator) {
        CmsContentDO content = this.dao().getById(contentId);
        if (Objects.isNull(content)) {
            throw exception(DATA_NOT_FOUND_BY_ID, "contentId", contentId);
        }
        boolean checkLock = content.isLock() && StringUtils.isNotEmpty(content.getLockUser())
                && !StringUtils.equals(content.getLockUser(), operator);
        if (checkLock) {
            throw exception(CONTENT_LOCKED, content.getLockUser());
        }

        content.setIsLock(YesOrNo.YES);
        content.setLockUser(operator);
        this.dao().updateById(content);
        ContentLogUtils.addLog(ContentOpType.LOCK, content);
    }

    @Override
    public void unLock(Long contentId, String operator) {
        CmsContentDO content = this.dao().getById(contentId);
        if (Objects.isNull(content)) {
            throw exception(DATA_NOT_FOUND_BY_ID, "contentId", contentId);
        }
        if (!content.isLock()) {
            return;
        }
        boolean checkOp = StringUtils.isNotEmpty(content.getLockUser())
                && !StringUtils.equals(content.getLockUser(), operator);
        if (checkOp) {
            throw exception(CONTENT_LOCKED, content.getLockUser());
        }
        content.setIsLock(YesOrNo.NO);
        content.setLockUser(StringUtils.EMPTY);
        this.dao().updateById(content);
        ContentLogUtils.addLog(ContentOpType.UNLOCK, content);
    }

    @Override
    public List<CmsContentDO> getRecycleList(List<Long> contentIds) {
        List<BCmsContent> bCmsContents = this.dao().getBackupMapper().selectList(BCmsContent::getId, contentIds);
        return BeanUtils.toBean(bCmsContents, CmsContentDO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recoverContents(List<Long> contentIds, Long userId) {

        LambdaQueryWrapper<BCmsContent> q = new LambdaQueryWrapper<BCmsContent>()
                .in(BCmsContent::getId, contentIds);
        List<BCmsContent> backupContents = this.dao().getBackupByQuery(q);

        for (BCmsContent backupContent : backupContents) {
            IContentType contentType = ContentCoreUtils.getContentType(backupContent.getContentType());
            contentType.recover(backupContent);

        }
        // 更新栏目内容数据
        List<CmsQuestionAssignDO> list = questionAssignMapper.selectList(CmsQuestionAssignDO::getInfoId, contentIds);
        Map<Long, Integer> catalogContentIncr = list.stream()
                .collect(Collectors.groupingBy(
                        CmsQuestionAssignDO::getCategoryId,
                        Collectors.collectingAndThen(
                                Collectors.counting(),
                                Long::intValue
                        )
                ));
        catalogContentIncr.forEach(this.catalogService::changeContentCount);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRecycleContents(List<Long> contentIds) {
        List<BCmsContent> backupContents = this.dao().listBackupContentByContentIds(contentIds, List.of(
                BCmsContent::getId,
                BCmsContent::getContentType
        ));
        // 删除信息
        for (BCmsContent backupContent : backupContents) {
            IContentType contentType = ContentCoreUtils.getContentType(backupContent.getContentType());
            contentType.deleteBackups(backupContent.getId());
        }
        // 删除栏目分配信息
        questionAssignMapper.delete(CmsQuestionAssignDO::getInfoId, contentIds);
    }

    @Override
    public void updateLikeCount(Long dataId, Integer voteType, Integer oldVoteType) {
        CmsContentDO content = getContent(dataId);

        VoteCounter counter = new VoteCounter(content.getLikeCount(), content.getDislikeCount());
        counter.applyVoteChange(oldVoteType, voteType);

        content.setLikeCount(counter.getLikeCount());
        content.setDislikeCount(counter.getDislikeCount());
        contentMapper.updateById(content);
    }

    @Override
    @TenantIgnore
    @Transactional(rollbackFor = Exception.class)
    public void customDeleteContent(String tableName, Long id) {
        if (StringUtils.isEmpty(tableName) || !IdUtils.validate(id)) {
            throw exception(FILE_PATH_PARAM_ERROR, "tableName/id");
        }
        Map<String, Object> map = contentMapper.customGetContent(tableName, id);
        if (ObjectUtils.isEmpty(map)) {
            throw exception(CONTENT_NOT_EXISTS);
        }
        int i = contentMapper.customDeleteContent(tableName, id);
        if (i != 1) {
            throw exception(CONTENT_DELETE_FAIL);
        }
        // 归档
        String jsonString = JsonUtils.toJsonString(map);
        contentMapper.customInsertContent(id, tableName, jsonString);
    }


    @Override
    public DeleteProgressVO getDeleteProgress(String taskId) {
        return progressMap.getOrDefault(taskId, new DeleteProgressVO());
    }

    @Override
    public List<CmsClassificationsRespVO> getClassifications(Long contentId) {
        List<CmsQuestionAssignDO> list = questionAssignMapper.selectList(CmsQuestionAssignDO::getInfoId, contentId);

        return list.stream().map(c -> new CmsClassificationsRespVO()
                        .setCategoryId(c.getCategoryId())
                        .setCategoryName(c.getCategoryName()))
                .toList();
    }


    @Override
    public void test(AdminUserRespDTO user) {

        //List<CmsContentDO> list = contentMapper.selectList(
        //        new LambdaQueryWrapperX<CmsContentDO>()
        //                .ne(CmsContentDO::getContentType, "question")
        //);
        //Set<Long> catalogIds = list.stream().map(CmsContentDO::getCatalogId).collect(Collectors.toSet());
        //Map<Long, CmsColumnDO> catalogMap = catalogService.getCatalogMap(catalogIds);
        //
        //List<CmsQuestionAssignDO> batch  = new ArrayList<>();
        //list.forEach(c -> {
        //    CmsColumnDO catalog = catalogMap.get(c.getCatalogId());
        //    if(catalog != null) {
        //        CmsQuestionAssignDO questionAssign = new CmsQuestionAssignDO();
        //        questionAssign.setInfoId(c.getId());
        //        questionAssign.setCategoryId(c.getCatalogId());
        //        questionAssign.setCategoryName(catalog.getName());
        //        batch.add(questionAssign);
        //    }else{
        //        System.out.println("没有找到栏目: " + c.getCatalogId() + "，信息Id：" + c.getId());
        //    }
        //
        //});
        //
        //System.out.println("批量插入" + batch.size());
        //questionAssignMapper.insertBatch(batch);

        //List<Long> ids = list.stream().map(CmsContentDO::getId).toList();
        //List<CmsQuestionDO> questionList = questionService.dao().list(
        //        new LambdaQueryWrapper<CmsQuestionDO>()
        //        .in(CmsQuestionDO::getContentId, ids));
        //
        //
        //
        //int total = list.size();
        //System.out.println("总共有" + total + "条数据");
        //
        //int total2 = questionList.size();
        //System.out.println("总共有" + total2 + "条数据");
        //
        //
        //Map<Long, List<CmsQuestionDO>> groupedList = questionList.stream()
        //        .collect(Collectors.groupingBy(CmsQuestionDO::getContentId));
        //
        //groupedList.forEach((contentId, examList) -> {
        //    if (examList.size() > 1) {
        //        System.out.println("找到复合题");
        //        //CmsQuestionDO question = examList.getFirst();
        //        //List<CmsExamDO> exams = examMapper.selectCustom(question.getParentQuestion(),  question.getParentSonType());
        //        //
        //        //    CmsExamDO examDO = exams.getFirst();
        //        //    List<CmsClassificationsReqVO> classifications = examMapper.getClassifications(examDO.getId(), "cms_info_exam");
        //        //    questionService.insertClassifications(classifications, question.getContentId(), 1L);
        //
        //    }else{
        //        System.out.println("找到一个 ID："+ examList.getFirst().getId());
        //        CmsQuestionDO question = examList.getFirst();
        //        List<CmsExamDO> exams = examMapper.selectCustom(question.getContent(),  question.getType());
        //
        //
        //            CmsExamDO examDO = exams.getFirst();
        //            List<CmsClassificationsReqVO> classifications = examMapper.getClassifications(examDO.getId(), "cms_info_exam");
        //            questionService.insertClassifications(classifications, question.getContentId(), 1L);
        //
        //    }
        //
        //});







        //groupedList.forEach((parentId, examList) -> {
        //
        //
        //    if (IdUtils.validate(parentId)) {
        //        //    复合题
        //        CmsExamDO examDO = examList.getFirst();
        //        CmsContentDO contentEntity = new CmsContentDO();
        //        contentEntity.setId(IdUtils.getSnowflakeId());
        //        contentEntity.setTitle(examDO.getContent().replaceAll("<[^>]*>", ""));
        //        contentEntity.setCatalogId(examDO.getCategoryId());
        //        contentEntity.setContentType(QuestionContentType.ID);
        //        contentEntity.setSiteId(4L);
        //
        //        List<CmsQuestionDO> questionList = new ArrayList<>();
        //
        //        for (CmsExamDO exam : examList) {
        //            CmsQuestionDO question = new CmsQuestionDO();
        //            question.setId(IdUtils.getSnowflakeId());
        //            question.setContentId(contentEntity.getId());
        //            question.setSiteId(4L);
        //            question.setType(exam.getPattern());
        //            question.setSourceType(exam.getQuestionType());
        //            question.setDifficulty(exam.getDifficulty());
        //            question.setContent(exam.getContent());
        //            question.setAnswer(exam.getAnswer());
        //            question.setAnalysis(exam.getAnalysis());
        //            question.setPoint(exam.getPoint());
        //            question.setOrigin(exam.getOrigin());
        //            question.setNum(exam.getNum());
        //            question.setCorrectNum(exam.getCorrectNum());
        //            question.setParentId(contentEntity.getId());
        //            question.setParentQuestion(exam.getParentQuestion());
        //            question.setParentSonType(exam.getParentSonPattern());
        //            question.setParentSonOrder(exam.getParentSonOrder());
        //
        //            question.setYear(exam.getQuestionYear());
        //
        //            String optionBox = exam.getOptionBox();
        //            if (StringUtils.isNotEmpty(optionBox)) {
        //                Map<String, String> newOption = new HashMap<>();
        //                String[] options = optionBox.split("###");
        //                for (String option : options) {
        //                    String[] split = option.split("．");
        //                    if (split.length == 2) {
        //                        newOption.put(split[0], split[1].trim());
        //                    }
        //                }
        //                question.setOptions(newOption);
        //            }
        //
        //            List<CmsClassificationsReqVO> classifications = examMapper.getClassifications(examDO.getId(), "cms_info_exam");
        //            question.setClassifications(classifications);
        //
        //            questionList.add(question);
        //            examMapper.delete("cms_info_exam",  exam.getId());
        //        }
        //
        //
        //        QuestionContent content = new QuestionContent();
        //        content.setContentEntity(contentEntity);
        //        content.setExtendEntity(questionList);
        //        content.setOperator(user);
        //
        //        this.addContent(content);
        //
        //        System.out.println("添加成功");
        //    } else {
        //        //普通题
        //        for (CmsExamDO exam0 : examList) {
        //            CmsContentDO contentEntity = new CmsContentDO();
        //            contentEntity.setId(IdUtils.getSnowflakeId());
        //            contentEntity.setTitle(exam0.getContent().replaceAll("<[^>]*>", ""));
        //            contentEntity.setCatalogId(exam0.getCategoryId());
        //            contentEntity.setContentType(QuestionContentType.ID);
        //            contentEntity.setSiteId(4L);
        //
        //            List<CmsQuestionDO> questionList = new ArrayList<>();
        //            CmsQuestionDO question = new CmsQuestionDO();
        //            question.setId(IdUtils.getSnowflakeId());
        //            question.setContentId(contentEntity.getId());
        //            question.setSiteId(4L);
        //            question.setType(exam0.getPattern());
        //            question.setSourceType(exam0.getQuestionType());
        //            question.setDifficulty(exam0.getDifficulty());
        //            question.setContent(exam0.getContent());
        //            question.setAnswer(exam0.getAnswer());
        //            question.setAnalysis(exam0.getAnalysis());
        //            question.setPoint(exam0.getPoint());
        //            question.setOrigin(exam0.getOrigin());
        //            question.setNum(exam0.getNum());
        //            question.setCorrectNum(exam0.getCorrectNum());
        //            question.setParentId(parentId);
        //            question.setYear(exam0.getQuestionYear());
        //
        //            List<CmsClassificationsReqVO> classifications = examMapper.getClassifications(exam0.getId(), "cms_info_exam");
        //            question.setClassifications(classifications);
        //
        //            String optionBox = exam0.getOptionBox();
        //            if (StringUtils.isNotEmpty(optionBox)) {
        //                Map<String, String> newOption = new HashMap<>();
        //                String[] options = optionBox.split("###");
        //                for (String option : options) {
        //                    String[] split = option.split("．");
        //                    if (split.length == 2) {
        //                        newOption.put(split[0], split[1].trim());
        //                    }
        //                }
        //                question.setOptions(newOption);
        //            }
        //            examMapper.delete("cms_info_exam",  exam0.getId());
        //            questionList.add(question);
        //            QuestionContent content = new QuestionContent();
        //            content.setContentEntity(contentEntity);
        //            content.setExtendEntity(questionList);
        //            content.setOperator(user);
        //
        //            this.addContent(content);
        //            System.out.println("添加成功");
        //        }
        //    }
        //
        //});
        //

    }



}