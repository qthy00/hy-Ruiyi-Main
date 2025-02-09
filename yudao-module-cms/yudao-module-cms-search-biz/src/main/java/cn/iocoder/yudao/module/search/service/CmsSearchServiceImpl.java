package cn.iocoder.yudao.module.search.service;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.cms.api.question.CmsQuestionApi;
import cn.iocoder.yudao.module.cms.api.question.dto.QuestionDto;
import cn.iocoder.yudao.module.search.controller.admin.vo.CmsSearchQuestionReqVO;
import cn.iocoder.yudao.module.search.dal.redis.dto.CmsQuestionRedisDAO;
import cn.iocoder.yudao.module.infra.tools.string.SimHashUtil;
import cn.iocoder.yudao.module.search.vo.CmsQuestionDoc;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.OpenPointInTimeResponse;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.TotalHits;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.Nullable;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.IntStream;

import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.module.search.constant.CmsSearchConstant.*;

/**
 * @author Lilia
 * @Description
 * @date 2025/1/15 22:01
 **/
@Service
@Slf4j
public class CmsSearchServiceImpl implements CmsSearchService {

    @Resource
    private ElasticsearchClient esClient;

    @Resource
    private CmsQuestionApi cmsQuestionApi;

    @Resource
    private CmsQuestionRedisDAO questionRedisDAO;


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

    @Override
    public void updateFingerprint(int pageSize) {
        int offset = 0;
        while (true) {
            // 分页查询数据
            List<QuestionDto> documents = cmsQuestionApi.selectQuestionsByPage(offset, pageSize);
            if (documents.isEmpty()) {
                break; // 如果没有数据，退出循环
            }

            // 遍历当前页的数据
            for (QuestionDto document : documents) {
                String text = document.getContent() + " " + document.getOptionBox();
                // 清洗文本，只保留字母、数字和中文字符, 避免了正则表达式的开销，适合处理大量数据
                StringBuilder cleanedText = new StringBuilder();
                for (char c : text.toCharArray()) {
                    if (Character.isLetterOrDigit(c) || Character.toString(c).matches("[\\u4e00-\\u9fa5]")) {
                        cleanedText.append(c);
                    }
                }
                text = cleanedText.toString();

                // 计算 SimHash
                long fingerprint = SimHashUtil.computeSimHash(text);
                // 更新 fingerprint 字段
                cmsQuestionApi.updateFingerprint(document.getId(), fingerprint);
            }
            // 更新偏移量
            offset += pageSize;
        }
    }


    /**
     * 利用 PIT + search_after 批量拉取所有文档。
     * 需设置合理的时间及 size 参数。
     */
    public List<CmsQuestionDoc> fetchAllDocuments(Long categoryId) throws IOException {
        List<CmsQuestionDoc> allDocs = new ArrayList<>();
        // 1. 打开一个 PIT，指定 keep_alive 时间（例如 2 分钟）
        OpenPointInTimeResponse pitResponse = esClient.openPointInTime(s -> s
                .index(QUESTION_INDEX_NAME)
                .keepAlive(t -> t.time("2m"))
        );
        String pitId = pitResponse.id();

        // 初始化 searchAfter 为 null（首次查询时传 null）
        //AtomicReference<List<Object>> searchAfterRef = new AtomicReference<>(null);
        try {
            // 2. 首次查询，使用 PIT 进行搜索，采用 _shard_doc 作为排序字段，
            //    size 参数控制每批返回的文档数量
            SearchRequest.Builder searchRequest = new SearchRequest.Builder()
                    .pit(p -> p.id(pitId).keepAlive(t -> t.time("2m")))
                    .sort(so -> so.field(f -> f.field("_shard_doc")))
                    .size(1000);

            // 2. 构造公共查询条件：默认筛选 deleted 为 false，如 categoryId 不为空，则额外添加 categoryId 过滤
            Query deletedFilter = Query.of(q -> q.term(t -> t.field(DELETED_FIELD).value(false)));
            BoolQuery.Builder boolQuery = new BoolQuery.Builder().must(deletedFilter);
            if (categoryId != null) {
                Query categoryFilter = Query.of(q -> q.term(t -> t.field(CATEGORY_ID_FIELD).value(categoryId)));
                boolQuery.must(categoryFilter);
            }
            Query baseQuery = Query.of(q -> q.bool(boolQuery.build()));

            // 获取 search_after 参数（取最后一条文档的 sort 值）
            List<FieldValue> searchAfter = null;

            // 3. 循环查询后续批次，直到没有更多数据
            while (true) {
                SearchRequest.Builder requestBuilder = new SearchRequest.Builder()
                        .pit(p -> p.id(pitId).keepAlive(t -> t.time("2m")))
                        .query(baseQuery)
                        .sort(so -> so.field(f -> f.field("_shard_doc").order(SortOrder.Asc)))
                        .size(1000);

                // 如果上一次查询有返回值，则设置 search_after 参数
                if (searchAfter != null) {
                    requestBuilder.searchAfter(searchAfter);
                }


                SearchResponse<CmsQuestionDoc> response = esClient.search(requestBuilder.build(), CmsQuestionDoc.class);

                // 如果当前批次没有返回任何文档，则退出循环
                List<Hit<CmsQuestionDoc>> hits  = response.hits().hits();
                if (hits .isEmpty()) {
                    break;
                }

                List<CmsQuestionDoc> docs = hits.stream()
                        .map(hit -> getQuestionDoc(hit, hit.source()))
                        .toList();
                allDocs.addAll(docs);

                // 更新 search_after 参数
                searchAfter = hits.getLast().sort();
            }
        } finally {
            //  关闭 PIT，释放 ES 资源
            esClient.closePointInTime(c -> c.id(pitId));
        }
        return allDocs;
    }

