package cn.iocoder.yudao.module.cms.service.column;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.iocoder.yudao.framework.common.exception.ServiceException;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.string.ChineseSpelling;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.cms.controller.admin.column.vo.*;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.publishPipe.vo.CmsPublishPipePropVO;
import cn.iocoder.yudao.module.cms.controller.admin.site.vo.SiteDefaultTemplateDTO;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.CmsSubjectRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.CmsSubjectSimpleRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.CmsSubjectTreeVO;
import cn.iocoder.yudao.module.cms.controller.app.category.vo.AppCmsCatalogListReqVO;
import cn.iocoder.yudao.module.cms.controller.app.category.vo.AppCmsColumnTreeRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.subject.CmsSubjectDO;
import cn.iocoder.yudao.module.cms.dal.mysql.column.CmsColumnMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentAssignMapper;
import cn.iocoder.yudao.module.cms.dal.redis.CatalogMonitoredDAO;
import cn.iocoder.yudao.module.cms.enums.CmsCoreConstants;
import cn.iocoder.yudao.module.cms.listener.event.AfterCatalogDeleteEvent;
import cn.iocoder.yudao.module.cms.listener.event.AfterCatalogSaveEvent;
import cn.iocoder.yudao.module.cms.listener.event.OnCatalogClearEvent;
import cn.iocoder.yudao.module.cms.listener.event.OnCatalogMergeEvent;
import cn.iocoder.yudao.module.cms.mq.producer.CmsElasticProducer;
import cn.iocoder.yudao.module.cms.service.column.impl.CatalogType_Common;
import cn.iocoder.yudao.module.cms.service.column.impl.CatalogType_Link;
import cn.iocoder.yudao.module.cms.service.internal.IInternalDataType;
import cn.iocoder.yudao.module.cms.service.internal.InternalURL;
import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.service.property.impl.ContentTypesProperty;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.service.subject.CmsSubjectService;
import cn.iocoder.yudao.module.cms.template.impl.tag.CmsCatalogTag;
import cn.iocoder.yudao.module.cms.template.impl.tag.CmsExamInfoTag;
import cn.iocoder.yudao.module.cms.utils.*;
import cn.iocoder.yudao.module.product.api.spu.ProductSpuApi;
import cn.iocoder.yudao.module.product.api.spu.dto.ProductSpuPageByIdsReqVO;
import cn.iocoder.yudao.module.product.api.spu.dto.ProductSpuPageRespVO;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import cn.iocoder.yudao.module.system.async.AsyncTask;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.mzt.logapi.context.LogRecordContext;
import com.mzt.logapi.starter.annotation.LogRecord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;

import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.filterList;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;
import static cn.iocoder.yudao.module.cms.enums.LogRecordConstants.*;
import static cn.iocoder.yudao.module.cms.utils.CmsCommonUtils.getTenantId;

