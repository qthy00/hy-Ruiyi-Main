package cn.iocoder.yudao.module.search.service;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.collection.ArrayUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsQuestionAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.cms.fixed.ContentStatus;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.search.dal.doc.ESContent;
import cn.iocoder.yudao.module.search.vo.ESContentVO;
import cn.iocoder.yudao.module.system.async.AsyncTask;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.IContent;
import cn.iocoder.yudao.module.cms.service.content.IContentType;
import cn.iocoder.yudao.module.cms.service.internal.impl.InternalDataType_Content;
import cn.iocoder.yudao.module.cms.service.model.IModelDataService;
import cn.iocoder.yudao.module.cms.utils.ContentCoreUtils;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import cn.iocoder.yudao.module.search.constant.CmsSearchConstant;
import cn.iocoder.yudao.module.search.properties.EnableIndexProperty;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.ElasticsearchException;
import co.elastic.clients.elasticsearch._types.mapping.TypeMapping;
import co.elastic.clients.elasticsearch.core.GetResponse;
import co.elastic.clients.elasticsearch.core.bulk.BulkOperation;
import co.elastic.clients.elasticsearch.indices.CreateIndexResponse;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;
import cn.iocoder.yudao.module.search.config.SearchAnalyzeType;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.search.enums.ErrorCodeConstants.CREATE_INDEX_ERR;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/24 23:09
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class ContentIndexService implements CommandLineRunner {


    private final  ElasticsearchClient esClient;

    private final CmsSiteService siteService;

    private final CmsColumnService catalogService;

    private final  CmsContentService contentService;

    private final AsyncTaskManager asyncTaskManager;

    private final IModelDataService extendModelService;

    @Override
    public void run(String... args) throws Exception {

    }

    public boolean isElasticSearchUnavailable() {
        try {
            return !esClient.ping().value();
        } catch (Exception e) {
            return true;
        }
    }

    public void createIndex(Long siteId) {
        log.info("创建索引");

        String indexName = CmsSearchConstant.indexName(siteId.toString());
        try {
            boolean exists = esClient.indices().exists(i -> i.index(indexName)).value();
            if (exists) {
                return;
            }

            String analyzeType = SearchAnalyzeType.getValue();

            // 创建索引
            TypeMapping typeMapping = new TypeMapping.Builder()
                    .properties("title", fn -> fn.text(b -> b
                            .analyzer(analyzeType)
                            .fields("suggest", s -> s
                                    .completion(c -> c
                                            .analyzer(analyzeType)
                                            .searchAnalyzer(analyzeType)
                                            .maxInputLength(50)
                                    ))
                    ))
                    .properties("fullText", fn -> fn.text(b -> b
                            .analyzer(analyzeType)
                    ))
                    .properties("keywords", fn -> fn
                            .keyword(b -> b.index(false)
                            )
                    )
                    .properties("tags", fn -> fn.keyword(b -> b.index(false)))
                    .properties("contentType", fn -> fn.keyword(b -> b))
                    .properties("catalogAncestors", fn -> fn.keyword(b -> b))
                    .properties("logo", fn -> fn.keyword(b -> b.index(false)))
                    .properties("author", fn -> fn.keyword(b -> b))
                    .properties("editor", fn -> fn.keyword(b -> b))
                    .properties("status", fn -> fn.keyword(b -> b))
                    .properties("publishDate", fn -> fn.long_(l -> l))
                    .build();
            CreateIndexResponse response = esClient.indices().create(fn -> fn
                    .index(indexName)
                    .mappings(typeMapping));
            if (!response.acknowledged()) {
                throw exception(CREATE_INDEX_ERR);
            }
        } catch (IOException e) {
            log.error("Create elasticsearch index failed: {}", indexName, e);
        }

    }




    public void rebuildCatalog(CmsColumnDO catalog, boolean includeChild) throws InterruptedException {
        CmsSiteDO site = this.siteService.getSite(catalog.getSiteId());
        Boolean enableIndex = EnableIndexProperty.getValue(catalog.getConfigProps(), site.getConfigProps());
        if (YesOrNo.isYes(enableIndex)) {

            MPJLambdaWrapper<CmsContentDO> queryWrapper = new MPJLambdaWrapper<CmsContentDO>()
                    .leftJoin(CmsQuestionAssignDO.class, CmsQuestionAssignDO::getInfoId, CmsContentDO::getId)
                    .eq(CmsQuestionAssignDO::getCategoryId, catalog.getId())
                    .ne(CmsContentDO::getCopyType, ContentCopyType.Mapping)
                    .eq(CmsContentDO::getStatus, ContentStatus.PUBLISHED)
                    .ne(CmsContentDO::getLinkFlag, YesOrNo.YES);

            Long total = contentService.getContentCountByQuery(queryWrapper);
            long pageSize = 200;
            int count = 1;
            for (int i = 0; i * pageSize < total; i++) {
                try {
                    AsyncTaskManager.setTaskProgressInfo((int) (count++ * 100 / total),
                            "正在重建栏目【" + catalog.getName() + "】内容索引");
                    AsyncTaskManager.checkInterrupt(); // 允许中断
                    PageParam pageParam = new PageParam().setPageNo(i+1).setPageSize((int) pageSize);
                    PageResult<CmsContentDO> pageResult = contentService.getContentPageByQuery(pageParam, queryWrapper);
                    batchContentDoc(site, catalog, pageResult.getList());
                } catch (IOException e) {
                    log.error("Create es documents fail.", e);
                    AsyncTaskManager.addErrMessage(e.getMessage());
                }
            }
        }
    }

    private void batchContentDoc(CmsSiteDO site, CmsColumnDO catalog, List<CmsContentDO> contents) throws IOException {
        if (contents.isEmpty()) {
            return;
        }
        List<BulkOperation> bulkOperationList = new ArrayList<>(contents.size());
        for (CmsContentDO xContent : contents) {
            // 判断栏目/站点配置是否生成索引
            Boolean enableIndex = EnableIndexProperty.getValue(catalog.getConfigProps(), site.getConfigProps());
            if (YesOrNo.isYes(enableIndex)) {
                try {
                    IContentType contentType = ContentCoreUtils.getContentType(xContent.getContentType());
                    IContent<?> icontent = contentType.loadContent(xContent);
                    BulkOperation bulkOperation = BulkOperation.of(b ->
                            b.update(up -> up.index(CmsSearchConstant.indexName(xContent.getSiteId().toString()))
                                    .id(xContent.getId().toString())
                                    .action(action -> action.docAsUpsert(true).doc(newESContentDoc(icontent))))
                    );
                    bulkOperationList.add(bulkOperation);
                } catch (Exception e) {
                    log.error("Generate es content instance fail.", e);
                    AsyncTaskManager.addErrMessage(e.getMessage());
                }
            }
        }
        if (!bulkOperationList.isEmpty()) {
            esClient.bulk(bulk -> bulk.operations(bulkOperationList));
        }
    }

    private Map<String, Object> newESContentDoc(IContent<?> content) {

        Map<String, Object> data = new HashMap<>();
        data.put("contentId", content.getContentEntity().getId());
        data.put("contentType", content.getContentEntity().getContentType());
        data.put("siteId", content.getSiteId());
        data.put("catalogIds", content.getCatalogIds());
        data.put("author", content.getContentEntity().getAuthor());
        data.put("editor", content.getContentEntity().getEditor());
        data.put("keywords", content.getContentEntity().getKeywords());
        data.put("tags", content.getContentEntity().getTags());
        data.put("createTime", content.getContentEntity().getCreateTime().toEpochSecond(ZoneOffset.UTC));
        data.put("logo", ArrayUtils.firstOrElse(content.getContentEntity().getImages(), StringUtils.EMPTY));
        data.put("status", content.getContentEntity().getStatus());
        data.put("publishDate", content.getContentEntity().getPublishDate().toEpochSecond(ZoneOffset.UTC));
        data.put("link", InternalUrlUtils.getInternalUrl(InternalDataType_Content.ID, content.getContentEntity().getId()));
        data.put("title", content.getContentEntity().getTitle());
        data.put("summary", content.getContentEntity().getSummary());
        data.put("fullText", content.getFullText());
        // 扩展模型数据
        this.extendModelService.getModelData(content.getContentEntity(), content.getCatalogs()).forEach(fd -> {
            switch (fd.getValue()) {
                case LocalDateTime date -> data.put(fd.getFieldName(), date.toInstant(ZoneOffset.UTC).toEpochMilli());
                case LocalDate date ->
                        data.put(fd.getFieldName(), date.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli());
                case Instant date -> data.put(fd.getFieldName(), date.toEpochMilli());
                case null, default -> data.put(fd.getFieldName(), fd.getValue());
            }
        });
        return data;
    }

    /**
     * 创建/更新内容索引Document
     */
    public void createContentDoc(IContent<?> content) {
        CmsSiteDO site = siteService.getSite(content.getSiteId());
        createIndex(content.getSiteId());
        // 判断栏目/站点配置是否生成索引
        List<CmsColumnDO> catalogs = content.getCatalogs();
        for (CmsColumnDO catalog : catalogs){
            Boolean enableIndex = EnableIndexProperty.getValue(catalog.getConfigProps(), content.getSite().getConfigProps());
            if (YesOrNo.isNo(enableIndex)) {
                return;
            }
        }

        try {
            esClient.update(fn -> fn
                    .index(CmsSearchConstant.indexName(content.getSiteId().toString()))
                    .id(content.getContentEntity().getId().toString())
                    .doc(newESContentDoc(content))
                    .docAsUpsert(true), ESContentVO.class);
        } catch (ElasticsearchException | IOException e) {
            AsyncTaskManager.addErrMessage(e.getMessage());
            log.error("Update es index document failed", e);
        }
    }

    /**
     * 删除内容索引
     */
    public void deleteContentDoc(Long siteId, List<Long> contentIds) throws ElasticsearchException, IOException{
        createIndex(siteId);
        List<BulkOperation> bulkOperationList = contentIds.stream().map(contentId -> BulkOperation
                .of(b -> b.delete(dq -> dq
                        .index(CmsSearchConstant.indexName(siteId.toString()))
                        .id(contentId.toString())
                ))).toList();
        this.esClient.bulk(bulk -> bulk.operations(bulkOperationList));
    }

    /**
     * 删除站点索引库
     */
    public void deleteIndex(Long siteId) throws IOException {
        String indexName = CmsSearchConstant.indexName(siteId.toString());
        deleteIndex(indexName);
    }
    public void deleteIndex(String indexName) throws IOException {
        boolean exists = esClient.indices().exists(fn -> fn.index(indexName)).value();
        if (!exists) {
            return;
        }
        esClient.indices().delete(fn -> fn.index(indexName));
        while(exists) {
            exists = esClient.indices().exists(fn -> fn.index(indexName)).value();
            if (exists) {
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    log.warn(e.getMessage(), e);
                }
            }
        }
    }

    /**
     * 获取指定内容索引详情
     *
     * @param contentId 内容ID
     * @return 索引Document详情
     */
    public ESContent getContentDocDetail(Long siteId, Long contentId) throws IOException {
        createIndex(siteId);
        GetResponse<ESContent> res = this.esClient.get(qb -> qb
                        .index(CmsSearchConstant.indexName(siteId.toString()))
                        .id(contentId.toString()),
                ESContent.class);
        return res.source();
    }
    /**
     * 重建指定站点所有内容索引
     */
    public AsyncTask rebuildAll(Long siteId) {
        AsyncTask asyncTask = new AsyncTask() {

            @Override
            public void run0() {
                try {
                    String indexName = CmsSearchConstant.indexName(siteId.toString());
                    boolean exists = esClient.indices().exists(fn -> fn.index(indexName)).value();
                    if (exists) {
                        // 先删除内容索引文档
                        deleteContentIndices(siteId);
                        deleteIndex(indexName);
                    }
                    createIndex(siteId);

                    List<CmsColumnDO> catalogs = catalogService.selectListBySiteId(siteId);
                    for (CmsColumnDO catalog : catalogs) {
                        rebuildCatalog(catalog, false);
                    }
                    this.setProgressInfo(100, "重建全站索引完成");
                } catch (Exception e) {
                    log.error("RebuildAllContentIndex failed.", e);
                    addErrorMessage(e.getMessage());
                }
            }
        };
        asyncTask.setTaskId("RebuildAllContentIndex");
        asyncTask.setType("ContentCore");
        asyncTask.setInterruptible(true);
        this.asyncTaskManager.execute(asyncTask);
        return asyncTask;
    }

    private void deleteContentIndices(Long siteId) throws IOException {
        createIndex(siteId);
        // 删除站点索引文档数据
        long total = this.contentService.dao().lambdaQuery().eq(CmsContentDO::getSiteId, siteId).count();
        long pageSize = 1000;
        for (int i = 0; i * pageSize < total; i++) {
            List<Long> contentIds = this.contentService.dao().lambdaQuery()
                    .select(List.of(CmsContentDO::getId))
                    .eq(CmsContentDO::getSiteId, siteId)
                    .page(new Page<>(i, pageSize, false))
                    .getRecords().stream().map(CmsContentDO::getId).toList();
            deleteContentDoc(siteId, contentIds);
        }
    }
}