    private static @Nullable CmsQuestionDoc getQuestionDoc(Hit<CmsQuestionDoc> hit, CmsQuestionDoc doc) {
        if (doc != null) {
            //  提取文档ID
            doc.setId(hit.id());
        }
        return doc;
    }


    /**
     * 根据用户传入的重复率对文档进行分组。
     * @param threshold 用户期望重复率，例如 "80%"，此处用于计算允许的最大 Hamming 距离
     * @return 分组后的文档列表，每个子列表是一组相似（重复）的文档
     */
    @Override
    public List<List<CmsQuestionDoc>> groupDocuments(Integer threshold) throws IOException {
        long startTime = System.currentTimeMillis();
        // 1. 批量拉取所有文档
        List<CmsQuestionDoc> docs = fetchAllDocuments(null);
        int n = docs.size();
        if(n == 0){
            return new ArrayList<>();
        }

        // 2. 根据 duplicateRate 计算允许的最大 Hamming 距离
        // 例如：80% 相似则允许 64 * (1 - 0.8) = 12.8，即 12 或 13 位差异（这里取整为 12）
        double rate = threshold / 100.0;
        int allowedDistance = (int) Math.floor(64 * (1 - rate));

        // 3. 构建“桶”： Map<桶标识, List<文档索引>>
        // 每个文档可能进入多个桶（每个片段都生成一个桶标识）
        Map<String, List<Integer>> buckets = new HashMap<>();
        for (int i = 0; i < n; i++) {
            long fp = docs.get(i).getFingerprint();
            if(fp == 0) {
                continue;
            }
            for (int seg = 0; seg < SEGMENTS; seg++) {
                long segmentValue = (fp >> (seg * BITS_PER_SEGMENT)) & 0xFFFFL;
                String bucketKey = seg + "_" + segmentValue;
                buckets.computeIfAbsent(bucketKey, k -> new ArrayList<>()).add(i);
            }
        }

        // 4. 利用桶来生成候选比较对，避免全量两两比较
        // 用 Set 存储候选对，避免重复比较（候选对用 (i,j) 的形式，其中 i<j）
        Set<Pair> candidatePairs = new HashSet<>();
        for (List<Integer> bucket : buckets.values()) {
            int size = bucket.size();
            if (size <= 1) {
                continue;
            }
            for (int i = 0; i < size; i++) {
                for (int j = i + 1; j < size; j++) {
                    candidatePairs.add(new Pair(bucket.get(i), bucket.get(j)));
                }
            }
        }

        // 5. 利用 Union-Find（并查集）将相似文档合并为同一组
        UnionFind uf = new UnionFind(n);
        for (Pair pair : candidatePairs) {
            int i = pair.i, j = pair.j;
            // 如果已经归在同一组，跳过
            if (uf.find(i) == uf.find(j)) {
                continue;
            }
            long fp1 = docs.get(i).getFingerprint();
            long fp2 = docs.get(j).getFingerprint();
            if (hammingDistance(fp1, fp2) <= allowedDistance) {
                uf.union(i, j);
            }
        }

        // 6. 根据并查集结果构造分组结果
        Map<Integer, List<CmsQuestionDoc>> groupMap = new HashMap<>();
        for (int i = 0; i < n; i++) {
            int root = uf.find(i);
            groupMap.computeIfAbsent(root, k -> new ArrayList<>()).add(docs.get(i));
        }
        groupMap.entrySet().removeIf(entry -> entry.getValue() != null && entry.getValue().size() == 1);

        long endTime = System.currentTimeMillis();
        System.out.println("Execution time:~~~~~~~~~~~~~~~~~~ " + (endTime - startTime) + " ms");
        return new ArrayList<>(groupMap.values());
    }

