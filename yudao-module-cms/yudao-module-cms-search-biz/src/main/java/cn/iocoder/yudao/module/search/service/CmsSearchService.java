package cn.iocoder.yudao.module.search.service;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.search.controller.admin.vo.CmsSearchPageReqVO;
import cn.iocoder.yudao.module.search.controller.admin.vo.CmsSearchQuestionReqVO;
import cn.iocoder.yudao.module.search.dal.doc.CmsQuestionDoc;
import cn.iocoder.yudao.module.search.dal.doc.ESContent;
import cn.iocoder.yudao.module.search.vo.ESContentVO;
import cn.iocoder.yudao.module.search.vo.ESQuestionVO;
import cn.iocoder.yudao.module.system.async.AsyncTask;
import jakarta.validation.Valid;

import java.io.IOException;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/1/20 22:15
 **/
public interface CmsSearchService {
    /**
     * 查询题目列表
     */
    PageResult<CmsQuestionDoc> queryDocument(CmsSearchQuestionReqVO reqVO);
    /**
     * 分页处理文档数据，计算并更新 fingerprint
     *
     * @param pageSize 每页大小
     */
    void updateFingerprint(int pageSize);

    //List<List<ESQuestionVO>> groupDocuments(Integer threshold) throws IOException;

    //@Override
    //public List<List<ESQuestionVO>> groupDocuments(Integer threshold) throws IOException {
    //    // 1. 批量拉取所有文档
    //    List<ESQuestionVO> docs = fetchAllDocuments(null);
    //    int n = docs.size();
    //    if(n == 0){
    //        return new ArrayList<>();
    //    }
    //
    //    // 2. 根据 duplicateRate 计算允许的最大 Hamming 距离
    //    // 例如：80% 相似则允许 64 * (1 - 0.8) = 12.8，即 12 或 13 位差异（这里取整为 12）
    //    double rate = threshold / 100.0;
    //    int allowedDistance = (int) Math.floor(64 * (1 - rate));
    //
    //    // 3. 构建“桶”： Map<桶标识, List<文档索引>>
    //    // 每个文档可能进入多个桶（每个片段都生成一个桶标识）
    //    Map<String, List<Integer>> buckets = new HashMap<>();
    //    for (int i = 0; i < n; i++) {
    //        long fp = docs.get(i).getFingerprint();
    //        if(fp == 0) {
    //            continue;
    //        }
    //        for (int seg = 0; seg < SEGMENTS; seg++) {
    //            long segmentValue = (fp >> (seg * BITS_PER_SEGMENT)) & 0xFFFFL;
    //            String bucketKey = seg + "_" + segmentValue;
    //            buckets.computeIfAbsent(bucketKey, k -> new ArrayList<>()).add(i);
    //        }
    //    }
    //
    //    // 4. 利用桶来生成候选比较对，避免全量两两比较
    //    // 用 Set 存储候选对，避免重复比较（候选对用 (i,j) 的形式，其中 i<j）
    //    Set<Pair> candidatePairs = new HashSet<>();
    //    for (List<Integer> bucket : buckets.values()) {
    //        int size = bucket.size();
    //        if (size <= 1) {
    //            continue;
    //        }
    //        for (int i = 0; i < size; i++) {
    //            for (int j = i + 1; j < size; j++) {
    //                candidatePairs.add(new Pair(bucket.get(i), bucket.get(j)));
    //            }
    //        }
    //    }
    //
    //    // 5. 利用 Union-Find（并查集）将相似文档合并为同一组
    //    UnionFind uf = new UnionFind(n);
    //    for (Pair pair : candidatePairs) {
    //        int i = pair.i, j = pair.j;
    //        // 如果已经归在同一组，跳过
    //        if (uf.find(i) == uf.find(j)) {
    //            continue;
    //        }
    //        long fp1 = docs.get(i).getFingerprint();
    //        long fp2 = docs.get(j).getFingerprint();
    //        if (hammingDistance(fp1, fp2) <= allowedDistance) {
    //            uf.union(i, j);
    //        }
    //    }
    //
    //    // 6. 根据并查集结果构造分组结果
    //    Map<Integer, List<ESQuestionVO>> groupMap = new HashMap<>();
    //    for (int i = 0; i < n; i++) {
    //        int root = uf.find(i);
    //        groupMap.computeIfAbsent(root, k -> new ArrayList<>()).add(docs.get(i));
    //    }
    //    groupMap.entrySet().removeIf(entry -> entry.getValue() != null && entry.getValue().size() == 1);
    //
    //    return new ArrayList<>(groupMap.values());
    //}

    List<List<ESQuestionVO>> groupDocumentsImprovedBucketing(Integer threshold, Long categoryId, Long siteId) throws IOException;

    PageResult<List<ESQuestionVO>> groupDuplicateDocuments(CmsSearchQuestionReqVO reqVO) throws IOException;

    PageResult<ESContentVO> selectDocumentList(CmsSearchPageReqVO reqVO, Long siteId) throws IOException;

    AsyncTask startSearchTask(@Valid CmsSearchQuestionReqVO reqVO);

    PageResult<List<ESQuestionVO>> getGroupPage(String taskId, int pageNo, int pageSize);

}
