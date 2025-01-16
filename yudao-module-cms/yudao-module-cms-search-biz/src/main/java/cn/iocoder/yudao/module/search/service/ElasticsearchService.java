package cn.iocoder.yudao.module.search.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;

/**
 * @author Lilia
 * @Description
 * @date 2025/1/15 22:01
 **/
@Service
public class ElasticsearchService {

    @Resource
    private ElasticsearchClient esClient;

    // 查询索引是否存在
    public boolean indexExists(String indexName) throws IOException {
        return esClient.indices().exists(i -> i.index(indexName)).value();
    }

    // 示例方法：索引文档
    public void indexDocument(String indexName, String documentId, Object document) throws IOException {
        esClient.index(i -> i
                .index(indexName)
                .id(documentId)
                .document(document)
        );
    }

    // 示例方法：查询文档
    public <T> T getDocument(String indexName, String documentId, Class<T> documentClass) throws IOException {
        return esClient.get(g -> g
                        .index(indexName)
                        .id(documentId),
                documentClass).source();
    }
}
