package cn.iocoder.yudao.module.search.constant;

/**
 * @author Lilia
 * @Description
 * @date 2025/1/20 22:56
 **/
public interface CmsSearchConstant {
    // 索引库名前缀
    String SEARCH_SOURCE_PREFIX = "cms:";

    // 索引库名
    String QUESTION_INDEX_NAME = "question";

    // 查询字段
    String QUESTION_FIELD_CONTENT = "content";

    String DELETED_FIELD = "deleted";
    String CATEGORY_ID_FIELD = "classifications.categoryId";
    String CLASSIFICATIONS_PATH = "classifications";


    // 分桶时使用的分段数（建议 4 段，每段 16 位）
    int SEGMENTS = 4;
    // 64 位指纹每段位数
    int BITS_PER_SEGMENT = 16;

    String IKAnalyzeType_Smart = "ik_smart";

    static String indexName(String uniqueId) {
        return "cc_" + uniqueId;
    }

    static String questionIndexName(String uniqueId) {
        return "question_" + uniqueId;
    }

    static String generateSearchSource(Long siteId) {
        return SEARCH_SOURCE_PREFIX + siteId;
    }

}