/**
 * 栏目管理 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
@Slf4j
@RequiredArgsConstructor
public class CmsColumnServiceImpl implements CmsColumnService {

    private final CmsSiteService siteService;

    private final RedissonClient redissonClient;

    private final CmsColumnMapper cmsColumnMapper;

    private final CmsSubjectService cmsSubjectService;

    private final CmsContentAssignMapper cmsContentAssignMapper;

    private final ProductSpuApi productSpuApi;

    private final CatalogMonitoredDAO catalogCache;

    private final AsyncTaskManager asyncTaskManager;

    private final CmsElasticProducer elasticProducer;

    /**
     * 初始化客户的通用字段
     *
     * @param column 栏目信息
     * @param siteId 所属站点编号
     * @return 栏目信息 DO
     */
    private static CmsColumnDO initColumn(Object column, Long siteId, Long parentId, String parentList, Integer level) {
        if (parentId.equals(CmsColumnDO.PARENT_ID_ROOT)) {
            parentList = null;
        }
        return BeanUtils.toBean(column, CmsColumnDO.class)
                .setSiteId(siteId)
                .setLevel(level)
                .setParentId(parentId)
                .setParentList(parentList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createColumnManager(CmsColumnSaveReqVO createReqVO) {
        // 检验并处理栏目路径的合法性
        String path = validatePath(createReqVO.getClassUrl());
        createReqVO.setClassUrl(path);
        // 校验栏目名称和路径的唯一性
        validateColumnNamePathUnique(null, createReqVO.getSiteId(), createReqVO.getAlias(), createReqVO.getClassUrl());
        if (!IdUtils.validate(createReqVO.getParentId())) {
            createReqVO.setParentId(CmsColumnDO.PARENT_ID_ROOT);
        }
        // 校验父栏目是否为终极栏目
        validateParentIsFinal(createReqVO.getParentId());
        CmsColumnDO columnManager = BeanUtils.toBean(createReqVO, CmsColumnDO.class);
        columnManager.setId(IdUtils.getSnowflakeId());
        columnManager.setLevel(1);
        columnManager.setParentList(StringUtils.EMPTY);

        // 设置父级ID合集
        String parentAncestors = StringUtils.EMPTY;
        if (IdUtils.validate(columnManager.getParentId())) {
            CmsColumnDO parentCatalog = cmsColumnMapper.selectById(columnManager.getParentId());
            boolean maxTreeLevelFlag = parentCatalog.getLevel() + 1 <= CmsCoreConstants.CATALOG_MAX_TREE_LEVEL;
            if (!maxTreeLevelFlag) {
                throw exception(CATALOG_MAX_TREE_LEVEL_ERROR);
            }
            columnManager.setLevel(parentCatalog.getLevel() + 1);
            parentCatalog.setChildCount(parentCatalog.getChildCount() + 1);
            cmsColumnMapper.updateById(parentCatalog);
            parentAncestors = parentCatalog.getParentList();
        }
        columnManager.setParentList(CatalogUtils.getCatalogAncestors(parentAncestors, columnManager.getId()));
        columnManager.setSeoTitle(columnManager.getName());
        if (StrUtils.isEmpty(columnManager.getSeoKeywords())) {
            columnManager.setSeoKeywords(columnManager.getName());
        }
        columnManager.setContentCount(0);
        columnManager.setChildCount(0);
        columnManager.setStaticFlag(YesOrNo.YES);
        columnManager.setVisibleFlag(YesOrNo.YES);
        columnManager.setTagIgnore(YesOrNo.NO);
        if (!IdUtils.validate(columnManager.getMyOrder())) {
            columnManager.setMyOrder(SortUtils.getDefaultSortValue());
        }
        cmsColumnMapper.insert(columnManager);

        Long id = columnManager.getId();
        if (createReqVO.getSubjects() != null) {
            //添加科目
            associatedCateSubject(createReqVO.getSubjects(), id);
        }
        // 返回
        return id;
    }

    @Override
    public void createCatalog(CmsColumnDO createReqVO) {
        cmsColumnMapper.insert(createReqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchAddCatalog(CmsColumnBatchSaveReqVO reqVO) {
        // 1. 查找父级栏目
        CmsColumnDO rootParent = null;
        if (IdUtils.validate(reqVO.getParentId())) {
            rootParent = getCatalog(reqVO.getParentId());
        }

        List<CmsColumnDO> list = cmsColumnMapper.selectList(
                new LambdaQueryWrapper<CmsColumnDO>()
                        .select(CmsColumnDO::getAlias, CmsColumnDO::getClassUrl)
                        .eq(CmsColumnDO::getSiteId, reqVO.getSiteId()));

        Set<String> aliasSet = list.stream().map(CmsColumnDO::getAlias).collect(Collectors.toSet());
        Set<String> pathSet = list.stream().map(CmsColumnDO::getClassUrl).collect(Collectors.toSet());

        List<CmsColumnDO> catalogs = new ArrayList<>();
        // 通过换行符分隔得待添加栏目数组
        String[] arr = reqVO.getCatalogs().split("\n");
        Map<Integer, CmsColumnDO> lastTreeLevelCatalogs = new HashMap<>();
        for (String item : arr) {
            int treeLevel = StringUtils.countMatches(item, "#") / 2 + 1;
            CmsColumnDO catalog = new CmsColumnDO();
            catalog.setId(IdUtils.getSnowflakeId());
            catalog.setName(item.replace("##", ""));
            catalog.setAliasName(catalog.getName());
            catalog.setParentId(0L);
            catalog.setLevel(1);
            catalog.setAlias(ChineseSpelling.getCapitalizedSpelling(catalog.getName()).toLowerCase());
            catalog.setClassUrl(catalog.getAlias() + StrUtils.SLASH);
            catalog.setChildCount(0);
            CmsColumnDO parent = rootParent;
            if (treeLevel > 1) {
                parent = lastTreeLevelCatalogs.get(treeLevel - 1);
            }
            if (Objects.nonNull(parent)) {
                catalog.setParentId(parent.getId());
                catalog.setLevel(parent.getLevel() + 1);
                catalog.setAlias(parent.getAlias() + StrUtils.Underline + catalog.getAlias());
                catalog.setClassUrl(parent.getClassUrl() + catalog.getClassUrl());
                parent.setChildCount(parent.getChildCount() + 1);
            }
            int index = 1;
            while (aliasSet.contains(catalog.getAlias())) {
                index++;
                catalog.setAlias(catalog.getAlias() + index);
            }
            index = 1;
            if (pathSet.contains(catalog.getClassUrl())) {
                index++;
                String path = StringUtils.substringBeforeLast(catalog.getClassUrl(), StrUtils.SLASH);
                catalog.setClassUrl(path + index + StrUtils.SLASH);
            }
            catalog.setParentList(CatalogUtils.getCatalogAncestors(parent, catalog.getId()));
            catalog.setSiteId(reqVO.getSiteId());
            catalog.setCatalogType(CatalogType_Common.ID);
            catalog.setMyOrder(0L);
            catalog.setContentCount(0);
            catalog.setStaticFlag(YesOrNo.YES);
            catalog.setVisibleFlag(YesOrNo.YES);
            catalog.setTagIgnore(YesOrNo.NO);
            catalog.setIsLast(YesOrNo.NO);
            catalogs.add(catalog);

            lastTreeLevelCatalogs.put(treeLevel, catalog);
            aliasSet.add(catalog.getAlias());
            pathSet.add(catalog.getClassUrl());
        }
        cmsColumnMapper.insertBatch(catalogs);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateColumnManager(CmsColumnUpdateReqVO updateReqVO) {
        // 检验并处理栏目路径的合法性
        String path = validatePath(updateReqVO.getClassUrl());
        updateReqVO.setClassUrl(path);
        // 校验存在
        CmsColumnDO catalog = validateColumnManagerExists(updateReqVO.getId());
        // 校验栏目名称和栏目路径的唯一性
        validateColumnNamePathUnique(catalog.getId(), catalog.getSiteId(), updateReqVO.getName(), updateReqVO.getClassUrl());
        // 校验内链
        checkRedirectUrl(updateReqVO.getCatalogType(), updateReqVO.getRedirectUrl());
        // 更新
        CmsColumnDO updateObj = BeanUtils.toBean(updateReqVO, CmsColumnDO.class);
        if (updateObj.getAliasName().isBlank()) {
            updateObj.setAliasName(updateObj.getName());
        }
        String oldPath = catalog.getClassUrl();
        Map<String, Map<String, Object>> publishPipeProps = updateReqVO.getPublishPipeData().stream()
                .collect(Collectors.toMap(CmsPublishPipePropVO::getCode, CmsPublishPipePropVO::getProps));
        updateObj.setPublishPipeProps(publishPipeProps);

        cmsColumnMapper.updateById(updateObj);
        clearCache(catalog);
        // 同步更新信息分配表中的栏目名
        if (!updateReqVO.getName().equals(catalog.getName())) {
            cmsContentAssignMapper.updateCatalogName(updateObj.getId(), updateObj.getName());
        }
        SpringUtil.publishEvent(new AfterCatalogSaveEvent(this, catalog, oldPath, updateReqVO.getParams()));
    }

    @Override
    public void updateColumnManager(CmsColumnDO updateReqVO) {
        cmsColumnMapper.updateById(updateReqVO);
    }

    void checkRedirectUrl(String catalogType, String redirectUrl) {
        if (CatalogType_Link.ID.equals(catalogType)) {
            // 校验redirectUrl是否是链接到了内部链接数据
            InternalURL internalURL = InternalUrlUtils.parseInternalUrl(redirectUrl);
            if (Objects.nonNull(internalURL)) {
                IInternalDataType idt = ContentCoreUtils.getInternalDataType(internalURL.getType());
                if (idt.isLinkData(internalURL.getId())) {
                    throw exception(DENY_LINK_TO_LINK_INTERNAL_DATA);
                }
            }
        }
    }

    private void associatedCateSubject(List<CmsSubjectSimpleRespVO> subjects, Long columnId) {
        if (CollUtil.isEmpty(subjects)) {
            return;
        }
        List<Long> subjectIds = subjects.stream()
                .map(CmsSubjectSimpleRespVO::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        cmsSubjectService.createColumnSubjectAss(subjectIds, columnId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteColumnManager(Long id, Long userId) {
        // 校验存在
        CmsColumnDO deleteObj = validateColumnManagerExists(id);
        // 校验是否有子栏目管理
        if (cmsColumnMapper.selectCount(CmsColumnDO::getParentId, id) > 0) {
            throw exception(COLUMN_MANAGER_EXITS_CHILDREN);
        }

        List<CmsContentAssignDO> list = cmsContentAssignMapper.selectList(CmsContentAssignDO::getCategoryId, id);
        if(CollUtil.isNotEmpty( list)){
            throw exception(COLUMN_MANAGER_EXITS_CONTENT);
        }
        // 删除前事件发布
        //AdminUserRespDTO user = adminUserApi.getUser(userId);
        // 删除栏目前会先删除栏目下的内容和页面部件（暂时不删）
        //SpringUtil.publishEvent(new BeforeCatalogDeleteEvent(this, deleteObj, user));

        AsyncTaskManager.setTaskMessage("正在删除栏目数据");
        if (deleteObj.getParentId() > 0) {
            CmsColumnDO parentCatalog = cmsColumnMapper.selectById(deleteObj.getParentId());
            parentCatalog.setChildCount(parentCatalog.getChildCount() - 1);
            cmsColumnMapper.updateById(parentCatalog);
        }
        // 删除
        deleteObj.setUpdater(userId.toString());
        cmsColumnMapper.deleteById(deleteObj);
        clearCache(deleteObj);
        cmsSubjectService.updateSubjectCategoryIds(id);
        System.out.println("======================");
        // 删除后事件发布
        SpringUtil.publishEvent(new AfterCatalogDeleteEvent(this, deleteObj));
    }


    @Override
    public CmsColumnDO getCatalog(Long id) {
        if (!IdUtils.validate(id)) {
            return null;
        }
        return this.catalogCache.get(id);
    }

    @Override
    public CmsColumnDO getCatalogByAlias(Long siteId, String alias) {
        if (!IdUtils.validate(siteId) || alias.isBlank()) {
            return null;
        }
        return this.catalogCache.getByAlias(siteId, alias);
    }

    @Override
    public PageResult<CmsColumnDO> getPageByQuery(PageParam pageParam, LambdaQueryWrapper<CmsColumnDO> query) {
        return cmsColumnMapper.selectPage(pageParam, query);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sortCatalog(CmsCatalogSortReqVO reqVO) {
        Integer sort = reqVO.getSort();
        CmsColumnDO catalog = this.getCatalog(reqVO.getId());
        // 构建公共查询条件
        PageParam pageParam = new PageParam().setPageNo(1).setPageSize(Math.abs(sort));
        LambdaQueryWrapper<CmsColumnDO> queryWrapper = new LambdaQueryWrapper<CmsColumnDO>()
                .select(List.of(CmsColumnDO::getSiteId, CmsColumnDO::getId, CmsColumnDO::getAlias, CmsColumnDO::getMyOrder))
                .eq(CmsColumnDO::getSiteId, catalog.getSiteId())
                .eq(CmsColumnDO::getParentId, catalog.getParentId())
                .orderByDesc(CmsColumnDO::getMyOrder);

        // 根据方向设置不同条件：上移（sort < 0）或下移（sort >= 0）
        if (sort < 0) {
            queryWrapper.lt(CmsColumnDO::getMyOrder, catalog.getMyOrder());
        } else {
            queryWrapper.gt(CmsColumnDO::getMyOrder, catalog.getMyOrder());
        }

        PageResult<CmsColumnDO> pageResult = cmsColumnMapper.selectPage(pageParam, queryWrapper);
        List<CmsColumnDO> catalogs = pageResult.getList();

        if (catalogs.isEmpty()) {
            return; // 无需排序
        }

        // 取列表中最后一个记录作为目标记录
        CmsColumnDO targetCatalog = catalogs.get(catalogs.size() - 1);

        // 根据方向调用对应的排序更新方法
        if (sort < 0) {
            this.catalogSortPlusOne(targetCatalog.getMyOrder(), catalog.getMyOrder());
        } else {
            this.catalogSortMinusOne(catalog.getMyOrder(), targetCatalog.getMyOrder());
        }

        // 更新当前记录排序值
        cmsColumnMapper.update(new LambdaUpdateWrapper<CmsColumnDO>()
                .eq(CmsColumnDO::getId, catalog.getId())
                .set(CmsColumnDO::getMyOrder, targetCatalog.getMyOrder()));

        // 清除缓存
        catalogs.forEach(this::clearCache);
        clearCache(catalog);
    }

    @Override
    public void changeContentCount(Long catalogId, int delta) {
        RLock lock = redissonClient.getLock("Catalog-" + catalogId);
        lock.lock();
        try {
            CmsColumnDO catalog = getCatalog(catalogId);
            catalog.setContentCount(catalog.getContentCount() + delta);
            cmsColumnMapper.updateById(catalog);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void changeContentCount(Set<Long> catalogIds, int delta) {
        cmsColumnMapper.updateContentCount(catalogIds, delta);
    }

    @Override
    public void changeVisible(Long id, Boolean visible) {
        CmsColumnDO catalog = cmsColumnMapper.selectById(id);
        if (visible.equals(catalog.getVisibleFlag())) {
            return;
        }
        catalog.setVisibleFlag(visible);
        cmsColumnMapper.updateById(catalog);
        clearCache(catalog);
    }

    @Override
    public AsyncTask mergeCatalogs(Long id, List<Long> mergeIds, AdminUserRespDTO operator) {
        CmsColumnDO catalog = getCatalog(id);
        List<CmsColumnDO> list = mergeIds.stream()
                .filter(cid -> !Objects.equals(cid, id)) // 过滤掉自己
                .map(this::getCatalog)
                .filter(Objects::nonNull)
                .toList();
        if (list.isEmpty()) {
            throw exception(CATALOG_MERGE_IS_EMPTY);
        }
        Long count = cmsColumnMapper.selectCount(new LambdaQueryWrapperX<CmsColumnDO>()
                .in(CmsColumnDO::getParentId, mergeIds));
        if (count > 0) {
            throw exception(CATALOG_MERGE_CHILD_EXISTS);
        }

        AsyncTask task = new AsyncTask("MergeCatalog") {

            @Override
            public void run0() throws Exception {
                SpringUtil.publishEvent(new OnCatalogMergeEvent(this, catalog,
                        list, operator));
                // 删除被合并栏目
                for (CmsColumnDO mergeCatalog : list) {
                    if (mergeCatalog.getParentId() > 0) {
                        CmsColumnDO parentCatalog = cmsColumnMapper.selectById(mergeCatalog.getParentId());
                        parentCatalog.setChildCount(parentCatalog.getChildCount() - 1);
                        cmsColumnMapper.updateById(parentCatalog);
                    }
                    cmsColumnMapper.deleteById(mergeCatalog);
                    clearCache(mergeCatalog);
                }
                AsyncTaskManager.completed();
            }
        };

        this.asyncTaskManager.execute(task);
        return task;
    }

    @Override
    @Transactional(rollbackFor = Throwable.class)
    public AsyncTask moveCatalog(CmsColumnDO fromCatalog, CmsColumnDO toCatalog) {
        // 所有需要迁移的子栏目，按Ancestors排序依次处理
        List<CmsColumnDO> children = cmsColumnMapper.selectList(new LambdaQueryWrapperX<CmsColumnDO>()
                .ne(CmsColumnDO::getId, fromCatalog.getId())
                .likeRight(CmsColumnDO::getParentList, fromCatalog.getParentList())
                .orderByAsc(CmsColumnDO::getParentList));

        // 判断栏目ancestors长度是否会超过限制
        int baseTreeLevel = Objects.isNull(toCatalog) ? 1 : toCatalog.getLevel() + 1;
        int maxTreeLevel = baseTreeLevel;
        for (CmsColumnDO catalog : children) {
            maxTreeLevel = Math.max(maxTreeLevel, catalog.getLevel() - fromCatalog.getLevel() + baseTreeLevel);
        }
        if (CmsCoreConstants.CATALOG_MAX_TREE_LEVEL < maxTreeLevel) {
            throw exception(CATALOG_MAX_TREE_LEVEL_ERROR);
        }

        AsyncTask task = new AsyncTask() {

            @Override
            public void run0() {
                moveCatalog0(fromCatalog, toCatalog, children);
            }
        };
        // 设置唯一任务ID避免同步执行，可能会导致数据错乱。
        task.setTaskId("CatalogMove");
        this.asyncTaskManager.execute(task);
        return task;
    }

    @Override
    public String getCatalogTree(Long siteId, Long catalogId) {

        CmsColumnDO parent = null;
        if (IdUtils.validate(catalogId)) {
            parent = getCatalog(catalogId);
        }

        LambdaQueryWrapper<CmsColumnDO> wrapper = new LambdaQueryWrapperX<CmsColumnDO>()
                .select(CmsColumnDO::getName, CmsColumnDO::getParentList, CmsColumnDO::getLevel)
                .eq(CmsColumnDO::getSiteId, siteId);

        if (Objects.nonNull(parent)) {
            wrapper.likeRight(CmsColumnDO::getParentList, parent.getParentList());
        }
        List<CmsColumnDO> list = cmsColumnMapper.selectList(wrapper);
        list.sort(Comparator.comparing(CmsColumnDO::getParentList));

        StringBuilder tree = new StringBuilder();
        list.forEach(catalog -> {
            String prefix = StringUtils.leftPad("", (catalog.getLevel() - 1) * 2);
            tree.append(prefix).append(catalog.getName()).append(StringUtils.LF);
        });

        return tree.toString();
    }

    @Override
    public AsyncTask clearCatalog(ClearCatalogReqVO reqVO) {
        CmsColumnDO catalog = getCatalog(reqVO.getId());
        AsyncTask task = new AsyncTask("Catalog-" + catalog.getId()) {

            @Override
            public void run0() {
                SpringUtil.publishEvent(new OnCatalogClearEvent(this, catalog, reqVO.getOperator()));
            }
        };
        this.asyncTaskManager.execute(task);
        return task;
    }

    @Override
    public void saveCatalogExtends(Long catalogId, Map<String, String> configs) {
        CmsColumnDO catalog = getCatalog(catalogId);
        ConfigPropertyUtils.filterConfigProps(configs, catalog.getConfigProps(), CmsPropertyService.UseType.Catalog);
        catalog.setConfigProps(configs);
        cmsColumnMapper.updateById(catalog);
        clearCache(catalog);
    }

    @Override
    public void applyConfigPropsToChildren(CatalogApplyConfigPropsReqVO reqVO) {
        CmsColumnDO catalog = this.getCatalog(reqVO.getId());

        LambdaQueryWrapper<CmsColumnDO> q = new LambdaQueryWrapper<>();
        if (StrUtils.isEmpty(reqVO.getToCatalogIds())) {
            q.likeRight(CmsColumnDO::getParentList, catalog.getParentList() + CatalogUtils.ANCESTORS_SPLITTER);
        } else {
            q.in(CmsColumnDO::getId, reqVO.getToCatalogIds());
        }
        List<CmsColumnDO> toCatalogs = cmsColumnMapper.selectList(q);
        for (CmsColumnDO toCatalog : toCatalogs) {
            if (reqVO.isAllExtends()) {
                toCatalog.setConfigProps(catalog.getConfigProps());
            } else if (StrUtils.isNotEmpty(reqVO.getConfigPropKeys())) {
                reqVO.getConfigPropKeys().forEach(propKey -> {
                    toCatalog.getConfigProps().put(propKey, catalog.getConfigProps().get(propKey));
                });
            }
        }
        if (!toCatalogs.isEmpty()) {
            cmsColumnMapper.updateBatch(toCatalogs);
            toCatalogs.forEach(this::clearCache);
        }
    }

    @Override
    public void applyPublishPipePropsToChildren(CatalogApplyConfigPropsReqVO reqVO) {
        CmsColumnDO catalog = this.getCatalog(reqVO.getId());

        LambdaQueryWrapper<CmsColumnDO> q = new LambdaQueryWrapper<>();
        q.likeRight(CmsColumnDO::getParentList, catalog.getParentList() + CatalogUtils.ANCESTORS_SPLITTER);
        List<CmsColumnDO> toCatalogs = cmsColumnMapper.selectList(q);
        for (CmsColumnDO toCatalog : toCatalogs) {
            Map<String, Object> publishPipeProps = toCatalog.getPublishPipeProps(reqVO.getPublishPipeCode());
            for (String propKey : reqVO.getPublishPipePropKeys()) {
                publishPipeProps.put(propKey, catalog.getPublishPipeProps(reqVO.getPublishPipeCode()).get(propKey));
            }
        }
        if (!toCatalogs.isEmpty()) {
            cmsColumnMapper.updateBatch(toCatalogs);
            toCatalogs.forEach(this::clearCache);
        }
    }

    @Override
    public void applyDefaultTemplateToCatalog(SiteDefaultTemplateDTO reqVO) {
        CmsSiteDO site = this.siteService.getSite(reqVO.getSiteId());

        LambdaQueryWrapper<CmsColumnDO> q = new LambdaQueryWrapper<CmsColumnDO>()
                .in(CmsColumnDO::getId, reqVO.getToCatalogIds());
        List<CmsColumnDO> toCatalogs = cmsColumnMapper.selectList(q);
        if (CollUtil.isNotEmpty(toCatalogs)) {
            for (CmsColumnDO toCatalog : toCatalogs) {
                List<CmsPublishPipePropVO> publishPipeProps = reqVO.getPublishPipeProps();
                for (CmsPublishPipePropVO publishPipeProp : publishPipeProps) {
                    Map<String, Object> sitePublishPipeProp = site.getPublishPipeProps()
                            .get(publishPipeProp.getCode());
                    Map<String, Object> catalogPublishPipeProp = toCatalog
                            .getPublishPipeProps(publishPipeProp.getCode());
                    publishPipeProp.getProps().keySet().forEach(key -> {
                        catalogPublishPipeProp.put(key, sitePublishPipeProp.get(key));
                    });
                }
            }
            cmsColumnMapper.updateBatch(toCatalogs);
        }
    }

    @Override
    public void clearCache(CmsColumnDO catalog) {
        catalogCache.delete(catalog);
    }

    @Override
    public void deleteByQuery(LambdaQueryWrapper<CmsColumnDO> query) {
        cmsColumnMapper.delete(query);
    }

    private void moveCatalog0(CmsColumnDO fromCatalog, CmsColumnDO toCatalog, List<CmsColumnDO> children) {
        Map<Long, CmsColumnDO> invokedCatalogs = new HashMap<>();
        AsyncTaskManager.setTaskPercent(10);
        // 1、原父级栏目子节点数-1
        if (fromCatalog.getParentId() > 0) {
            AsyncTaskManager.setTaskMessage("更新转移栏目原父级栏目数据");
            CmsColumnDO parent = cmsColumnMapper.selectById(fromCatalog.getParentId());
            parent.setChildCount(parent.getChildCount() - 1);
            invokedCatalogs.put(parent.getId(), parent);
        }
        // 2、来源栏目修改相关属性
        AsyncTaskManager.setTaskMessage("更新转移栏目数据");
        fromCatalog.setParentId(Objects.isNull(toCatalog) ? 0 : toCatalog.getId());
        String fromCatalogAncestors = CatalogUtils.getCatalogAncestors(toCatalog, fromCatalog.getId());
        fromCatalog.setParentList(fromCatalogAncestors);
        fromCatalog.setLevel(Objects.isNull(toCatalog) ? 1 : toCatalog.getLevel() + 1);
        fromCatalog.setMyOrder(SortUtils.getDefaultSortValue());
        invokedCatalogs.put(fromCatalog.getId(), fromCatalog);
        // 3、依次处理所有栏目
        for (CmsColumnDO child : children) {
            AsyncTaskManager.setTaskMessage("更新转移栏目子栏目数据");
            CmsColumnDO parent = invokedCatalogs.get(child.getParentId());
            child.setParentList(CatalogUtils.getCatalogAncestors(parent.getParentList(), child.getId()));
            child.setLevel(parent.getLevel() + 1);
            invokedCatalogs.put(child.getId(), child);
        }
        // 4、目标栏目子栏目数+1
        if (Objects.nonNull(toCatalog)) {
            AsyncTaskManager.setTaskMessage("更新转移目标栏目数据");
            toCatalog.setChildCount(toCatalog.getChildCount() + 1);
            invokedCatalogs.put(toCatalog.getId(), toCatalog);
        }
        AsyncTaskManager.setTaskPercent(20);
        // 5、批量更新数据库
        invokedCatalogs.values().forEach(cmsColumnMapper::updateById);
        AsyncTaskManager.setTaskPercent(30);
        // 6、更新缓存
        invokedCatalogs.values().forEach(this::clearCache);
        // 7、更新除目标栏目外的所有栏目内容数据
        AsyncTaskManager.setTaskProgressInfo(40, "更新转移栏目及其子栏目内容");
        // 8、其他扩展，例如：重建栏目内容索引
        elasticProducer.sendAfterCatalogMoveMessage(fromCatalog, toCatalog, children);
    }

    /**
     * 排序标识范围内[startSort, endSort)的所有栏目排序值+1
     */
    private void catalogSortPlusOne(long startSort, long endSort) {
        List<CmsColumnDO> catalogs = cmsColumnMapper.selectList(
                new LambdaQueryWrapperX<CmsColumnDO>()
                        .select(CmsColumnDO::getId, CmsColumnDO::getMyOrder)
                        .ge(CmsColumnDO::getMyOrder, startSort)
                        .lt(CmsColumnDO::getMyOrder, endSort));

        catalogs.forEach(catalog -> {
            cmsColumnMapper.update(
                    new LambdaUpdateWrapper<CmsColumnDO>()
                            .eq(CmsColumnDO::getId, catalog.getId())
                            .set(CmsColumnDO::getMyOrder, catalog.getMyOrder() + 1));
        });
    }

    /**
     * 排序标识范围内(startSort, endSort]的所有栏目排序值-1
     */
    private void catalogSortMinusOne(long startSort, long endSort) {
        List<CmsColumnDO> catalogs = cmsColumnMapper.selectList(
                new LambdaQueryWrapperX<CmsColumnDO>()
                        .select(CmsColumnDO::getId, CmsColumnDO::getMyOrder)
                        .gt(CmsColumnDO::getMyOrder, startSort)
                        .le(CmsColumnDO::getMyOrder, endSort));

        catalogs.forEach(catalog -> {
            cmsColumnMapper.update(
                    new LambdaUpdateWrapper<CmsColumnDO>()
                            .eq(CmsColumnDO::getId, catalog.getId())
                            .set(CmsColumnDO::getMyOrder, catalog.getMyOrder() - 1));
        });
    }

    @Override
    public List<CmsColumnDO> selectListBySiteId(Long siteId) {
        return cmsColumnMapper.selectList(CmsColumnDO::getSiteId, siteId);
    }

    @Override
    public Long selectCountBySiteId(Long siteId) {
        return cmsColumnMapper.selectCount(CmsColumnDO::getSiteId, siteId);
    }

    @Override
    public String getCatalogLink(CmsColumnDO catalog, int pageIndex, String publishPipeCode, boolean isPreview) {
        CmsSiteDO site = siteService.getSite(catalog.getSiteId());
        return CatalogUtils.getCatalogListLink(site, catalog, pageIndex, publishPipeCode, "index", null, isPreview);
    }

    @Override
    public String getCatalogListLink(CmsColumnDO catalog, int pageIndex, String publishPipeCode, String contentType, String tag, boolean isPreview) {
        CmsSiteDO site = siteService.getSite(catalog.getSiteId());
        return CatalogUtils.getCatalogListLink(site, catalog, pageIndex, publishPipeCode, contentType, tag, isPreview);
    }

    @Override
    public List<CmsColumnDO> selectListByQuery(LambdaQueryWrapper<CmsColumnDO> query) {
        return cmsColumnMapper.selectList(query);
    }

    @Override
    public List<CmsColumnDO> getColumnManagerList(CmsColumnListReqVO listReqVO) {
        return cmsColumnMapper.selectList(listReqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CmsColumnImportRespVO importColumnList(List<CmsColumnImportExcelVO> importColumns,
                                                  CmsColumnImportReqVO importReqVO) {
        // 1.校验非空
        importColumns = filterList(importColumns, item -> Objects.nonNull(item.getName()));
        if (CollUtil.isEmpty(importColumns)) {
            throw exception(COLUMN_IMPORT_LIST_IS_EMPTY);
        }
        // 2.逐条处理并将结果添加到响应对象中
        CmsColumnImportRespVO respVO = CmsColumnImportRespVO.builder()
                .createColumnNames(new ArrayList<>())
                .updateColumnNames(new ArrayList<>())
                .failureColumnNames(new LinkedHashMap<>())
                .build();

        for (CmsColumnImportExcelVO item : importColumns) {
            try {
                // 2.1 校验，判断是否有不符合的原因
                validateColumnForCreate(item);
                // 2.2 获取本栏目所在层级
                int level = 1;
                Long parentId = CmsColumnDO.PARENT_ID_ROOT;
                ArrayList<String> parentName = new ArrayList<>();
                List<Long> parentList = new ArrayList<>();
                parentList.add(parentId);
                if (item.getParentName() != null) {
                    String[] parentNameList = item.getParentName().split("#");
                    Collections.addAll(parentName, parentNameList);
                    level = parentNameList.length + 1;
                }
                //2.3 顶级栏目是否存在重复
                if (parentName.isEmpty()) {
                    List<CmsColumnDO> colList = cmsColumnMapper.selectList(new LambdaQueryWrapperX<CmsColumnDO>()
                            .eq(CmsColumnDO::getName, item.getName())
                            .eq(CmsColumnDO::getLevel, level));
                    if (!colList.isEmpty()) {
                        respVO.getFailureColumnNames().put("No." + item.getIndex() + " 【" + item.getName() + "】",
                                StrUtil.format(COLUMN_NAME_EXISTS.getMsg(), item.getName()));
                    }
                } else {
                    //获取本栏目的父级栏目ID合集
                    for (int i = 0; i < parentName.size(); i++) {
                        String name = parentName.get(i);
                        List<CmsColumnDO> colList = cmsColumnMapper.selectList(new LambdaQueryWrapperX<CmsColumnDO>()
                                .eq(CmsColumnDO::getName, name)
                                .eq(CmsColumnDO::getParentId, parentId)
                                .eq(CmsColumnDO::getLevel, i + 1));
                        if (colList.isEmpty()) {
                            throw exception(COLUMN_MANAGER_PARENT_NOT_EXITS);
                        } else if (colList.size() == 1) {
                            parentId = colList.get(0).getId();
                            parentList.add(0, parentId);
                            Boolean isLast = colList.get(0).getIsLast();
                            if (isLast != null && isLast) {
                                //如果父级栏目是终极栏目，则直接抛出异常,终极栏目下不可再添加栏目
                                throw exception(COLUMN_MANAGER_PARENT_IS_FINAL);
                            }
                        }
                    }
                }

                // 判断是否已存在
                List<CmsColumnDO> existColumn = cmsColumnMapper.selectList(new LambdaQueryWrapperX<CmsColumnDO>()
                        .eq(CmsColumnDO::getName, item.getName())
                        .eq(CmsColumnDO::getParentId, parentId)
                        .eq(CmsColumnDO::getLevel, level));
                // 情况一：判断如果不存在，再进行插入
                if (existColumn.isEmpty()) {
                    // 检验栏目路径是否唯一
                    validateColumnPathExist(null, item.getClassUrl());
                    // 1.1 插入数据
                    CmsColumnDO column = initColumn(item, importReqVO.getSiteId(), parentId, parentList.toString(), level);
                    cmsColumnMapper.insert(column);
                    respVO.getCreateColumnNames().add("No." + item.getIndex() + " 【" + item.getName() + "】");

                    if (!StrUtil.isEmpty(item.getParentName())) {
                        // 1.2 设置子级栏目ID合集,遍历查询parentList中的id,更新父级栏目所在数据的子栏目ID合集
                        //updateColumnManagerSonList(parentList);
                    }
                    // 1.3 记录操作日志
                    getSelf().importColumnLog(column, false);
                } else {
                    // 情况二：如果存在，判断是否允许更新
                    if (!importReqVO.getUpdateSupport()) {
                        respVO.getFailureColumnNames().put("No." + item.getIndex() + " 【" + item.getName() + "】",
                                StrUtil.format(COLUMN_NAME_EXISTS.getMsg(), item.getName()));
                        continue;
                    }
                    // 检验栏目路径是否唯一
                    validateColumnPathExist(existColumn.get(0).getId(), item.getClassUrl());
                    // 2.1 更新栏目信息
                    CmsColumnDO updateColumn = BeanUtils.toBean(item, CmsColumnDO.class)
                            .setId(existColumn.get(0).getId())
                            .setParentId(parentId);
                    // 2.2 设置父级ID合集
                    updateColumn.setParentList(parentList.toString());
                    cmsColumnMapper.updateById(updateColumn);
                    // 设置子级栏目ID合集,遍历查询parentList中的id,更新父级栏目所在数据的子栏目ID合集
                    //updateColumnManagerSonList(parentList);
                    respVO.getUpdateColumnNames().add("No." + item.getIndex() + " 【" + item.getName() + "】");
                }
            } catch (ServiceException ex) {
                respVO.getFailureColumnNames().put("No." + item.getIndex() + " 【" + item.getName() + "】", ex.getMessage());
            }
        }
        return respVO;
    }

    @Override
    public CmsColumnTagRespVO getColumnTagList(Long id, Long siteId) {
        CmsColumnDO column = cmsColumnMapper.selectOne(CmsColumnDO::getId, id, CmsColumnDO::getSiteId, siteId);
        CmsColumnTagRespVO respVO = BeanUtils.toBean(column, CmsColumnTagRespVO.class);
        List<CmsSubjectDO> tagList = cmsSubjectService.getSubjectsByCateId(id);
        respVO.setTagList(BeanUtils.toBean(tagList, CmsSubjectRespVO.class));
        return respVO;
    }

    @Override
    @TenantIgnore
    public CmsColumnSubjectTreeVO getSubjectInfo(Long id) {
        CmsColumnDO column = cmsColumnMapper.selectById(id);
        CmsColumnSubjectTreeVO respVO = new CmsColumnSubjectTreeVO().setId(id).setName(column.getName());
        List<CmsSubjectTreeVO> tree = cmsSubjectService.getSubjectTree(id);
        respVO.setSubjectTree(tree);
        return respVO;
    }

    @Override
    public List<String> getAllowedContentTypes(Long catalogId, Long siteId) {
        // 获取当前栏目的配置
        String[] propValue;
        if (IdUtils.validate(catalogId)) {
            CmsColumnDO catalog = getCatalog(catalogId);
            propValue = ContentTypesProperty.getValue(catalog.getConfigProps());
            if (propValue != null && propValue.length > 0) {
                return Arrays.asList(propValue);
            }
        }
        // 获取当前站点的配置
        CmsSiteDO site = siteService.getSite(siteId);
        propValue = ContentTypesProperty.getValue(site.getConfigProps());
        return propValue != null && propValue.length > 0 ? Arrays.asList(propValue) : null;
    }

    @Override
    public boolean addGoods(CmsCateAddGoodsReqVO reqVO) {
        // 将 spuIds 转换为逗号分隔的字符串
        String spuIdsStr = StrUtil.join(",", reqVO.getSpuIds());

        CmsColumnDO columnDO = cmsColumnMapper.selectById(reqVO.getId());
        if (columnDO == null) {
            return false;
        }
        // 如果现有的 spuIds 字符串不为空，则在其基础上追加新的 spuIds
        if (columnDO.getSpuIds() != null && !columnDO.getSpuIds().isEmpty()) {
            spuIdsStr = columnDO.getSpuIds() + "," + spuIdsStr;
        }
        // 创建更新对象
        CmsColumnDO update = new CmsColumnDO()
                .setSpuIds(spuIdsStr)
                .setId(reqVO.getId());
        // 更新数据库，并检查返回结果
        int rowsAffected = cmsColumnMapper.updateById(update);
        return rowsAffected > 0;
    }

    @Override
    public PageResult<ProductSpuPageRespVO> getSpuPage(CmsCateSpuReqVO reqVO) {
        CmsColumnDO cmsColumnDO = cmsColumnMapper.selectById(reqVO.getCategoryId());
        String ids = cmsColumnDO.getSpuIds();
        Set<Long> spuIds = Arrays.stream(ids.split(","))
                .map(String::trim)            // 去除可能的空白字符
                .filter(s -> !s.isEmpty())    // 过滤空字符串，避免异常
                .map(Long::parseLong)         // 将字符串转换为 Long
                .collect(Collectors.toSet()); // 收集成 Set

        ProductSpuPageByIdsReqVO spuReq = new ProductSpuPageByIdsReqVO().setSpuIds(spuIds);
        spuReq.setPageNo(reqVO.getPageNo());
        spuReq.setPageSize(reqVO.getPageSize());

        return productSpuApi.getSpuPage(spuReq);
    }

    @Override
    public boolean removeGoods(CmsCateAddGoodsReqVO reqVO) {
        // 如果传入的 spuIds 为空，则不需要进行操作
        if (reqVO.getSpuIds() == null || reqVO.getSpuIds().isEmpty()) {
            return false;
        }

        CmsColumnDO cmsColumnDO = cmsColumnMapper.selectById(reqVO.getId());
        if (cmsColumnDO == null) {
            return false;
        }
        // 获取现有的 spuIds 字符串
        String ids = cmsColumnDO.getSpuIds();
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        // 将现有的 spuIds 转换为 Set<Long>
        Set<Long> existIds = Arrays.stream(ids.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Long::parseLong)
                .collect(Collectors.toSet());

        for (Integer spuId : reqVO.getSpuIds()) {
            existIds.remove(spuId.longValue());
        }

        String spuIdsStr = StrUtil.join(",", existIds);
        // 创建更新对象
        CmsColumnDO update = new CmsColumnDO()
                .setSpuIds(spuIdsStr)
                .setId(reqVO.getId());

        // 更新数据库，并检查返回结果
        int rowsAffected = cmsColumnMapper.updateById(update);
        return rowsAffected > 0;
    }

    @Override
    public Long getLastId(Long siteId) {
        return cmsColumnMapper.selectLastId(siteId);
    }


    // ======================= 校验相关 =======================

    /**
     * 记录导入客户时的操作日志
     *
     * @param column   栏目信息
     * @param isUpdate 是否更新；true - 更新，false - 新增
     */
    @LogRecord(type = CMS_COLUMN_TYPE, subType = CMS_COLUMN_IMPORT_SUB_TYPE, bizNo = "{{#category.id}}",
            success = CMS_COLUMN_IMPORT_SUCCESS)
    public void importColumnLog(CmsColumnDO column, boolean isUpdate) {
        LogRecordContext.putVariable("category", column);
        LogRecordContext.putVariable("isUpdate", isUpdate);
    }

    private void validateParentIsFinal(Long parentId) {
        if (parentId.equals(CmsColumnDO.PARENT_ID_ROOT)) {
            return;
        }

        CmsColumnDO parent = cmsColumnMapper.selectById(parentId);
        if (parent.getIsLast()) {
            throw exception(COLUMN_MANAGER_PARENT_IS_FINAL);
        }
    }

    private void validateColumnPathExist(Long id, String path) {
        List<CmsColumnDO> columns = cmsColumnMapper.selectList(CmsColumnDO::getClassUrl, path);
        if (id == null) {
            if (!CollUtil.isEmpty(columns)) {
                throw exception(COLUMN_MANAGER_CLASS_PATH_DUPLICATE);
            }
        } else {
            boolean pathExists = columns.stream()
                    .anyMatch(column -> !column.getId().equals(id));
            if (pathExists) {
                throw exception(COLUMN_MANAGER_CLASS_PATH_DUPLICATE);
            }
        }
    }

    private void validateColumnForCreate(CmsColumnImportExcelVO item) {
        // 校验栏目名称不能为空
        if (StrUtil.isEmptyIfStr(item.getName())) {
            throw exception(COLUMN_CREATE_NAME_NOT_NULL);
        }
        // 栏目路径不能为空
        if (StrUtil.isEmptyIfStr(item.getClassUrl())) {
            throw exception(COLUMN_CREATE_PATH_NOT_NULL);
        }
    }

    private void validateColumnNamePathUnique(Long id, Long siteId, String alias, String path) {
        Long count = cmsColumnMapper.selectCount(
                new LambdaQueryWrapperX<CmsColumnDO>()
                        .eqIfPresent(CmsColumnDO::getSiteId, siteId)
                        .neIfPresent(CmsColumnDO::getId, id)
                        .and(w -> w
                                .eq(CmsColumnDO::getAlias, alias)
                                .or()
                                .eq(CmsColumnDO::getClassUrl, path)));
        if (count > 0) {
            throw exception(COLUMN_MANAGER_ALIAS_OR_PATH_DUPLICATE);
        }
    }

    private CmsColumnDO validateColumnManagerExists(Long id) {
        CmsColumnDO columnDO = cmsColumnMapper.selectById(id);
        if (columnDO == null) {
            throw exception(COLUMN_MANAGER_NOT_EXISTS);
        }
        return columnDO;
    }

    private String validatePath(String path) {
        String newPath = CatalogUtils.formatCatalogPath(path);
        if ("/".equals(newPath)) {
            throw exception(CATALOG_PATH_ROOT_ERROR);
        }
        return newPath;
    }

    @Override
    public Map<Long, CmsColumnDO> getCatalogMap(Set<Long> allCategoryIds) {
        if (CollUtil.isEmpty(allCategoryIds)) {
            return Collections.emptyMap();
        }
        List<CmsColumnDO> list = cmsColumnMapper.selectList(CmsColumnDO::getId, allCategoryIds);
        return CollUtil.isEmpty(list) ? Collections.emptyMap() : list.stream().collect(Collectors.toMap(CmsColumnDO::getId, v -> v));
    }

    @Override
    public void handleClassifications(List<CmsClassificationsReqVO> classifications, Long contentId, boolean isUpdate) {
        Set<Long> oldCategoryIds = Collections.emptySet();
        if (isUpdate) {
            oldCategoryIds = getCategoryIdsByClassifications(contentId);
            // 删除旧分类
            deleteClassifications(contentId);
        }

        // 插入新分类并提取新的栏目 ID
        Set<Long> newCategoryIds = insertClassifications(classifications, contentId, getTenantId());

        // 如果是更新，则比较新旧分类，处理栏目内容数变更
        if (isUpdate) {
            Set<Long> added = new HashSet<>(newCategoryIds);
            added.removeAll(oldCategoryIds);

            Set<Long> removed = new HashSet<>(oldCategoryIds);
            removed.removeAll(newCategoryIds);

            if (!added.isEmpty()) {
                changeContentCount(added, 1);
            }
            if (!removed.isEmpty()) {
                changeContentCount(removed, -1);
            }
        }else{
            changeContentCount(newCategoryIds, 1);
        }
    }

    private Set<Long> insertClassifications(List<CmsClassificationsReqVO> classifications, Long contentId, Long tenantId) {
        //空列表检查
        if (CollectionUtils.isEmpty(classifications)) {
            return Collections.emptySet();
        }

        Set<CmsContentAssignDO> assignList = new HashSet<>();
        Set<Long> newCategoryIds = new HashSet<>();

        for (CmsClassificationsReqVO vo : classifications) {
            //如果SubjectId不为空则检查是否为公共科目
            if (IdUtils.validate(vo.getSubjectId())) {
                CmsSubjectDO subjects = cmsSubjectService.getSubjects(vo.getSubjectId());
                List<CmsColumnDO> list = cmsColumnMapper.selectList(CmsColumnDO::getId, subjects.getCategoryIds());

                if (CollUtil.isNotEmpty(list)) {
                    for (CmsColumnDO item : list) {
                        CmsContentAssignDO assignDO = createAssignDO(vo, contentId, tenantId);
                        assignDO.setCategoryId(item.getId());
                        assignDO.setCategoryName(item.getName());
                        assignList.add(assignDO);
                        newCategoryIds.add(item.getId());
                    }
                }
            } else {
                CmsContentAssignDO assignDO = createAssignDO(vo, contentId, tenantId);
                assignList.add(assignDO);
                newCategoryIds.add(vo.getCategoryId());
            }
        }
        //批量插入
        cmsContentAssignMapper.insertBatch(assignList);
        return newCategoryIds;
    }

    private CmsContentAssignDO createAssignDO(CmsClassificationsReqVO vo, Long infoId, Long tenantId) {
        CmsContentAssignDO assignDO = BeanUtils.toBean(vo, CmsContentAssignDO.class);
        assignDO.setInfoId(infoId);
        assignDO.setTenantId(tenantId);
        return assignDO;
    }

    @Override
    public Set<Long> getCategoryIdsByClassifications(Long contentId) {
        List<Long> categoryIds = cmsContentAssignMapper.getCategoryIdsByContentId(contentId);
        return CollUtil.isEmpty(categoryIds) ? Collections.emptySet() : new HashSet<>(categoryIds);
    }

    private void deleteClassifications(Long contentId) {
        cmsContentAssignMapper.delete(CmsContentAssignDO::getInfoId, contentId);
    }

    @Override
    public void deleteClassificationsByCategoryId(Long contentId, Long categoryId) {
        int delete = cmsContentAssignMapper.delete(new LambdaQueryWrapperX<CmsContentAssignDO>()
                .eq(CmsContentAssignDO::getInfoId, contentId)
                .eq(CmsContentAssignDO::getCategoryId, categoryId));
        if(delete > 0){
            changeContentCount(categoryId, -delete);
        }

    }

    @Override
    public void addClassificationsByCategoryId(Long id, CmsColumnDO toCatalog) {
        CmsContentAssignDO assignDO = new CmsContentAssignDO();
        assignDO.setInfoId(id);
        assignDO.setCategoryId(toCatalog.getId());
        assignDO.setCategoryName(toCatalog.getName());
        cmsContentAssignMapper.insert(assignDO);

        changeContentCount(toCatalog.getId(), 1);
    }


    @Override
    public void batchSetting(CatalogBatchSettingReqVO reqVO) {
        List<Long> catalogIds = reqVO.getCatalogIds();

        if(CatalogType_Link.ID.equals(reqVO.getCatalogType())){
            checkRedirectUrl(reqVO.getCatalogType(), reqVO.getRedirectUrl());
        }

        List<CmsColumnDO> updateList = new ArrayList<>();
        for (Long catalogId : catalogIds){
            CmsColumnDO catalog = this.getCatalog(catalogId);

            if (reqVO.getIsLast() != null) catalog.setIsLast(reqVO.getIsLast());
            if (reqVO.getVisible() != null) catalog.setVisibleFlag(reqVO.getVisible());
            if (reqVO.getTagIgnore() != null) catalog.setTagIgnore(reqVO.getTagIgnore());
            if (reqVO.getStaticFlag() != null) catalog.setStaticFlag(reqVO.getStaticFlag());
            if (StrUtil.isNotBlank(reqVO.getRedirectUrl())) catalog.setRedirectUrl(reqVO.getRedirectUrl());
            if (StrUtil.isNotBlank(reqVO.getCatalogType())) catalog.setCatalogType(reqVO.getCatalogType());
            if (StrUtil.isNotBlank(reqVO.getDetailNameRule())) catalog.setDetailNameRule(reqVO.getDetailNameRule());

            if (MapUtil.isNotEmpty(reqVO.getPublishPipeProps())) {
                Map<String, Map<String, Object>> sourceMap = reqVO.getPublishPipeProps();
                Map<String, Map<String, Object>> targetMap = catalog.getPublishPipeProps();

                if (targetMap == null) {
                    targetMap = new HashMap<>();
                }

                for (Map.Entry<String, Map<String, Object>> entry : sourceMap.entrySet()) {
                    String key = entry.getKey();
                    Map<String, Object> newSubMap = entry.getValue();

                    if (MapUtil.isNotEmpty(newSubMap)) {
                        Map<String, Object> targetSubMap = targetMap.getOrDefault(key, new HashMap<>());
                        targetSubMap.putAll(newSubMap);
                        targetMap.put(key, targetSubMap);
                    }
                }
                catalog.setPublishPipeProps(targetMap);
            }
            updateList.add(catalog);
            clearCache(catalog);
        }
        cmsColumnMapper.updateBatch(updateList);

    }


    @Override
    public List<CmsColumnDO> resolveCatalogList(long siteId, CmsColumnDO catalog, String level) {
        if (StringUtils.isEmpty(level)) level = "Current";

        LambdaQueryWrapper<CmsColumnDO> q = new LambdaQueryWrapper<CmsColumnDO>()
                .eq(CmsColumnDO::getSiteId, siteId)
                .eq(CmsColumnDO::getVisibleFlag, YesOrNo.YES)
                .ne(CmsColumnDO::getTagIgnore, YesOrNo.YES);

        if (catalog != null) {
            if (CmsExamInfoTag.CatalogTagLevel.isCurrent(level)) {
                q.eq(CmsColumnDO::getParentId, catalog.getParentId());
            } else if (CmsExamInfoTag.CatalogTagLevel.isChild(level)) {
                q.eq(CmsColumnDO::getParentId, catalog.getId());
            } else if (CmsExamInfoTag.CatalogTagLevel.isCurrentAndChild(level)) {
                q.likeLeft(CmsColumnDO::getParentList, catalog.getParentList());
            } else if (CmsExamInfoTag.CatalogTagLevel.isLast(level)) {
                q.eq(CmsColumnDO::getParentId, catalog.getId());
                q.eq(CmsColumnDO::getIsLast, true);
            } else if (CmsExamInfoTag.CatalogTagLevel.isSelf(level)) {
                q.eq(CmsColumnDO::getId, catalog.getId());
            }
        }

        q.orderByAsc(CmsColumnDO::getMyOrder);
        return this.selectListByQuery(q);
    }






    @Override
    public List<CmsColumnDO> getCmsCatalogListByApp(AppCmsCatalogListReqVO reqVO) {
        Long catalogId = reqVO.getId();
        Long siteId = reqVO.getSiteId();
        String alias = reqVO.getAlias();
        String level = reqVO.getLevel();
        Boolean isTopic = reqVO.getIsTopic();
        Integer limit = reqVO.getLimit();

        CmsColumnDO catalog = getCatalog(catalogId);
        if (Objects.isNull(catalog) && StrUtils.isNotEmpty(alias)) {
            catalog = getCatalogByAlias(siteId, alias);
        }

        if (!CmsCatalogTag.CatalogTagLevel.isRoot(level) && Objects.isNull(catalog)) {
            throw exception(COLUMN_MANAGER_NOT_EXISTS, catalogId + alias);
        }

        LambdaQueryWrapper<CmsColumnDO> q = new LambdaQueryWrapper<CmsColumnDO>()
                .eq(CmsColumnDO::getSiteId, siteId)
                .eq(CmsColumnDO::getVisibleFlag, YesOrNo.YES)
                .ne(CmsColumnDO::getTagIgnore, YesOrNo.YES);

        if (CmsCatalogTag.CatalogTagLevel.isCurrent(level)) {
            q.eq(CmsColumnDO::getParentId, catalog.getParentId());
        } else if (CmsCatalogTag.CatalogTagLevel.isChild(level)) {
            q.eq(CmsColumnDO::getParentId, catalog.getId());
        } else if (CmsCatalogTag.CatalogTagLevel.isCurrentAndChild(level)) {
            q.likeRight(CmsColumnDO::getParentList, catalog.getParentList());
        } else if (CmsCatalogTag.CatalogTagLevel.isLast(level)) {
            q.likeRight(CmsColumnDO::getParentList, catalog.getParentList());
            q.eq(CmsColumnDO::getIsLast, true);
        } else if (CmsCatalogTag.CatalogTagLevel.isSelf(level)) {
            q.eq(CmsColumnDO::getId, catalog.getId());
        }

        q.orderByAsc(CmsColumnDO::getId);
        if(limit != null){
            q.last("limit " + limit);
        }

        List<CmsColumnDO> list = null;
        if (Boolean.TRUE.equals(isTopic)) {
            //TODO 专题暂未实现
            //list = this.topicService.getPageByQuery(pageParam, q);
        } else {
            list = cmsColumnMapper.selectList(q);
        }

        return list;
    }

    @Override
    public List<AppCmsColumnTreeRespVO> getCmsCatalogTreeByApp(AppCmsCatalogListReqVO reqVO) {
        CmsColumnListReqVO req = new CmsColumnListReqVO();
        req.setSiteId(reqVO.getSiteId());
        req.setVisibleFlag(YesOrNo.YES);
        req.setTagIgnore(YesOrNo.NO);

        List<CmsColumnDO> list = getColumnManagerList(req);
        List<CmsColumnDO> buildTree = buildTree4App(list);
        List<CmsColumnDO> dos = buildTree.stream().filter(c -> c.getParentId() == 0L).toList();

        return BeanUtils.toBean(dos, AppCmsColumnTreeRespVO.class);
    }

    @Override
    public List<CmsColumnDO> getChildrenCatalogs(CmsColumnDO catalog, Boolean isLast) {
        if(catalog == null) return Collections.emptyList();
        LambdaQueryWrapper<CmsColumnDO> q = new LambdaQueryWrapper<CmsColumnDO>()
                .eq(CmsColumnDO::getVisibleFlag, YesOrNo.YES);
        if(isLast){
            q.likeRight(CmsColumnDO::getParentList, catalog.getParentList());
            q.eq(CmsColumnDO::getIsLast, true);
        }else {
            q.eq(CmsColumnDO::getParentId, catalog.getId());
        }

        return cmsColumnMapper.selectList(q);
    }

    private List<CmsColumnDO>  buildTree4App(List<CmsColumnDO> list) {

        List<CmsColumnDO> returnList = new ArrayList<CmsColumnDO>();
        List<Long> tempList = new ArrayList<Long>();
        for (CmsColumnDO column : list) {
            tempList.add(column.getId());
        }
        for (CmsColumnDO column : list) {
            // 如果是顶级节点, 遍历该父节点的所有子节点
            boolean contains = tempList.contains(column.getParentId());
            if (!contains) {
                recursionFn(list, column);
                returnList.add(column);
            }
        }
        if (returnList.isEmpty()) {
            returnList = list;
        }



        return returnList;
    }

    /**
     * 递归列表
     */
    private void recursionFn(List<CmsColumnDO> list, CmsColumnDO t) {
        // 得到子节点列表
        List<CmsColumnDO> childList = getChildList(list, t);
        t.setChildren(childList);
        for (CmsColumnDO tChild : childList) {
            if (hasChild(list, tChild)) {
                recursionFn(list, tChild);
            }
        }
    }

    /**
     * 得到子节点列表
     */
    private List<CmsColumnDO> getChildList(List<CmsColumnDO> list, CmsColumnDO t) {
        List<CmsColumnDO> tlist = new ArrayList<>();
        for (CmsColumnDO n : list) {
            if (n.getParentId().longValue() == t.getId().longValue()) {
                tlist.add(n);
            }
        }
        return tlist;
    }

    /**
     * 判断是否有子节点
     */
    private boolean hasChild(List<CmsColumnDO> list, CmsColumnDO t) {
        return !getChildList(list, t).isEmpty();
    }


    /**
     * 获得自身的代理对象，解决 AOP 生效问题
     *
     * @return 自己
     */
    private CmsColumnServiceImpl getSelf() {
        return SpringUtil.getBean(getClass());
    }





    @Override
    public void test() {
// 更新栏目和科目之间的关联
        List<CmsContentAssignDO> assignList  = cmsContentAssignMapper.selectList(
                new LambdaQueryWrapperX<CmsContentAssignDO>()
                        .eq(CmsContentAssignDO::getCategoryId, 14L));

        for (CmsContentAssignDO assign : assignList){
            assign.setCategoryId(716032787017797L);
            try {
                cmsContentAssignMapper.updateById(assign);
            } catch (Exception e){
                log.error("[moveSubject][更新栏目和科目之间的关联异常] {}", e.getMessage());
            }
        }
    }


}