    public List<List<CmsQuestionDoc>> groupDocumentsImprovedBucketing(Integer threshold, Long categoryId) throws IOException {
        long startTime = System.currentTimeMillis();
        // 1. 批量拉取所有文档
        List<CmsQuestionDoc> docs = fetchAllDocuments(categoryId);
        int n = docs.size();
        System.out.println("题目: ~~~~~~~~~~~~~~~~~~" + n + " 条");
        if(n == 0){
            return new ArrayList<>();
        }
        long endTime = System.currentTimeMillis();
        System.out.println("累计耗时1: ~~~~~~~~~~~~~~~~~~" + (endTime - startTime)/1000 + " s");

        // 2. 根据用户传入的相似率（threshold: 50-90）计算允许的最大 Hamming 距离
        // 例如：threshold 为 90 表示要求 90% 相似，
        // 则允许 64 * (1 - 0.9) = 6.4，向下取整得到 6 位差异（或根据业务要求向上取整为 7 位）
        double rate = threshold / 100.0;
        int allowedDistance = (int) Math.floor(64 * (1 - rate));

        // 3. 改进分桶：引入多种桶划分策略
        // 每种策略定义一组分段起始偏移量（以 16 位为一段）
        List<int[]> strategies = new ArrayList<>();
        strategies.add(new int[]{0, 16, 32, 48});   // 策略0：非重叠
        strategies.add(new int[]{4, 20, 36, 52});    // 策略1：整体右移4位
        strategies.add(new int[]{8, 24, 40, 56});    // 策略2：整体右移8位

        // 用 Map 存储所有策略生成的桶，键格式为 "策略编号_段起始位_段值"
        //Map<String, List<Integer>> buckets = new HashMap<>();
        long mask = (1L << BITS_PER_SEGMENT) - 1; // 0xFFFF 掩码


        // 预处理所有文档的段值
        List<long[][]> precomputed = new ArrayList<>(n);
        for (CmsQuestionDoc doc : docs) {
            long fp = doc.getFingerprint();
            long[][] stratSegments = new long[strategies.size()][];
            for (int s = 0; s < strategies.size(); s++) {
                int[] offsets = strategies.get(s);
                stratSegments[s] = new long[offsets.length];
                for (int o = 0; o < offsets.length; o++) {
                    stratSegments[s][o] = (fp >> offsets[o]) & mask;
                }
            }
            precomputed.add(stratSegments);
        }

        System.out.println("期间耗时1.5: ~~~~~~~~~" + (System.currentTimeMillis() - endTime)/1000 + " s");
        endTime = System.currentTimeMillis();
        System.out.println("累计耗时1.5: ~~~~~~~~~~~~~~~~~~" + (endTime - startTime)/1000 + " s");

        // 并行分桶
        Map<String, List<Integer>> buckets = new ConcurrentHashMap<>();
        IntStream.range(0, strategies.size()).parallel().forEach(s -> {
            int[] offsets = strategies.get(s);
            for (int i = 0; i < n; i++) {
                long[] segments = precomputed.get(i)[s];
                for (int o = 0; o < offsets.length; o++) {
                    String bucketKey = s + "_" + offsets[o] + "_" + segments[o];
                    buckets.computeIfAbsent(bucketKey, k -> new CopyOnWriteArrayList<>()).add(i);
                }
            }
        });

        //// 对每个策略分别生成桶键
        //for (int stratIndex = 0; stratIndex < strategies.size(); stratIndex++) {
        //    int[] offsets = strategies.get(stratIndex);
        //    for (int i = 0; i < n; i++) {
        //        long fp = docs.get(i).getFingerprint();
        //        if (fp == 0) {
        //            continue; // 跳过无效指纹
        //        }
        //        // 对于当前策略，遍历每个段
        //        for (int offset : offsets) {
        //            long segmentValue = (fp >> offset) & mask;
        //            // 桶键包含策略编号和当前段的起始位，保证不同策略之间互不干扰
        //            String bucketKey = stratIndex + "_" + offset + "_" + segmentValue;
        //            buckets.computeIfAbsent(bucketKey, k -> new ArrayList<>()).add(i);
        //        }
        //    }
        //}
        System.out.println("期间耗时2: ~~~~~~~~~" + (System.currentTimeMillis() - endTime)/1000 + " s");
        endTime = System.currentTimeMillis();
        System.out.println("累计耗时2: ~~~~~~~~~~~~~~~~~~" + (endTime - startTime)/1000 + " s");

        // 并行生成候选对并立即过滤
        UnionFind uf = new UnionFind(n);
        buckets.values().parallelStream().forEach(bucket -> {
            int size = bucket.size();
            if (size < 2) return;
            for (int i = 0; i < size; i++) {
                int x = bucket.get(i);
                for (int j = i + 1; j < size; j++) {
                    int y = bucket.get(j);
                    if (uf.find(x) != uf.find(y)) {
                        long fp1 = docs.get(x).getFingerprint();
                        long fp2 = docs.get(y).getFingerprint();
                        if (Long.bitCount(fp1 ^ fp2) <= allowedDistance) {
                            synchronized(uf) { // 确保线程安全合并
                                uf.union(x, y);
                            }
                        }
                    }
                }
            }
        });



        //// 4. 利用所有桶生成候选对：仅对同一桶内的文档建立候选对（避免全量两两比较）
        //Set<Pair> candidatePairs = new HashSet<>();
        //for (List<Integer> bucket : buckets.values()) {
        //    int size = bucket.size();
        //    if (size <= 1) {
        //        continue;
        //    }
        //    // 对桶内文档索引两两组合，加入候选对集合
        //    for (int i = 0; i < size; i++) {
        //        for (int j = i + 1; j < size; j++) {
        //            candidatePairs.add(new Pair(bucket.get(i), bucket.get(j)));
        //        }
        //    }
        //}
        //System.out.println("期间耗时3: ~~~~~~~~~" + (System.currentTimeMillis() - endTime)/1000 + " s");
        //endTime = System.currentTimeMillis();
        //System.out.println("累计耗时3: ~~~~~~~~~~~~~~~~~~" + (endTime - startTime)/1000 + " s");
        //// 5. 利用 Union-Find 将候选对中相似的文档合并到同一组中
        //UnionFind uf = new UnionFind(n);
        //for (Pair pair : candidatePairs) {
        //    int i = pair.i, j = pair.j;
        //    // 若已经在同一组则跳过
        //    if (uf.find(i) == uf.find(j)) {
        //        continue;
        //    }
        //    long fp1 = docs.get(i).getFingerprint();
        //    long fp2 = docs.get(j).getFingerprint();
        //    // 如果两个文档的 Hamming 距离在允许范围内，则合并
        //    if (hammingDistance(fp1, fp2) <= allowedDistance) {
        //        uf.union(i, j);
        //    }
        //}
        System.out.println("期间耗时4: ~~~~~~~~~" + (System.currentTimeMillis() - endTime)/1000 + " s");
        endTime = System.currentTimeMillis();
        System.out.println("累计耗时4: ~~~~~~~~~~~~~~~~~~" + (endTime - startTime)/1000 + " s");
        // 6. 根据并查集结果构造最终分组
        Map<Integer, List<CmsQuestionDoc>> groupMap = new HashMap<>();
        for (int i = 0; i < n; i++) {
            int root = uf.find(i);
            groupMap.computeIfAbsent(root, k -> new ArrayList<>()).add(docs.get(i));
        }
        // 过滤掉只包含单个文档的分组（非重复组）
        groupMap.entrySet().removeIf(entry -> entry.getValue().size() == 1);

        System.out.println("期间耗时5: ~~~~~~~~~" + (System.currentTimeMillis() - endTime)/1000 + " s");
        endTime = System.currentTimeMillis();
        System.out.println("累计耗时5: ~~~~~~~~~~~~~~~~~~" + (endTime - startTime)/1000 + " s");

        return new ArrayList<>(groupMap.values());
    }



