package cn.iocoder.yudao.module.search.service;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.model.IModelDataService;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.search.config.SearchAnalyzeType;
import cn.iocoder.yudao.module.search.constant.CmsSearchConstant;
import cn.iocoder.yudao.module.search.vo.ESContentVO;
import cn.iocoder.yudao.module.search.vo.ESQuestionVO;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.ElasticsearchException;
import co.elastic.clients.elasticsearch._types.mapping.DynamicMapping;
import co.elastic.clients.elasticsearch._types.mapping.TypeMapping;
import co.elastic.clients.elasticsearch.core.BulkRequest;
import co.elastic.clients.elasticsearch.core.BulkResponse;
import co.elastic.clients.elasticsearch.core.bulk.BulkOperation;
import co.elastic.clients.elasticsearch.core.bulk.BulkResponseItem;
import co.elastic.clients.elasticsearch.indices.CreateIndexResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
                            .properties("tenantId", p -> p.integer(b -> b))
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


    public void bulkDeleteQuestions(List<Long> ids, Long siteId) {
        if (CollUtil.isEmpty(ids)) return;

        String indexName = CmsSearchConstant.questionIndexName(siteId.toString());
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
}
