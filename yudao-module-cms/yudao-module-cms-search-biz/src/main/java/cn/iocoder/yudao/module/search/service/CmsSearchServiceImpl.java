package cn.iocoder.yudao.module.search.service;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.api.question.CmsQuestionApi;
import cn.iocoder.yudao.module.cms.api.question.dto.QuestionDto;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.model.IMetaModelType;
import cn.iocoder.yudao.module.cms.utils.CatalogUtils;
import cn.iocoder.yudao.module.infra.tools.string.SimHashUtil;
import cn.iocoder.yudao.module.search.constant.CmsSearchConstant;
import cn.iocoder.yudao.module.search.controller.admin.vo.CmsSearchPageReqVO;
import cn.iocoder.yudao.module.search.controller.admin.vo.CmsSearchQuestionReqVO;
import cn.iocoder.yudao.module.search.dal.doc.CmsQuestionDoc;
import cn.iocoder.yudao.module.search.dal.doc.DeleteWithLocks;
import cn.iocoder.yudao.module.search.dal.redis.dto.CmsQuestionRedisDAO;
import cn.iocoder.yudao.module.search.vo.ESContentVO;
import cn.iocoder.yudao.module.search.vo.ESQuestionVO;
import cn.iocoder.yudao.module.system.async.AsyncTask;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.CountResponse;
import co.elastic.clients.elasticsearch.core.OpenPointInTimeResponse;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.TotalHits;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nullable;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.module.search.constant.CmsSearchConstant.*;
import static cn.iocoder.yudao.module.system.async.AsyncTaskManager.setTaskProgressInfo;

/**
 * @author Lilia
 * @Description
 * @date 2025/1/15 22:01
 **/
@Service
@Slf4j
@RequiredArgsConstructor
public class CmsSearchServiceImpl implements CmsSearchService {


    private final ElasticsearchClient esClient;

    private final CmsColumnService catalogService;

    private final CmsQuestionApi cmsQuestionApi;

    private final CmsQuestionRedisDAO questionRedisDAO;

    private final AsyncTaskManager asyncTaskManager;

    private static final int DEFAULT_BATCH_SIZE = 1000;
    private static final String PIT_KEEP_ALIVE = "2m";

