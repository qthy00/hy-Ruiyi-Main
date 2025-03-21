package cn.iocoder.yudao.module.search.core;

import cn.iocoder.yudao.module.search.controller.admin.model.vo.SearchModelReqVO;

import java.io.IOException;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/18 13:46
 **/
public interface ISearchType {
    /**
     * 检索类型
     */
    String getType();

    /**
     * 添加索引
     *
     * @param dto
     */
    boolean addIndex(SearchModelReqVO dto) throws IOException;

    /**
     * 删除索引
     *
     * @param indexName
     */
    boolean deleteIndex(String indexName) throws IOException;

    /**
     * 添加索引文档
     */
    void addDocument(String indexName, List<BaseDocument> docs) throws  IOException;

    /**
     * 更新索引文档
     */
    void updateDocument(String indexName, List<BaseDocument> docs) throws IOException;

    /**
     * 删除索引文档
     */
    void deleteDocument(String indexName, List<String> documentIds) throws IOException;
}

