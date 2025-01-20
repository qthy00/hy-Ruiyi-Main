package cn.iocoder.yudao.module.search.service;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.search.controller.admin.vo.CmsSearchQuestionReqVO;
import cn.iocoder.yudao.module.search.vo.CmsQuestionDoc;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.TotalHits;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

import static cn.iocoder.yudao.module.search.constant.CmsSearchConstant.QUESTION_FIELD_CONTENT;
import static cn.iocoder.yudao.module.search.constant.CmsSearchConstant.QUESTION_INDEX_NAME;

/**
 * @author Lilia
 * @Description
 * @date 2025/1/15 22:01
 **/
@Service
public class CmsSearchServiceImpl implements CmsSearchService {

    @Resource
    private ElasticsearchClient esClient;

    @Override
    public PageResult<CmsQuestionDoc> queryDocument(CmsSearchQuestionReqVO reqVO) {
        try {
            SearchResponse<CmsQuestionDoc> response = esClient.search(s -> s
                    .index(QUESTION_INDEX_NAME)
                    .query(q -> q
                            .moreLikeThis(m -> m
                                    .fields(QUESTION_FIELD_CONTENT)
                                    .minTermFreq(1)
                                    .minDocFreq(1)
                                    .like(l -> l
                                            .text(reqVO.getKeyword())
                                    )
                            )
                    ).highlight(h -> h
                            .fields(QUESTION_FIELD_CONTENT, hf -> hf
                                    .preTags("<em>")
                                    .postTags("</em>")
                            )
                    ).from((reqVO.getPageNo() - 1) * reqVO.getPageSize())
                    .size(reqVO.getPageSize()), CmsQuestionDoc.class);

            long total = 0L;
            TotalHits totalHits = response.hits().total();
            if (totalHits != null) {
                total = totalHits.value();
            }
            List<CmsQuestionDoc> list = response.hits().hits().stream()
                    .map(hit -> {
                        CmsQuestionDoc doc = hit.source();
                        // 提取高亮内容
                        if (doc != null) {
                            if (hit.highlight() != null && hit.highlight().containsKey(QUESTION_FIELD_CONTENT)) {
                                List<String> highlights  = hit.highlight().get(QUESTION_FIELD_CONTENT);
                                if (!highlights.isEmpty()) {
                                    doc.setContent(highlights.getFirst());
                                }
                            }
                            //  提取文档ID
                            doc.setId(hit.id());
                        }

                        return doc;
                    })
                    .filter(Objects::nonNull)
                    .toList();

            return new PageResult<>(list, total);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    // 查询索引是否存在
    //public boolean indexExists(String indexName) throws IOException {
    //    return esClient.indices().exists(i -> i.index(indexName)).value();
    //}
    //
    //// 示例方法：索引文档
    //public void indexDocument(String indexName, String documentId, Object document) throws IOException {
    //    esClient.index(i -> i
    //            .index(indexName)
    //            .id(documentId)
    //            .document(document)
    //    );
    //}
    //
    //// 示例方法：查询文档
    //public <T> T getDocument(String indexName, String documentId, Class<T> documentClass) throws IOException {
    //    return esClient.get(g -> g
    //                    .index(indexName)
    //                    .id(documentId),
    //            documentClass).source();
    //}


}