    // 每次任务可重用的 PIT 信息
    private final Map<String, String> pitMap = new ConcurrentHashMap<>();
    private final Map<String, List<FieldValue>> searchAfterMap = new ConcurrentHashMap<>();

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
                                List<String> highlights = hit.highlight().get(QUESTION_FIELD_CONTENT);
                                if (!highlights.isEmpty()) {
                                    doc.setContent(highlights.get(0));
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
    public List<ESQuestionVO> fetchAllDocuments(Long categoryId, Long siteId) throws IOException {
        setTaskProgressInfo(5, "开始拉取全部数据");
        String indexName = CmsSearchConstant.questionIndexName(Objects.requireNonNull(siteId).toString());
        List<ESQuestionVO> allDocs = new ArrayList<>();
        // 1. 打开一个 PIT，指定 keep_alive 时间（例如 2 分钟）
        OpenPointInTimeResponse pitResponse = esClient.openPointInTime(s -> s
                .index(indexName)
                .keepAlive(t -> t.time("2m"))
        );
        String pitId = pitResponse.id();
        if (pitId == null || pitId.isEmpty()) {
            throw new IOException("获取 PIT 失败，索引：" + indexName);
        }
        int batchSize = 1000;
        int totalDocs = 0;
        int totalBatch = 0;
        try {
            // 获取 search_after 参数（取最后一条文档的 sort 值）
            List<FieldValue> searchAfter = null;
            // 2. 首次查询，使用 PIT 进行搜索，采用 _shard_doc 作为排序字段，
            int batchCount = 0;
            //    size 参数控制每批返回的文档数量
            while (true) {
                SearchRequest.Builder searchBuilder = new SearchRequest.Builder()
                        .pit(p -> p.id(pitId).keepAlive(t -> t.time("2m")))
                        .sort(so -> so.field(f -> f.field("_shard_doc").order(SortOrder.Asc)))
                        .size(batchSize)
                        .trackTotalHits(b -> b.enabled(true));

                // 2. 构造公共查询条件：添加 categoryId 过滤
                Query baseQuery;
                if (categoryId != null) {
                    baseQuery = Query.of(q -> q.bool(b -> b.must(m -> m
                            .nested(n -> n.path(CLASSIFICATIONS_PATH).query(nq -> nq
                                    .term(t -> t.field(CATEGORY_ID_FIELD)
                                            .value(categoryId)))))));
                } else {
                    baseQuery = Query.of(q -> q.matchAll(m -> m));
                }
                searchBuilder.query(baseQuery);

                //BoolQuery.Builder boolQuery = new BoolQuery.Builder();
                //if (categoryId != null) {
                //    Query categoryFilter = Query.of(q -> q.term(t -> t.field(CATEGORY_ID_FIELD).value(categoryId)));
                //    boolQuery.must(categoryFilter);
                //}
                //Query baseQuery = Query.of(q -> q.bool(boolQuery.build()));

                // 如果上一次查询有返回值，则设置 search_after 参数
                if (searchAfter != null) {
                    searchBuilder.searchAfter(searchAfter);
                }

                SearchResponse<ESQuestionVO> response = esClient.search(searchBuilder.build(), ESQuestionVO.class);

                // 如果当前批次没有返回任何文档，则退出循环
                List<Hit<ESQuestionVO>> hits = response.hits().hits();
                if (hits.isEmpty()) {
                    break;
                }
                // 第一次返回时获取总文档数
                if (batchCount == 0) {
                    if (response.hits().total() != null) {
                        totalDocs = (int) response.hits().total().value(); // 估算总数
                    }
                    totalBatch = (int) Math.ceil((double) totalDocs / batchSize);
                }

                List<ESQuestionVO> docs = hits.stream()
                        .map(hit -> getQuestionDoc(hit, hit.source()))
                        .toList();
                allDocs.addAll(docs);

                // 更新 search_after 参数
                searchAfter = hits.get(hits.size() - 1).sort();
                batchCount++;
                if (totalBatch > 0) {
                    int progress = mapSubProgress(batchCount, totalBatch, 5, 25);
                    setTaskProgressInfo(progress, "正在拉取数据，第 " + batchCount + " 批...");
                }
            }
        } finally {
            //  关闭 PIT，释放 ES 资源
            try {
                esClient.closePointInTime(c -> c.id(pitId));
            } catch (Exception e) {
                log.warn("关闭 PIT 失败：{}: {}", indexName, e.getMessage());
            }
        }
        setTaskProgressInfo(25, "数据拉取完毕，共计 " + allDocs.size() + " 条");
        return allDocs;
    }


    public List<ESQuestionVO> fetchDocumentsByPage(Long categoryId, Long siteId, String userId, int page) throws IOException {
        String indexName = CmsSearchConstant.questionIndexName(siteId.toString());

        // 1. 打开或复用 PIT
        String pitId = pitMap.computeIfAbsent(userId, key -> {
            OpenPointInTimeResponse response = null;
            try {
                response = esClient.openPointInTime(s -> s
                        .index(indexName)
                        .keepAlive(t -> t.time(PIT_KEEP_ALIVE)));
            } catch (IOException e) {
                throw new RuntimeException("打开 PIT 失败", e);
            }
            return response.id();
        });

        if (pitId == null || pitId.isEmpty()) {
            throw new IOException("获取 PIT 失败，索引：" + indexName);
        }
        // 2. 构建查询
        SearchRequest.Builder searchBuilder = new SearchRequest.Builder()
                .pit(p -> p.id(pitId).keepAlive(t -> t.time(PIT_KEEP_ALIVE)))
                .sort(so -> so.field(f -> f.field("_shard_doc").order(SortOrder.Asc)))
                .size(DEFAULT_BATCH_SIZE);

        // 3. 构造查询条件
        Query query = (categoryId != null)
                ? Query.of(q -> q.bool(b -> b.must(m -> m
                .nested(n -> n.path(CLASSIFICATIONS_PATH).query(nq -> nq
                        .term(t -> t.field(CATEGORY_ID_FIELD).value(categoryId)))))))
                : Query.of(q -> q.matchAll(m -> m));

        searchBuilder.query(query);

        // 4. 加入 search_after（如果非第一页）
        if (page > 0 && searchAfterMap.containsKey(userId)) {
            searchBuilder.searchAfter(searchAfterMap.get(userId));
        }

        // 5. 执行搜索
        SearchResponse<ESQuestionVO> response = esClient.search(searchBuilder.build(), ESQuestionVO.class);
        List<Hit<ESQuestionVO>> hits = response.hits().hits();

        // 6. 保存 search_after
        if (!hits.isEmpty()) {
            searchAfterMap.put(userId, hits.get(hits.size() - 1).sort());
        }

        // 7. 返回结果
        return hits.stream()
                .map(hit -> getQuestionDoc(hit, hit.source()))
                .filter(Objects::nonNull)
                .toList();
    }

    public void closePIT(String userId) {
        String pitId = pitMap.remove(userId);
        if (pitId != null) {
            try {
                esClient.closePointInTime(c -> c.id(pitId));
            } catch (IOException e) {
                log.warn("关闭 PIT 失败：{}", e.getMessage());
            }
        }
        searchAfterMap.remove(userId);
    }


    private int mapSubProgress(int current, int total, int startPercent, int endPercent) {
        if (total == 0) return startPercent;
        int localProgress = (int) ((double) current / total * 100);
        int mappedProgress = startPercent + (localProgress * (endPercent - startPercent) / 100);
        return Math.min(mappedProgress, endPercent);
    }

    private static @Nullable ESQuestionVO getQuestionDoc(Hit<ESQuestionVO> hit, ESQuestionVO doc) {
        if (doc != null) {
            //  提取文档ID
            if (hit.id() != null) {
                doc.setId(Long.valueOf(hit.id()));
            }
        }
        return doc;
    }


    /**
     * 根据用户传入的重复率对文档进行分组。
     *
     * @param threshold 用户期望重复率，例如 "80%"，此处用于计算允许的最大 Hamming 距离
     * @return 分组后的文档列表，每个子列表是一组相似（重复）的文档
     */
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
    @Override
    public List<List<ESQuestionVO>> groupDocumentsImprovedBucketing(Integer threshold, Long categoryId, Long siteId) throws IOException {
        setTaskProgressInfo(5, "开始拉取全部文档");
        // 1. 批量拉取所有文档
        List<ESQuestionVO> docs = fetchAllDocuments(categoryId, siteId);
        int n = docs.size();
        if (n == 0) {
            setTaskProgressInfo(100, "没有找到任何文档");
            return new ArrayList<>();
        }

        setTaskProgressInfo(25, "文档加载完毕，开始预处理");

        // 2. 根据用户传入的相似率（threshold: 50-90）计算允许的最大 Hamming 距离
        // 例如：threshold 为 90 表示要求 90% 相似，
        // 则允许 64 * (1 - 0.9) = 6.4，向下取整得到 6 位差异（或根据业务要求向上取整为 7 位）
        double rate = threshold / 100.0;
        int allowedDistance = (int) Math.floor(64 * (1 - rate));

        // 3. 改进分桶：引入多种桶划分策略
        //保留一个策略即可，降低内存占用
        List<int[]> strategies = List.of(new int[]{0, 16, 32, 48});
        // 每种策略定义一组分段起始偏移量（以 16 位为一段）
        //List<int[]> strategies = new ArrayList<>();
        //strategies.add(new int[]{0, 16, 32, 48});   // 策略0：非重叠
        //strategies.add(new int[]{4, 20, 36, 52});    // 策略1：整体右移4位 内存爆炸啦
        //strategies.add(new int[]{8, 24, 40, 56});    // 策略2：整体右移8位

        // 用 Map 存储所有策略生成的桶，键格式为 "策略编号_段起始位_段值"
        //Map<String, List<Integer>> buckets = new HashMap<>();
        long mask = (1L << BITS_PER_SEGMENT) - 1; // 0xFFFF 掩码


        // 预处理所有文档的段值
        List<long[]> precomputed = new ArrayList<>(n);
        for (ESQuestionVO doc : docs) {
            long fp = doc.getFingerprint();
            int[] offsets = strategies.get(0);
            long[] segments = new long[offsets.length];
            for (int i = 0; i < offsets.length; i++) {
                segments[i] = (fp >> offsets[i]) & mask;
            }
            precomputed.add(segments);
        }
        //List<long[][]> precomputed = new ArrayList<>(n);
        //for (ESQuestionVO doc : docs) {
        //    long fp = doc.getFingerprint();
        //    long[][] stratSegments = new long[strategies.size()][];
        //    for (int s = 0; s < strategies.size(); s++) {
        //        int[] offsets = strategies.get(s);
        //        stratSegments[s] = new long[offsets.length];
        //        for (int o = 0; o < offsets.length; o++) {
        //            stratSegments[s][o] = (fp >> offsets[o]) & mask;
        //        }
        //    }
        //    precomputed.add(stratSegments);
        //}

        setTaskProgressInfo(35, "预处理完成，开始分桶");
        // 并行分桶
        Map<String, List<Integer>> buckets = new ConcurrentHashMap<>();
        int[] offsets = strategies.get(0);

        for (int i = 0; i < n; i++) {
            long[] segments = precomputed.get(i);
            for (int j = 0; j < offsets.length; j++) {
                String key = offsets[j] + "_" + segments[j];
                buckets.computeIfAbsent(key, k -> Collections.synchronizedList(new ArrayList<>())).add(i);
            }
        }
        //Map<String, List<Integer>> buckets = new ConcurrentHashMap<>();
        //IntStream.range(0, strategies.size()).parallel().forEach(s -> {
        //    int[] offsets = strategies.get(s);
        //    for (int i = 0; i < n; i++) {
        //        long[] segments = precomputed.get(i)[s];
        //        for (int o = 0; o < offsets.length; o++) {
        //            String bucketKey = s + "_" + offsets[o] + "_" + segments[o];
        //            buckets.computeIfAbsent(bucketKey, k -> Collections.synchronizedList(new ArrayList<>())).add(i);
        //        }
        //    }
        //});

        setTaskProgressInfo(45, "分桶完成，开始过滤候选");

        // 并行生成候选对并立即过滤
        UnionFind uf = new UnionFind(n);
        AtomicInteger processedBuckets = new AtomicInteger(0);
        int totalBuckets = buckets.size();
        int MAX_BUCKET_SIZE = 1000;  // ❗️防止大桶内存膨胀

        buckets.values().parallelStream().forEach(bucket -> {
            int size = bucket.size();
            if (size < 2 || size > MAX_BUCKET_SIZE) return;

            for (int i = 0; i < size; i++) {
                int x = bucket.get(i);
                for (int j = i + 1; j < size; j++) {
                    int y = bucket.get(j);
                    if (uf.find(x) != uf.find(y)) {
                        long fp1 = docs.get(x).getFingerprint();
                        long fp2 = docs.get(y).getFingerprint();
                        if (Long.bitCount(fp1 ^ fp2) <= allowedDistance) {
                            synchronized (uf) {
                                uf.union(x, y);
                            }
                        }
                    }
                }
            }
            int done = processedBuckets.incrementAndGet();
            if (done % 5 == 0) {
                int percent = mapSubProgress(done, totalBuckets, 45, 80);
                setTaskProgressInfo(percent, "正在处理候选集合...");
            }
        });

        setTaskProgressInfo(80, "相似文档合并完成，构造最终分组");
        // 6. 根据并查集结果构造最终分组
        Map<Integer, List<ESQuestionVO>> groupMap = new HashMap<>();
        for (int i = 0; i < n; i++) {
            int root = uf.find(i);
            groupMap.computeIfAbsent(root, k -> new ArrayList<>()).add(docs.get(i));
        }

        List<List<ESQuestionVO>> resultGroups = processData(new ArrayList<>(groupMap.values()));

        setTaskProgressInfo(95, "分组构造完成，正在保存结果");

        return resultGroups;
    }


    private List<List<ESQuestionVO>> processData(List<List<ESQuestionVO>> groups) {
        List<List<ESQuestionVO>> resultGroups = new ArrayList<>();

        if (groups == null || groups.isEmpty()) return resultGroups;


        for (List<ESQuestionVO> group : groups) {
            if (group == null || group.size() <= 1) continue;

            // 1: contentId 去重（保留第一条）
            Map<Long, ESQuestionVO> uniqueByContentId = group.stream()
                    .filter(q -> q.getContentId() != null)
                    .collect(Collectors.toMap(
                            ESQuestionVO::getContentId,
                            q -> q,
                            (q1, q2) -> q1  // 重复 contentId 保留第一个
                    ));

            if (uniqueByContentId.size() <= 1) continue;

            // Step 2: 按 type 分组处理
            uniqueByContentId.values().stream()
                    .collect(Collectors.groupingBy(ESQuestionVO::getType))
                    .values()
                    .stream()
                    .filter(g -> g.size() > 1) // 忽略单条
                    .forEach(groupByType -> {
                        // Step 3: 拆分为非重复和重复
                        List<ESQuestionVO> nonDuplicated = new ArrayList<>();
                        List<ESQuestionVO> duplicated = new ArrayList<>();

                        for (ESQuestionVO q : groupByType) {
                            if (Boolean.TRUE.equals(q.getDuplicated())) {
                                duplicated.add(q);
                            } else {
                                nonDuplicated.add(q);
                            }
                        }

                        // Step 4: 构造最终分组
                        if (!nonDuplicated.isEmpty() && !duplicated.isEmpty()) {
                            for (ESQuestionVO dup : duplicated) {
                                List<ESQuestionVO> combined = new ArrayList<>(nonDuplicated.size() + 1);
                                combined.addAll(nonDuplicated);
                                combined.add(dup);
                                resultGroups.add(combined);
                            }
                        } else {
                            resultGroups.add(groupByType);
                        }
                    });
        }
        return resultGroups;
    }


    public List<List<ESQuestionVO>> groupSingleBatch(List<ESQuestionVO> docs, int threshold) throws IOException {
        int n = docs.size();
        if (n <= 1) return Collections.emptyList();
        setTaskProgressInfo(5, "开始拉取全部文档");
        // 根据相似度阈值（50~90）计算允许的最大 Hamming 距离
        double rate = threshold / 100.0;
        int allowedDistance = (int) Math.floor(64 * (1 - rate));

        // 分桶策略（简化版：1 个策略，4 段，每段16位）
        int[] offsets = new int[]{0, 16, 32, 48};
        int segmentCount = offsets.length;
        long mask = (1L << 16) - 1;  // 每段16位

        // 1. 预处理 fingerprint 分段
        List<long[]> precomputed = new ArrayList<>(n);
        for (ESQuestionVO doc : docs) {
            long[] segments = new long[segmentCount];
            long fp = doc.getFingerprint();
            for (int i = 0; i < segmentCount; i++) {
                segments[i] = (fp >> offsets[i]) & mask;
            }
            precomputed.add(segments);
        }

        // 2. 构建桶：key = 段索引_段值
        Map<String, List<Integer>> buckets = new HashMap<>();
        for (int i = 0; i < n; i++) {
            long[] segments = precomputed.get(i);
            for (int j = 0; j < segmentCount; j++) {
                String key = j + "_" + segments[j];
                buckets.computeIfAbsent(key, k -> Collections.synchronizedList(new ArrayList<>())).add(i);
            }
        }

        // 并行生成候选对并立即过滤
        UnionFind uf = new UnionFind(n);
        AtomicInteger processedBuckets = new AtomicInteger(0);
        int totalBuckets = buckets.size();
        int MAX_BUCKET_SIZE = 1000;  // ❗️防止大桶内存膨胀

        buckets.values().parallelStream().forEach(bucket -> {
            int size = bucket.size();
            if (size < 2 || size > MAX_BUCKET_SIZE) return;

            for (int i = 0; i < size; i++) {
                int x = bucket.get(i);
                for (int j = i + 1; j < size; j++) {
                    int y = bucket.get(j);
                    if (uf.find(x) != uf.find(y)) {
                        long fp1 = docs.get(x).getFingerprint();
                        long fp2 = docs.get(y).getFingerprint();
                        if (Long.bitCount(fp1 ^ fp2) <= allowedDistance) {
                            synchronized (uf) {
                                uf.union(x, y);
                            }
                        }
                    }
                }
            }
            int done = processedBuckets.incrementAndGet();
            if (done % 5 == 0) {
                int percent = mapSubProgress(done, totalBuckets, 45, 80);
                setTaskProgressInfo(percent, "正在处理候选集合...");
            }
        });

        setTaskProgressInfo(80, "相似文档合并完成，构造最终分组");
        // 6. 根据并查集结果构造最终分组
        Map<Integer, List<ESQuestionVO>> groupMap = new HashMap<>();
        for (int i = 0; i < n; i++) {
            int root = uf.find(i);
            groupMap.computeIfAbsent(root, k -> new ArrayList<>()).add(docs.get(i));
        }
        return new ArrayList<>(groupMap.values());
    }


    private long getTotalDocs(Long siteId, Long categoryId) throws IOException {
        String indexName = CmsSearchConstant.questionIndexName(siteId.toString());

        if (!esClient.indices().exists(i -> i.index(indexName)).value()) {
            return 0L;
        }

        // 构造查询条件
        Query query = (categoryId != null)
                ? Query.of(q -> q.bool(b -> b.must(m -> m
                .nested(n -> n.path(CLASSIFICATIONS_PATH).query(nq -> nq
                        .term(t -> t.field(CATEGORY_ID_FIELD).value(categoryId)))))))
                : Query.of(q -> q.matchAll(m -> m));

        CountResponse response = esClient.count(c -> c
                .index(indexName)
                .query(query)
        );

        return response != null ? response.count() : 0L;
    }

    public void clusterByCategoryAsync(Long categoryId, Long siteId, Integer threshold, Long userId) throws IOException {
        int page = 0;
        int totalDocs = (int) getTotalDocs(siteId, categoryId) / DEFAULT_BATCH_SIZE;
        while (true) {
            List<ESQuestionVO> docs = fetchDocumentsByPage(categoryId, siteId, userId.toString(), page);
            if (docs.isEmpty()) break;


            // Redis 去重（使用 pipeline 优化多个 contains）
            List<String> fingerprints = docs.stream()
                    .map(q -> String.valueOf(q.getFingerprint()))
                    .toList();

            List<ESQuestionVO> newDocs = new ArrayList<>();
            Map<String, List<ESQuestionVO>> duplicateMap = new HashMap<>();
            // 查询 Redis：fingerprint -> groupId
            Map<String, String> fpToGroupMap = questionRedisDAO.getFingerprintGroupMapping(userId, fingerprints);

            for (ESQuestionVO doc : docs) {
                String fp = String.valueOf(doc.getFingerprint());
                String groupId = fpToGroupMap.get(fp);

                if (groupId != null) {
                    duplicateMap.computeIfAbsent(groupId, k -> new ArrayList<>()).add(doc);
                } else {
                    newDocs.add(doc);
                }
            }

            // 正常聚类处理新文档
            List<List<ESQuestionVO>> groups = groupSingleBatch(newDocs, threshold);

            // 保存新聚类和映射
            for (List<ESQuestionVO> group : groups) {
                questionRedisDAO.saveResult(group, userId);
            }

            // 把重复文档加入原来的 group
            for (Map.Entry<String, List<ESQuestionVO>> entry : duplicateMap.entrySet()) {
                questionRedisDAO.appendToGroup(userId, entry.getKey(), entry.getValue());
            }

            // 更新任务进度
            setTaskProgressInfo(mapSubProgress(page, totalDocs, 20, 80), "已完成第【" + page + "】页的数据分析");
            page++;
        }

        setTaskProgressInfo(100, "完成全部聚类任务");
    }

    @Override
    public PageResult<ESContentVO> selectDocumentList(CmsSearchPageReqVO reqVO, Long siteId) throws IOException {
        String indexName = CmsSearchConstant.indexName(siteId.toString());
        SearchResponse<ObjectNode> sr = esClient.search(s -> {
            s.index(indexName)
                    .query(q ->
                            q.bool(b -> {
                                if (StrUtils.isNotEmpty(reqVO.getContentType())) {
                                    b.must(must -> must.term(tq ->
                                            tq.field("contentType").value(reqVO.getContentType())));
                                }
                                if (StrUtils.isNotEmpty(reqVO.getQuery())) {
                                    if (reqVO.getOnlyTitle()) {
                                        b.must(must -> must
                                                .match(match -> match
                                                        .analyzer(CmsSearchConstant.IKAnalyzeType_Smart)
                                                        .field("title")
                                                        .query(reqVO.getQuery())
                                                )
                                        );
                                    } else {
                                        b.must(must -> must
                                                .multiMatch(match -> match
                                                        .analyzer(CmsSearchConstant.IKAnalyzeType_Smart)
                                                        .fields("title^10", "fullText^1")
                                                        .query(reqVO.getQuery())
                                                )
                                        );
                                    }
                                }
                                return b;
                            })
                    );
            if (StrUtils.isNotEmpty(reqVO.getQuery())) {
                s.highlight(h ->
                        h.fields("title", f -> f.preTags("<font color='red'>").postTags("</font>"))
                                .fields("fullText", f ->
                                        f.preTags("<font color='red'>").postTags("</font>")));
            }
            s.sort(sort -> sort.field(f -> f.field("_score").order(SortOrder.Desc)));
            s.sort(sort -> sort.field(f -> f.field("publishDate").order(SortOrder.Desc))); // 排序: _score:desc + publishDate:desc
//			s.source(source -> source.filter(f -> f.excludes("fullText"))); // 过滤字段
            s.from((reqVO.getPageNo() - 1) * reqVO.getPageSize()).size(reqVO.getPageSize());  // 分页
            return s;
        }, ObjectNode.class);
        List<ESContentVO> list = sr.hits().hits().stream().map(hit -> {
            ObjectNode source = hit.source();
            ESContentVO vo = JsonUtils.getObjectMapper().convertValue(source, ESContentVO.class);
            if (source != null) {
                source.fieldNames().forEachRemaining(fieldName -> {
                    if (fieldName.startsWith(IMetaModelType.DATA_FIELD_PREFIX)) {
                        vo.getExtendData().put(fieldName, source.get(fieldName).asText());
                    }
                });
            }
            vo.setHitScore(hit.score());
            vo.setPublishDateInstance(LocalDateTime.ofEpochSecond(vo.getPublishDate(), 0, ZoneOffset.UTC));
            vo.setCreateTimeInstance(LocalDateTime.ofEpochSecond(vo.getCreateTime(), 0, ZoneOffset.UTC));
            CmsColumnDO catalog = this.catalogService.getCatalog(vo.getCatalogId());
            if (Objects.nonNull(catalog)) {
                String catalogName = Stream.of(catalog.getParentList()
                                .split(CatalogUtils.ANCESTORS_SPLITTER))
                        .map(cid -> {
                            CmsColumnDO parent = this.catalogService.getCatalog(Long.valueOf(cid));
                            return Objects.nonNull(parent) ? parent.getName() : "[Unknown]";
                        })
                        .collect(Collectors.joining(" > "));
                vo.setCatalogName(catalogName);
            }
            hit.highlight().forEach((key, value) -> {
                if (key.equals("fullText")) {
                    vo.setFullText(StringUtils.join(value.toArray(String[]::new)));
                } else if (key.equals("title")) {
                    vo.setTitle(StringUtils.join(value.toArray(String[]::new)));
                }
            });
            return vo;
        }).toList();

        return new PageResult<>(list, sr.hits().total().value());
    }

    @Override
    public AsyncTask startSearchTask(CmsSearchQuestionReqVO reqVO) {
        Long userId = getLoginUserId();
        Long siteId = ServletUtils.getCurrentSite();
        AsyncTask task = new AsyncTask() {

            @Override
            public void run0() throws IOException {
                questionRedisDAO.clearGroupsForUser(userId);
                setProgressInfo(0, "开始获取数据");
                clusterByCategoryAsync(reqVO.getCategoryId(), siteId, reqVO.getThreshold(), userId);
                closePIT(userId.toString());
                //List<List<ESQuestionVO>> groups = groupDocumentsImprovedBucketing(reqVO.getThreshold(), reqVO.getCategoryId(), siteId);
                //questionRedisDAO.setGroups(userId, groups);
                //setProgressInfo(100, "分组任务完成，共 " + groups.size() + " 个重复组");
            }
        };
        asyncTaskManager.execute(task);
        return task;
    }

    @Override
    public PageResult<List<ESQuestionVO>> getGroupPage(String taskId, int pageNo, int pageSize) {
        Long userId = getLoginUserId();
        AsyncTask task = asyncTaskManager.getTask(taskId);
        if (task == null) {
            return PageResult.empty();
        }
        if (!task.isEnd()) {
            throw new RuntimeException("任务尚未完成");
        }

        return questionRedisDAO.getPagedGroups(userId, pageNo, pageSize);
    }

    @Override
    public PageResult<List<ESQuestionVO>> getGroupPage(int pageNo, int pageSize) {
        Long userId = getLoginUserId();
        return questionRedisDAO.getPagedGroups(userId, pageNo, pageSize);
    }

    @Override
    public DeleteWithLocks getContentIdsForRemoval(List<ESQuestionVO> questionList, String taskId) {
        if (CollUtil.isEmpty(questionList) || questionList.size() == 1) {
            return new DeleteWithLocks(Collections.emptyList(), Collections.emptyList());
        }

        // 按字段分组
        Map<Key, List<ESQuestionVO>> grouped = questionList.stream()
                .collect(Collectors.groupingBy(this::buildKey));

        List<Long> toDelete = new ArrayList<>();
        // 记录当前任务获取的锁，便于最终清理（防止死锁）
        List<String> acquiredLocks = new ArrayList<>();

        try {
            for (Map.Entry<Key, List<ESQuestionVO>> entry : grouped.entrySet()) {
                List<ESQuestionVO> groupList = entry.getValue();

                if (groupList.size() <= 1) {
                    continue; // 无重复，不处理
                }

                // 1. 对当前分组加锁，防止多任务同时处理同一分组
                String groupLockKey = questionRedisDAO.buildGroupLockKey(groupList);
                Boolean groupLocked = questionRedisDAO.lock(groupLockKey, taskId); // 5分钟自动释放
                if (Boolean.FALSE.equals(groupLocked)) {
                    log.warn("分组被其他任务锁定，跳过处理。groupKey: {}, 当前任务: {}", groupLockKey, taskId);
                    continue;
                }
                acquiredLocks.add(groupLockKey); // 记录已获取的锁

                // 合并 classification 去重
                Set<String> allClassifications = groupList.stream()
                        .flatMap(q -> Optional.ofNullable(q.getClassifications())
                                .orElse(Collections.emptyList()).stream())
                        .map(c -> String.format("%s:%s###%s:%s###%s:%s###%s:%s",
                                c.getCategoryId(), c.getCategoryName(),
                                c.getSubjectId(), c.getSubjectName(),
                                c.getChapterId(), c.getChapterName(),
                                c.getSectionId(), c.getSectionName()))
                        .collect(Collectors.toSet());

                // 选择 analysis 文本最长的那一条作为保留项
                ESQuestionVO retained = groupList.stream()
                        .max(Comparator.comparingInt(q -> safeText(q.getAnalysis()).length()))
                        .orElse(groupList.getFirst()); // 兜底
                Long retainedContentId = retained.getContentId();
                if (retainedContentId == null) {
                    log.warn("分组中保留项的contentId为空，跳过处理。groupKey: {}", groupLockKey);
                    continue;
                }
                // 4. 对保留项加锁，防止并发更新classification
                String retainLockKey = questionRedisDAO.buildContentLockKey(retainedContentId);
                Boolean retainLocked = questionRedisDAO.lock(retainLockKey, taskId);
                if (Boolean.FALSE.equals(retainLocked)) {
                    log.warn("保留项被其他任务锁定，跳过处理。contentId: {}, groupKey: {}", retainedContentId, groupLockKey);
                    continue;
                }
                acquiredLocks.add(retainLockKey);

                // 判断是否需要更新 classification
                List<CmsClassificationsReqVO> merged = allClassifications.stream()
                        .map(this::parseClassification)
                        .collect(Collectors.toList());

                List<CmsClassificationsReqVO> original = Optional.ofNullable(retained.getClassifications())
                        .orElse(Collections.emptyList());
                if (!isSameClassification(original, merged)) {
                    catalogService.handleClassifications(merged, retained.getContentId(), true);
                }

                // 4. 收集待删除ID并获取删除项锁
                for (ESQuestionVO question : groupList) {
                    Long contentId = question.getContentId();
                    if (contentId == null || Objects.equals(contentId, retainedContentId)) {
                        continue;
                    }

                    String deleteLockKey = questionRedisDAO.buildContentLockKey(contentId);
                    Boolean deleteLocked = questionRedisDAO.lock(deleteLockKey, taskId);
                    if (Boolean.TRUE.equals(deleteLocked)) {
                        toDelete.add(contentId);
                        acquiredLocks.add(deleteLockKey);
                    }
                }
            }

        } catch (Exception e) {
            log.error("获取待删除ID失败", e);
            // 异常时尝试释放已获取的锁（避免部分锁残留）
            questionRedisDAO.releaseLocks(acquiredLocks, taskId);
            return new DeleteWithLocks(Collections.emptyList(), Collections.emptyList());
        }
            return new DeleteWithLocks(toDelete, acquiredLocks);
        }

        private boolean isSameClassification (List < CmsClassificationsReqVO > a, List < CmsClassificationsReqVO > b){
            if (a.size() != b.size()) return false;

            Set<String> sa = a.stream()
                    .map(c -> c.getCategoryId() + ":" + c.getSubjectId() + ":" + c.getChapterId() + ":" + c.getSectionId())
                    .collect(Collectors.toSet());

            Set<String> sb = b.stream()
                    .map(c -> c.getCategoryId() + ":" + c.getSubjectId() + ":" + c.getChapterId() + ":" + c.getSectionId())
                    .collect(Collectors.toSet());

            return sa.equals(sb);
        }

        private CmsClassificationsReqVO parseClassification (String s){
            CmsClassificationsReqVO qc = new CmsClassificationsReqVO();
            if (StringUtils.isBlank(s)) {
                return qc;
            }
            String[] parts = s.split("###");
            if (parts.length != 4) {
                return qc;
            }
            try {
                String[][] mappings = new String[4][];
                for (int i = 0; i < 4; i++) {
                    mappings[i] = parts[i].split(":", 2); // 限制分割为两个部分（ID:Name）
                }

                qc.setCategoryId(Long.valueOf(mappings[0][0]));
                qc.setCategoryName(mappings[0][1]);

                qc.setSubjectId(Long.valueOf(mappings[1][0]));
                qc.setSubjectName(mappings[1][1]);

                qc.setChapterId(Long.valueOf(mappings[2][0]));
                qc.setChapterName(mappings[2][1]);

                qc.setSectionId(Long.valueOf(mappings[3][0]));
                qc.setSectionName(mappings[3][1]);
            } catch (Exception e) {
                log.warn("parseClassification error: {}", e.getMessage());
                return qc;
            }

            return qc;
        }

        // 自定义唯一性 key（根据业务字段选择字段组合）
        record Key(
                Integer type,
                String content,
                Map<String, String> options,
                Integer parentSonType,
                String parentQuestion
        ) {
        }

        // 抽取方法
        private Key buildKey (ESQuestionVO q){
            String contentText = safeText(q.getContent());
            String parentQuestionText = safeText(q.getParentQuestion());

            return new Key(
                    q.getType(),
                    contentText,
                    q.getOptions(),
                    q.getParentSonType(),
                    parentQuestionText
            );
        }

        // 工具方法：安全提取文本
        private String safeText (String html){
            if (StringUtils.isBlank(html)) {
                return "";
            }

            // 1. 提取纯文本
            String text = Jsoup.parse(html).text();

            // 2. 保留中文、英文（大小写）和数字
            return text.replaceAll("[^\\p{IsHan}a-zA-Z0-9]", "");
        }


        // 计算两个 64 位指纹的 Hamming 距离
        private int hammingDistance ( long a, long b){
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


    }
