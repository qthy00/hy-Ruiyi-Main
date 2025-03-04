package cn.iocoder.yudao.module.search.service;

import cn.iocoder.yudao.module.cms.api.site.CmsSiteApi;
import cn.iocoder.yudao.module.search.constant.CmsSearchConstant;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.ElasticsearchException;
import co.elastic.clients.elasticsearch._types.mapping.TypeMapping;
import co.elastic.clients.elasticsearch.core.bulk.BulkOperation;
import co.elastic.clients.elasticsearch.indices.CreateIndexResponse;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;
import cn.iocoder.yudao.module.search.config.SearchAnalyzeType;

import java.io.IOException;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.search.enums.ErrorCodeConstants.CREATE_INDEX_ERR;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/24 23:09
 **/
@Slf4j
@Service
public class ContentIndexService implements CommandLineRunner {

    @Resource
    private ElasticsearchClient esClient;

    @Resource
    private CmsSiteApi siteService;

    @Override
    public void run(String... args) throws Exception {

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

    public boolean isElasticSearchUnavailable() {
        try {
            return !esClient.ping().value();
        } catch (Exception e) {
            return true;
        }
    }

}