    @Override
    public PageResult<List<CmsQuestionDoc>> groupDuplicateDocuments(CmsSearchQuestionReqVO reqVO) throws IOException {
        long startTime = System.currentTimeMillis();
        Long userId = getLoginUserId();
        // 判断是否需要从缓存中读取
        if (reqVO.getCacheClear() == null || !reqVO.getCacheClear()) {
            // 优先从 Redis 中获取
            if(questionRedisDAO.hasKey(userId)) {
                return questionRedisDAO.getGroupPage(userId, reqVO.getPageNo(), reqVO.getPageSize());
            }
        }
        long endTime = System.currentTimeMillis();
        System.out.println("累计耗时0: ~~~~~~~~~~~~~~~~~~" + (endTime - startTime)/1000 + " s");
        // 如果缓存不存在或不从缓存中读取，则调用业务逻辑进行分组
        List<List<CmsQuestionDoc>> groups = groupDocumentsImprovedBucketing(reqVO.getThreshold(), reqVO.getCategoryId());
        long total = groups.size();
        System.out.println("总计数量: ~~~~~~~~~~~~~~~~~~" + total + " 个");
        if(CollUtil.isEmpty(groups)){
            return new PageResult<>(List.of(), 0L);
        }
        // 将分组结果存入 Redis
        questionRedisDAO.setGroups(userId,groups);

        System.out.println("redis:期间耗时6: ~~~~~~~~~" + (System.currentTimeMillis() - endTime)/1000 + " s");
        endTime = System.currentTimeMillis();
        System.out.println("累计耗时6: ~~~~~~~~~~~~~~~~~~" + (endTime - startTime)/1000 + " s");


        // 计算分页范围，注意 subList 的结束下标是排它性的
        int pageNo = reqVO.getPageNo();
        int pageSize = reqVO.getPageSize();
        int start = (pageNo - 1) * pageSize;
        int end = Math.min(start + pageSize, groups.size());
        // 返回分页后的数据
        if (start >= groups.size()) {
            // 超出范围，返回空列表
            return new PageResult<>(List.of(), total);
        }
        // 截取指定分页数据
        List<List<CmsQuestionDoc>> lists = groups.subList(start, end);
        System.out.println("期间耗时7: ~~~~~~~~~" + (System.currentTimeMillis() - endTime)/1000 + " s");
        endTime = System.currentTimeMillis();
        System.out.println("累计耗时7: ~~~~~~~~~~~~~~~~~~" + (endTime - startTime)/1000 + " s");

        return new PageResult<>(lists, total);
    }



