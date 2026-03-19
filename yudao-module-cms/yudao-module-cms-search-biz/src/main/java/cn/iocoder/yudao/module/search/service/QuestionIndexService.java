package cn.iocoder.yudao.module.search.service;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentAssignMapper;
import cn.iocoder.yudao.module.cms.service.content.question.CmsQuestionService;
import cn.iocoder.yudao.module.search.config.SearchAnalyzeType;
import cn.iocoder.yudao.module.search.constant.CmsSearchConstant;
import cn.iocoder.yudao.module.system.async.AsyncTask;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.ElasticsearchException;
import co.elastic.clients.elasticsearch._types.mapping.DynamicMapping;
import co.elastic.clients.elasticsearch._types.mapping.TypeMapping;
import co.elastic.clients.elasticsearch.core.BulkRequest;
import co.elastic.clients.elasticsearch.core.BulkResponse;
import co.elastic.clients.elasticsearch.core.bulk.BulkResponseItem;
import co.elastic.clients.elasticsearch.indices.CreateIndexResponse;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.search.enums.ErrorCodeConstants.CREATE_INDEX_ERR;

/**
 * @author Lilia
 * @Description
 * @date 2025/6/19 14:52
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionIndexService implements CommandLineRunner {


    private final  ElasticsearchClient esClient;

    private final CmsQuestionService questionService;

    private final AsyncTaskManager asyncTaskManager;

    private final ContentIndexService contentIndexService;

    private final CmsContentAssignMapper cmsContentAssignMapper;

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
        String indexName = CmsSearchConstant.questionIndexName(siteId.toString());
        try {
            boolean exists = esClient.indices().exists(i -> i.index(indexName)).value();
            if (exists) {
                return;
            }

            String analyzeType = SearchAnalyzeType.getValue();

            // 创建索引
            TypeMapping typeMapping = new TypeMapping.Builder()
                    .properties("content", fn -> fn.text(b -> b
                            .analyzer(analyzeType)
                            .fields("suggest", s -> s
                                    .completion(c -> c
                                            .analyzer(analyzeType)
                                            .searchAnalyzer(analyzeType)
                                            .maxInputLength(50)
                                    ))
                    ))
                    .properties("contentId", fn -> fn.long_(b -> b))
                    .properties("siteId", fn -> fn.long_(b -> b))
                    .properties("type", fn -> fn.integer(b -> b))
                    .properties("sourceType", fn -> fn.integer(b -> b))
                    .properties("difficulty", fn -> fn.integer(b -> b))
                    .properties("options", fn -> fn.object(o -> o
                            .dynamic(DynamicMapping.True)
                            .enabled(true) // 默认开启 index，值为 text
                    ))
                    .properties("answer", fn -> fn.text(b -> b.analyzer("ik_max_word")))
                    .properties("analysis", fn -> fn.text(b -> b.analyzer("ik_max_word")))
                    .properties("point", fn -> fn.text(b -> b.analyzer("ik_max_word")))
                    .properties("num", fn -> fn.long_(b -> b))
                    .properties("correctNum", fn -> fn.long_(b -> b))
                    .properties("subjected", fn -> fn.boolean_(b -> b))
                    .properties("duplicated", fn -> fn.boolean_(b -> b))
                    .properties("parentId", fn -> fn.long_(b -> b))
                    .properties("parentSonType", fn -> fn.integer(b -> b))
                    .properties("parentSonOrder", fn -> fn.integer(b -> b))
                    .properties("parentQuestion", fn -> fn.text(b -> b.analyzer("ik_max_word")))
                    .properties("year", fn -> fn.integer(b -> b))
                    .properties("fingerprint", fn -> fn.long_(b -> b))

                    // 嵌套章节信息
                    .properties("classifications", fn -> fn.nested(n -> n
                            .properties("categoryId", p -> p.long_(b -> b))
                            .properties("categoryName", p -> p.keyword(b -> b))
                            .properties("subjectId", p -> p.long_(b -> b))
                            .properties("subjectName", p -> p.keyword(b -> b))
                            .properties("chapterId", p -> p.long_(b -> b))
                            .properties("chapterName", p -> p.keyword(b -> b))
                            .properties("sectionId", p -> p.long_(b -> b))
                            .properties("sectionName", p -> p.keyword(b -> b))
                    ))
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

    private Map<String, Object> newQuestionDoc(CmsQuestionDO question) {
        Map<String, Object> data = new HashMap<>();
        data.put("contentId", question.getContentId());
        data.put("siteId", question.getSiteId());
        data.put("type", question.getType());
        data.put("sourceType", question.getSourceType());
        data.put("difficulty", question.getDifficulty());
        data.put("content", question.getContent());
        data.put("options", question.getOptions());
        data.put("answer", question.getAnswer());
        data.put("analysis", question.getAnalysis());
        data.put("point", question.getPoint());
        data.put("num", question.getNum());
        data.put("correctNum", question.getCorrectNum());
        data.put("parentId", question.getParentId());
        data.put("parentSonType", question.getParentSonType());
        data.put("parentSonOrder", question.getParentSonOrder());
        data.put("parentQuestion", question.getParentQuestion());
        data.put("year", question.getYear());
        data.put("fingerprint", question.getFingerprint());
        data.put("classifications", question.getClassifications());

        return data;
    }

    public void bulkUpsertQuestions(List<CmsQuestionDO> questions, Long siteId) {
        if (CollUtil.isEmpty(questions)) {
            return;
        }
        createIndex(siteId);
        String indexName = CmsSearchConstant.questionIndexName(siteId.toString());

        try {
            BulkRequest.Builder br = new BulkRequest.Builder();

            for (CmsQuestionDO question : questions) {
                Map<String, Object> doc = newQuestionDoc(question);

                br.operations(op -> op
                        .update(u -> u
                                .index(indexName)
                                .id(question.getId().toString())
                                .action(a -> a
                                        .doc(doc)
                                        .docAsUpsert(true)
                                ))
                );
            }
            BulkResponse response = esClient.bulk(br.build());
            handleBulkErrors(response);
        } catch (ElasticsearchException | IOException e) {
            AsyncTaskManager.addErrMessage(e.getMessage());
            log.error("Bulk update ES index documents failed", e);
        }
    }


    public void bulkDeleteQuestions(List<Long> ids, Long siteId) throws IOException {
        if (CollUtil.isEmpty(ids)) return;
        String indexName = CmsSearchConstant.questionIndexName(siteId.toString());

        boolean exists = esClient.indices().exists(fn -> fn.index(indexName)).value();
        if (!exists) {
            return;
        }

        List<List<Long>> batches = CollUtil.split(ids, 1000);

        for (List<Long> batch : batches) {
            BulkRequest.Builder br = new BulkRequest.Builder();

            for (Long id : batch) {
                br.operations(op -> op
                        .delete(d -> d
                                .index(indexName)
                                .id(id.toString())));
            }

            try {
                BulkResponse response = esClient.bulk(br.build());
                handleBulkErrors(response);
            } catch (IOException | ElasticsearchException e) {
                log.error("Bulk delete failed", e);
                AsyncTaskManager.addErrMessage(e.getMessage());
            }
        }
    }

    private void handleBulkErrors(BulkResponse response) {
        if (response.errors()) {
            for (BulkResponseItem item : response.items()) {
                if (item.error() != null) {
                    log.error("Bulk operation failed for ID {}: {}", item.id(), item.error().reason());
                    AsyncTaskManager.addErrMessage("ES操作失败: " + item.id() + " -> " + item.error().reason());
                }
            }
        }
    }

    public AsyncTask rebuildAll(Long siteId) {
        AsyncTask asyncTask = new AsyncTask() {

            @Override
            public void run0() {
                try {
                    String indexName = CmsSearchConstant.questionIndexName(siteId.toString());
                    boolean exists = esClient.indices().exists(fn -> fn.index(indexName)).value();
                    if (exists) {
                        contentIndexService.deleteIndex(indexName);
                    }
                    createIndex(siteId);

                    rebuildQuestions(siteId);

                    this.setProgressInfo(100, "重建题目索引完成");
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

    private void rebuildQuestions(Long siteId) throws InterruptedException {
        long total = questionService.dao().lambdaQuery().count();
        log.info("开始重建题目索引，siteId: {}, 总数量: {}", siteId, total);

        if (total == 0) {
            AsyncTaskManager.setTaskProgressInfo(100, "无题目数据可重建");
            return;
        }

        final long pageSize = 1000;
        long totalPages = (total + pageSize - 1) / pageSize;

        for (int pageIndex = 0; pageIndex < totalPages; pageIndex++) {
            // 优先检查任务是否被用户中断
            AsyncTaskManager.checkInterrupt();

            Page<CmsQuestionDO> page = questionService.dao()
                    .page(new Page<>(pageIndex + 1, pageSize, false));

            List<CmsQuestionDO> records = page.getRecords();
            if (CollUtil.isNotEmpty(records)) {
                // 查询内容关联的分类信息
                Set<Long> contentIds = records.stream().map(CmsQuestionDO::getContentId).collect(Collectors.toSet());

                List<CmsContentAssignDO> assignList = cmsContentAssignMapper
                        .selectList(CmsContentAssignDO::getInfoId, contentIds);

                Map<Long, List<CmsContentAssignDO>> assignMap = assignList.stream()
                        .collect(Collectors.groupingBy(CmsContentAssignDO::getInfoId));

                // 2. 使用 parallelStream 进行并行分类赋值
                records.parallelStream().forEach(q -> {
                    List<CmsContentAssignDO> rawAssigns = assignMap.get(q.getContentId());
                    if (CollUtil.isNotEmpty(rawAssigns)) {
                        List<CmsClassificationsReqVO> assigns =
                                BeanUtils.toBean(rawAssigns, CmsClassificationsReqVO.class);
                        q.setClassifications(assigns);
                    }
                });

                bulkUpsertQuestions(records, siteId);
            }
            // 设置任务进度
            int progress = (int) (((pageIndex + 1) * 100) / totalPages);
            AsyncTaskManager.setTaskProgressInfo(Math.min(progress, 99),
                    String.format("正在重建索引 [%d/%d]", (pageIndex + 1) * pageSize, total));
        }
        AsyncTaskManager.setTaskProgressInfo(100, "题目索引重建完成");
    }



    public void bulkUpdateQuestions(List<Long> questionIds, Long siteId) {
        List<CmsQuestionDO> records = questionService.dao().lambdaQuery()
                .in(CmsQuestionDO::getId, questionIds)
                .list();

        if (CollUtil.isNotEmpty(records)) {
            // 查询内容关联的分类信息
            Set<Long> contentIds = records.stream().map(CmsQuestionDO::getContentId).collect(Collectors.toSet());

            List<CmsContentAssignDO> assignList = cmsContentAssignMapper
                    .selectList(CmsContentAssignDO::getInfoId, contentIds);

            Map<Long, List<CmsContentAssignDO>> assignMap = assignList.stream()
                    .collect(Collectors.groupingBy(CmsContentAssignDO::getInfoId));

            // 2. 使用 parallelStream 进行并行分类赋值
            records.parallelStream().forEach(q -> {
                List<CmsContentAssignDO> rawAssigns = assignMap.get(q.getContentId());
                if (CollUtil.isNotEmpty(rawAssigns)) {
                    List<CmsClassificationsReqVO> assigns =
                            BeanUtils.toBean(rawAssigns, CmsClassificationsReqVO.class);
                    q.setClassifications(assigns);
                }
            });

            bulkUpsertQuestions(records, siteId);
        }

    }
}