    // 计算两个 64 位指纹的 Hamming 距离
    private int hammingDistance(long a, long b) {
        return Long.bitCount(a ^ b);
    }

    // 内部类：候选对表示（保证 i < j，便于去重）
    private static class Pair {
        int i, j;
        public Pair(int i, int j) {
            if (i < j) {
                this.i = i;
                this.j = j;
            } else {
                this.i = j;
                this.j = i;
            }
        }
        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof Pair)) {
                return false;
            }
            Pair pair = (Pair) o;
            return i == pair.i && j == pair.j;
        }
        @Override
        public int hashCode() {
            return Objects.hash(i, j);
        }
    }

    // 内部类：并查集（Union-Find）
    //private static class UnionFind {
    //    private int[] parent;
    //    public UnionFind(int n) {
    //        parent = new int[n];
    //        for (int i = 0; i < n; i++) {
    //            parent[i] = i;
    //        }
    //    }
    //    public int find(int x) {
    //        if (parent[x] != x) {
    //            parent[x] = find(parent[x]);
    //        }
    //        return parent[x];
    //    }
    //    public void union(int x, int y) {
    //        int rootX = find(x);
    //        int rootY = find(y);
    //        if (rootX != rootY) {
    //            parent[rootY] = rootX;
    //        }
    //    }
    //}

    private static class UnionFind {
        private final int[] parent;
        private final int[] rank;

        public UnionFind(int size) {
            parent = new int[size];
            rank = new int[size];
            for (int i = 0; i < size; i++) parent[i] = i;
        }

        public int find(int x) {
            if (parent[x] != x) parent[x] = find(parent[x]);
            return parent[x];
        }
        // 同步保证线程安全
        public synchronized void union(int x, int y) {
            int rootX = find(x), rootY = find(y);
            if (rootX == rootY) return;
            if (rank[rootX] > rank[rootY]) parent[rootY] = rootX;
            else {
                parent[rootX] = rootY;
                if (rank[rootX] == rank[rootY]) rank[rootY]++;
            }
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
